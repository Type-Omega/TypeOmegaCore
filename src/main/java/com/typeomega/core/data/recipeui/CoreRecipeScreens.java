package com.typeomega.core.data.recipeui;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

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
 * Illustrated GTNH-style recipe screens (D-435) for all 9 remaining {@link TypeOmegaRecipeTypes}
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
        register(TypeOmegaRecipeTypes.SEED_ANALYZER, seedAnalyzerLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.MUTATION_CHAMBER, mutationChamberLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.ENTANGLED_MINER, entangledMinerLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.FRAGMENT_COLLECTOR, fragmentCollectorLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.ORE_PROCESSING_PLANT, oreProcessingPlantLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.ROCKET_ASSEMBLY, rocketAssemblyLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.GRID_DISPATCH, gridDispatchLayout(), 0, (r, l) -> {});
        register(TypeOmegaRecipeTypes.MISSION_CONTROL, missionControlLayout(), 0, (r, l) -> {});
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
                .mark("flow_right", 24, 36, 94, 8);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 120, 13, 2, 3);
        return b.build();
    }

    private static PanelLayout seedAnalyzerLayout() {
        return PanelLayout.builder(160, 80).art(art("seed_analyzer"))
                .item(PanelLayout.Role.INPUT, 4, 31)
                .mark("flow_right", 24, 36, 111, 8)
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
                .mark("flow_right", 42, 36, 93, 8)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout entangledMinerLayout() {
        var b = PanelLayout.builder(160, 80).art(art("entangled_miner"))
                .item(PanelLayout.Role.INPUT, 4, 31)
                .mark("flow_right", 24, 36, 94, 8);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 120, 22, 2, 2);
        return b.build();
    }

    private static PanelLayout fragmentCollectorLayout() {
        var b = PanelLayout.builder(160, 80).art(art("fragment_collector"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 22, 1, 2);
        b.mark("flow_right", 24, 36, 58, 8);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 84, 4, 4, 4);
        return b.build();
    }

    private static PanelLayout oreProcessingPlantLayout() {
        var b = PanelLayout.builder(160, 80).art(art("ore_processing_plant"))
                .item(PanelLayout.Role.INPUT, 4, 21)
                .fluid(PanelLayout.Role.INPUT, 4, 41)
                .mark("flow_right", 24, 36, 111, 8);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 138, 13, 1, 3);
        return b.build();
    }

    private static PanelLayout rocketAssemblyLayout() {
        var b = PanelLayout.builder(160, 80).art(art("rocket_assembly"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 13, 3, 3);
        return b.fluid(PanelLayout.Role.INPUT, 60, 31)
                .mark("flow_right", 80, 36, 55, 8)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout gridDispatchLayout() {
        var b = PanelLayout.builder(160, 80).art(art("grid_dispatch"));
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.INPUT, 4, 22, 2, 2);
        return b.mark("flow_right", 42, 36, 93, 8)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }

    private static PanelLayout missionControlLayout() {
        return PanelLayout.builder(160, 80).art(art("mission_control"))
                .item(PanelLayout.Role.INPUT, 4, 13)
                .item(PanelLayout.Role.INPUT, 4, 31)
                .fluid(PanelLayout.Role.INPUT, 4, 51)
                .mark("flow_right", 24, 36, 111, 8)
                .item(PanelLayout.Role.OUTPUT, 138, 31)
                .build();
    }
}
