package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.processing.TierParallel;
import com.typeomega.core.processing.TypeOmegaProcessing;

import java.util.HashMap;
import java.util.Map;

/**
 * F3 machines (D-365 to D-369): each forms from its preview and breaks without a key block; GTL's parallels.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class ProcessingGameTests {

    private ProcessingGameTests() {}

    private static void forms(GameTestHelper h, MultiblockMachineDefinition def) {
        var c = FragmentCollectorGameTests.build(h, def, null);
        h.assertTrue(c != null && c.checkPattern(), def.getName() + " must form from its preview");
        h.succeed();
    }

    private static void breaks(GameTestHelper h, MultiblockMachineDefinition def, Block remove) {
        var c = FragmentCollectorGameTests.build(h, def, remove);
        h.assertTrue(c != null && !c.checkPattern(), def.getName() + " must not form without " + remove);
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void largeFurnaceForms(GameTestHelper h) {
        var def = TypeOmegaProcessing.LARGE_FURNACE;
        var cells = def.getMatchingShapes().get(0).getBlocks();
        h.assertTrue(cells.length == 17 && cells[0].length == 7 && cells[0][0].length == 8, "17 × 7 × 8 JEI grid");
        Map<Block, Integer> bill = new HashMap<>();
        for (var plane : cells)
            for (var line : plane)
                for (var cell : line)
                    if (!cell.getBlockState().isAir()) bill.merge(cell.getBlockState().getBlock(), 1, Integer::sum);
        h.assertTrue(bill.values().stream().mapToInt(Integer::intValue).sum() == 452 &&
                bill.getOrDefault(GTBlocks.CASING_STEEL_SOLID.get(), 0) == 207 &&
                bill.getOrDefault(GTBlocks.CASING_PRIMITIVE_BRICKS.get(), 0) == 196 &&
                bill.getOrDefault(GTBlocks.CASING_COKE_BRICKS.get(), 0) == 32 &&
                bill.getOrDefault(GTBlocks.CASING_TEMPERED_GLASS.get(), 0) == 12,
                "LV bill is 207 steel (including reserve), 196 firebricks, 32 coke bricks, 12 glass and 5 machines");
        forms(h, def);
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void largeFurnaceNeedsThermalLining(GameTestHelper h) {
        breaks(h, TypeOmegaProcessing.LARGE_FURNACE, GTBlocks.CASING_COKE_BRICKS.get());
    }

    // EN: The helper places the north-facing JEI page at (+1,+1,+1).
    // PT: O auxiliar monta a página norte do JEI a partir de (+1,+1,+1).
    // ZH: 测试辅助方法从 (+1,+1,+1) 放置朝北的 JEI 结构。
    private static BlockPos furnaceCell(int x, int y, int z) {
        return new BlockPos(17 - x, y + 1, z + 1);
    }

    private static MetaMachine furnacePart(GameTestHelper h, int x, int y, int z) {
        return MetaMachine.getMachine(h.getLevel(), h.absolutePos(furnaceCell(x, y, z)));
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void largeFurnaceRequiresClearHeatGallery(GameTestHelper h) {
        var c = FragmentCollectorGameTests.build(h, TypeOmegaProcessing.LARGE_FURNACE, null);
        h.setBlock(furnaceCell(5, 3, 3), Blocks.STONE);
        h.assertTrue(c != null && !c.checkPattern(),
                "a blocked heat rail behind the sight glass must prevent formation");
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 100)
    public static void largeFurnaceFormsInFourDirections(GameTestHelper h) {
        var def = TypeOmegaProcessing.LARGE_FURNACE;
        var cells = def.getMatchingShapes().get(0).getBlocks();
        var origin = new BlockPos(12, 1, 12);
        for (var turn : Rotation.values()) {
            for (int x = 0; x < cells.length; x++)
                for (int y = 0; y < cells[x].length; y++)
                    for (int z = 0; z < cells[x][y].length; z++)
                        h.setBlock(origin.offset(new BlockPos(x - 8, y, z).rotate(turn)),
                                cells[x][y][z].getBlockState().rotate(turn));
            var c = (WorkableElectricMultiblockMachine) MetaMachine.getMachine(h.getLevel(),
                    h.absolutePos(origin.above()));
            h.assertTrue(c != null && c.getFrontFacing() == turn.rotate(Direction.NORTH) && c.checkPattern(),
                    "the rotated starter pattern must form at " + turn);
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void largeFurnaceAcceptsRearReserve(GameTestHelper h) {
        var c = FragmentCollectorGameTests.build(h, TypeOmegaProcessing.LARGE_FURNACE, null);
        var reserve = furnaceCell(14, 1, 7);
        h.setBlock(reserve, GTMachines.ENERGY_INPUT_HATCH[GTValues.LV].getBlock());
        h.assertTrue(c != null && c.checkPattern(), "the rear reserve accepts a second energy hatch");
        h.setBlock(reserve, GCYMMachines.PARALLEL_HATCH[GTValues.IV].getBlock());
        h.assertTrue(c.checkPattern(), "the rear reserve accepts the optional parallel hatch");
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 420)
    public static void largeFurnaceSmeltsAtLv(GameTestHelper h) {
        var c = (WorkableElectricMultiblockMachine) FragmentCollectorGameTests.build(h,
                TypeOmegaProcessing.LARGE_FURNACE, null);
        h.assertTrue(c != null && c.checkPattern(), "LV starter layout must form");
        c.onStructureFormed();
        var input = (ItemBusPartMachine) furnacePart(h, 0, 2, 2);
        var output = (ItemBusPartMachine) furnacePart(h, 16, 2, 2);
        var energy = (EnergyHatchPartMachine) furnacePart(h, 2, 1, 7);
        var maintenance = (MaintenanceHatchPartMachine) furnacePart(h, 8, 1, 7);
        h.assertTrue(c.getTier() == GTValues.LV && c.getFrontFacing() == Direction.NORTH &&
                input.getFrontFacing() == Direction.EAST && output.getFrontFacing() == Direction.WEST &&
                energy.getFrontFacing() == Direction.SOUTH && maintenance.getFrontFacing() == Direction.SOUTH,
                "LV preview hatches must face outward on the approved automation faces");
        maintenance.fixAllMaintenanceProblems();
        energy.energyContainer.addEnergy(energy.energyContainer.getEnergyCapacity());
        input.getInventory().setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 64));
        boolean[] workedInParallel = { false };
        h.succeedWhen(() -> {
            energy.energyContainer.addEnergy(32);
            var logic = c.getRecipeLogic();
            if (logic.isWorking() && logic.getLastRecipe() != null && logic.getLastRecipe().parallels == 64)
                workedInParallel[0] = true;
            var result = output.getInventory().getStackInSlot(0);
            h.assertTrue(workedInParallel[0] && result.is(Items.STONE) && result.getCount() == 64,
                    "expected one 64-way LV batch, got " + result + "; input: " +
                            input.getInventory().getStackInSlot(0) +
                            "; " + logic.getStatus() + "; parallels: " +
                            (logic.getLastRecipe() != null ? logic.getLastRecipe().parallels : 0));
        });
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void largeFurnaceStillHonorsItemsSpaceAndVoltage(GameTestHelper h) {
        var c = (WorkableElectricMultiblockMachine) FragmentCollectorGameTests.build(h,
                TypeOmegaProcessing.LARGE_FURNACE, null);
        h.assertTrue(c != null && c.checkPattern(), "minimum LV layout must form");
        c.onStructureFormed();
        var input = ((ItemBusPartMachine) furnacePart(h, 0, 2, 2)).getInventory();
        var output = ((ItemBusPartMachine) furnacePart(h, 16, 2, 2)).getInventory();
        ((MaintenanceHatchPartMachine) furnacePart(h, 8, 1, 7)).fixAllMaintenanceProblems();
        var recipe = GTRecipeTypes.FURNACE_RECIPES.recipeBuilder("qa_tunnel").inputItems(Items.COBBLESTONE)
                .outputItems(Items.STONE).duration(200).EUt(4).buildRawRecipe();
        input.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 25));
        var limited = c.fullModifyRecipe(recipe);
        h.assertTrue(limited != null && limited.parallels == 25, "available inputs must still cap the batch");
        for (int i = 1; i < output.getSlots(); i++) output.setStackInSlot(i, new ItemStack(Items.DIRT, 64));
        output.setStackInSlot(0, new ItemStack(Items.STONE, 60));
        limited = c.fullModifyRecipe(recipe);
        h.assertTrue(limited != null && limited.parallels == 4,
                "remaining space, not just the batch cap, limits outputs");
        var overVoltage = GTRecipeTypes.FURNACE_RECIPES.recipeBuilder("qa_tunnel_hv").inputItems(Items.COBBLESTONE)
                .outputItems(Items.STONE).duration(200).EUt(512).buildRawRecipe();
        h.assertTrue(c.fullModifyRecipe(overVoltage) == null, "one overvoltage recipe cannot run in the LV layout");
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void orePlantForms(GameTestHelper h) {
        forms(h, TypeOmegaProcessing.ORE_PROCESSING_PLANT);
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void orePlantNeedsItsCrusher(GameTestHelper h) {
        breaks(h, TypeOmegaProcessing.ORE_PROCESSING_PLANT, GTBlocks.CASING_STEEL_GEARBOX.get());
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void plusFactoriesForm(GameTestHelper h) {
        for (var plus : TypeOmegaProcessing.PLUS) {
            var c = FragmentCollectorGameTests.build(h, plus, null);
            h.assertTrue(c != null && c.checkPattern(), plus.getName() + " must form from its preview");
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "processing", timeoutTicks = 60)
    public static void plusNeedsItsFamilyModule(GameTestHelper h) {
        breaks(h, TypeOmegaProcessing.PROCESSING_PLUS, GTBlocks.CASING_STEEL_GEARBOX.get());
    }

    @GameTest(template = "qa_empty_5x5", batch = "processing", timeoutTicks = 20)
    public static void gtlParallels(GameTestHelper h) {
        h.assertTrue(TierParallel.largeFurnace(GTValues.LV) == 64 && TierParallel.largeFurnace(GTValues.MV) == 128,
                "large furnace 64 at LV, doubled per tier");
        h.assertTrue(TierParallel.orePlant(GTValues.MV) == 64 && TierParallel.orePlant(GTValues.HV) == 164,
                "ore plant 64 at MV, +100 per tier");
        h.assertTrue(TierParallel.plus(GTValues.LV) == 16 && TierParallel.plus(GTValues.IV) == 256 &&
                TierParallel.plus(GTValues.UV) == 256, "plus 16 at LV, 256 from IV");
        var rm = h.getLevel().getRecipeManager();
        var ids = rm.getAllRecipesFor(com.typeomega.core.data.TypeOmegaRecipeTypes.ORE_PROCESSING_PLANT).stream()
                .map(r -> r.getId().getPath()).toList();
        h.assertTrue(ids.size() > 30 && ids.stream().anyMatch(i -> i.endsWith("ore_plant_iron")) &&
                ids.stream().anyMatch(i -> i.endsWith("ore_plant_chalcopyrite")),
                "ore plant recipes for every ore, got " + ids.size());
        h.succeed();
    }
}
