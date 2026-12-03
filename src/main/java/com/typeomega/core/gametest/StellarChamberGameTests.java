package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.TypeOmegaMegastructures;

/**
 * The Stellar Chamber (D-472, D-473): the budget and its proportional share; the whole chamber forms and holds the
 * home star once the team reaches Barrow BV-; without a pylon block it does not form. Slots 50 and 51.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class StellarChamberGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private StellarChamberGameTests() {}

    private static boolean skip(GameTestHelper helper) {
        if (TypeOmegaMegastructures.STELLAR_CHAMBER_DEF != null) return false;
        TypeOmegaMod.LOGGER
                .warn("Stellar Chamber not registered (no GTNA or no shape file): its GameTests are skipped");
        helper.succeed();
        return true;
    }

    @GameTest(template = TEMPLATE, batch = "stellar_chamber_math", timeoutTicks = 100)
    public static void chamberBudgetMath(GameTestHelper helper) {
        StellarChamberTestRig.budgetMath(helper);
    }

    @GameTest(template = TEMPLATE, batch = "stellar_chamber_runs", timeoutTicks = 2400)
    public static void chamberFormsAndHoldsTheStar(GameTestHelper helper) {
        if (!skip(helper)) StellarChamberTestRig.formsAndHolds(helper);
    }

    @GameTest(template = TEMPLATE, batch = "stellar_chamber_wrong", timeoutTicks = 2400)
    public static void chamberMissingPylonNoForm(GameTestHelper helper) {
        if (!skip(helper)) StellarChamberTestRig.missingRingNoForm(helper);
    }
}
