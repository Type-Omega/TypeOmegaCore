package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.StarSystems;
import com.typeomega.core.mega.system.SystemSkyLayout;

import java.util.Arrays;

/**
 * EN: Sky and star system ambience tests (PROPOSTA_AMBIENTACAO_DIMENSOES_v01): Nexus starts with a 1 M☉ G-type star,
 * existing altered Nexus stars are preserved, and system seeds deterministically select bodies and rare events.
 * PT: Testes de céu e sistemas estelares: o Nexus começa com estrela tipo G de 1 M☉, estrelas do Nexus já alteradas
 * são preservadas, e a seed sorteia corpos e eventos raros de forma estável.
 * ZH: 恒星系与天空环境测试：连结星系初始即拥有 1 M☉ G 型恒星、保留已改造的连结星系恒星，且种子稳定地决定天体与稀有事件。
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class SkySystemGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private SkySystemGameTests() {}

    @GameTest(template = TEMPLATE, batch = "sky_system", timeoutTicks = 20)
    public static void nexusHasYellowDwarfOnNewWorld(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var systems = StarSystems.get(server);
        var nexus = systems.star(StarSystems.NEXUS);
        helper.assertTrue(nexus != null, "Nexus has a star on load");
        Kind prevKind = nexus.kind;
        double prevMass = nexus.mass;
        double prevFuel = nexus.fuel;
        try {
            helper.assertTrue(nexus.kind == Kind.YELLOW_DWARF, "Nexus starts as a G-type yellow dwarf");
            helper.assertTrue(Math.abs(nexus.mass - 1.0) < 1e-6, "Nexus star starts at 1.0 solar mass");

            nexus.kind = Kind.BLACK_HOLE;
            nexus.mass = 5.0;
            systems.changed();
            var reloaded = StarSystems.get(server).star(StarSystems.NEXUS);
            helper.assertTrue(reloaded != null && reloaded.kind == Kind.BLACK_HOLE,
                    "existing altered Nexus star is preserved");
            helper.succeed();
        } finally {
            nexus.kind = prevKind;
            nexus.mass = prevMass;
            nexus.fuel = prevFuel;
            systems.changed();
        }
    }

    @GameTest(template = TEMPLATE, batch = "sky_system", timeoutTicks = 20)
    public static void seedSelectsBodiesAndEventsStably(GameTestHelper helper) {
        String sys1 = StarSystems.slot(0).location().toString();
        var a = SystemSkyLayout.forSystem(sys1, 987654321L, Kind.YELLOW_DWARF, 0);
        var b = SystemSkyLayout.forSystem(sys1, 987654321L, Kind.YELLOW_DWARF, 0);

        helper.assertTrue(a.seed == b.seed, "seed stays identical");
        helper.assertTrue(Arrays.equals(a.nebulaPrimary, b.nebulaPrimary), "nebula colour is deterministic");
        helper.assertTrue(a.hasAurora == b.hasAurora && a.hasConstellation == b.hasConstellation,
                "rare events are stable for a given seed");
        helper.assertTrue(a.bodies.size() >= 1 && a.bodies.size() <= 3,
                "stellar system draws 1..3 bodies: " + a.bodies.size());
        helper.assertTrue(a.bodies.equals(b.bodies), "drawn bodies are deterministic");

        var disintegrated = SystemSkyLayout.forSystem(sys1, 987654321L, Kind.NONE, 0);
        helper.assertTrue(disintegrated.bodies.isEmpty(), "disintegrated stellar system drops its bodies");
        helper.assertTrue(disintegrated.nebulaPrimary[0] + disintegrated.nebulaPrimary[1] +
                disintegrated.nebulaPrimary[2] > 0.1f, "disintegrated system keeps its background nebula");

        String nexusId = StarSystems.NEXUS.location().toString();
        var nexusBase = SystemSkyLayout.forSystem(nexusId, 0L, Kind.YELLOW_DWARF, 0);
        var nexusVisited = SystemSkyLayout.forSystem(nexusId, 0L, Kind.YELLOW_DWARF, 0b11111);
        helper.assertTrue(nexusBase.bodies.size() == 3, "Nexus starts with 3 fixed bodies");
        helper.assertTrue(nexusVisited.bodies.size() == 8, "Nexus adds visited Ad Astra planets");
        helper.succeed();
    }
}
