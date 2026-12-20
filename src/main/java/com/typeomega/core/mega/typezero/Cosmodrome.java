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

/** R02 orbital survey launch site. The shaft air check includes the plume below the pad and full ascent. */
public final class Cosmodrome {

    public static final String ID = "cosmodrome";

    /** The layout, legend in {@code data/typeomega/multiblock/typezero/cosmodrome.txt}. */
    public static final String[][] AISLES = TypeZeroPattern.read(ID);

    public static final MultiblockMachineDefinition DEFINITION = TypeOmegaMod.REGISTRATE
            .multiblock(ID, CosmodromeMachine::new)
            .langValue("Cosmodrome")
            .rotationState(RotationState.NON_Y_AXIS)
            .allowFlip(false)
            .allowExtendedFacing(false)
            .recipeType(TypeOmegaRecipeTypes.MISSION_CONTROL)
            .recipeModifiers(CosmodromeMachine::requireLink, GTRecipeModifiers.OC_NON_PERFECT_SUBTICK)
            .appearanceBlock(GTBlocks.CASING_STAINLESS_CLEAN)
            .pattern(definition -> {
                var builder = FactoryBlockPattern.start();
                for (String[] aisle : AISLES) builder.aisle(aisle);
                return builder
                        .where('K', Predicates.controller(blocks(definition.getBlock())))
                        .where('C', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                        .where('S', blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                        .where('W', blocks(TypeZeroBlocks.CONSOLE_CASING.get()))
                        .where('R', blocks(GTBlocks.CASING_STEEL_PIPE.get()))
                        .where('O', blocks(GTBlocks.METAL_SHEETS.get(DyeColor.ORANGE).get()))
                        .where('U', blocks(GTBlocks.LARGE_METAL_SHEETS.get(DyeColor.WHITE).get()))
                        // EN: Six discrete facade ports. No casings elsewhere can substitute for them.
                        // PT: Seis portas na fachada; nenhum casco fora dela substitui essas portas.
                        // ZH: 六个接口固定在正面，其他外壳不能替换为接口。
                        .where('I', Predicates.abilities(PartAbility.IMPORT_ITEMS))
                        .where('F', Predicates.abilities(PartAbility.IMPORT_FLUIDS))
                        .where('E', Predicates.abilities(PartAbility.INPUT_ENERGY))
                        .where('Q', Predicates.abilities(PartAbility.EXPORT_ITEMS))
                        .where('H', ConfigHolder.INSTANCE.machines.enableMaintenance ?
                                Predicates.abilities(PartAbility.MAINTENANCE) :
                                blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()).or(
                                        Predicates.abilities(PartAbility.MAINTENANCE)))
                        .where('J', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()).or(
                                Predicates.abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS,
                                        PartAbility.INPUT_ENERGY, PartAbility.EXPORT_ITEMS)))
                        .where('A', Predicates.air())
                        .where('.', Predicates.any())
                        .build();
            })
            .modelProperty(com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS,
                    com.gregtechceu.gtceu.api.machine.trait.RecipeLogic.Status.IDLE)
            .model(com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel(
                    GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
                    GTCEu.id("block/multiblock/research_station"))
                    .andThen(builder -> builder.addDynamicRenderer(CosmodromeRenderer::new)))
            .tooltipBuilder(TypeOmegaTooltips.lazy(ID))
            .register();

    private Cosmodrome() {}

    public static void init() {}
}
