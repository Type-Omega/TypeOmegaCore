package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.processing.TierParallel;
import com.typeomega.core.processing.TypeOmegaProcessing;

import java.util.Arrays;

@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class PlusFactoryGameTests {

    private PlusFactoryGameTests() {}

    // Approved R01 author-space coordinates (right/up/back), independent of the runtime layout loader.
    private record Rig(MultiblockMachineDefinition def, int w, int h, int d, int cells,
                       BlockPos ctrl, BlockPos input, BlockPos output, Direction outputFace,
                       BlockPos energy, BlockPos maintenance, BlockPos fluid, BlockPos keepout) {

        BlockPos at(BlockPos local, Rotation turn) {
            var centered = new BlockPos(w - 1 - local.getX() - w / 2, local.getY(), local.getZ() - d / 2);
            return p(12, 1, 12).offset(centered.rotate(turn));
        }

        MetaMachine machine(GameTestHelper g, BlockPos local, Rotation turn) {
            return MetaMachine.getMachine(g.getLevel(), g.absolutePos(at(local, turn)));
        }

        WorkableElectricMultiblockMachine build(GameTestHelper g, Rotation turn) {
            var shape = def.getMatchingShapes().get(0).getBlocks();
            g.assertTrue(shape.length == w && shape[0].length == h && shape[0][0].length == d,
                    def.getId() + " R01 JEI dimensions");
            // Install the controller last: background formation must not see a partially placed JEI page.
            g.setBlock(at(ctrl, turn), Blocks.AIR);
            int count = 0;
            for (int x = 0; x < w; x++) {
                for (int y = 0; y < h; y++) {
                    for (int z = 0; z < d; z++) {
                        var state = shape[w - 1 - x][y][z].getBlockState().rotate(turn);
                        if (!state.is(def.getBlock())) g.setBlock(at(p(x, y, z), turn), state);
                        if (!state.isAir()) count++;
                    }
                }
            }
            var controllerState = shape[w - 1 - ctrl.getX()][ctrl.getY()][ctrl.getZ()].getBlockState();
            g.setBlock(at(ctrl, turn), controllerState.rotate(turn));
            var c = (WorkableElectricMultiblockMachine) machine(g, ctrl, turn);
            g.assertTrue(count == cells && c != null && c.getDefinition() == def &&
                    c.getFrontFacing() == turn.rotate(Direction.NORTH),
                    def.getId() + " controller and bill (" + count + "/" + cells + ") at " + turn);
            boolean formed = c.checkPatternWithLock();
            var state = c.getMultiblockState();
            g.assertTrue(formed, def.getId() + " R01 formation at " + turn + ": " + state.error + ", position " +
                    state.getPos() + ", controller " + c.getPos());
            return c;
        }
    }

    private static BlockPos p(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    private static final Rig PROCESS = new Rig(TypeOmegaProcessing.PROCESSING_PLUS, 15, 11, 11, 430,
            p(12, 1, 0), p(0, 1, 3), p(14, 1, 4), Direction.WEST, p(9, 1, 10), p(11, 1, 10), p(8, 1, 10), p(0, 3, 3));
    private static final Rig ASSEMBLE = new Rig(TypeOmegaProcessing.ASSEMBLING_PLUS, 15, 8, 9, 351,
            p(11, 2, 0), p(0, 2, 3), p(14, 2, 4), Direction.WEST, p(8, 1, 8), p(10, 1, 8), p(0, 2, 4), p(0, 4, 1));
    private static final Rig SEPARATE = new Rig(TypeOmegaProcessing.SEPARATING_PLUS, 17, 11, 9, 410,
            p(2, 2, 0), p(0, 2, 3), p(6, 1, 1), Direction.NORTH, p(1, 1, 7), p(13, 1, 6), p(0, 2, 5), p(3, 5, 3));
    private static final Rig MIX = new Rig(TypeOmegaProcessing.MIXING_PLUS, 16, 10, 9, 254,
            p(1, 1, 1), p(0, 1, 2), p(15, 1, 5), Direction.WEST, p(11, 1, 8), p(13, 1, 8), p(0, 1, 3), p(2, 2, 2));

    private static void checkLayout(GameTestHelper g, Rig r) {
        for (var turn : Rotation.values()) {
            var c = r.build(g, turn);
            var in = r.machine(g, r.input, turn);
            var out = r.machine(g, r.output, turn);
            var fluid = r.machine(g, r.fluid, turn);
            var energy = r.machine(g, r.energy, turn);
            var maintenance = r.machine(g, r.maintenance, turn);
            g.assertTrue(in != null && in.getDefinition() == GTMachines.ITEM_IMPORT_BUS[GTValues.MV] &&
                    in.getFrontFacing() == turn.rotate(Direction.EAST) &&
                    out != null && out.getDefinition() == GTMachines.ITEM_EXPORT_BUS[GTValues.MV] &&
                    out.getFrontFacing() == turn.rotate(r.outputFace) &&
                    fluid != null && fluid.getDefinition() == GTMachines.FLUID_IMPORT_HATCH[GTValues.MV] &&
                    fluid.getFrontFacing() == turn.rotate(r == PROCESS ? Direction.SOUTH : Direction.EAST) &&
                    energy != null && energy.getDefinition() == GTMachines.ENERGY_INPUT_HATCH[GTValues.MV] &&
                    energy.getFrontFacing() == turn.rotate(Direction.SOUTH) &&
                    maintenance instanceof MaintenanceHatchPartMachine &&
                    maintenance.getFrontFacing() == turn.rotate(Direction.SOUTH),
                    r.def.getId() + " automation " + turn);
            var blocked = r.at(r.keepout, turn);
            g.assertTrue(g.getBlockState(blocked).isAir(), "motion clearance must start empty: " + r.keepout);
            g.setBlock(blocked, Blocks.STONE);
            g.assertTrue(!c.checkPatternWithLock(), "blocking motion clearance must prevent formation: " + r.keepout);
            g.setBlock(blocked, Blocks.AIR);
            g.assertTrue(c.checkPatternWithLock(), "removing obstruction must restore formation");
            var energyCell = r.at(r.energy, turn);
            var energyState = g.getBlockState(energyCell);
            g.setBlock(energyCell, GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get());
            g.assertTrue(!c.checkPatternWithLock(), "starter must not form with zero energy hatches");
            g.setBlock(energyCell, energyState);
            g.assertTrue(c.checkPatternWithLock(), "reinstalling the MV hatch must restore formation");
            // Unlike the old shared hall, another Plus controller may not take over this structure.
            var controllerCell = r.at(r.ctrl, turn);
            var replacement = r == PROCESS ? ASSEMBLE.def : PROCESS.def;
            g.setBlock(controllerCell, replacement.getBlock());
            var wrong = (WorkableElectricMultiblockMachine) r.machine(g, r.ctrl, turn);
            g.assertTrue(wrong != null, "foreign controller should exist for substitution test");
            wrong.setFrontFacing(turn.rotate(Direction.NORTH));
            g.assertTrue(!wrong.checkPatternWithLock(), "foreign controller must reject " + r.def.getId());
        }
        g.succeed();
    }

    private static void maps(GameTestHelper g, Rig rig, GTRecipeType... types) {
        // Order matters: it determines the first mode and the saved index of each selectable mode.
        g.assertTrue(Arrays.equals(rig.def.getRecipeTypes(), types), "changed D-367 recipe maps: " + rig.def.getId());
    }

    @GameTest(template = "qa_empty_5x5", batch = "plus_r01", timeoutTicks = 20)
    public static void plusR01RecipeContract(GameTestHelper g) {
        maps(g, PROCESS, GTRecipeTypes.BENDER_RECIPES, GTRecipeTypes.COMPRESSOR_RECIPES,
                GTRecipeTypes.FORGE_HAMMER_RECIPES, GTRecipeTypes.CUTTER_RECIPES, GTRecipeTypes.EXTRUDER_RECIPES,
                GTRecipeTypes.LATHE_RECIPES, GTRecipeTypes.WIREMILL_RECIPES, GTRecipeTypes.FORMING_PRESS_RECIPES,
                GTRecipeTypes.POLARIZER_RECIPES, GTRecipeTypes.LASER_ENGRAVER_RECIPES,
                GTRecipeTypes.FLUID_SOLIDFICATION_RECIPES);
        maps(g, ASSEMBLE, GTRecipeTypes.ASSEMBLER_RECIPES, GTRecipeTypes.CIRCUIT_ASSEMBLER_RECIPES);
        maps(g, SEPARATE, GTRecipeTypes.CENTRIFUGE_RECIPES, GTRecipeTypes.THERMAL_CENTRIFUGE_RECIPES,
                GTRecipeTypes.ELECTROLYZER_RECIPES, GTRecipeTypes.SIFTER_RECIPES, GTRecipeTypes.MACERATOR_RECIPES,
                GTRecipeTypes.EXTRACTOR_RECIPES);
        maps(g, MIX, GTRecipeTypes.CHEMICAL_RECIPES, GTRecipeTypes.MIXER_RECIPES,
                GTRecipeTypes.CHEMICAL_BATH_RECIPES, GTRecipeTypes.ORE_WASHER_RECIPES);
        g.assertTrue(TierParallel.plus(GTValues.LV) == 16 && TierParallel.plus(GTValues.MV) == 32 &&
                TierParallel.plus(GTValues.HV) == 64 && TierParallel.plus(GTValues.EV) == 128 &&
                TierParallel.plus(GTValues.IV) == 256 && TierParallel.plus(GTValues.UV) == 256, "D-367 nominal cap");
        g.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01", timeoutTicks = 80)
    public static void plusR01FlexibleServicePositions(GameTestHelper g) {
        // The first three have a marked rear reserve; the fourth keeps the original flexible casing contract.
        for (var r : new Rig[] { PROCESS, ASSEMBLE, SEPARATE, MIX }) {
            var c = r.build(g, Rotation.NONE);
            var reserve = r == PROCESS ? p(12, 1, 10) : r == ASSEMBLE ? p(12, 1, 8) :
                    r == SEPARATE ? p(15, 1, 6) : p(12, 1, 8);
            var at = r.at(reserve, Rotation.NONE);
            g.assertTrue(g.getBlockState(at).is(GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get()),
                    r.def.getId() + " starter reserve/flexible casing");
            g.setBlock(at, GTMachines.ENERGY_INPUT_HATCH[GTValues.MV].getBlock());
            g.assertTrue(c.checkPatternWithLock(), r.def.getId() + " second energy input");
            g.setBlock(at, GCYMMachines.PARALLEL_HATCH[GTValues.IV].getBlock());
            g.assertTrue(c.checkPatternWithLock(), r.def.getId() + " optional parallel hatch");
        }
        g.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01", timeoutTicks = 80)
    public static void plusR01ProcessingRotationsAndClearance(GameTestHelper g) {
        checkLayout(g, PROCESS);
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01", timeoutTicks = 80)
    public static void plusR01AssemblingRotationsAndClearance(GameTestHelper g) {
        checkLayout(g, ASSEMBLE);
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01", timeoutTicks = 80)
    public static void plusR01SeparatingRotationsAndClearance(GameTestHelper g) {
        checkLayout(g, SEPARATE);
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01", timeoutTicks = 80)
    public static void plusR01MixingRotationsAndClearance(GameTestHelper g) {
        checkLayout(g, MIX);
    }

    private static ItemStack stack(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(id)), count);
    }

    private static void run(GameTestHelper g, Rig r, String recipePath, String result, int perCraft,
                            int expectedParallel, ItemStack... ingredients) {
        var c = r.build(g, Rotation.NONE);
        c.onStructureFormed();
        var input = (ItemBusPartMachine) r.machine(g, r.input, Rotation.NONE);
        var output = (ItemBusPartMachine) r.machine(g, r.output, Rotation.NONE);
        var energy = (EnergyHatchPartMachine) r.machine(g, r.energy, Rotation.NONE);
        var service = (MaintenanceHatchPartMachine) r.machine(g, r.maintenance, Rotation.NONE);
        g.assertTrue(c.getTier() == GTValues.MV && c.getOverclockVoltage() == 128,
                "starter has one real MV energy input");
        service.fixAllMaintenanceProblems();
        energy.energyContainer.addEnergy(energy.energyContainer.getEnergyCapacity());
        if (r == PROCESS) input.getCircuitInventory().setStackInSlot(0, IntCircuitBehaviour.stack(1));
        if (r == MIX) {
            var tank = (FluidHatchPartMachine) r.machine(g, p(0, 1, 4), Rotation.NONE);
            g.assertTrue(tank != null && tank != r.machine(g, r.fluid, Rotation.NONE),
                    "second fluid intake is independent");
            tank.tank.setFluidInTank(0, new FluidStack(Fluids.WATER, 16_000));
        }
        for (int i = 0; i < ingredients.length; i++) input.getInventory().setStackInSlot(i, ingredients[i]);
        String id = "gtceu:" + recipePath;
        var product = stack(result, 1).getItem();
        int[] firstBatch = { 0 };
        g.succeedWhen(() -> {
            energy.energyContainer.addEnergy(128);
            var logic = c.getRecipeLogic();
            var last = logic.getLastRecipe();
            if (firstBatch[0] == 0 && logic.isWorking() && last != null && last.id.toString().equals(id))
                firstBatch[0] = last.parallels;
            int count = 0;
            for (int i = 0; i < output.getInventory().getSlots(); i++) {
                var slot = output.getInventory().getStackInSlot(i);
                if (slot.is(product)) count += slot.getCount();
            }
            g.assertTrue(firstBatch[0] == expectedParallel && count >= perCraft * expectedParallel,
                    r.def.getId() + " expected " + id + " x" + expectedParallel + ", " + result + " x" +
                            (perCraft * expectedParallel) + "; observed batch " + firstBatch[0] + ", products " +
                            count + ", active " + (last == null ? "none" : last.id + " x" + last.parallels));
            TypeOmegaMod.LOGGER.info("Plus R01 {}: {} x{} at {} V -> {} x{}", r.def.getId(), id,
                    firstBatch[0], c.getOverclockVoltage(), result, count);
        });
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01_operation", timeoutTicks = 350)
    public static void plusR01ProcessingBendsIron(GameTestHelper g) {
        run(g, PROCESS, "bender/bend_iron_to_plate", "gtceu:iron_plate", 1, 5, stack("minecraft:iron_ingot", 64));
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01_operation", timeoutTicks = 350)
    public static void plusR01AssemblingMakesPistons(GameTestHelper g) {
        run(g, ASSEMBLE, "assembler/sticky_piston_slime", "minecraft:sticky_piston", 1, 32,
                stack("minecraft:slime_ball", 64), stack("minecraft:piston", 64));
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01_operation", timeoutTicks = 350)
    public static void plusR01SeparatingCentrifugesCoal(GameTestHelper g) {
        run(g, SEPARATE, "centrifuge/coal_separation", "gtceu:carbon_dust", 2, 4, stack("gtceu:coal_dust", 64));
    }

    @GameTest(template = "qa_empty_24", batch = "plus_r01_operation", timeoutTicks = 350)
    public static void plusR01MixingHydratesQuicklime(GameTestHelper g) {
        run(g, MIX, "chemical_reactor/calcium_hydroxide", "gtceu:calcium_hydroxide_dust", 3, 2,
                stack("gtceu:quicklime_dust", 64));
    }
}
