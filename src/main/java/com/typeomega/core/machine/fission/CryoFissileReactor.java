package com.typeomega.core.machine.fission;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;

import net.minecraft.world.item.DyeColor;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

public final class CryoFissileReactor {

    public static final String[][] LAYERS = loadLayers();

    private static String[][] loadLayers() {
        var layers = new String[49][42];
        try (var input = CryoFissileReactor.class.getResourceAsStream(
                "/assets/typeomega/render/cryo_fissile_reactor/layers.txt");
                var reader = new java.io.BufferedReader(new java.io.InputStreamReader(
                        java.util.Objects.requireNonNull(input), java.nio.charset.StandardCharsets.US_ASCII))) {
            for (var layer : layers) {
                for (int z = 0; z < layer.length; z++) {
                    String row = reader.readLine();
                    if (row == null || row.length() != 41) throw new IllegalStateException("Invalid reactor layer");
                    layer[z] = row;
                }
            }
            if (reader.readLine() != null) throw new IllegalStateException("Extra reactor layers");
            return layers;
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    public static final MultiblockMachineDefinition CRYO_FISSILE_REACTOR = TypeOmegaMod.REGISTRATE
            .multiblock("cryo_fissile_reactor", CryoFissileReactorMachine::new)
            .langValue("Cryo-Fissile Reactor")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(TypeOmegaRecipeTypes.FISSION_CRYO)
            .generator(true)
            .recipeModifiers(GTRecipeModifiers.OC_NON_PERFECT)
            .appearanceBlock(GTBlocks.CASING_TITANIUM_STABLE)
            .pattern(def -> {
                var b = FactoryBlockPattern.start();
                for (int z = 0; z < LAYERS[0].length; z++) {
                    String[] aisle = new String[LAYERS.length];
                    for (int y = 0; y < LAYERS.length; y++) {
                        aisle[y] = LAYERS[y][z];
                    }
                    b.aisle(aisle);
                }
                return b.where('@', Predicates.controller(blocks(def.getBlock())))
                        .where('R', blocks(GTBlocks.CASING_TITANIUM_STABLE.get()).setMinGlobalLimited(180)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.autoAbilities(true, false, false)))
                        .where('V', blocks(GTBlocks.CASING_ENGINE_INTAKE.get()))
                        .where('H', blocks(GTBlocks.CASING_GRATE.get()))
                        .where('C', blocks(GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get()))
                        .where('S', blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                        .where('G', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                        .where('A', Predicates.air())
                        .where('P', blocks(GTBlocks.CASING_TITANIUM_PIPE.get()))
                        .where('L', blocks(GTBlocks.LAMPS.get(DyeColor.CYAN).get()))
                        .where('.', Predicates.any())
                        .build();
            })
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(GTMachineModels.createWorkableCasingMachineModel(
                    GTCEu.id("block/casings/solid/machine_casing_stable_titanium"),
                    GTCEu.id("block/multiblock/fusion_reactor"))
                    .andThen(builder -> builder.addDynamicRenderer(CryoCherenkovRenderer::new)))
            .tooltipBuilder(com.typeomega.core.data.TypeOmegaTooltips.lazy("cryo_fissile_reactor"))
            .register();

    private CryoFissileReactor() {}

    public static void init() {}
}
