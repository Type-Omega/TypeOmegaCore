package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Apia-Core colony (Sistema Apícola, Frente 1 and 6): bees kept as counts per (species, grade), never as entities,
 * so a cycle costs O(unique species). Outputs build up in {@link #dropProgress} and leave as whole items only, so
 * the same colony gives the same items every time.
 */
public final class ApiaCoreColony {

    /** One kind of bee in the colony; {@code grade} 1 to 3 (Linhagem Mk I to Mk III). */
    public record BeeKey(String species, int grade) {

        String id() {
            return species + "#" + grade;
        }

        static BeeKey parse(String id) {
            int i = id.lastIndexOf('#');
            return new BeeKey(id.substring(0, i), Integer.parseInt(id.substring(i + 1)));
        }
    }

    /** What the colony is fed with this cycle: comb and time multipliers of the nutrient and the frame. */
    public record Feed(double nutrientCombs, double nutrientTime, double frameCombs, double frameTime,
                       boolean bioactive) {

        public static final Feed WATER = new Feed(1, 1, 1, 1, false);
    }

    /** The result of one cycle: how much of each output is now ready, the EU and the nutrient it took. */
    public record Cycle(Map<String, Integer> ready, long eu, int nutrient) {}

    // EN: Fixed 10 s cycle: the other 199 ticks simulate nothing. A bee makes what one Industrial Apiary of its tier
    // makes (4 combs per 3200 ticks, 0.25 per cycle) and draws the full VA of its tier, double the singleblock's
    // half VA: the Domo pays in energy for not needing one machine per bee.
    // PT: Ciclo fixo de 10 s: nos outros 199 ticks nada é simulado. Uma abelha faz o que um Apiário Industrial do
    // tier dela faz (4 favos a cada 3200 ticks, 0,25 por ciclo) e gasta o VA inteiro do tier, o dobro da metade
    // de VA do singleblock: o Domo paga em energia por não precisar de uma máquina por abelha.
    // ZH: 固定 10 秒周期：其余 199 刻不做任何模拟。每只蜜蜂的产量等同于其等级的一台工业蜂箱（每 3200 刻 4 个蜂巢，
    // 即每周期 0.25 个），并消耗该等级完整的 VA，是单方块一半 VA 的两倍：穹顶以能耗换取无需一蜂一机。
    public static final int CYCLE_TICKS = 200;
    public static final double COMBS_PER_BEE = 4.0 * CYCLE_TICKS / 3200;
    public static final int NUTRIENT_PER_BEE = 25;

    // EN: Biodiversity is only ever a bonus (never a nerf): a monoculture runs at 100 %, 2+ species give +5 % each
    // up to +40 % at 8, and one species of each of the 4 eco groups adds +15 % and saves 15 % nutrient.
    // PT: Biodiversidade é só bônus (nunca nerf): monocultura roda a 100 %, 2+ espécies dão +5 % cada até +40 %
    // com 8, e uma espécie de cada um dos 4 grupos ecológicos soma +15 % e economiza 15 % de nutriente.
    // ZH: 生物多样性只会带来加成（绝不削弱）：单一物种以 100% 运行，2 种及以上每种 +5%，8 种封顶 +40%；
    // 4 个生态组各有一种时再 +15% 产量并节省 15% 营养液。
    public static final double PER_SPECIES = 0.05, DIVERSITY_CAP = 0.40, SYMBIOSIS = 0.15, SYMBIOSIS_NUTRIENT = 0.85;

    private final Map<BeeKey, Integer> bees = new LinkedHashMap<>();
    private final Map<String, Double> dropProgress = new HashMap<>();

    public Map<BeeKey, Integer> bees() {
        return bees;
    }

    public int size() {
        int n = 0;
        for (int c : bees.values()) n += c;
        return n;
    }

    public void add(BeeKey key, int count) {
        bees.merge(key, count, Integer::sum);
    }

    public void clear() {
        bees.clear();
        dropProgress.clear();
    }

    public int uniqueSpecies() {
        Set<String> species = new HashSet<>();
        for (var key : bees.keySet()) species.add(key.species());
        return species.size();
    }

    public boolean symbiosis() {
        Set<com.typeomega.core.data.TypeOmegaBeeSpecies.BeeEcoGroup> groups = new HashSet<>();
        for (var key : bees.keySet()) groups.add(BeeEcoGroups.of(key.species()));
        return groups.size() == com.typeomega.core.data.TypeOmegaBeeSpecies.BeeEcoGroup.values().length;
    }

    /** Production bonus from biodiversity and symbiosis, 0 to 0.55. */
    public double biodiversityBonus() {
        int unique = uniqueSpecies();
        double bonus = unique < 2 ? 0 : Math.min(DIVERSITY_CAP, PER_SPECIES * unique);
        return symbiosis() ? bonus + SYMBIOSIS : bonus;
    }

    public static double gradeBonus(int grade) {
        return grade >= 3 ? 0.75 : grade == 2 ? 0.35 : 0;
    }

    /** Nutrient per cycle for the whole colony. */
    public int nutrientDemand() {
        return (int) Math.ceil(size() * NUTRIENT_PER_BEE * (symbiosis() ? SYMBIOSIS_NUTRIENT : 1));
    }

    /** EU per cycle: each bee draws the VA of its species' tier. */
    public long euDemand() {
        long eut = 0;
        for (var e : bees.entrySet()) eut += (long) GTValues.VA[BeeEcoGroups.tier(e.getKey().species())] * e.getValue();
        return eut * CYCLE_TICKS;
    }

    /**
     * Runs one cycle: adds this cycle's share to every output and takes the whole items out. Output keys are
     * {@code comb:<species>}, {@code wax} and {@code royal_jelly}.
     */
    public Cycle run(Feed feed) {
        double global = feed.nutrientCombs() / feed.nutrientTime() * feed.frameCombs() / feed.frameTime() *
                (1 + biodiversityBonus());
        double combs = 0;
        for (var e : bees.entrySet()) {
            double made = e.getValue() * COMBS_PER_BEE * (1 + gradeBonus(e.getKey().grade())) * global;
            dropProgress.merge("comb:" + e.getKey().species(), made, Double::sum);
            combs += made;
        }
        if (feed.bioactive()) {
            // EN: Bioactive frame extras: wax at 10 % of the combs, royal jelly at 2 % per bee.
            // PT: Extras do frame bioativo: cera a 10 % dos favos, geleia real a 2 % por abelha.
            // ZH: 生物活性框额外产出：蜂蜡为蜂巢的 10%，蜂王浆为每只蜜蜂 2%。
            dropProgress.merge("wax", combs * 0.10, Double::sum);
            dropProgress.merge("royal_jelly", size() * 0.02, Double::sum);
        }
        Map<String, Integer> ready = new LinkedHashMap<>();
        for (var e : dropProgress.entrySet()) {
            int whole = (int) Math.floor(e.getValue() + 1e-9);
            if (whole <= 0) continue;
            ready.put(e.getKey(), whole);
            e.setValue(e.getValue() - whole);
        }
        return new Cycle(ready, euDemand(), nutrientDemand());
    }

    /** Puts back what could not be ejected, so nothing is lost when the output buses are full. */
    public void refund(String key, int count) {
        dropProgress.merge(key, (double) count, Double::sum);
    }

    public CompoundTag save() {
        var tag = new CompoundTag();
        var beeTag = new CompoundTag();
        bees.forEach((k, v) -> beeTag.putInt(k.id(), v));
        tag.put("bees", beeTag);
        var progress = new CompoundTag();
        dropProgress.forEach(progress::putDouble);
        tag.put("dropProgress", progress);
        return tag;
    }

    public void load(CompoundTag tag) {
        clear();
        var beeTag = tag.getCompound("bees");
        for (String id : beeTag.getAllKeys()) bees.put(BeeKey.parse(id), beeTag.getInt(id));
        var progress = tag.getCompound("dropProgress");
        for (String id : progress.getAllKeys()) dropProgress.put(id, progress.getDouble(id));
    }
}
