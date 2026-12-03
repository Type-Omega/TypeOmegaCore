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
}
