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
 * Illustrated GTNH-style recipe screens for the iconic {@link TypeOmegaRecipeTypes} ({@code entangled_miner},
 * {@code mission_control}) alongside {@link com.typeomega.core.mega.typezero.TokamakScreen}.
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

        register(TypeOmegaRecipeTypes.ENTANGLED_MINER, entangledMinerLayout(), 0, (r, l) -> {});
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

    private static PanelLayout entangledMinerLayout() {
        var b = PanelLayout.builder(160, 80).art(art("entangled_miner"))
                .item(PanelLayout.Role.INPUT, 4, 31)
                .mark("flow_right", 22, 22, 98, 36);
        grid(b, PanelLayout.Kind.ITEM, PanelLayout.Role.OUTPUT, 120, 22, 2, 2);
        return b.build();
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
