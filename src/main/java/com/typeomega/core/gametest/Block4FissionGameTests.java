package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.machine.fission.CryoFissileReactor;
import com.typeomega.core.machine.fission.CryoFissileReactorMachine;
import com.typeomega.core.machine.fission.NuclearItems;

/**
 * EN: Block 4 verification: Cryo-Fissile Reactor recipes, planetary bedrock veins, positive formation, and negative
 * formation.
 * PT: Verificação do Bloco 4: receitas do Reator Criofíssil, veios planetários, formação positiva e formação negativa.
 * ZH: 第四阶段验证：低温裂变反应堆配方、行星基岩矿脉、正向成型及反向成型测试。
 */
@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Block4FissionGameTests {

    @GameTest(template = "qa_empty_5x5", batch = "block4")
    public static void fissionAndPurexRecipesPresent(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager();
        for (String id : new String[] {
                "typeomega:fission_cryo/nuclear/fission_u235",
                "typeomega:fission_cryo/nuclear/breed_tritium_he3",
                "typeomega:fission_cryo/nuclear/breed_polonium",
                "typeomega:fission_cryo/nuclear/fission_mox_iv",
                "typeomega:vacuum_freezer/nuclear/cool_nak_cell",
                "typeomega:chemical_reactor/nuclear/purex_reprocessing"
        }) {
            h.assertTrue(rm.byKey(new ResourceLocation(id)).isPresent(), id + " must exist");
        }
        for (String vein : new String[] { "typeomega:fluorite", "typeomega:lunar_zircon",
                "typeomega:martian_rhenium", "typeomega:venusian_ge_sc" }) {
            h.assertTrue(GTRegistries.BEDROCK_ORE_DEFINITIONS.containKey(new ResourceLocation(vein)),
                    vein + " bedrock vein must be registered");
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "cryo_thermal")
    public static void cryoTemperatureSurvivesSaveAndBelongsToClientFields(GameTestHelper h) {
        var a = new BlockPos(1, 1, 1);
        var b = new BlockPos(3, 1, 1);
        var controller = CryoFissileReactor.CRYO_FISSILE_REACTOR.getBlock().defaultBlockState();
        h.setBlock(a, controller);
        h.setBlock(b, controller);
        var hotHolder = (IMachineBlockEntity) h.getBlockEntity(a);
        var freshHolder = (IMachineBlockEntity) h.getBlockEntity(b);
        var hot = (CryoFissileReactorMachine) hotHolder.getMetaMachine();
        var fresh = (CryoFissileReactorMachine) freshHolder.getMetaMachine();
        for (int i = 0; i < 125; i++) hot.onWorking();
        h.assertTrue(hot.getCoreTemp() == 550 && fresh.getCoreTemp() == 300, "Expected hot and cold controls");
        var saved = new CompoundTag();
        hotHolder.saveManagedPersistentData(saved, false);
        freshHolder.loadManagedPersistentData(saved);
        h.assertTrue(fresh.getCoreTemp() == 550 && fresh.getRedstoneSignal() == hot.getRedstoneSignal(),
                "Fresh controller must restore the saved temperature and comparator level");
        var key = hot.getFieldHolder().getSyncedFieldIndex("coreTemp");
        h.assertTrue(key != null && key.isDestSync(), "Initial and incremental client sync must include coreTemp");
        h.succeed();
    }

    @GameTest(template = "qa_empty_52", batch = "cryo_formation")
    public static void cryoFissileReactorPositiveAndNegativeFormation(GameTestHelper h) {
        BlockState casing = GTBlocks.CASING_TITANIUM_STABLE.get().defaultBlockState();
        BlockState vent = GTBlocks.CASING_ENGINE_INTAKE.get().defaultBlockState();
        BlockState heatVent = GTBlocks.CASING_GRATE.get().defaultBlockState();
        BlockState frost = GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get().defaultBlockState();
        BlockState steel = GTBlocks.CASING_STEEL_SOLID.get().defaultBlockState();
        BlockState glass = GTBlocks.CASING_TEMPERED_GLASS.get().defaultBlockState();
        BlockState pipe = GTBlocks.CASING_TITANIUM_PIPE.get().defaultBlockState();
        BlockState lamp = GTBlocks.LAMPS.get(DyeColor.CYAN).get().defaultBlockState();
        int yOff = 1;
        BlockPos ctrlPos = null;
        for (int y = 0; y < CryoFissileReactor.LAYERS.length; y++) {
            for (int z = 0; z < CryoFissileReactor.LAYERS[y].length; z++) {
                String row = CryoFissileReactor.LAYERS[y][z];
                for (int x = 0; x < row.length(); x++) {
                    char ch = row.charAt(x);
                    if (ch == '.' || ch == 'A') continue;
                    BlockPos pos = new BlockPos(x, yOff + y, z);
                    BlockState state = switch (ch) {
                        case '@' -> {
                            ctrlPos = pos;
                            yield CryoFissileReactor.CRYO_FISSILE_REACTOR.getBlock().defaultBlockState();
                        }
                        case 'R' -> casing;
                        case 'V' -> vent;
                        case 'H' -> heatVent;
                        case 'C' -> frost;
                        case 'S' -> steel;
                        case 'G' -> glass;
                        case 'P' -> pipe;
                        case 'L' -> lamp;
                        default -> Blocks.AIR.defaultBlockState();
                    };
                    h.setBlock(pos, state);
                }
            }
        }
        h.setBlock(new BlockPos(16, yOff + 2, 38),
                GTMachines.ENERGY_OUTPUT_HATCH[GTValues.IV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(22, yOff + 2, 38),
                GTMachines.ENERGY_OUTPUT_HATCH[GTValues.IV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(17, yOff + 2, 38),
                GTMachines.ITEM_IMPORT_BUS[GTValues.EV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(18, yOff + 2, 38),
                GTMachines.FLUID_EXPORT_HATCH[GTValues.EV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(19, yOff + 2, 38),
                GTMachines.ITEM_EXPORT_BUS[GTValues.EV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(21, yOff + 2, 38), GTMachines.MAINTENANCE_HATCH.getBlock().defaultBlockState());

        var be = h.getBlockEntity(ctrlPos);
        h.assertTrue(be instanceof IMachineBlockEntity mbe && mbe.getMetaMachine() instanceof CryoFissileReactorMachine,
                "Controller must be CryoFissileReactorMachine");
        var machine = (CryoFissileReactorMachine) ((IMachineBlockEntity) be).getMetaMachine();
        machine.setFrontFacing(Direction.SOUTH);
        boolean formed = machine.checkPatternWithLock();
        if (formed) machine.onStructureFormed();
        h.assertTrue(formed && machine.isFormed(),
                "Cryo-Fissile Reactor (41x49x42) must form: " +
                        (machine.getMultiblockState().error != null ?
                                machine.getMultiblockState().error.getErrorInfo() : "unknown"));

        for (var part : machine.getParts()) {
            if (part instanceof IMaintenanceMachine maintenance) {
                maintenance.setMaintenanceProblems(TypeZeroTestRig.NO_PROBLEMS);
            }
        }
        var input = (ItemBusPartMachine) ((IMachineBlockEntity) h.getBlockEntity(
                new BlockPos(17, yOff + 2, 38))).getMetaMachine();
        input.getInventory().storage.insertItem(0, NuclearItems.U235_FUEL_ROD.asStack(), false);
        input.getInventory().storage.insertItem(1, NuclearItems.NAK_COOLANT_CELL.asStack(2), false);
        var logic = machine.getRecipeLogic();
        logic.findAndHandleRecipe();
        h.assertTrue(logic.getLastRecipe() != null &&
                logic.getLastRecipe().getId().getPath().endsWith("/nuclear/fission_u235"),
                "The formed reactor with two IV dynamos must select the U-235 recipe");
        var obstruction = new BlockPos(20, yOff + 20, 20);
        h.setBlock(obstruction, steel);
        h.assertTrue(!machine.checkPatternWithLock(), "The control rod chamber must stay clear");
        h.setBlock(obstruction, Blocks.AIR.defaultBlockState());
        h.assertTrue(machine.checkPatternWithLock(), "Clearing the chamber must restore the pattern");

        h.setBlock(new BlockPos(26, yOff + 15, 27), Blocks.AIR.defaultBlockState());
        h.assertTrue(!machine.checkPatternWithLock(),
                "Cryo-Fissile Reactor must NOT form when core pipe is missing");

        h.succeed();
    }
}
