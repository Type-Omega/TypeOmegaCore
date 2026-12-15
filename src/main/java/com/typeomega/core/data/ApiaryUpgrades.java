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

    /** Recipe modifier of the apiary: runs before the overclock. */
    public static ModifierFunction modifier(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof IndustrialApiaryMachine apiary)) return ModifierFunction.IDENTITY;
        var e = combine(apiary.upgrades);
        if (e.bonus() == 0 && e.energy() == 1 && e.duration() == 1) return ModifierFunction.IDENTITY;
        return ModifierFunction.builder()
                .outputModifier(ContentModifier.multiplier(1 + e.bonus()))
                .eutMultiplier(e.energy())
                .durationMultiplier(e.duration())
                .build();
    }
}
