package com.typeomega.core.data.recipeui;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;
import com.typeomega.lib.ui.IllustratedRecipeUI;
import com.typeomega.lib.ui.InfoLines;
import com.typeomega.lib.ui.PanelLayout;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Illustrated GTNH-style recipe screens (D-435, D-535) for all non-Tokamak {@link TypeOmegaRecipeTypes}
 * alongside {@link com.typeomega.core.mega.typezero.TokamakScreen}.
 */
public final class CoreRecipeScreens {

    private static final Map<GTRecipeType, PanelLayout> LAYOUTS = new LinkedHashMap<>();
    private static boolean initialized;

    private CoreRecipeScreens() {}

    public static Map<GTRecipeType, PanelLayout> layouts() {
        return Collections.unmodifiableMap(LAYOUTS);
    }

    public static synchronized void init() {
        if (initialized) return;
        initialized = true;

        register(TypeOmegaRecipeTypes.INDUSTRIAL_APIARY, industrialApiaryLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.MUTATION_CHAMBER, mutationChamberLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.ENTANGLED_MINER, entangledMinerLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.FRAGMENT_COLLECTOR, fragmentCollectorLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.ORE_PROCESSING_PLANT, oreProcessingPlantLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.ROCKET_ASSEMBLY, rocketAssemblyLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.GRID_DISPATCH, gridDispatchLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.MISSION_CONTROL, missionControlLayout(), 0, (r, l) -> {});

        register(TypeOmegaRecipeTypes.ORBITAL_BIO_SYNTHESIS, orbitalBioSynthesisLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.STELLAR_NUCLEOSYNTHESIS, stellarNucleosynthesisLayout(), 1,
                CoreRecipeScreens::tempLine);
        register(TypeOmegaRecipeTypes.QUANTUM_COMPUTATION, quantumComputationLayout(), 1, CoreRecipeScreens::psiLine);
        register(TypeOmegaRecipeTypes.CAUSAL_INVERSION, causalInversionLayout(), 1, CoreRecipeScreens::debtLine);
        register(TypeOmegaRecipeTypes.NEGENTROPY_HARVEST, negentropyHarvestLayout(), 1,
                CoreRecipeScreens::negentropyLine);
    }

    private static void register(GTRecipeType type, PanelLayout layout, int extraLines,
                                 BiConsumer<GTRecipe, InfoLines> extra) {
        type.setRecipeUI(new IllustratedRecipeUI(type, layout, extraLines, extra));
        LAYOUTS.put(type, layout);
    }

    private static ResourceLocation art(String name) {
        return TypeOmegaMod.id("textures/gui/recipe/" + name + ".png");
    }

    private static void grid(PanelLayout.Builder b, PanelLayout.Kind kind, PanelLayout.Role role,
                             int x0, int y0, int cols, int rows) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                b.slot(kind, role, x0 + 18 * c, y0 + 18 * r);
            }
        }
    }

    private static PanelLayout industrialApiaryLayout() {
        var b = PanelLayout.builder(160, 80).art(art("industrial_apiary"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 4, 1, 3);
        b.fluid(PanelLayout.Role.INPUT, 4, 60)
                .mark("flow_right", 22, 8, 98, 64);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 120, 13, 2, 3);
        return b.build();
    }

    private static void tempLine(GTRecipe recipe, InfoLines lines) {
        int temp = recipe.data.getInt("ebf_temp");
        if (temp > 0) {
            lines.line(Component.translatable("gtceu.recipe.temperature", FormattingUtil.formatTemperature(temp)));
        }
    }

    private static void psiLine(GTRecipe recipe, InfoLines lines) {
        long psi = recipe.data.getLong("psi_cost");
        if (psi > 0) {
            lines.line(Component.translatable("typeomega.recipe.psi_cost", FormattingUtil.formatNumbers(psi)));
        }
    }

    private static void debtLine(GTRecipe recipe, InfoLines lines) {
        long debt = recipe.data.getLong("causal_debt");
        if (debt > 0) {
            lines.line(Component.translatable("typeomega.recipe.causal_debt", FormattingUtil.formatNumbers(debt)));
        }
    }

    private static void negentropyLine(GTRecipe recipe, InfoLines lines) {
        int yield = recipe.data.getInt("negentropy_yield");
        if (yield > 0) {
            lines.line(Component.translatable("typeomega.recipe.negentropy_yield", yield));
        }
    }

    private static PanelLayout orbitalBioSynthesisLayout() {
        var b = PanelLayout.builder(160, 80).art(art("orbital_bio_synthesis"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 13, 1, 3);
        grid(b, PanelLayout.Kind.FLUID, PanelLayout.Role.INPUT, 22, 22, 1, 2);
        b.mark("flow_right", 40, 20, 62, 40);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 102, 22, 2, 2);
        return b.fluid(PanelLayout.Role.OUTPUT, 138, 31).build();
    }

    private static PanelLayout stellarNucleosynthesisLayout() {
        var b = PanelLayout.builder(180, 80).art(art("stellar_nucleosynthesis"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 22, 1, 2);
        grid(b, PanelLayout.Kind.FLUID, PanelLayout.Role.INPUT, 22, 13, 1, 3);
        b.mark("flow_right", 40, 14, 80, 52);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 120, 22, 1, 2);
        grid(b, PanelLayout.Kind.FLUID, PanelLayout.Role.OUTPUT, 138, 22, 1, 2);
        return b.build();
    }

    private static PanelLayout quantumComputationLayout() {
        var b = PanelLayout.builder(160, 80).art(art("quantum_computation"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 22, 2, 2);
        grid(b, PanelLayout.Kind.FLUID, PanelLayout.Role.INPUT, 42, 22, 1, 2);
        return b.mark("flow_right", 60, 14, 78, 52)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout causalInversionLayout() {
        var b = PanelLayout.builder(180, 80).art(art("causal_inversion"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 22, 2, 2);
        grid(b, PanelLayout.Kind.FLUID, PanelLayout.Role.INPUT, 42, 22, 1, 2);
        b.mark("flow_right", 60, 20, 80, 40);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 140, 22, 1, 2);
        return b.fluid(PanelLayout.Role.OUTPUT, 158, 31).build();
    }

    private static PanelLayout negentropyHarvestLayout() {
        return PanelLayout.builder(160, 80).art(art("negentropy_harvest"))
                .item(PanelLayout.Role.INPUT, 4, 13)
                .fluid(PanelLayout.Role.INPUT, 4, 31)
                .fluid(PanelLayout.Role.INPUT, 4, 49)
                .mark("flow_right", 22, 14, 116, 52)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout mutationChamberLayout() {
        return PanelLayout.builder(160, 80).art(art("mutation_chamber"))
                .item(PanelLayout.Role.INPUT, 4, 13)
                .item(PanelLayout.Role.INPUT, 4, 31)
                .item(PanelLayout.Role.INPUT, 4, 49)
                .item(PanelLayout.Role.INPUT, 22, 22)
                .item(PanelLayout.Role.INPUT, 22, 40)
                .mark("flow_right", 40, 20, 98, 40)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout entangledMinerLayout() {
        var b = PanelLayout.builder(160, 80).art(art("entangled_miner"))
                .item(PanelLayout.Role.INPUT, 4, 31)
                .mark("flow_right", 22, 22, 98, 36);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 120, 22, 2, 2);
        return b.build();
    }

    private static PanelLayout fragmentCollectorLayout() {
        var b = PanelLayout.builder(160, 80).art(art("fragment_collector"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 22, 1, 2);
        b.mark("flow_right", 22, 8, 62, 64);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 84, 4, 4, 4);
        return b.build();
    }

    private static PanelLayout oreProcessingPlantLayout() {
        var b = PanelLayout.builder(160, 80).art(art("ore_processing_plant"))
                .item(PanelLayout.Role.INPUT, 4, 21)
                .fluid(PanelLayout.Role.INPUT, 4, 41)
                .mark("flow_right", 22, 14, 116, 52);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 138, 13, 1, 3);
        return b.build();
    }

    private static PanelLayout rocketAssemblyLayout() {
        var b = PanelLayout.builder(160, 80).art(art("rocket_assembly"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 13, 3, 3);
        return b.fluid(PanelLayout.Role.INPUT, 60, 31)
                .mark("flow_right", 78, 20, 60, 40)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout gridDispatchLayout() {
        var b = PanelLayout.builder(160, 80).art(art("grid_dispatch"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 22, 2, 2);
        return b.mark("flow_right", 40, 18, 98, 44)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout missionControlLayout() {
        return PanelLayout.builder(160, 80).art(art("mission_control"))
                .item(PanelLayout.Role.INPUT, 4, 13)
                .item(PanelLayout.Role.INPUT, 4, 31)
                .fluid(PanelLayout.Role.INPUT, 4, 51)
                .mark("flow_right", 22, 12, 116, 56)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }
}
