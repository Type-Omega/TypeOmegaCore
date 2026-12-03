package com.typeomega.core.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.barrow.BarrowScale;

@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BarrowGameTests {

    private BarrowGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "barrow", timeoutTicks = 20)
    public static void everyMilestoneItemExistsAndTheDeepestLevelWins(GameTestHelper h) {
        for (int i = 1; i < BarrowScale.LEVELS.length; i++) {
            var id = new ResourceLocation(BarrowScale.LEVELS[i].milestone());
            h.assertTrue(BuiltInRegistries.ITEM.get(id) != Items.AIR, "milestone item missing: " + id);
        }
        h.assertTrue(BarrowScale.level(0) == 0, "no milestone is BI-");
        h.assertTrue(BarrowScale.level(0b0000110) == 2, "genes and molecules give molecules");
        h.assertTrue(BarrowScale.level(0b0010000) == 4, "out of order: nuclei alone gives nuclei");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "barrow", timeoutTicks = 20)
    public static void kardashevTrophiesAreGivenOncePerType(GameTestHelper h) {
        var player = net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "trophy_test"));
        var trophies = new com.typeomega.core.trophy.KardashevTrophies();
        boolean trofers = !com.typeomega.core.trophy.KardashevTrophies.trophy(1).isEmpty();
        int first = trophies.give(player, 2);
        h.assertTrue(first == (trofers ? 2 : 0), "type II gives two trophies when Trofers is loaded: " + first);
        h.assertTrue(trophies.give(player, 2) == 0, "nothing is given twice");
        h.assertTrue(trophies.give(player, 3) == (trofers ? 1 : 0), "reaching type III gives one more");
        h.succeed();
    }
}
