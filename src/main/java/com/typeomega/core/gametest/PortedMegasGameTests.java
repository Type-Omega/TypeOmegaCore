package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.TypeOmegaMegastructures;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;

/**
 * The megastructures ported from the Stellaris mods (D-500, D-528): phase 1 forms on its own, and a missing phase-1
 * block keeps it from forming.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class PortedMegasGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private PortedMegasGameTests() {}

    private static void forms(GameTestHelper helper, String shape, MultiblockMachineDefinition def, int slot) {
        helper.assertTrue(def != null, shape + " is registered (GTNA and its shape files are present)");
        MegaMachine m = MegaTestRig.build(helper, shape, def, 1, slot);
        helper.assertTrue(m.checkPatternWithLock(), shape + " forms with phase 1: " + MegaTestRig.error(m));
        helper.succeed();
    }

    private static void brokenDoesNotForm(GameTestHelper helper, String shape, MultiblockMachineDefinition def,
                                          int slot) {
        helper.assertTrue(def != null, shape + " is registered (GTNA and its shape files are present)");
        MegaMachine m = MegaTestRig.build(helper, shape, def, 1, slot);
        var data = MegaShape.get(shape);
        // EN: Take away one block of the first phase-1 body piece that is not the mount: the structure must refuse.
        // PT: Tira um bloco da primeira peça de corpo da fase 1 que não é o mount: a estrutura tem de recusar.
        // ZH: 移除第一个非安装平台的第 1 阶段主体部件中的一个方块：结构必须拒绝成型。
        MegaShape.Part piece = null;
        for (var part : data.parts.values())
            if (part.phase() == 1 && !part.mount() && !part.ring().equals("arm") &&
                    part.letter() != MegaShape.Part.HATCH && !part.moving()) {
                        piece = part;
                        break;
                    }
        helper.assertTrue(piece != null, shape + " has a phase-1 body piece");
        int[] c = MegaTestRig.firstCell(data, piece);
        helper.getLevel().setBlock(data.world(m.getPos(), MegaTestRig.FRONT, c[0], c[1], c[2]),
                Blocks.AIR.defaultBlockState(), 2 | 16);
        helper.assertTrue(!m.checkPatternWithLock(), shape + " forms with a phase-1 block missing");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas", timeoutTicks = 1200)
    public static void automatedStripmineForms(GameTestHelper h) {
        forms(h, TypeOmegaMegastructures.AUTOMATED_STRIPMINE, TypeOmegaMegastructures.AUTOMATED_STRIPMINE_DEF, 40);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas_wrong", timeoutTicks = 1200)
    public static void automatedStripmineNeedsItsBody(GameTestHelper h) {
        brokenDoesNotForm(h, TypeOmegaMegastructures.AUTOMATED_STRIPMINE,
                TypeOmegaMegastructures.AUTOMATED_STRIPMINE_DEF, 40);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas", timeoutTicks = 1200)
    public static void captiveStarForms(GameTestHelper h) {
        forms(h, TypeOmegaMegastructures.CAPTIVE_STAR, TypeOmegaMegastructures.CAPTIVE_STAR_DEF, 41);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas_wrong", timeoutTicks = 1200)
    public static void captiveStarNeedsItsBody(GameTestHelper h) {
        brokenDoesNotForm(h, TypeOmegaMegastructures.CAPTIVE_STAR, TypeOmegaMegastructures.CAPTIVE_STAR_DEF, 41);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas", timeoutTicks = 1200)
    public static void precursorScienceNexusForms(GameTestHelper h) {
        forms(h, TypeOmegaMegastructures.PRECURSOR_SCIENCE_NEXUS,
                TypeOmegaMegastructures.PRECURSOR_SCIENCE_NEXUS_DEF, 42);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas_wrong", timeoutTicks = 1200)
    public static void precursorScienceNexusNeedsItsBody(GameTestHelper h) {
        brokenDoesNotForm(h, TypeOmegaMegastructures.PRECURSOR_SCIENCE_NEXUS,
                TypeOmegaMegastructures.PRECURSOR_SCIENCE_NEXUS_DEF, 42);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas", timeoutTicks = 1200)
    public static void precursorDysonSphereForms(GameTestHelper h) {
        forms(h, TypeOmegaMegastructures.PRECURSOR_DYSON_SPHERE, TypeOmegaMegastructures.PRECURSOR_DYSON_SPHERE_DEF,
                43);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas_wrong", timeoutTicks = 1200)
    public static void precursorDysonSphereNeedsItsBody(GameTestHelper h) {
        brokenDoesNotForm(h, TypeOmegaMegastructures.PRECURSOR_DYSON_SPHERE,
                TypeOmegaMegastructures.PRECURSOR_DYSON_SPHERE_DEF, 43);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas", timeoutTicks = 1200)
    public static void naniteDisassemblerForms(GameTestHelper h) {
        forms(h, TypeOmegaMegastructures.NANITE_DISASSEMBLER, TypeOmegaMegastructures.NANITE_DISASSEMBLER_DEF, 44);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas_wrong", timeoutTicks = 1200)
    public static void naniteDisassemblerNeedsItsBody(GameTestHelper h) {
        brokenDoesNotForm(h, TypeOmegaMegastructures.NANITE_DISASSEMBLER,
                TypeOmegaMegastructures.NANITE_DISASSEMBLER_DEF, 44);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas", timeoutTicks = 1200)
    public static void dimensionalTearerForms(GameTestHelper h) {
        forms(h, TypeOmegaMegastructures.DIMENSIONAL_TEARER, TypeOmegaMegastructures.DIMENSIONAL_TEARER_DEF, 45);
    }

    @GameTest(template = TEMPLATE, batch = "ported_megas_wrong", timeoutTicks = 1200)
    public static void dimensionalTearerNeedsItsBody(GameTestHelper h) {
        brokenDoesNotForm(h, TypeOmegaMegastructures.DIMENSIONAL_TEARER,
                TypeOmegaMegastructures.DIMENSIONAL_TEARER_DEF, 45);
    }
}
