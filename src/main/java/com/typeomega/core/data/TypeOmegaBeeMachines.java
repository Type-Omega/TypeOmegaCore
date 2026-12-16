package com.typeomega.core.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;

import net.minecraft.network.chat.Component;

import com.typeomega.core.TypeOmegaMod;

import java.util.Locale;

/** Farm machines: bees from LV (D-554); Seed Analyzer was retired in D-535 after Agronomica was archived. */
public final class TypeOmegaBeeMachines {

    // EN: LV is the first tier (D-554): bees start expensive and slow, each comb tier has its own acid.
    // PT: LV é o primeiro tier (D-554): abelhas começam caras e lentas, e cada tier de favo tem o seu ácido.
    // ZH: LV 为最低等级（D-554）：蜜蜂起步昂贵且缓慢，每个蜂巢等级使用各自的酸。
    public static final int FIRST_TIER = GTValues.LV;

    public static final MachineDefinition[] INDUSTRIAL_APIARY = registerApiaries();
    public static final MachineDefinition[] MUTATION_CHAMBER = registerMutationChambers();

    private static MachineDefinition[] registerMutationChambers() {
        MachineDefinition[] machines = new MachineDefinition[GTValues.TIER_COUNT];
        for (int tier : GTValues.tiersBetween(FIRST_TIER, GTValues.UV)) {
            String id = GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_mutation_chamber";
            machines[tier] = TypeOmegaMod.REGISTRATE
                    .machine(id, holder -> new SimpleTieredMachine(holder, tier,
                            GTMachineUtils.defaultTankSizeFunction))
                    .tier(tier)
                    .langValue("%s Mutation Chamber %s".formatted(GTValues.VLVH[tier], GTValues.VLVT[tier]))
                    .editableUI(SimpleTieredMachine.EDITABLE_UI_CREATOR.apply(TypeOmegaMod.id("mutation_chamber"),
                            TypeOmegaRecipeTypes.MUTATION_CHAMBER))
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(TypeOmegaRecipeTypes.MUTATION_CHAMBER)
                    .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT)
                    .workableTieredHullModel(GTCEu.id("block/machines/chemical_bath"))
                    .tooltips(Component.empty().append(com.typeomega.lib.tooltip.TooltipIcon.BIO.glyph())
                            .append(Component.translatable("typeomega.machine.mutation_chamber.tooltip")))
                    .tooltips(GTMachineUtils.workableTiered(tier, GTValues.V[tier], GTValues.V[tier] * 64L,
                            TypeOmegaRecipeTypes.MUTATION_CHAMBER,
                            GTMachineUtils.defaultTankSizeFunction.applyAsInt(tier),
                            true))
                    .register();
            com.typeomega.lib.tooltip.TooltipBorders.register(TypeOmegaMod.id(id),
                    com.typeomega.lib.tooltip.TooltipTheme.forTier(tier));
        }
        return machines;
    }

    private TypeOmegaBeeMachines() {}

    private static MachineDefinition[] registerApiaries() {
        MachineDefinition[] machines = new MachineDefinition[GTValues.TIER_COUNT];
        for (int tier : GTValues.tiersBetween(FIRST_TIER, GTValues.UV)) {
            String id = GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_industrial_apiary";
            machines[tier] = TypeOmegaMod.REGISTRATE
                    .machine(id, holder -> new IndustrialApiaryMachine(holder, tier))
                    .tier(tier)
                    .langValue("%s Industrial Apiary %s".formatted(GTValues.VLVH[tier], GTValues.VLVT[tier]))
                    .editableUI(IndustrialApiaryMachine.ui())
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(TypeOmegaRecipeTypes.INDUSTRIAL_APIARY)
                    .recipeModifiers(ApiaryUpgrades::modifier, GTRecipeModifiers.OC_NON_PERFECT,
                            ApiaryUpgrades::clampMinDuration)
                    .workableTieredHullModel(GTCEu.id("block/machines/brewery"))
                    .tooltips(Component.empty().append(com.typeomega.lib.tooltip.TooltipIcon.BIO.glyph())
                            .append(Component.translatable("typeomega.machine.industrial_apiary.tooltip.purpose")),
                            Component.translatable("typeomega.machine.industrial_apiary.tooltip.bees"),
                            Component.translatable("typeomega.machine.industrial_apiary.tooltip.upgrades"))
                    .tooltips(GTMachineUtils.workableTiered(tier, GTValues.V[tier], GTValues.V[tier] * 64L,
                            TypeOmegaRecipeTypes.INDUSTRIAL_APIARY,
                            GTMachineUtils.defaultTankSizeFunction.applyAsInt(tier),
                            true))
                    .register();
            com.typeomega.lib.tooltip.TooltipBorders.register(TypeOmegaMod.id(id),
                    com.typeomega.lib.tooltip.TooltipTheme.forTier(tier));
        }
        return machines;
    }

    public static void init() {}
}
