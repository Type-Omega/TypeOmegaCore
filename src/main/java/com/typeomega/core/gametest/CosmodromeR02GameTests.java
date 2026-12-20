package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.rocket.TypeOmegaRocketAssembler;
import com.typeomega.core.mega.typezero.Cosmodrome;
import com.typeomega.core.mega.typezero.CosmodromeMachine;
import com.typeomega.core.mega.typezero.TypeZeroBlocks;

import java.util.UUID;

@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CosmodromeR02GameTests {

    private CosmodromeR02GameTests() {}

    private static Block block(char c) {
        return switch (c) {
            case 'K' -> Cosmodrome.DEFINITION.getBlock();
            case 'I' -> GTMachines.ITEM_IMPORT_BUS[GTValues.HV].getBlock();
            case 'F' -> GTMachines.FLUID_IMPORT_HATCH[GTValues.HV].getBlock();
            case 'E' -> GTMachines.ENERGY_INPUT_HATCH[GTValues.HV].getBlock();
            case 'Q' -> GTMachines.ITEM_EXPORT_BUS[GTValues.HV].getBlock();
            case 'H' -> GTMachines.MAINTENANCE_HATCH.getBlock();
            case 'J', 'C' -> GTBlocks.CASING_STAINLESS_CLEAN.get();
            case 'S' -> GTBlocks.CASING_STEEL_SOLID.get();
            case 'W' -> TypeZeroBlocks.CONSOLE_CASING.get();
            case 'U' -> GTBlocks.LARGE_METAL_SHEETS.get(DyeColor.WHITE).get();
            case 'O' -> GTBlocks.METAL_SHEETS.get(DyeColor.ORANGE).get();
            case 'R' -> GTBlocks.CASING_STEEL_PIPE.get();
            case 'A' -> Blocks.AIR;
            default -> throw new IllegalArgumentException("Not an R02 cell: " + c);
        };
    }

    /** Convert the authored coordinates separately from the pattern matcher and its JEI example. */
    private static BlockPos at(BlockPos k, Direction front, int x, int y, int z) {
        return k.relative(front.getCounterClockWise(), x).relative(front.getOpposite(), y + 25).above(z - 1);
    }

    private static CosmodromeMachine place(GameTestHelper h, Direction front, int slot) {
        var world = h.getLevel();
        var k = TypeZeroTestRig.slot(h, slot);
        // GTCEu checks isLoaded even for unconstrained cells, including the empty corners.
        var corner1 = at(k, front, -23, -25, 0);
        var corner2 = at(k, front, 24, 17, 0);
        for (int cx = Math.min(corner1.getX(), corner2.getX()) >> 4; cx <=
                Math.max(corner1.getX(), corner2.getX()) >> 4; cx++) {
            for (int cz = Math.min(corner1.getZ(), corner2.getZ()) >> 4; cz <=
                    Math.max(corner1.getZ(), corner2.getZ()) >> 4; cz++) {
                world.getChunk(cx, cz);
            }
        }
        int occupied = 0, clear = 0;
        for (int y = -25; y <= 17; y++) {
            for (int z = -10; z <= 98; z++) {
                String row = Cosmodrome.AISLES[17 - y][z + 10];
                for (int x = -23; x <= 24; x++) {
                    char c = row.charAt(x + 23);
                    if (c == '.') continue;
                    if (c == 'A') clear++;
                    else occupied++;
                    var pos = at(k, front, x, y, z);
                    var state = block(c).defaultBlockState();
                    if (world.getBlockState(pos) != state) world.setBlock(pos, state, 2 | 16);
                    if ("IFKEQH".indexOf(c) >= 0) MetaMachine.getMachine(world, pos).setFrontFacing(front);
                }
            }
        }
        h.assertTrue(occupied == 9968 && clear == 8269, "approved physical grade and independent clearance count");
        var machine = (CosmodromeMachine) MetaMachine.getMachine(world, k);
        machine.setOwnerUUID(UUID.randomUUID());
        return machine;
    }

    @GameTest(template = "qa_empty_5x5", batch = "cosmodrome_r02", timeoutTicks = 180)
    public static void cosmodromeR02CardinalRotations(GameTestHelper h) {
        int slot = 30;
        for (var front : Direction.Plane.HORIZONTAL) {
            var machine = place(h, front, slot++);
            h.assertTrue(TypeZeroTestRig.form(machine), "R02 accepts surveyed facade/ports facing " + front);
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "cosmodrome_r02_neg", timeoutTicks = 180)
    public static void cosmodromeR02PortAndShaftNegatives(GameTestHelper h) {
        var front = Direction.WEST;
        var world = h.getLevel();
        var machine = place(h, front, 34);
        var k = machine.getPos();
        h.assertTrue(machine.checkPatternWithLock(), "complete R02 in independent west-facing fixture");
        for (int i : new int[] { -3, -2, -1, 1, 2 }) {
            if (i == 2 && !ConfigHolder.INSTANCE.machines.enableMaintenance) continue;
            var p = at(k, front, i, -25, 1);
            var old = world.getBlockState(p);
            world.setBlock(p, GTBlocks.CASING_STAINLESS_CLEAN.getDefaultState(), 2 | 16);
            h.assertFalse(machine.checkPatternWithLock(), "missing facade role at index " + i);
            world.setBlock(p, old, 2 | 16);
        }
        // Top of ascent and exhaust below the grade, not just a blocked controller or a missing frame.
        for (int z : new int[] { -10, 50, 98 }) {
            var p = at(k, front, 0, 0, z);
            world.setBlock(p, Blocks.STONE.defaultBlockState(), 2 | 16);
            h.assertFalse(machine.checkPatternWithLock(), "blocked launch shaft at authored height " + z);
            world.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
        }
        var reserve = at(k, front, 3, -25, 1);
        world.setBlock(reserve, block('I').defaultBlockState(), 2 | 16);
        h.assertTrue(machine.checkPatternWithLock(), "reserve accepts second compatible hatch");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "cosmodrome_r02_work", timeoutTicks = 180)
    public static void cosmodromeR02RealWorkStartsOnlySurvey(GameTestHelper h) {
        var mission = place(h, Direction.NORTH, 35);
        var k = mission.getPos();
        var world = h.getLevel();
        h.assertTrue(TypeZeroTestRig.form(mission), "form launch site before testing recipes");
        var assembler = TypeZeroTestRig.place(h, TypeOmegaRocketAssembler.ROCKET_ASSEMBLER,
                k.offset(-7, 0, -25), UUID.randomUUID(), null);
        h.assertTrue(TypeZeroTestRig.form(assembler.controller()), "form linked assembly structure");
        mission.relink();
        h.assertTrue(mission.linkedAssembler() != null, "linked assembler");
        var energy = ((EnergyHatchPartMachine) MetaMachine.getMachine(world,
                at(k, Direction.NORTH, -1, -25, 1))).energyContainer;
        var bus = ((ItemBusPartMachine) MetaMachine.getMachine(world, at(k, Direction.NORTH, -3, -25, 1)))
                .getInventory().storage;
        var fluids = ((FluidHatchPartMachine) MetaMachine.getMachine(world, at(k, Direction.NORTH, -2, -25, 1))).tank;
        var logic = mission.getRecipeLogic();
        for (String path : new String[] { "lunar_survey_copy", "lunar_survey" }) {
            var id = TypeOmegaMod.id("mission_control/" + path);
            var recipe = (GTRecipe) world.getServer().getRecipeManager().byKey(id).orElseThrow();
            int slot = 0;
            for (var stack : RecipeHelper.getInputItems(recipe))
                h.assertTrue(bus.insertItem(slot++, stack.copy(), false).isEmpty(), "deliver required " + stack);
            for (var fluid : RecipeHelper.getInputFluids(recipe))
                h.assertTrue(fluids.fillInternal(fluid.copy(), IFluidHandler.FluidAction.EXECUTE) == fluid.getAmount(),
                        "deliver required fluid");
            energy.changeEnergy(energy.getEnergyCapacity() - energy.getEnergyStored());
            logic.findAndHandleRecipe();
            h.assertTrue(logic.isWorking() && logic.getLastRecipe() != null && id.equals(logic.getLastRecipe().getId()),
                    "matched actual recipe " + path);
            h.assertTrue(mission.launchTick() == CosmodromeMachine.NOT_LAUNCHED, "no launch before processing");
            logic.handleRecipeWorking();
            h.assertTrue(logic.getProgress() > 0, "real EU/t tick consumed for " + path);
            boolean survey = !path.endsWith("_copy");
            h.assertTrue(mission.launchTick() == (survey ? world.getGameTime() : CosmodromeMachine.NOT_LAUNCHED),
                    "data copy stays still, real survey timestamps ignition");
            logic.interruptRecipe();
        }
        h.assertTrue(mission.launchTick() != CosmodromeMachine.NOT_LAUNCHED, "brief stop did not reset launch");
        mission.onStructureInvalid();
        h.assertTrue(mission.launchTick() == CosmodromeMachine.NOT_LAUNCHED, "unforming cleans up the event");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "cosmodrome_r02_state", timeoutTicks = 40)
    public static void cosmodromeR02SurveyDoesNotLoopOrLaunchDataCopies(GameTestHelper h) {
        var manager = h.getLevel().getServer().getRecipeManager();
        for (String path : new String[] { "lunar_survey", "mars_survey", "lunar_survey_copy", "mars_survey_copy" }) {
            var id = TypeOmegaMod.id("mission_control/" + path);
            h.assertTrue(manager.byKey(id).isPresent(), "unchanged registered recipe " + path);
            h.assertTrue(CosmodromeMachine.isSurvey(id) == !path.endsWith("_copy"), "event only for surveys " + path);
        }
        long t = 3_000_000_000L;
        h.assertTrue(CosmodromeMachine.visualFrame(CosmodromeMachine.NOT_LAUNCHED, t, 0) == 1, "vehicle docked");
        h.assertTrue(CosmodromeMachine.visualFrame(t, t + 16, 0) < 21 &&
                CosmodromeMachine.visualFrame(t, t + 17, 0) >= 21, "24 fps, flame threshold is frame 21");
        h.assertTrue(!CosmodromeMachine.canLaunch(t, t + 99), "consecutive survey cannot reset active flight");
        h.assertTrue(CosmodromeMachine.visualFrame(t, t + 99, 1) == 121 &&
                CosmodromeMachine.visualFrame(t, t + 100, 0) == 0 &&
                CosmodromeMachine.visualFrame(t, t + 1000, 0) == 0, "spent vehicle stays absent");
        h.assertTrue(CosmodromeMachine.canLaunch(t, t + 100), "next real survey can rearm when clear");
        h.succeed();
    }
}
