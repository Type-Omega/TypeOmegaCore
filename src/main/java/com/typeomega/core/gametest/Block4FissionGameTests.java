package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ExoMetallurgyMaterials;
import com.typeomega.core.machine.fission.CryoFissileReactor;
import com.typeomega.core.machine.fission.CryoFissileReactorMachine;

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

    @GameTest(template = "qa_empty_24", batch = "block4")
    public static void cryoFissileReactorPositiveAndNegativeFormation(GameTestHelper h) {
        BlockState casing = GTBlocks.CASING_TITANIUM_STABLE.get().defaultBlockState();
        BlockState vent = GTBlocks.CASING_ENGINE_INTAKE.get().defaultBlockState();
        BlockState heatVent = GTBlocks.CASING_GRATE.get().defaultBlockState();
        BlockState frost = GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get().defaultBlockState();
        BlockState steel = GTBlocks.CASING_STEEL_SOLID.get().defaultBlockState();
        BlockState glass = GTBlocks.CASING_TEMPERED_GLASS.get().defaultBlockState();
        BlockState pipe = GTBlocks.CASING_TITANIUM_PIPE.get().defaultBlockState();
        BlockState lamp = GTBlocks.LAMPS.get(DyeColor.CYAN).get().defaultBlockState();
        BlockState whiteLamp = GTBlocks.LAMPS.get(DyeColor.WHITE).get().defaultBlockState();
        BlockState frame = ChemicalHelper.getBlock(TagPrefix.frameGt, ExoMetallurgyMaterials.ZIRCALOY)
                .defaultBlockState();

        int yOff = 1;
        BlockPos ctrlPos = null;
        for (int y = 0; y < CryoFissileReactor.LAYERS.length; y++) {
            for (int z = 0; z < 15; z++) {
                String row = CryoFissileReactor.LAYERS[y][z];
                for (int x = 0; x < 15; x++) {
                    char ch = row.charAt(x);
                    if (ch == '.') continue;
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
                        case 'F' -> frame;
                        case 'P' -> pipe;
                        case 'L' -> lamp;
                        case 'W' -> whiteLamp;
                        default -> Blocks.AIR.defaultBlockState();
                    };
                    h.setBlock(pos, state);
                }
            }
        }
        // Replace 5 base 'R' blocks on the z=0 octagonal edge with required hatches
        h.setBlock(new BlockPos(5, yOff, 0),
                GTMachines.ENERGY_OUTPUT_HATCH[GTValues.EV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(6, yOff, 0), GTMachines.ITEM_IMPORT_BUS[GTValues.EV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(7, yOff, 0), GTMachines.FLUID_EXPORT_HATCH[GTValues.EV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(8, yOff, 0), GTMachines.ITEM_EXPORT_BUS[GTValues.EV].getBlock().defaultBlockState());
        h.setBlock(new BlockPos(9, yOff, 0), GTMachines.MAINTENANCE_HATCH.getBlock().defaultBlockState());

        var be = h.getBlockEntity(ctrlPos);
        h.assertTrue(be instanceof IMachineBlockEntity mbe && mbe.getMetaMachine() instanceof CryoFissileReactorMachine,
                "Controller must be CryoFissileReactorMachine");
        var machine = (CryoFissileReactorMachine) ((IMachineBlockEntity) be).getMetaMachine();
        machine.setFrontFacing(Direction.SOUTH);
        boolean formed = machine.checkPatternWithLock();
        if (formed) machine.onStructureFormed();
        h.assertTrue(formed && machine.isFormed(),
                "Cryo-Fissile Reactor (Option C 9x11x9) must form: " +
                        (machine.getMultiblockState().error != null ?
                                machine.getMultiblockState().error.getErrorInfo() : "unknown"));

        // Negative test: remove center core lamp at (7, yOff + 5, 7)
        h.setBlock(new BlockPos(7, yOff + 5, 7), Blocks.AIR.defaultBlockState());
        h.assertTrue(!machine.checkPatternWithLock(),
                "Cryo-Fissile Reactor must NOT form when center pipe is missing");

        h.succeed();
    }
}
