package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.StarSystems;

import java.util.UUID;

/** D-471: stars belong to the team; a null team keeps the old shared stars. */
@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TeamStarGameTests {

    private TeamStarGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "teamstar", timeoutTicks = 40)
    public static void eachTeamHasItsOwnStars(GameTestHelper helper) {
        var store = StarSystems.get(helper.getLevel().getServer());
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        var homeA = store.star(StarSystems.homeKey(a));
        var homeB = store.star(StarSystems.homeKey(b));
        helper.assertTrue(homeA != null && homeA.kind == Kind.YELLOW_DWARF, "team A starts with a yellow dwarf");
        helper.assertTrue(homeB != null && homeA != homeB, "team B has its own home star");
        helper.assertTrue(store.create(a, 0, Kind.RED_DWARF, a, 1, 1), "team A lights a star in its first slot");
        helper.assertTrue(store.star(StarSystems.slotKey(a, 0)).kind == Kind.RED_DWARF, "team A sees it");
        helper.assertTrue(store.star(StarSystems.slotKey(b, 0)) == null, "team B does not");
        helper.assertTrue(store.freeSlot(a) == 1 && store.freeSlot(b) == 0, "free slots are per team");
        helper.assertTrue(store.madeBy(a, a) == 1 && store.madeBy(a, b) == 0, "made stars count per team");
        store.clear(a, 0);
        helper.assertTrue(store.freeSlot(a) == 0, "clearing frees team A's slot");
        helper.assertTrue(StarSystems.homeKey(null).equals(StarSystems.NEXUS.location()),
                "without a team the shared home star is used");
        helper.succeed();
    }
}
