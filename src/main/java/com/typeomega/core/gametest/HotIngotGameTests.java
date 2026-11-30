package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.HotIngotItem;
import com.typeomega.core.data.TypeOmegaItems;

/** The hot iron ingot burns the hand that holds it (playtest 01). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class HotIngotGameTests {

    private HotIngotGameTests() {}

    @GameTest(template = "qa_empty_5x5", timeoutTicks = 20)
    public static void hotIngotBurnsTheHolder(GameTestHelper h) {
        var player = h.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, TypeOmegaItems.HOT_IRON_INGOT.asStack());
        float before = player.getHealth();
        if (!(player.getMainHandItem().getItem() instanceof HotIngotItem))
            h.fail("the hot ingot is not a HotIngotItem");
        HotIngotItem.burn(player);
        if (player.getHealth() >= before) h.fail("holding the hot ingot did not hurt: " + before + " -> " +
                player.getHealth());
        h.succeed();
    }
}
