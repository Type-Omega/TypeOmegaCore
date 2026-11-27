package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.TypeOmegaMegastructures;
import com.typeomega.core.mega.common.CreativeEnvironmentHatch;
import com.typeomega.core.mega.gigaforge.GigaforgeMachine;
import com.typeomega.core.mega.system.StarPhysics.Kind;

import java.util.UUID;

/**
 * The Creative Environment Hatch (dev only): a megastructure forms and runs outside the star systems around the star
 * the hatch is set to, with free power; without the hatch it is out of place. Slots 80 to 82.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class EnvironmentHatchGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private EnvironmentHatchGameTests() {}

    private static boolean skip(GameTestHelper helper) {
        if (TypeOmegaMegastructures.NEUTRONIUM_GIGAFORGE_DEF != null && CreativeEnvironmentHatch.DEFINITION != null)
            return false;
        TypeOmegaMod.LOGGER.warn("Gigaforge or Creative Environment Hatch not registered: test skipped");
        helper.succeed();
        return true;
    }

    private static GigaforgeMachine gigaforge(GameTestHelper helper, int slot) {
        GigaforgeMachine m = MegaTestRig.build(helper, GigaforgeMachine.SHAPE,
                TypeOmegaMegastructures.NEUTRONIUM_GIGAFORGE_DEF, 3, slot);
        MegaTestRig.hatch(helper, m, 0, GTMachines.ITEM_EXPORT_BUS[GTValues.LuV]);
        return m;
    }

    @GameTest(template = TEMPLATE, batch = "environment_hatch", timeoutTicks = 2400)
    public static void runsOutsideSystemsWithHatch(GameTestHelper helper) {
        if (skip(helper)) return;
        GigaforgeMachine m = gigaforge(helper, 80);
        var hatch = (CreativeEnvironmentHatch) MegaTestRig.hatch(helper, m, 1, CreativeEnvironmentHatch.DEFINITION);
        hatch.set(Kind.NEUTRON_STAR, 1.4, 7);
        helper.assertTrue(m.checkPatternWithLock(), "Gigaforge forms with the hatch: " + MegaTestRig.error(m));
        m.onStructureFormed();
        m.testSecond(UUID.randomUUID());
        helper.assertTrue(m.anyDimension() && m.inPlace(), "the hatch puts the Gigaforge in place outside systems");
        helper.assertTrue(m.extracted() > 0, "runs on the simulated neutron star with free power, got " +
                m.extracted());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "environment_hatch", timeoutTicks = 2400)
    public static void hatchStarKindIsRespected(GameTestHelper helper) {
        if (skip(helper)) return;
        GigaforgeMachine m = gigaforge(helper, 81);
        var hatch = (CreativeEnvironmentHatch) MegaTestRig.hatch(helper, m, 1, CreativeEnvironmentHatch.DEFINITION);
        hatch.set(Kind.YELLOW_DWARF, 1.0, 8);
        helper.assertTrue(m.checkPatternWithLock(), "Gigaforge forms with the hatch: " + MegaTestRig.error(m));
        m.onStructureFormed();
        m.testSecond(UUID.randomUUID());
        helper.assertTrue(!m.inPlace() && m.extracted() == 0, "a simulated yellow dwarf still blocks the Gigaforge");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "environment_hatch", timeoutTicks = 2400)
    public static void outOfPlaceWithoutHatch(GameTestHelper helper) {
        if (skip(helper)) return;
        GigaforgeMachine m = gigaforge(helper, 82);
        helper.assertTrue(m.checkPatternWithLock(), "Gigaforge forms: " + MegaTestRig.error(m));
        m.onStructureFormed();
        m.testSecond(UUID.randomUUID());
        helper.assertTrue(!m.anyDimension() && !m.inPlace(), "without the hatch it is out of place outside systems");
        helper.succeed();
    }
}
