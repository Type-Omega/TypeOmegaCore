package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chronos.ChronosBottleItem;
import com.typeomega.core.chronos.ChronosTier;
import com.typeomega.core.data.TypeOmegaItems;

@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ChronosBottleGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private ChronosBottleGameTests() {}

    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void chronosBottleTiersAndTime(GameTestHelper helper) {
        ItemStack steam = TypeOmegaItems.STEAM_CHRONOS_VIAL.asStack();
        ItemStack mk1 = TypeOmegaItems.CHRONOS_BOTTLE_MK1.asStack();
        ItemStack omega = TypeOmegaItems.CHRONOS_BOTTLE_OMEGA.asStack();

        helper.assertTrue(steam.getItem() instanceof ChronosBottleItem, "steam vial must be ChronosBottleItem");
        helper.assertTrue(mk1.getItem() instanceof ChronosBottleItem, "mk1 bottle must be ChronosBottleItem");
        helper.assertTrue(omega.getItem() instanceof ChronosBottleItem, "omega bottle must be ChronosBottleItem");

        // Tier gating
        helper.assertTrue(ChronosTier.STEAM.supportsMachineTier(GTValues.ULV), "steam vial supports ULV");
        helper.assertTrue(ChronosTier.STEAM.supportsMachineTier(GTValues.LV), "steam vial supports LV");
        helper.assertTrue(!ChronosTier.STEAM.supportsMachineTier(GTValues.MV), "steam vial rejects MV");

        helper.assertTrue(!ChronosTier.MK1.supportsMachineTier(GTValues.LV), "mk1 rejects LV");
        helper.assertTrue(ChronosTier.MK1.supportsMachineTier(GTValues.MV), "mk1 supports MV");
        helper.assertTrue(ChronosTier.MK1.supportsMachineTier(GTValues.IV), "mk1 supports IV");
        helper.assertTrue(!ChronosTier.MK1.supportsMachineTier(GTValues.LuV), "mk1 rejects LuV");

        helper.assertTrue(!ChronosTier.OMEGA.supportsMachineTier(GTValues.EV), "omega rejects EV");
        helper.assertTrue(ChronosTier.OMEGA.supportsMachineTier(GTValues.IV), "omega supports IV");
        helper.assertTrue(ChronosTier.OMEGA.supportsMachineTier(GTValues.MAX), "omega supports MAX");

        // Uncapped stored time (e.g. 100 hours)
        long hundredHours = 100L * 3600L * 20L;
        ChronosBottleItem.setStoredTime(steam, hundredHours);
        helper.assertTrue(ChronosBottleItem.getStoredTime(steam) == hundredHours,
                "stored time must have no cap");

        helper.assertTrue(ChronosTier.STEAM.timeCostTicks(2) == ChronosTier.BOOST_DURATION_TICKS,
                "2x boost costs one 30s block of stored time");
        helper.succeed();
    }
}
