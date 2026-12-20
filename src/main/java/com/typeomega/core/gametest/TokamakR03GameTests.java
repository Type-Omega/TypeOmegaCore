package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.typezero.FusionIgnition;
import com.typeomega.core.mega.typezero.Tokamak;
import com.typeomega.core.mega.typezero.TokamakMachine;
import com.typeomega.core.mega.typezero.TypeZeroRecipes;

import java.util.UUID;

@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class TokamakR03GameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    private static final int FLAGS = 2 | 16;

    private TokamakR03GameTests() {}

    // Matcher includes the crown and side polish outside the occupied 41 x 28 x 47 block volume.
    static void loadVolume(GameTestHelper h, BlockPos center) {
        loadVolume(h, center, Direction.NORTH);
        // TypeZeroTestRig clears the physical preview only. A reused test world may contain old builds
        // in the two side/top clearance layers; clear just those cells, never the actual assembly.
        for (int a = 0; a < 47; a++) for (int z = 0; z < 30; z++) for (int i = 0; i < 45; i++) {
            if ((z < 28 && i >= 2 && i <= 42) || Tokamak.AISLES[a][z].charAt(i) != '.') continue;
            var pos = center.offset(22 - i, z - 1, 46 - a);
            if (!h.getLevel().getBlockState(pos).isAir())
                h.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
        }
    }

    private static void loadVolume(GameTestHelper h, BlockPos center, Direction front) {
        var first = center.relative(front.getClockWise(), 22);
        var last = center.relative(front.getCounterClockWise(), 22).relative(front.getOpposite(), 46);
        for (int cx = Math.min(first.getX(), last.getX()) >> 4; cx <= Math.max(first.getX(), last.getX()) >> 4; cx++)
            for (int cz = Math.min(first.getZ(), last.getZ()) >> 4; cz <=
                    Math.max(first.getZ(), last.getZ()) >> 4; cz++) {
                        h.getLevel().setChunkForced(cx, cz, true);
                        h.getLevel().getChunk(cx, cz);
                    }
    }

    static String formationError(com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine m) {
        var s = m.getMultiblockState();
        var er = s.error;
        var pos = s.getPos();
        if (er == null || pos == null) return "no recorded mismatch";
        return er.getErrorInfo().getString() + " at K+" + pos.subtract(m.getPos()) + ", found " + s.getBlockState();
    }

    @GameTest(template = TEMPLATE, batch = "tokamak_r03", timeoutTicks = 100)
    public static void tokamakR03UniformUpgradesAndClearance(GameTestHelper h) {
        var p = TypeZeroTestRig.place(h, Tokamak.DEFINITION, TypeZeroTestRig.slot(h, 31), UUID.randomUUID(), null);
        var machine = (TokamakMachine) p.controller();
        var k = machine.getPos();
        var level = h.getLevel();
        loadVolume(h, k);
        var previews = Tokamak.DEFINITION.getMatchingShapes();
        h.assertTrue(previews.size() == 3, "R03 offers the three complete assembly pages");
        h.assertTrue(TypeZeroTestRig.form(machine) && machine.structureStage() == 1,
                "bronze stage forms: " + formationError(machine));
        // A shield beside the non-routing edge of the front panel is the second legal startup inlet.
        var optional = k.relative(Direction.EAST, 7);
        var old = level.getBlockState(optional);
        level.setBlock(optional, GTMachines.ENERGY_INPUT_HATCH[GTValues.HV].getBlock().defaultBlockState(), FLAGS);
        h.assertTrue(TypeZeroTestRig.form(machine), "the second startup hatch is legal at H -7");
        level.setBlock(optional, old, FLAGS);
        for (int stage = 2; stage <= 3; stage++) {
            var previous = previews.get(stage - 2).getBlocks();
            var next = previews.get(stage - 1).getBlocks();
            int changes = 0;
            for (int x = 0; x < 41; x++) for (int y = 0; y < 28; y++) for (int z = 0; z < 47; z++) {
                var target = next[x][y][z].getBlockState();
                if (target == previous[x][y][z].getBlockState()) continue;
                level.setBlock(p.at(x, y, z), target, FLAGS);
                if (++changes == 1) h.assertFalse(machine.checkPatternWithLock(), "a mixed upgrade cannot form");
            }
            h.assertTrue(changes == (stage == 2 ? 6167 : 6131), "exact approved replacement count");
            h.assertTrue(TypeZeroTestRig.form(machine) && machine.structureStage() == stage,
                    "complete material stage " + stage);
            h.assertTrue(MetaMachine.getMachine(level, k) == machine, "same controller block entity through upgrades");
        }
        // Use a cell from the top surface of the approved crown mesh, outside the physical grid.
        var crown = k.offset(0, 28, 23);
        // Pick a real reserved cell in row z=29 of the generated matcher.
        outer:
        for (int a = 0; a < Tokamak.AISLES.length; a++)
            for (int x = 0; x < Tokamak.AISLES[a][29].length(); x++)
                if (Tokamak.AISLES[a][29].charAt(x) == '.') {
                    crown = k.offset(22 - x, 28, 46 - a);
                    break outer;
                }
        level.setBlock(crown, Blocks.STONE.defaultBlockState(), FLAGS);
        h.assertFalse(machine.checkPatternWithLock(), "a blocked crown prevents formation");
        level.setBlock(crown, Blocks.AIR.defaultBlockState(), FLAGS);
        var exterior = k.offset(22, 28, 46);
        level.setBlock(exterior, Blocks.STONE.defaultBlockState(), FLAGS);
        h.assertTrue(TypeZeroTestRig.form(machine), "outside the clear envelope adjacent construction is allowed");
        level.setBlock(exterior, Blocks.AIR.defaultBlockState(), FLAGS);
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "tokamak_r03", timeoutTicks = 100)
    public static void tokamakR03AllFacadePortsAndCardinalRotations(GameTestHelper h) {
        var level = h.getLevel();
        var shape = Tokamak.DEFINITION.getMatchingShapes().get(0).getBlocks();
        int i = 0;
        for (var rotation : Rotation.values()) {
            var k = TypeZeroTestRig.slot(h, 33 + i++);
            loadVolume(h, k, rotation.rotate(Direction.NORTH));
            // Clear the full matcher, including the portion of the crown outside the buildable grid.
            for (int x = -22; x <= 22; x++) for (int y = -1; y < 29; y++) for (int z = 0; z < 47; z++) {
                var pos = k.offset(new BlockPos(x, y, z).rotate(rotation));
                if (!level.getBlockState(pos).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
            }
            // Cable/pipe approach belongs to the fixture, not the matcher: a connected pipe must remain legal.
            for (int x = -6; x <= 6; x++) {
                var approach = k.offset(new BlockPos(x, 0, -1).rotate(rotation));
                level.setBlock(approach, Blocks.AIR.defaultBlockState(), FLAGS);
            }
            for (int x = 0; x < 41; x++) for (int y = 0; y < 28; y++) for (int z = 0; z < 47; z++) {
                var s = shape[x][y][z].getBlockState();
                if (s.isAir()) continue;
                var pos = k.offset(new BlockPos(x - 20, y - 1, z).rotate(rotation));
                level.setBlock(pos, s.rotate(rotation), FLAGS);
            }
            var machine = (TokamakMachine) MetaMachine.getMachine(level, k);
            h.assertTrue(machine != null && machine.getFrontFacing() == rotation.rotate(Direction.NORTH) &&
                    TypeZeroTestRig.form(machine),
                    "the whole panel forms facing " + rotation.rotate(Direction.NORTH) + ": " +
                            (machine == null ? "missing" : formationError(machine)));
            for (int idx = -6; idx <= 6; idx++) {
                if (idx == 0) continue;
                var port = k.relative(machine.getFrontFacing().getCounterClockWise(), idx);
                var original = level.getBlockState(port);
                var part = MetaMachine.getMachine(level, port);
                h.assertTrue(part != null && part.getFrontFacing() == machine.getFrontFacing() &&
                        level.getBlockState(port.relative(part.getFrontFacing())).isAir(),
                        "operable facade port " + idx + " rotation=" + rotation + " state=" + original +
                                " partFront=" + (part == null ? "missing" : part.getFrontFacing()) + " approach=" +
                                level.getBlockState(port.relative(machine.getFrontFacing())));
                // Invalid block, not a permissible optional refill of this slot.
                level.setBlock(port, Blocks.STONE.defaultBlockState(), FLAGS);
                h.assertFalse(machine.checkPatternWithLock(), "reject an invalid port " + idx);
                level.setBlock(port, original, FLAGS);
            }
            h.assertTrue(TypeZeroTestRig.form(machine), "repaired panel forms");
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "tokamak_r03", timeoutTicks = 400)
    public static void tokamakR03HeliumThreeProducesHydrogenWithoutDtMilestone(GameTestHelper h) {
        var owner = UUID.randomUUID();
        var p = TypeZeroTestRig.place(h, Tokamak.DEFINITION, TypeZeroTestRig.slot(h, 32), owner, null);
        var machine = (TokamakMachine) p.controller();
        var level = h.getLevel();
        var k = machine.getPos();
        loadVolume(h, k);
        h.assertTrue(TypeZeroTestRig.form(machine), "the reactor forms: " + formationError(machine));
        var fuels = new net.minecraftforge.fluids.FluidStack[] { GTMaterials.Deuterium.getFluid(100),
                GTMaterials.Helium3.getFluid(100), GTMaterials.Helium.getFluid(FluidStorageKeys.LIQUID, 50) };
        for (int i = 0; i < 3; i++) {
            var hatch = (FluidHatchPartMachine) MetaMachine.getMachine(level, k.east(6 - i));
            hatch.tank.fillInternal(fuels[i], IFluidHandler.FluidAction.EXECUTE);
        }
        var delivered = new java.util.concurrent.atomic.AtomicLong();
        var dynamos = machine.getParts().stream()
                .filter(p0 -> p0 instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine)
                .map(p0 -> ((com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine) p0).energyContainer)
                .filter(buffer -> buffer.getOutputVoltage() > 0).toList();
        h.onEachTick(() -> {
            for (var buffer : dynamos) delivered.addAndGet(-buffer.changeEnergy(-buffer.getEnergyStored()));
        });
        machine.addStartChargeForTests(TokamakMachine.START_EU);
        h.succeedWhen(() -> {
            long hydrogen = 0, helium = 0;
            for (int port = 5; port <= 6; port++) {
                var fluid = ((FluidHatchPartMachine) MetaMachine.getMachine(level, k.west(port))).tank
                        .getFluidInTank(0);
                if (fluid.isFluidEqual(GTMaterials.Hydrogen.getFluid(1))) hydrogen += fluid.getAmount();
                if (fluid.isFluidEqual(GTMaterials.Helium.getFluid(1))) helium += fluid.getAmount();
            }
            h.assertTrue(hydrogen == 100 && helium == 150, "one complete unchanged D-He3 cycle yields 100/150 mB");
            h.assertTrue(
                    delivered.get() + machine.getEnergyContainer().getEnergyStored() ==
                            TypeZeroRecipes.DHE3_EUT * TypeZeroRecipes.FUSION_TICKS,
                    "four HV amps per tick for exactly one cycle");
            h.assertFalse(FusionIgnition.ignited(level.getServer(), owner), "D-He3 does not award D-T ignition");
        });
    }
}
