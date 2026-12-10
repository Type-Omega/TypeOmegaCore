package com.typeomega.core.mega.common;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * // EN: MegaRecipeEngine v2 (D-536): runs one or more distinct GTCEu recipes concurrently in threads.
 * // EN: Each thread gets 20 * speed ticks per second, runs batches of up to `parallel` items/fluids,
 * // EN: and settles EU directly with the owner's Nexus network.
 * // PT: MegaRecipeEngine v2 (D-536): roda uma ou mais receitas distintas em paralelo (threads).
 * // PT: Cada thread recebe 20 * speed ticks por segundo, executa lotes de até `parallel`,
 * // PT: e quita o EU direto na rede Nexus do dono.
 * // ZH: MegaRecipeEngine v2（D-536）：在多线程中同时运行一个或多个不同配方，每个线程按 20*speed 推进并直接在 Nexus 网络结算 EU。
 */
public final class MegaRecipeEngine {

    /** At most this many batches per second across all threads, so a fast recipe cannot hold the server. */
    public static final int MAX_BATCHES = 64;
    // EN: Parallel ceiling for every era (D-539): past it, scale comes from exclusive recipes, not bigger numbers.
    // PT: Teto de paralelos em qualquer era (D-539): dali em diante a escala vem de receita exclusiva, não de número.
    // ZH: 所有纪元的并行上限（D-539）：超过之后，规模来自专属配方，而不是更大的数字。
    public static final long MAX_PARALLEL = 65_536;

    private MegaRecipeEngine() {}

    /** Work carried over between seconds for one recipe thread. */
    public static final class Progress {

        public double ticks;
        public String recipe = "";
        public long crafted;
        public String last = "";
    }

    /** Independent progress slots for multi-thread megastructures (D-536). */
    public static final class MultiProgress {

        private final List<Progress> slots = new ArrayList<>();

        public Progress slot(int index) {
            while (slots.size() <= index) slots.add(new Progress());
            return slots.get(index);
        }

        public List<Progress> slots() {
            return slots;
        }

        public CompoundTag save() {
            CompoundTag root = new CompoundTag();
            ListTag list = new ListTag();
            for (Progress p : slots) {
                CompoundTag tag = new CompoundTag();
                tag.putDouble("ticks", p.ticks);
                tag.putString("recipe", p.recipe);
                tag.putLong("crafted", p.crafted);
                tag.putString("last", p.last);
                list.add(tag);
            }
            root.put("threads", list);
            return root;
        }

        public void load(CompoundTag root) {
            slots.clear();
            if (root == null || !root.contains("threads", Tag.TAG_LIST)) return;
            ListTag list = root.getList("threads", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag tag = list.getCompound(i);
                Progress p = new Progress();
                p.ticks = tag.getDouble("ticks");
                p.recipe = tag.getString("recipe");
                p.crafted = tag.getLong("crafted");
                p.last = tag.getString("last");
                slots.add(p);
            }
        }
    }

    public record Limits(long parallel, double speed, double euFactor, Predicate<GTRecipe> allowed, int maxBatches,
                         java.util.function.ToDoubleFunction<GTRecipe> recipeEu, int threads) {

        public Limits {
            parallel = Math.min(parallel, MAX_PARALLEL);
        }

        public Limits(long parallel, double speed, double euFactor, Predicate<GTRecipe> allowed, int maxBatches,
                      java.util.function.ToDoubleFunction<GTRecipe> recipeEu) {
            this(parallel, speed, euFactor, allowed, maxBatches, recipeEu, 1);
        }

        public Limits(long parallel, double speed, double euFactor, Predicate<GTRecipe> allowed, int maxBatches) {
            this(parallel, speed, euFactor, allowed, maxBatches, r -> 1, 1);
        }

        public Limits(long parallel, double speed, double euFactor, Predicate<GTRecipe> allowed) {
            this(parallel, speed, euFactor, allowed, MAX_BATCHES, r -> 1, 1);
        }
    }

    /** What one second did across all threads: crafts, EU spent, primary recipe summary, blocked reason, threads. */
    public record Result(long crafts, double eu, String recipe, String blocked, int batches, int activeThreads) {

        public Result(long crafts, double eu, String recipe, String blocked) {
            this(crafts, eu, recipe, blocked, 0, 0);
        }

        public Result(long crafts, double eu, String recipe, String blocked, int batches) {
            this(crafts, eu, recipe, blocked, batches, batches > 0 || !recipe.isEmpty() ? 1 : 0);
        }

        public boolean busy() {
            return crafts > 0 || !recipe.isEmpty() && blocked.isEmpty();
        }
    }

    /** Single-thread compatibility wrapper. */
    public static Result second(MegaMachine m, ServerLevel level, List<GTRecipeType> types, Limits lim,
                                Progress progress) {
        MultiProgress pool = new MultiProgress();
        pool.slots.add(progress);
        Limits singleLim = lim.threads() == 1 ? lim :
                new Limits(lim.parallel(), lim.speed(), lim.euFactor(), lim.allowed(), lim.maxBatches(),
                        lim.recipeEu(), 1);
        return second(m, level, types, singleLim, pool);
    }

    /** Multi-thread execution: each thread claims a distinct matching recipe and runs batches independently. */
    public static Result second(MegaMachine m, ServerLevel level, List<GTRecipeType> types, Limits lim,
                                MultiProgress pool) {
        int maxThreads = Math.max(1, lim.threads());
        List<GTRecipe> assigned = assignThreads(m, types, lim.allowed(), pool, maxThreads);
        if (assigned.isEmpty()) {
            for (Progress p : pool.slots()) p.ticks = 0;
            return new Result(0, 0, "", "no_recipe", 0, 0);
        }

        long totalCrafts = 0;
        double totalEu = 0;
        int totalDone = 0;
        int batchesLeft = Math.min(MAX_BATCHES, lim.maxBatches());
        String firstRecipe = "";
        String lastBlocked = "";
        int activeThreads = 0;

        for (int i = 0; i < assigned.size(); i++) {
            GTRecipe found = assigned.get(i);
            Progress slot = pool.slot(i);
            String id = found.id.toString();
            if (!id.equals(slot.recipe)) {
                slot.recipe = id;
                slot.ticks = 0;
            }
            if (firstRecipe.isEmpty()) firstRecipe = id;
            GTRecipe recipe = withoutEu(found);
            int duration = Math.max(1, recipe.duration);
            slot.ticks += 20 * lim.speed();
            activeThreads++;

            long threadCrafts = 0;
            String blocked = "";
            while (slot.ticks >= duration && batchesLeft > 0) {
                batchesLeft--;
                int capParallel = (int) Math.min(Integer.MAX_VALUE, Math.max(1L, lim.parallel()));
                int p = ParallelLogic.getParallelAmountWithoutEU(m, recipe, capParallel);
                if (p <= 0) {
                    blocked = "inputs";
                    break;
                }
                double cost = RecipeHelper.getRealEUt(found).getTotalEU() * (double) duration * p * lim.euFactor() *
                        lim.recipeEu().applyAsDouble(found);
                if (!m.pay(level, cost)) {
                    blocked = "power";
                    break;
                }
                var run = p == 1 ? recipe : recipe.copy(ContentModifier.multiplier(p), false);
                var caches = new HashMap<com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability<?>, it.unimi.dsi.fastutil.objects.Object2IntMap<?>>();
                if (!RecipeHelper.handleRecipeIO(m, run, IO.IN, caches).isSuccess()) {
                    blocked = "inputs";
                    break;
                }
                RecipeHelper.handleRecipeIO(m, run, IO.OUT, caches);
                slot.ticks -= duration;
                totalDone++;
                threadCrafts += p;
                totalCrafts += p;
                totalEu += cost;
            }
            if (!blocked.isEmpty()) {
                slot.ticks = Math.min(slot.ticks, duration);
                if (lastBlocked.isEmpty()) lastBlocked = blocked;
            }
            slot.crafted += threadCrafts;
            slot.last = id;
        }

        // Clear any leftover idle thread slots above assigned count.
        for (int i = assigned.size(); i < pool.slots().size(); i++) {
            pool.slot(i).ticks = 0;
            pool.slot(i).recipe = "";
        }

        String summary = activeThreads > 1 ? firstRecipe + " (+" + (activeThreads - 1) + ")" : firstRecipe;
        String finalBlocked = totalDone > 0 ? "" : lastBlocked;
        return new Result(totalCrafts, totalEu, summary, finalBlocked, totalDone, activeThreads);
    }

    private static List<GTRecipe> assignThreads(MegaMachine m, List<GTRecipeType> types, Predicate<GTRecipe> allowed,
                                                MultiProgress pool, int maxThreads) {
        List<GTRecipe> picked = new ArrayList<>(maxThreads);
        Set<String> claimed = new HashSet<>();

        // Preserve recipes already in flight so partial ticks carry over cleanly.
        for (int i = 0; i < Math.min(maxThreads, pool.slots().size()); i++) {
            String prev = pool.slot(i).recipe;
            if (prev.isEmpty() || claimed.contains(prev)) continue;
            GTRecipe match = findById(m, types, allowed, prev);
            if (match != null) {
                picked.add(match);
                claimed.add(prev);
            }
        }
        if (picked.size() >= maxThreads) return picked;

        for (var type : types) {
            var it = type.searchRecipe(m,
                    r -> allowed.test(r) && !claimed.contains(r.id.toString()) &&
                            RecipeHelper.matchContents(m, withoutEu(r)).isSuccess());
            while (it.hasNext() && picked.size() < maxThreads) {
                var r = it.next();
                if (r != null && claimed.add(r.id.toString())) picked.add(r);
            }
            if (picked.size() >= maxThreads) break;
        }
        return picked;
    }

    private static GTRecipe findById(MegaMachine m, List<GTRecipeType> types, Predicate<GTRecipe> allowed,
                                     String targetId) {
        for (var type : types) {
            var it = type.searchRecipe(m,
                    r -> targetId.equals(r.id.toString()) && allowed.test(r) &&
                            RecipeHelper.matchContents(m, withoutEu(r)).isSuccess());
            while (it.hasNext()) {
                var r = it.next();
                if (r != null) return r;
            }
        }
        return null;
    }

    /** The recipe without its EU: the megastructure pays it from the Nexus network instead of an energy hatch. */
    static GTRecipe withoutEu(GTRecipe r) {
        var c = r.copy();
        var eu = com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability.CAP;
        c.inputs.remove(eu);
        c.tickInputs.remove(eu);
        c.outputs.remove(eu);
        c.tickOutputs.remove(eu);
        return c;
    }
}
