package com.typeomega.core.mega.typezero;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.world.item.DyeColor;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;
import com.typeomega.core.data.TypeOmegaTooltips;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

/** R02 four-bank dispatch yard. Its grid transponder recipe and team Kardashev gate remain unchanged. */
public final class NationalDispatchCenter {

    public static final String ID = "national_dispatch_center";

    /** The layout; legend in {@code data/typeomega/multiblock/typezero/national_dispatch_center.txt}. */
    public static final String[][] AISLES = TypeZeroPattern.read(ID);

    public static final MultiblockMachineDefinition DEFINITION = TypeOmegaMod.REGISTRATE
            .multiblock(ID, NationalDispatchCenterMachine::new)
            .langValue("National Dispatch Center")
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .allowFlip(false)
            .recipeType(TypeOmegaRecipeTypes.GRID_DISPATCH)
            .recipeModifiers(GTRecipeModifiers.OC_NON_PERFECT_SUBTICK)
            .appearanceBlock(GTBlocks.CASING_STAINLESS_CLEAN)
            .pattern(definition -> {
                var builder = FactoryBlockPattern.start();
                for (String[] aisle : AISLES) builder.aisle(aisle);
                return builder
                        .where('K', Predicates.controller(blocks(definition.getBlock())))
                        // X from the player at the facade: item in, power, maintenance, K, item out, two reserves.
                        // A second energy input may use either reserve, never both (preserve the two-hatch cap).
                        .where('I', Predicates.abilities(PartAbility.IMPORT_ITEMS))
                        .where('E', Predicates.abilities(PartAbility.INPUT_ENERGY))
                        .where('M', ConfigHolder.INSTANCE.machines.enableMaintenance ?
                                Predicates.abilities(PartAbility.MAINTENANCE) :
                                blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()).or(
                                        Predicates.abilities(PartAbility.MAINTENANCE)))
                        .where('Q', Predicates.abilities(PartAbility.EXPORT_ITEMS))
                        .where('J', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                                .or(Predicates.abilities(PartAbility.IMPORT_ITEMS))
                                .or(Predicates.abilities(PartAbility.EXPORT_ITEMS))
                                .or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(1)))
                        .where('C', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                        .where('S', blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                        .where('A', blocks(GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get()))
                        .where('R', blocks(GTBlocks.CASING_STEEL_PIPE.get()))
                        .where('O', blocks(GTBlocks.METAL_SHEETS.get(DyeColor.ORANGE).get()))
                        .where('U', blocks(GTBlocks.LARGE_METAL_SHEETS.get(DyeColor.WHITE).get()))
                        .where('W', blocks(TypeZeroBlocks.CONSOLE_CASING.get()))
                        .where('~', Predicates.air())
                        .where('.', Predicates.any())
                        .build();
            })
            .modelProperty(com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS,
                    com.gregtechceu.gtceu.api.machine.trait.RecipeLogic.Status.IDLE)
            .model(com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel(
                    GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
                    GTCEu.id("block/multiblock/power_substation"))
                    .andThen(builder -> builder.addDynamicRenderer(NationalDispatchCenterRenderer::new)))
            .tooltipBuilder(TypeOmegaTooltips.lazy(ID))
            .register();

    private NationalDispatchCenter() {}

    public static void init() {}
}
