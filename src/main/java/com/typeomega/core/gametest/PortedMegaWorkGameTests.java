package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.raishxn.gtna.common.data.GTNAGtoMegaRecipeTypes;
import com.raishxn.gtna.common.data.GTNAItems;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.TypeOmegaMegastructures;
import com.typeomega.core.mega.common.BatchMegaMachine;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.dyson.PrecursorDysonMachine;

import java.util.List;
import java.util.UUID;

/** The D-528 megastructures do their work: take apart, mix catalysts, drill Bedrockium, launch a swarm. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class PortedMegaWorkGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private PortedMegaWorkGameTests() {}

    private interface Work {

        void run(MegaMachine m, UUID owner, List<ItemBusPartMachine> in, ItemBusPartMachine out);
    }

    /** Builds the given phase, puts two input buses and optionally one output bus, and runs. */
    private static void works(GameTestHelper helper, String shape, MultiblockMachineDefinition def, int slot,
                              boolean itemsOut, Work work) {
        works(helper, shape, def, slot, itemsOut, work, 1);
    }

    private static void works(GameTestHelper helper, String shape, MultiblockMachineDefinition def, int slot,
                              boolean itemsOut, Work work, int phaseCount) {
        if (PortedMegasGameTests.skip(helper, def, shape)) return;
        try {
            MegaMachine.anyDimensionForTests = true;
            MegaMachine m = MegaTestRig.build(helper, shape, def, phaseCount, slot);
            var a = (ItemBusPartMachine) MegaTestRig.hatch(helper, m, 0, GTMachines.ITEM_IMPORT_BUS[GTValues.UV]);
            var b = (ItemBusPartMachine) MegaTestRig.hatch(helper, m, 1, GTMachines.ITEM_IMPORT_BUS[GTValues.UV]);
            ItemBusPartMachine out = null;
            if (itemsOut)
                out = (ItemBusPartMachine) MegaTestRig.hatch(helper, m, 2, GTMachines.ITEM_EXPORT_BUS[GTValues.UV]);
            helper.assertTrue(m.checkPatternWithLock(), shape + " forms: " + MegaTestRig.error(m));
            m.onStructureFormed();
            UUID owner = UUID.randomUUID();
            StellarEngineTestRig.power(helper, owner);
            work.run(m, owner, List.of(a, b), out);
            helper.succeed();
        } finally {
            MegaMachine.anyDimensionForTests = false;
        }
    }

    private static void put(ItemBusPartMachine bus, ItemStack stack) {
        var left = stack.copy();
        for (int s = 0; s < bus.getInventory().getSlots() && !left.isEmpty(); s++)
            left = bus.getInventory().storage.insertItem(s, left, false);
    }

    private static boolean anyOut(ItemBusPartMachine out) {
        for (int s = 0; s < out.getInventory().getSlots(); s++)
            if (!out.getInventory().storage.getStackInSlot(s).isEmpty()) return true;
        return false;
    }

    private static void runUntilCrafted(GameTestHelper helper, MegaMachine m, UUID owner, GTRecipe recipe) {
        var batch = (BatchMegaMachine) m;
        for (int i = 0; i < recipe.duration / 20 + 6 && batch.crafted() == 0; i++) m.testSecond(owner);
        helper.assertTrue(batch.crafted() > 0, m.shapeName() + " ran " + recipe.id + " (" + batch.blocked() + ")");
    }

    /** The Nanite Disassembler takes an assembled item apart into its parts. */
    @GameTest(template = TEMPLATE, batch = "ported_megas_work", timeoutTicks = 1200)
    public static void naniteDisassemblerTakesThingsApart(GameTestHelper helper) {
        works(helper, TypeOmegaMegastructures.NANITE_DISASSEMBLER, TypeOmegaMegastructures.NANITE_DISASSEMBLER_DEF, 46,
                true,
                (m, owner, in, out) -> {
                    var recipes = helper.getLevel().getRecipeManager()
                            .getAllRecipesFor(GTNAGtoMegaRecipeTypes.DISASSEMBLY_RECIPES);
                    helper.assertTrue(!recipes.isEmpty(), "there are disassembly recipes");
                    GTRecipe recipe = null;
                    for (var r : recipes)
                        if (RecipeHelper.getInputItems(r).size() == 1 && RecipeHelper.getOutputFluids(r).isEmpty() &&
                                (recipe == null || r.duration < recipe.duration))
                            recipe = r;
                    helper.assertTrue(recipe != null, "an item-only disassembly recipe");
                    put(in.get(0), RecipeHelper.getInputItems(recipe).get(0).copyWithCount(16));
                    runUntilCrafted(helper, m, owner, recipe);
                    helper.assertTrue(anyOut(out), "the parts reach the output bus");
                });
    }

    /** The Dimensional Tearer makes the first Plasma Forge catalyst from its plasmas. */
    @GameTest(template = TEMPLATE, batch = "ported_megas_work", timeoutTicks = 1200)
    public static void dimensionalTearerMixesCatalysts(GameTestHelper helper) {
        works(helper, TypeOmegaMegastructures.DIMENSIONAL_TEARER, TypeOmegaMegastructures.DIMENSIONAL_TEARER_DEF, 47,
                false,
                (m, owner, in, out) -> {
                    var recipe = (GTRecipe) helper.getLevel().getRecipeManager()
                            .byKey(new net.minecraft.resources.ResourceLocation("gtna",
                                    "dimensionally_transcendent_shock/dtcc"))
                            .orElseThrow();
                    var fluids = RecipeHelper.getInputFluids(recipe);
                    for (int i = 0; i < fluids.size(); i++)
                        MegaTestRig.hatch(helper, m, 2 + i, GTMachines.FLUID_IMPORT_HATCH[GTValues.UV]);
                    var output = (FluidHatchPartMachine) MegaTestRig.hatch(helper, m, 2 + fluids.size(),
                            GTMachines.FLUID_EXPORT_HATCH[GTValues.UV]);
                    helper.assertTrue(m.checkPatternWithLock(), "the Tearer forms with its hatches");
                    m.onStructureFormed();
                    for (var fluid : fluids) {
                        var big = fluid.copy();
                        big.setAmount(64_000);
                        m.fillInputForTests(big);
                    }
                    for (var stack : RecipeHelper.getInputItems(recipe)) put(in.get(0), stack);
                    runUntilCrafted(helper, m, owner, recipe);
                    helper.assertTrue(!output.tank.getFluidInTank(0).isEmpty(), "the catalyst reaches the hatch");
                });
    }

    /** The Automated Stripmine locks Bedrock Drilling until phase 3 (D-534). */
    @GameTest(template = TEMPLATE, batch = "ported_megas_work", timeoutTicks = 1200)
    public static void automatedStripmineLocksBedrockUntilPhase3(GameTestHelper helper) {
        works(helper, TypeOmegaMegastructures.AUTOMATED_STRIPMINE, TypeOmegaMegastructures.AUTOMATED_STRIPMINE_DEF, 48,
                true,
                (m, owner, in, out) -> {
                    var recipe = (GTRecipe) helper.getLevel().getRecipeManager()
                            .byKey(new net.minecraft.resources.ResourceLocation("gtna", "bedrock_drilling_rig/" +
                                    "bedrock_dust_1"))
                            .orElseThrow();
                    for (var stack : RecipeHelper.getInputItems(recipe)) put(in.get(0), stack.copyWithCount(64));
                    m.testSecond(owner);
                    var batch = (BatchMegaMachine) m;
                    helper.assertTrue(batch.crafted() == 0,
                            "phase 1 must not run Bedrock Drilling Rig yet");
                    helper.assertTrue(batch.parallel() == 128 && batch.maxThreads() == 1,
                            "phase 1 stripmine uses 128 parallel and 1 thread");
                });
    }

    /** At phase 3+, the Automated Stripmine unlocks Bedrock Drilling Rig and 2 threads (D-534). */
    @GameTest(template = TEMPLATE, batch = "ported_megas_work", timeoutTicks = 1200)
    public static void automatedStripmineDrillsBedrockium(GameTestHelper helper) {
        works(helper, TypeOmegaMegastructures.AUTOMATED_STRIPMINE, TypeOmegaMegastructures.AUTOMATED_STRIPMINE_DEF, 51,
                true,
                (m, owner, in, out) -> {
                    var recipe = (GTRecipe) helper.getLevel().getRecipeManager()
                            .byKey(new net.minecraft.resources.ResourceLocation("gtna", "bedrock_drilling_rig/" +
                                    "bedrock_dust_1"))
                            .orElseThrow();
                    for (var stack : RecipeHelper.getInputItems(recipe)) put(in.get(0), stack.copyWithCount(64));
                    runUntilCrafted(helper, m, owner, recipe);
                    var batch = (BatchMegaMachine) m;
                    helper.assertTrue(batch.parallel() == 512 && batch.maxThreads() == 2,
                            "phase 3 stripmine scales to 512 parallel and 2 threads");
                    helper.assertTrue(anyOut(out), "the Bedrockium reaches the output bus");
                },
                3);
    }

    /** Multi-thread execution: Nanite Disassembler at phase 2 runs two distinct recipes concurrently (D-534). */
    @GameTest(template = TEMPLATE, batch = "ported_megas_work", timeoutTicks = 1200)
    public static void naniteDisassemblerRunsMultipleThreads(GameTestHelper helper) {
        works(helper, TypeOmegaMegastructures.NANITE_DISASSEMBLER, TypeOmegaMegastructures.NANITE_DISASSEMBLER_DEF, 52,
                true,
                (m, owner, in, out) -> {
                    var recipes = helper.getLevel().getRecipeManager()
                            .getAllRecipesFor(GTNAGtoMegaRecipeTypes.DISASSEMBLY_RECIPES);
                    List<GTRecipe> picked = new java.util.ArrayList<>();
                    java.util.Set<net.minecraft.world.item.Item> seen = new java.util.HashSet<>();
                    for (var r : recipes) {
                        var ins = RecipeHelper.getInputItems(r);
                        if (ins.size() == 1 && RecipeHelper.getOutputFluids(r).isEmpty() && r.duration <= 200 &&
                                seen.add(ins.get(0).getItem())) {
                            picked.add(r);
                            if (picked.size() == 2) break;
                        }
                    }
                    helper.assertTrue(picked.size() == 2, "two distinct item-only disassembly recipes");
                    put(in.get(0), RecipeHelper.getInputItems(picked.get(0)).get(0).copyWithCount(16));
                    put(in.get(1), RecipeHelper.getInputItems(picked.get(1)).get(0).copyWithCount(16));
                    var batch = (BatchMegaMachine) m;
                    int wait = Math.max(picked.get(0).duration, picked.get(1).duration) / 20 + 6;
                    for (int i = 0; i < wait && batch.activeThreads() < 2; i++) m.testSecond(owner);
                    helper.assertTrue(batch.maxThreads() == 2 && batch.activeThreads() == 2,
                            "expected 2 active threads on Nanite Disassembler phase 2, got " + batch.activeThreads() +
                                    " / " + batch.maxThreads() + " (" + batch.blocked() + ")");
                },
                2);
    }

    /** The Precursor Dyson Sphere launches modules into its swarm, and the swarm stays within the phase cap. */
    @GameTest(template = TEMPLATE, batch = "ported_megas_work", timeoutTicks = 1200)
    public static void precursorDysonLaunchesItsSwarm(GameTestHelper helper) {
        works(helper, TypeOmegaMegastructures.PRECURSOR_DYSON_SPHERE,
                TypeOmegaMegastructures.PRECURSOR_DYSON_SPHERE_DEF, 49, false, (m, owner, in, out) -> {
                    var dyson = (PrecursorDysonMachine) m;
                    put(in.get(0), GTNAItems.DYSON_SWARM_MODULE.asStack(64));
                    put(in.get(1), GTNAItems.DYSON_SWARM_MODULE.asStack(64));
                    m.testSecond(owner);
                    helper.assertTrue(dyson.modules() == 128, "two launches of 64: " + dyson.modules());
                    dyson.addModules(1_000_000);
                    helper.assertTrue(dyson.modules() == dyson.capacity(), "the swarm stops at the phase cap");
                });
    }
}
