package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/**
 * Industrial Apiary upgrades (Type Omega take on GTNH's apiary upgrades): Productive Bees' upgrade items in the
 * apiary's 4 upgrade slots. Productivity adds combs, Time shortens the cycle, both raise the energy.
 */
public final class ApiaryUpgrades {

    /** {@code bonus} extra combs (0.25 = +25 %), energy and duration multipliers, how many count. */
    public record Effect(double bonus, double energy, double duration, int max) {}

    // EN: Like GTNH, the comb bonus grows slower than the energy (4 Productivity IV: +800 % combs, x256 EU/t), so
    // the voltage of the apiary is the real ceiling.
    // PT: Como no GTNH, o bônus de favos cresce mais devagar que a energia (4 Produtividade IV: +800 % de favos,
    // x256 EU/t), então a voltagem do apiário é o teto de verdade.
    // ZH: 与 GTNH 一样，蜂巢加成的增长慢于能耗（4 个生产力 IV：蜂巢 +800%，EU/t x256），因此蜂箱的电压才是真正的上限。
    public static final Map<String, Effect> EFFECTS = Map.of(
            "productivebees:upgrade_productivity", new Effect(0.25, 1.4, 1, 4),
            "productivebees:upgrade_productivity_2", new Effect(0.5, 1.8, 1, 4),
            "productivebees:upgrade_productivity_3", new Effect(1.0, 2.5, 1, 4),
            "productivebees:upgrade_productivity_4", new Effect(2.0, 4.0, 1, 4),
            "productivebees:upgrade_time", new Effect(0, 1.5, 0.8, 2));

    private ApiaryUpgrades() {}

    public static boolean isUpgrade(ItemStack stack) {
        return EFFECTS.containsKey(id(stack));
    }

    private static String id(ItemStack stack) {
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key == null ? "" : key.toString();
    }

    /** The combined effect of the upgrades in {@code slots}; an upgrade past its limit does nothing. */
    public static Effect combine(IItemHandler slots) {
        double bonus = 0, energy = 1, duration = 1;
        Map<String, Integer> used = new java.util.HashMap<>();
        for (int i = 0; i < slots.getSlots(); i++) {
            var stack = slots.getStackInSlot(i);
            var effect = EFFECTS.get(id(stack));
            if (effect == null) continue;
            String group = id(stack).startsWith("productivebees:upgrade_productivity") ? "productivity" : id(stack);
            if (used.merge(group, 1, Integer::sum) > effect.max()) continue;
            bonus += effect.bonus();
            energy *= effect.energy();
            duration *= effect.duration();
        }
        return new Effect(bonus, energy, duration, 0);
    }

    public static final int MIN_CYCLE_TICKS = 100;

    /** Recipe modifier of the apiary: runs before the overclock (upgrades + lineage + nutrient + frame). */
    public static ModifierFunction modifier(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof IndustrialApiaryMachine apiary)) return ModifierFunction.IDENTITY;
        var e = apiary.cachedUpgrades();
        double bonus = e.bonus();
        double energy = e.energy();
        double duration = e.duration();

        // Lineage grade (Mk I = 1, Mk II = +35%, Mk III = +75%, additive) and catalytic frame
        for (int i = 0; i < apiary.importItems.getSlots(); i++) {
            var stack = apiary.importItems.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (key == null) continue;
            if ("productivebees".equals(key.getNamespace()) && "bee_cage".equals(key.getPath())) {
                int grade = BeeCageIngredient.gradeOf(stack);
                if (grade == 2) bonus += 0.35;
                else if (grade >= 3) bonus += 0.75;
            } else if ("typeomega".equals(key.getNamespace())) {
                switch (key.getPath()) {
                    case "waxed_bee_frame" -> bonus += 0.25;
                    case "metabolic_bee_frame" -> duration *= 0.75;
                    case "bioactive_bee_frame" -> bonus += 0.50;
                    default -> {}
                }
            }
        }

        // Feedstock tuning (nutrient fluid in tank 0)
        var fluid = apiary.importFluids.getFluidInTank(0);
        if (!fluid.isEmpty()) {
            var fkey = ForgeRegistries.FLUIDS.getKey(fluid.getFluid());
            if (fkey != null) {
                String fid = fkey.toString();
                if ("gtceu:distilled_water".equals(fid)) {
                    duration *= 0.85;
                } else if ("typeomega:honey_solution".equals(fid)) {
                    bonus += 0.25;
                    duration *= 0.85;
                } else if ("typeomega:enzymatic_nutrient".equals(fid)) {
                    bonus += 0.50;
                    duration *= 0.75;
                }
            }
        }

        if (bonus == 0 && energy == 1 && duration == 1) return ModifierFunction.IDENTITY;
        return ModifierFunction.builder()
                .outputModifier(ContentModifier.multiplier(1 + bonus))
                .eutMultiplier(energy)
                .durationMultiplier(duration)
                .build();
    }

    /**
     * // EN: Like GTNH's MTEIndustrialApiary, clamps cycle duration to >= 100 ticks (5 s) and converts excess speed
     * // EN: into comb output multiplier to protect server TPS.
     * // PT: Como no MTEIndustrialApiary do GTNH, trava o ciclo em >= 100 ticks (5 s) e converte o excesso de
     * // PT: velocidade em multiplicador de favos para proteger o TPS.
     * // ZH: 与 GTNH 的 MTEIndustrialApiary 一样，将周期限制在 >= 100 tick（5 秒），并将多余速度转化为蜂巢倍率以保护 TPS。
     */
    public static ModifierFunction clampMinDuration(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof IndustrialApiaryMachine) || recipe.duration >= MIN_CYCLE_TICKS || recipe.duration <= 0)
            return ModifierFunction.IDENTITY;
        double scale = (double) MIN_CYCLE_TICKS / recipe.duration;
        return ModifierFunction.builder()
                .durationMultiplier(scale)
                .outputModifier(ContentModifier.multiplier(scale))
                .build();
    }
}
