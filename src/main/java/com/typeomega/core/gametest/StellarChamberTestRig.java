package com.typeomega.core.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.barrow.BarrowLedger;
import com.typeomega.core.mega.TypeOmegaMegastructures;
import com.typeomega.core.mega.chamber.StarBudget;
import com.typeomega.core.mega.chamber.StellarChamberMachine;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;
import com.typeomega.core.mega.system.StarPhysics.Kind;

import java.util.UUID;

/** Bodies of {@link StellarChamberGameTests}, apart so the GTNA classes load only when it is registered. */
final class StellarChamberTestRig {

    private StellarChamberTestRig() {}

    static void budgetMath(GameTestHelper helper) {
        helper.assertTrue(StarBudget.budget(Kind.YELLOW_DWARF, 1, false) == 4 &&
                StarBudget.budget(Kind.YELLOW_DWARF, 4, false) == 8 &&
                StarBudget.budget(Kind.BLUE_GIANT, 15, true) == 20 && StarBudget.budget(Kind.NONE, 1, true) == 0,
                "budget by kind, square root of the mass, doubled at BVI-");
        helper.assertTrue(StarBudget.share(4, 3) == 1 && StarBudget.share(4, 8) == 0.5,
                "within the budget full speed; above it the proportional share");

        var star = TypeOmegaMod.id("test/chamber_math");
        long now = 1000;
        StarBudget.clear();
        GlobalPos chamber = GlobalPos.of(Level.OVERWORLD, new BlockPos(0, 0, 0));
        helper.assertTrue(StarBudget.claim(star, mega(1), 1, now) == StarBudget.NO_CHAMBER_YIELD,
                "without a chamber a megastructure runs at 25%");
        helper.assertTrue(StarBudget.hold(star, chamber, 4, now), "the chamber holds the star");
        helper.assertTrue(!StarBudget.hold(star, GlobalPos.of(Level.OVERWORLD, new BlockPos(9, 9, 9)), 4, now),
                "a second chamber cannot hold the same star");
        for (int i = 2; i <= 8; i++) StarBudget.claim(star, mega(i), 1, now);
        helper.assertTrue(StarBudget.linked(star, now) == 8 && StarBudget.claim(star, mega(1), 1, now) == 0.5,
                "eight megastructures on a budget of four run at half speed");
        helper.assertTrue(StarBudget.claim(star, mega(1), 1, now + 100) == StarBudget.NO_CHAMBER_YIELD &&
                StarBudget.linked(star, now + 100) == 1, "a chamber and demands not renewed are forgotten");
        StarBudget.clear();
        helper.succeed();
    }

    private static GlobalPos mega(int i) {
        return GlobalPos.of(Level.OVERWORLD, new BlockPos(100 * i, 64, 0));
    }

    static void formsAndHolds(GameTestHelper helper) {
        try {
            MegaMachine.anyDimensionForTests = true;
            StellarChamberMachine m = MegaTestRig.build(helper, StellarChamberMachine.SHAPE,
                    TypeOmegaMegastructures.STELLAR_CHAMBER_DEF, 2, 50);
            helper.assertTrue(m.checkPatternWithLock(), "the whole chamber forms: " + MegaTestRig.error(m));
            m.onStructureFormed();
            UUID owner = UUID.randomUUID();
            m.setOwnerForTests(owner);
            m.setStarOwnerForTests(owner);
            UUID team = m.starTeam();
            var ledger = BarrowLedger.get(helper.getLevel().getServer());

            ledger.setLevelForTests(team, 3);
            m.testSecond(owner);
            helper.assertTrue("barrow".equals(m.blocked()) && m.view()[6] == 0, "below BV- it holds nothing: team=" +
                    team + " blocked=" + m.blocked() + " phases=" + m.phases() + " running=" + m.isRunning());

            ledger.setLevelForTests(team, 4);
            m.testSecond(owner);
            helper.assertTrue(m.blocked().isEmpty() && m.view()[6] == 1 && m.view()[0] == 4,
                    "at BV- it holds the home yellow dwarf with a budget of 4: " + m.blocked() + " " + m.view()[0]);
            ledger.setLevelForTests(team, 5);
            m.testSecond(owner);
            helper.assertTrue(m.view()[0] == 8, "BVI- doubles the budget");
            MegaTestRig.capturesAndReleases(helper, m);
            helper.succeed();
        } finally {
            MegaMachine.anyDimensionForTests = false;
            StarBudget.clear();
        }
    }

    static void missingRingNoForm(GameTestHelper helper) {
        StellarChamberMachine m = MegaTestRig.build(helper, StellarChamberMachine.SHAPE,
                TypeOmegaMegastructures.STELLAR_CHAMBER_DEF, 2, 51);
        var shape = MegaShape.get(StellarChamberMachine.SHAPE);
        int[] c = MegaTestRig.firstCell(shape, MegaTestRig.part(shape, "pylons", "rib"));
        helper.getLevel().setBlock(shape.world(m.getPos(), MegaTestRig.FRONT, c[0], c[1], c[2]),
                Blocks.AIR.defaultBlockState(), 2 | 16);
        helper.assertTrue(!m.checkPatternWithLock(), "a missing pylon block keeps the chamber from forming");
        helper.succeed();
    }
}
