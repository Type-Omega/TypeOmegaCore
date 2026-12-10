package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.route.Type0ComponentGates;

import java.util.List;

/** The lines that close Type 0 (D-520 to D-523, D-537, D-538) are loaded end to end. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class Type0LineGameTests {

    private static final List<String> LINES = List.of(
            "typeomega:chemical_reactor/apt/sodium_tungstate_from_scheelite",
            "typeomega:chemical_reactor/apt/sodium_tungstate_from_tungstate",
            "typeomega:chemical_reactor/apt/ammonium_paratungstate",
            "typeomega:electric_blast_furnace/apt/tungsten_trioxide",
            "typeomega:electric_blast_furnace/apt/tungsten_hydrogen_reduction",
            "typeomega:chemical_reactor/lithium/lithium_sulfate",
            "typeomega:chemical_reactor/lithium/lithium_carbonate",
            "typeomega:chemical_reactor/lithium/lithium_chloride",
            "gtceu:electrolyzer/decomposition_electrolyzing_lithium_chloride",
            "typeomega:chemical_reactor/rare_earth/leach_monazite",
            "typeomega:chemical_reactor/rare_earth/leach_bastnasite",
            "typeomega:centrifuge/rare_earth/sulfate",
            "typeomega:chemical_reactor/rare_earth/oxalic_acid",
            "typeomega:chemical_reactor/rare_earth/oxalate",
            "typeomega:electric_blast_furnace/rare_earth/oxide",
            "typeomega:electrolyzer/rare_earth/oxide_electrolysis",
            "typeomega:electric_blast_furnace/aod/stainless_steel",
            "typeomega:electric_blast_furnace/copper/blister_copper",
            "typeomega:electrolyzer/copper/electrorefining",
            "typeomega:centrifuge/copper/anode_slime",
            "typeomega:mixer/borosilicate_from_boric_acid");

    private Type0LineGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "type0_lines", timeoutTicks = 20)
    public static void type0ClosingLinesAreLoaded(GameTestHelper h) {
        var manager = h.getLevel().getServer().getRecipeManager();
        var missing = LINES.stream().map(ResourceLocation::new).filter(id -> manager.byKey(id).isEmpty()).toList();
        h.assertTrue(missing.isEmpty(), "Type 0 closing lines missing: " + missing);
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "type0_lines", timeoutTicks = 20)
    public static void pulsatingComponentsReplaceGtceuOnes(GameTestHelper h) {
        var manager = h.getLevel().getServer().getRecipeManager();
        var present = Type0ComponentGates.ids().stream().filter(id -> manager.byKey(id).isPresent()).toList();
        var ours = List.of("emitter_lv", "sensor_lv", "emitter_mv", "sensor_mv", "field_generator_mv");
        var missing = ours.stream().filter(n -> manager.byKey(TypeOmegaMod.id("shaped/" + n)).isEmpty()
                || manager.byKey(TypeOmegaMod.id("assembler/" + n)).isEmpty()).toList();
        var phase = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKeys().stream()
                .filter(k -> k.getNamespace().equals(TypeOmegaMod.MOD_ID) && k.getPath().contains("phase_matrix"))
                .toList();
        h.assertTrue(present.isEmpty(), "GTCEu component recipes still loaded: " + present);
        h.assertTrue(missing.isEmpty(), "Pulsating component recipes missing: " + missing);
        h.assertTrue(phase.isEmpty(), "phase matrix items still registered: " + phase);
        h.succeed();
    }
}
