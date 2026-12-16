package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.capability.recipe.CWURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Domo Apícola Industrial (Apia-Core, EV+): a closed dome that keeps a colony of caged bees as counts, with no
 * flowers or entities in the world. Every 200 ticks it takes in caged bees from the input buses, feeds them the
 * best nutrient in the hatches and ejects whole combs ({@link ApiaCoreColony}).
 */
public class ApiaCoreMachine extends WorkableElectricMultiblockMachine
                             implements com.gregtechceu.gtceu.api.machine.feature.IMachineLife {

    public static final ResourceLocation CAGE = new ResourceLocation("productivebees", "bee_cage");
    public static final String CONFIGURABLE = "productivebees:configurable_bee";

    // EN: The dome glass caps the Energy Hatches (D-539 scale): a hatch above the glass tier stops the dome. One
    // bee per amp of EV; at IV+ an Optical Computation Hatch adds one bee per 4 CWU/t.
    // PT: O vidro do domo limita as Energy Hatches (régua da D-539): hatch acima do tier do vidro para o domo. Uma
    // abelha por ampere de EV; no IV+ uma Optical Computation Hatch soma uma abelha a cada 4 CWU/t.
    // ZH: 穹顶玻璃限制能源仓等级（D-539 标尺）：能源仓高于玻璃等级时穹顶停机。每安培 EV 容纳一只蜜蜂；
    // IV 及以上时光学计算仓每 4 CWU/t 再增加一只。
    public static final int CWU_PER_BEE = 4;
    public static final double FRAME_WEAR = 0.02;

    /** A nutrient fluid (by registry id) and its comb and time multipliers (Feedstock Tuning). */
    public record Nutrient(String fluid, double combs, double time) {}

    public static final List<Nutrient> NUTRIENTS = List.of(
            new Nutrient("typeomega:enzymatic_nutrient", 1.5, 0.75),
            new Nutrient("typeomega:honey_solution", 1.25, 0.85),
            new Nutrient("gtceu:distilled_water", 1, 0.85),
            new Nutrient("minecraft:water", 1, 1));

    /** A frame (by item id), its spent form and its comb and time multipliers. */
    public record Frame(String item, String spent, double combs, double time) {}

    public static final List<Frame> FRAMES = List.of(
            new Frame("typeomega:bioactive_bee_frame", "typeomega:spent_bioactive_bee_frame", 1.5, 1),
            new Frame("typeomega:metabolic_bee_frame", "typeomega:spent_metabolic_bee_frame", 1, 0.75),
            new Frame("typeomega:waxed_bee_frame", "typeomega:spent_waxed_bee_frame", 1.25, 1));

    private final ApiaCoreColony colony = new ApiaCoreColony();
    private @Nullable Map<String, Integer> accept;
    private double frameWear;
    private int glassTier;
    private int cwuBees;
    private @Nullable Component status;
    private @Nullable TickableSubscription ticker;

    public ApiaCoreMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    public ApiaCoreColony colony() {
        return colony;
    }

    public int glassTier() {
        return glassTier;
    }

    public int hatchTier() {
        var energy = getEnergyContainer();
        return energy == null || energy.getInputVoltage() <= 0 ? 0 : GTUtil.getTierByVoltage(energy.getInputVoltage());
    }

    public int capacity() {
        var energy = getEnergyContainer();
        if (energy == null) return 0;
        return (int) (energy.getInputVoltage() * energy.getInputAmperage() / GTValues.V[GTValues.EV]) + cwuBees;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        Object glass = getMultiblockState().getMatchContext().get(ApiaCoreStructure.GLASS_KEY);
        glassTier = glass instanceof Integer t ? t : GTValues.EV;
        ticker = subscribeServerTick(ticker, this::tick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        unsubscribe(ticker);
        ticker = null;
    }

    private void tick() {
        if (getOffsetTimer() % ApiaCoreColony.CYCLE_TICKS == 0) runCycle();
    }

    /** One 10 s cycle; public so the GameTests can run it without waiting. */
    public void runCycle() {
        if (hatchTier() > glassTier) {
            status = Component.translatable("typeomega.apia_core.status.glass", GTValues.VNF[glassTier]);
            return;
        }
        requestComputation();
        absorbCages();
        if (colony.size() == 0) {
            status = Component.translatable("typeomega.apia_core.status.empty");
            return;
        }
        var nutrient = findNutrient(colony.nutrientDemand());
        if (nutrient == null) {
            status = Component.translatable("typeomega.apia_core.status.nutrient");
            return;
        }
        long eu = colony.euDemand();
        var energy = getEnergyContainer();
        if (energy.getEnergyStored() < eu) {
            status = Component.translatable("typeomega.apia_core.status.energy");
            return;
        }
        var frame = findFrame();
        drain(nutrient, colony.nutrientDemand());
        energy.changeEnergy(-eu);
        var feed = new ApiaCoreColony.Feed(nutrient.combs(), nutrient.time(), frame == null ? 1 : frame.combs(),
                frame == null ? 1 : frame.time(), frame != null && frame.item().endsWith("bioactive_bee_frame"));
        var cycle = colony.run(feed);
        if (frame != null) wearFrame(frame);
        cycle.ready().forEach(this::eject);
        status = null;
    }

    private List<IItemHandlerModifiable> items(IO io) {
        List<IItemHandlerModifiable> list = new ArrayList<>();
        for (var h : getCapabilitiesFlat(io, ItemRecipeCapability.CAP))
            if (h instanceof NotifiableItemStackHandler n) list.add(n.storage);
        return list;
    }

    private List<NotifiableFluidTank> tanks() {
        List<NotifiableFluidTank> list = new ArrayList<>();
        for (var h : getCapabilitiesFlat(IO.IN, FluidRecipeCapability.CAP))
            if (h instanceof NotifiableFluidTank t) list.add(t);
        return list;
    }

    private void requestComputation() {
        cwuBees = 0;
        if (hatchTier() < GTValues.IV) return;
        for (var h : getCapabilitiesFlat(IO.IN, CWURecipeCapability.CAP))
            if (h instanceof IOpticalComputationProvider p) {
                int max = p.requestCWUt(Integer.MAX_VALUE, true);
                cwuBees += p.requestCWUt(max, false) / CWU_PER_BEE;
            }
    }

    /** The cage's species id (without namespace), or null if it holds no Type Omega bee. */
    public static @Nullable String species(ItemStack stack) {
        if (!CAGE.equals(ForgeRegistries.ITEMS.getKey(stack.getItem())) || stack.getTag() == null) return null;
        var tag = stack.getTag();
        if (!CONFIGURABLE.equals(tag.getString("entity"))) return null;
        String type = tag.getString("type");
        String id = type.startsWith("productivebees:") ? type.substring("productivebees:".length()) : "";
        return BeeEcoGroups.known(id) ? id : null;
    }

    /** NBT {@code grade} on the cage; absent means 1 (shared contract). */
    public static int grade(ItemStack stack) {
        var tag = stack.getTag();
        return tag == null || !tag.contains("grade") ? 1 : Math.max(1, Math.min(3, tag.getInt("grade")));
    }

    public static ItemStack cage(String species, int grade, int count) {
        var item = ForgeRegistries.ITEMS.getValue(CAGE);
        if (item == null) return ItemStack.EMPTY;
        var stack = new ItemStack(item, count);
        var tag = stack.getOrCreateTag();
        tag.putString("entity", CONFIGURABLE);
        tag.putString("type", "productivebees:" + species);
        if (grade > 1) tag.putInt("grade", grade);
        return stack;
    }

    private void absorbCages() {
        int room = capacity() - colony.size();
        for (var handler : items(IO.IN)) {
            for (int slot = 0; slot < handler.getSlots() && room > 0; slot++) {
                var stack = handler.getStackInSlot(slot);
                String species = species(stack);
                if (species == null) continue;
                var key = new ApiaCoreColony.BeeKey(species, grade(stack));
                int take = Math.min(room, Math.min(stack.getCount(), allowed(key)));
                if (take <= 0) continue;
                var empty = new ItemStack(stack.getItem(), take);
                if (!insert(empty)) continue;
                colony.add(key, take);
                room -= take;
                var rest = stack.copy();
                rest.shrink(take);
                handler.setStackInSlot(slot, rest);
            }
        }
    }

    private int allowed(ApiaCoreColony.BeeKey key) {
        if (accept == null) return Integer.MAX_VALUE;
        return accept.getOrDefault(key.species() + "#" + key.grade(), 0) - colony.bees().getOrDefault(key, 0);
    }

    private @Nullable Nutrient findNutrient(int demand) {
        for (var n : NUTRIENTS) {
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(n.fluid()));
            if (fluid == null) continue;
            int have = 0;
            for (var t : tanks()) have += t.drainInternal(new FluidStack(fluid, demand), FluidAction.SIMULATE)
                    .getAmount();
            if (have >= demand) return n;
        }
        return null;
    }

    private void drain(Nutrient n, int amount) {
        Fluid fluid = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(n.fluid()));
        for (var t : tanks()) {
            if (amount <= 0) return;
            amount -= t.drainInternal(new FluidStack(fluid, amount), FluidAction.EXECUTE).getAmount();
        }
    }

    private @Nullable Frame findFrame() {
        for (var f : FRAMES) if (frameSlot(f) != null) return f;
        return null;
    }

    private int @Nullable [] frameSlot(Frame f) {
        var handlers = items(IO.IN);
        for (int h = 0; h < handlers.size(); h++)
            for (int s = 0; s < handlers.get(h).getSlots(); s++)
                if (f.item().equals(String.valueOf(ForgeRegistries.ITEMS.getKey(
                        handlers.get(h).getStackInSlot(s).getItem()))))
                    return new int[] { h, s };
        return null;
    }

    // EN: 2 % per cycle as a deterministic counter (no RNG): every 50th cycle one frame turns spent, for the Chemical
    // Bath to regenerate at 90 % (D-547).
    // PT: 2 % por ciclo como contador determinístico (sem RNG): a cada 50 ciclos um frame vira gasto, para o
    // Chemical Bath regenerar a 90 % (D-547).
    // ZH: 每周期 2% 以确定性计数器实现（无随机）：每 50 个周期一个蜂框变为废框，由化学浸洗机以 90% 再生（D-547）。
    private void wearFrame(Frame f) {
        frameWear += FRAME_WEAR;
        if (frameWear < 1 - 1e-9) return;
        var spent = ForgeRegistries.ITEMS.getValue(new ResourceLocation(f.spent()));
        var at = frameSlot(f);
        if (spent == null || at == null || !insert(new ItemStack(spent))) return;
        frameWear -= 1;
        var handler = items(IO.IN).get(at[0]);
        var stack = handler.getStackInSlot(at[1]).copy();
        stack.shrink(1);
        handler.setStackInSlot(at[1], stack);
    }

    private boolean insert(ItemStack stack) {
        var left = stack.copy();
        for (var handler : items(IO.OUT)) {
            left = ItemHandlerHelper.insertItemStacked(handler, left, true);
            if (left.isEmpty()) break;
        }
        if (!left.isEmpty()) return false;
        left = stack.copy();
        for (var handler : items(IO.OUT)) left = ItemHandlerHelper.insertItemStacked(handler, left, false);
        return true;
    }

    private void eject(String key, int count) {
        var stack = output(key);
        if (stack.isEmpty()) return;
        int left = count;
        while (left > 0) {
            int n = Math.min(left, stack.getMaxStackSize());
            if (!insert(stack.copyWithCount(n))) break;
            left -= n;
        }
        if (left > 0) colony.refund(key, left);
    }

    /** A stack of a registered item, or null when its mod (or Fase A) does not register it. */
    public static @Nullable ItemStack item(String id, int count) {
        var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return item == null || item == net.minecraft.world.item.Items.AIR ? null : new ItemStack(item, count);
    }

    /** The item of a colony output key; empty when its mod or Fase A item is not loaded. */
    public static ItemStack output(String key) {
        if (key.startsWith("comb:")) {
            var comb = ForgeRegistries.ITEMS.getValue(new ResourceLocation("productivebees", "configurable_honeycomb"));
            if (comb == null) return ItemStack.EMPTY;
            var stack = new ItemStack(comb);
            var entity = new CompoundTag();
            entity.putString("type", "productivebees:" + key.substring(5));
            stack.getOrCreateTag().put("EntityTag", entity);
            return stack;
        }
        var item = ForgeRegistries.ITEMS.getValue(key.equals("wax") ? new ResourceLocation("productivebees", "wax") :
                new ResourceLocation("typeomega", key));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    /** The colony as a Data Stick preset, with telemetry. */
    public CompoundTag preset() {
        var tag = new CompoundTag();
        var bees = new CompoundTag();
        colony.bees().forEach((k, v) -> bees.putInt(k.species() + "#" + k.grade(), v));
        tag.put("bees", bees);
        tag.putInt("size", colony.size());
        tag.putInt("unique", colony.uniqueSpecies());
        tag.putDouble("bonus", colony.biodiversityBonus());
        return tag;
    }

    public void applyPreset(CompoundTag bees) {
        var map = new LinkedHashMap<String, Integer>();
        for (String id : bees.getAllKeys()) map.put(id, bees.getInt(id));
        accept = map;
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.translatable("typeomega.apia_core.colony", colony.size(), capacity(),
                colony.uniqueSpecies()));
        text.add(Component.translatable("typeomega.apia_core.biodiversity",
                Math.round(colony.biodiversityBonus() * 100)).withStyle(ChatFormatting.GREEN));
        if (colony.symbiosis())
            text.add(Component.translatable("typeomega.apia_core.symbiosis").withStyle(ChatFormatting.AQUA));
        text.add(Component.translatable("typeomega.apia_core.glass", GTValues.VNF[glassTier]));
        if (status != null) text.add(status.copy().withStyle(ChatFormatting.RED));
    }

    @Override
    public void onMachineRemoved() {
        // EN: Breaking the controller gives the whole colony back as caged bees: no bee is ever lost.
        // PT: Quebrar o controlador devolve a colônia inteira em gaiolas: nenhuma abelha se perde.
        // ZH: 拆除控制器会以蜂笼形式返还整个蜂群：不会丢失任何蜜蜂。
        if (getLevel() == null) return;
        colony.bees().forEach((k, v) -> {
            for (int left = v; left > 0;) {
                var stack = cage(k.species(), k.grade(), left);
                stack.setCount(Math.min(left, stack.getMaxStackSize()));
                left -= stack.getCount();
                Block.popResource(getLevel(), getPos(), stack);
            }
        });
        colony.clear();
    }

    @Override
    public void saveCustomPersistedData(CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        tag.put("colony", colony.save());
        tag.putDouble("frameWear", frameWear);
        if (accept != null) {
            var a = new CompoundTag();
            accept.forEach(a::putInt);
            tag.put("accept", a);
        }
    }

    @Override
    public void loadCustomPersistedData(CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        colony.load(tag.getCompound("colony"));
        frameWear = tag.getDouble("frameWear");
        if (tag.contains("accept")) applyPreset(tag.getCompound("accept"));
    }
}
