package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.mega.TypeOmegaMegastructures;
import com.typeomega.core.mega.captivestar.CaptiveStarMachine;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.precursornexus.PrecursorScienceNexusMachine;
import com.typeomega.core.mega.stripmine.AutomatedStripmineMachine;

/** Formation and negative GameTests for the ported Stellaris megastructures (D-500). */
@GameTestHolder(GTCEu.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PortedMegasGameTests {

    private PortedMegasGameTests() {}

    private static void verifyMega(GameTestHelper helper, String shape, MultiblockMachineDefinition def, int slot) {
        if (!TypeOmegaMegastructures.available(shape)) {
            helper.succeed();
            return;
        }
        // EN: Positive test — phase 1 builds and forms
        // PT: Teste positivo — fase 1 constrói e forma
        // ZH: 正面测试 — 第 1 阶段建造并成型
        MegaMachine formed = MegaTestRig.build(helper, shape, def, 1, slot);
        if (!formed.isFormed()) {
            helper.fail(shape + " failed to form at phase 1");
            return;
        }
        // EN: Negative test — isolated controller without casings must not form
        // PT: Teste negativo — controlador isolado sem blocos não deve formar
        // ZH: 负面测试 — 孤立控制器不应成型
        BlockPos alonePos = new BlockPos(7, 2, 7);
        helper.setBlock(alonePos, def.getBlock().defaultBlockState());
        if (helper.getBlockEntity(alonePos) instanceof IMachineBlockEntity be &&
                be.getMetaMachine() instanceof MegaMachine alone) {
            alone.checkPatternWithLock();
            if (alone.isFormed()) {
                helper.fail(shape + " formed without structure");
                return;
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty_15x15", timeoutTicks = 200)
    public static void automatedStripmineFormsAndRejectsBroken(GameTestHelper helper) {
        verifyMega(helper, AutomatedStripmineMachine.SHAPE, TypeOmegaMegastructures.AUTOMATED_STRIPMINE_DEF, 30);
    }

    @GameTest(template = "empty_15x15", timeoutTicks = 200)
    public static void captiveStarFormsAndRejectsBroken(GameTestHelper helper) {
        verifyMega(helper, CaptiveStarMachine.SHAPE, TypeOmegaMegastructures.CAPTIVE_STAR_DEF, 31);
    }

    @GameTest(template = "empty_15x15", timeoutTicks = 200)
    public static void precursorScienceNexusFormsAndRejectsBroken(GameTestHelper helper) {
        verifyMega(helper, PrecursorScienceNexusMachine.SHAPE, TypeOmegaMegastructures.PRECURSOR_SCIENCE_NEXUS_DEF, 32);
    }
}
