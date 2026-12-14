package com.typeomega.core.chem;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;

import net.minecraft.network.chat.Component;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.Locale;

/** Reaction Furnace (D-547), single-block from LV to IV; it may become a multiblock later. */
public final class ReactionFurnace {

    public static final int FIRST_TIER = GTValues.LV;
    public static final int LAST_TIER = GTValues.IV;

    public static final MachineDefinition[] MACHINES = register();

    private ReactionFurnace() {}

    public static void init() {
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.reaction_furnace", "Reaction Furnace");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.machine.reaction_furnace.tooltip",
                "Roasts sulfide dusts in air or oxygen: metal oxide out, sulfur dioxide for the lead chamber.");
    }

    private static MachineDefinition[] register() {
        MachineDefinition[] machines = new MachineDefinition[GTValues.TIER_COUNT];
        for (int tier : GTValues.tiersBetween(FIRST_TIER, LAST_TIER)) {
            String id = GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_reaction_furnace";
            machines[tier] = TypeOmegaMod.REGISTRATE
                    .machine(id, holder -> new SimpleTieredMachine(holder, tier,
                            GTMachineUtils.defaultTankSizeFunction))
                    .tier(tier)
                    .langValue("%s Reaction Furnace %s".formatted(GTValues.VLVH[tier], GTValues.VLVT[tier]))
                    .editableUI(SimpleTieredMachine.EDITABLE_UI_CREATOR.apply(TypeOmegaMod.id("reaction_furnace"),
                            TypeOmegaRecipeTypes.REACTION_FURNACE))
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(TypeOmegaRecipeTypes.REACTION_FURNACE)
                    .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT)
                    .workableTieredHullModel(GTCEu.id("block/machines/arc_furnace"))
                    .tooltips(Component.translatable("typeomega.machine.reaction_furnace.tooltip"))
                    .tooltips(GTMachineUtils.workableTiered(tier, GTValues.V[tier], GTValues.V[tier] * 64L,
                            TypeOmegaRecipeTypes.REACTION_FURNACE,
                            GTMachineUtils.defaultTankSizeFunction.applyAsInt(tier), true))
                    .register();
            com.typeomega.lib.tooltip.TooltipBorders.register(TypeOmegaMod.id(id),
                    com.typeomega.lib.tooltip.TooltipTheme.forTier(tier));
        }
        return machines;
    }
}
