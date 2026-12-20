package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.typezero.NationalDispatchCenter;
import com.typeomega.core.mega.typezero.NationalDispatchCenterMachine;
import com.typeomega.core.mega.typezero.TypeZeroBlocks;
import com.typeomega.core.mega.typezero.TypeZeroItems;

import java.util.UUID;

/** Builds the R02 grade from the documented north transform (not GTCEu's already-oriented preview). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class NationalDispatchCenterR02GameTests {

    private NationalDispatchCenterR02GameTests() {}

    private static Block block(char c) {
        return switch (c) {
            case 'K' -> NationalDispatchCenter.DEFINITION.getBlock();
            case 'I' -> GTMachines.ITEM_IMPORT_BUS[GTValues.HV].getBlock();
            case 'E' -> GTMachines.ENERGY_INPUT_HATCH[GTValues.HV].getBlock();
            case 'M' -> GTMachines.MAINTENANCE_HATCH.getBlock();
            case 'Q' -> GTMachines.ITEM_EXPORT_BUS[GTValues.HV].getBlock();
            case 'J', 'C' -> GTBlocks.CASING_STAINLESS_CLEAN.get();
            case 'A' -> GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get();
            case 'S' -> GTBlocks.CASING_STEEL_SOLID.get();
            case 'R' -> GTBlocks.CASING_STEEL_PIPE.get();
            case 'O' -> GTBlocks.METAL_SHEETS.get(DyeColor.ORANGE).get();
            case 'U' -> GTBlocks.LARGE_METAL_SHEETS.get(DyeColor.WHITE).get();
            case 'W' -> TypeZeroBlocks.CONSOLE_CASING.get();
            case '~' -> Blocks.AIR;
            default -> throw new AssertionError("unexpected R02 cell: " + c);
        };
    }

    /** Integer coords from the accepted JSON: its +X points to the player's right while facing the controller. */
    private static BlockPos at(BlockPos k, Direction front, int x, int y, int z) {
        return k.relative(front.getCounterClockWise(), x).relative(front.getOpposite(), y + 27).above(z - 1);
    }

    private static NationalDispatchCenterMachine place(GameTestHelper h, Direction front, int slot) {
        BlockPos k = TypeZeroTestRig.slot(h, slot);
        var level = h.getLevel();
        var aisles = NationalDispatchCenter.AISLES;
        h.assertTrue(aisles.length == 48 && aisles[0].length == 30 && aisles[0][0].length() == 55,
                "55x22x48 construction and 8 transparent levels for bus/atlas clearance");
        int built = 0, clear = 0, highest = -1;
        // GTCEu checks isLoaded before testing even unconstrained '.', so include the exterior empty corners.
        var cornerA = at(k, front, -27, -27, 0);
        var cornerB = at(k, front, 27, 20, 29);
        for (int cx = Math.min(cornerA.getX(), cornerB.getX()) >> 4; cx <=
                Math.max(cornerA.getX(), cornerB.getX()) >> 4; cx++)
            for (int cz = Math.min(cornerA.getZ(), cornerB.getZ()) >> 4; cz <=
                    Math.max(cornerA.getZ(), cornerB.getZ()) >> 4; cz++)
                level.setChunkForced(cx, cz, true);
        for (int y = -27; y <= 20; y++)
            for (int z = 0; z <= 29; z++)
                for (int x = -27; x <= 27; x++) {
                    char c = aisles[20 - y][z].charAt(x + 27);
                    if (c == '.') continue;
                    var pos = at(k, front, x, y, z);
                    if (c == '~') clear++;
                    else {
                        built++;
                        highest = Math.max(highest, z);
                    }
                    var state = block(c).defaultBlockState();
                    if (level.getBlockState(pos) != state) level.setBlock(pos, state, 2 | 16);
                    if ("IEMQK".indexOf(c) >= 0)
                        MetaMachine.getMachine(level, pos).setFrontFacing(front);
                }
        h.assertTrue(built == 9035 && highest == 21 && clear == 3638,
                "authored shell, six physical service positions and swept-air cell tally");
        var machine = (NationalDispatchCenterMachine) MetaMachine.getMachine(level, k);
        machine.setOwnerUUID(UUID.randomUUID());
        return machine;
    }

    private static String error(NationalDispatchCenterMachine machine) {
        var state = machine.getMultiblockState();
        return state.error == null ? "no error" : state.error.getErrorInfo().getString() + " at " + state.getPos() +
                " relative " + state.getPos().subtract(machine.getPos()) + ", found " + state.getBlockState();
    }

    @GameTest(template = "qa_empty_5x5", batch = "typezero_ndc_r02", timeoutTicks = 120)
    public static void dispatchR02FormsFourFacingsWithServicePanel(GameTestHelper h) {
        int idx = 0;
        for (Direction front : new Direction[] { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST }) {
            var machine = place(h, front, 12 + idx++);
            h.assertTrue(TypeZeroTestRig.form(machine), "four-bank R02 failed on " + front + ": " + error(machine));
            for (int x : new int[] { -3, -2, -1, 1, 2, 3 }) {
                var port = at(machine.getPos(), front, x, -27, 1);
                h.assertTrue(h.getLevel().isEmptyBlock(port.relative(front)), "facade blocked " + front + "/" + x);
            }
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "typezero_ndc_r02", timeoutTicks = 120)
    public static void dispatchR02RejectsWrongPortsAndBlockedProjection(GameTestHelper h) {
        int min = h.getLevel().getMinBuildHeight(), max = h.getLevel().getMaxBuildHeight();
        h.assertTrue(NationalDispatchCenterMachine.fitsBuildHeight(min + 1, min, max) &&
                NationalDispatchCenterMachine.fitsBuildHeight(max - 29, min, max), "inclusive real clearance limits");
        h.assertFalse(NationalDispatchCenterMachine.fitsBuildHeight(min, min, max) ||
                NationalDispatchCenterMachine.fitsBuildHeight(max - 28, min, max), "void air does not count");
        var front = Direction.NORTH;
        var machine = place(h, front, 17);
        var level = h.getLevel();
        var k = machine.getPos();
        h.assertTrue(machine.checkPatternWithLock(), "baseline must form: " + error(machine));
        int[] sockets = { -3, -2, -1, 1 };
        for (int i = 0; i < sockets.length; i++) {
            var pos = at(k, front, sockets[i], -27, 1);
            var before = level.getBlockState(pos);
            level.setBlock(pos, block('C').defaultBlockState(), 2 | 16);
            boolean optional = i == 2 && !ConfigHolder.INSTANCE.machines.enableMaintenance;
            h.assertTrue(machine.checkPatternWithLock() == optional,
                    "incorrect missing-port acceptance: " + sockets[i]);
            level.setBlock(pos, before, 2 | 16);
        }
        var reserveA = at(k, front, 2, -27, 1);
        var reserveB = at(k, front, 3, -27, 1);
        level.setBlock(reserveA, block('E').defaultBlockState(), 2 | 16);
        level.setBlock(reserveB, block('I').defaultBlockState(), 2 | 16);
        h.assertTrue(machine.checkPatternWithLock(), "both spare positions can be connected");
        level.setBlock(reserveB, block('E').defaultBlockState(), 2 | 16);
        h.assertFalse(machine.checkPatternWithLock(), "do not add a third energy hatch or change overclock balance");
        level.setBlock(reserveA, block('C').defaultBlockState(), 2 | 16);
        level.setBlock(reserveB, block('C').defaultBlockState(), 2 | 16);
        for (int[] point : new int[][] { { -9, -7, 10 }, { -25, -11, 29 } }) {
            var pos = at(k, front, point[0], point[1], point[2]);
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2 | 16);
            h.assertFalse(machine.checkPatternWithLock(), "obstructed exported geometry at " + pos);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
        }
        h.assertTrue(machine.checkPatternWithLock(), "clearing interference should restore formation");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "typezero_ndc_r02", timeoutTicks = 360)
    public static void dispatchR02ProgramsOneTransponderOnHvPanel(GameTestHelper h) {
        var level = h.getLevel();
        var k = TypeZeroTestRig.slot(h, 18);
        var machine = place(h, Direction.NORTH, 18);
        h.assertTrue(TypeZeroTestRig.form(machine), "operating fixture must form: " + error(machine));
        var recipe = (GTRecipe) level.getRecipeManager().byKey(TypeOmegaMod.id("grid_dispatch/grid_transponder"))
                .orElseThrow();
        var input = ((ItemBusPartMachine) MetaMachine.getMachine(level, k.east(3))).getInventory().storage;
        var output = ((ItemBusPartMachine) MetaMachine.getMachine(level, k.west())).getInventory().storage;
        var power = ((EnergyHatchPartMachine) MetaMachine.getMachine(level, k.east(2))).energyContainer;
        var ingredients = RecipeHelper.getInputItems(recipe);
        int[] amounts = { 2, 1, 4 };
        h.assertTrue(ingredients.size() == 3 && recipe.duration == 200, "unchanged HV three-ingredient recipe");
        for (int i = 0; i < amounts.length; i++) {
            var stack = ingredients.get(i).copy();
            stack.setCount(amounts[i]);
            h.assertTrue(input.insertItem(i, stack, false).isEmpty(), "the input bus must accept ingredient " + i);
        }
        power.changeEnergy(power.getEnergyCapacity());
        var sawWorking = new java.util.concurrent.atomic.AtomicBoolean();
        h.onEachTick(() -> {
            power.changeEnergy(power.getEnergyCapacity() - power.getEnergyStored());
            if (machine.getRecipeLogic().isWorking()) sawWorking.set(true);
        });
        h.succeedWhen(() -> {
            h.assertTrue(sawWorking.get(), "controller must actually enter the working state");
            h.assertTrue(output.getStackInSlot(0).is(TypeZeroItems.GRID_TRANSPONDER.get()) &&
                    output.getStackInSlot(0).getCount() == 1, "one programmed transponder must reach the output bus");
        });
    }
}
