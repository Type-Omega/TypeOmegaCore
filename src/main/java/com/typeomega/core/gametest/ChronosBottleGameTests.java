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
    public static void chronosBottleTiersAndCosts(GameTestHelper helper) {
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

        // Energy scaling
        helper.assertTrue(ChronosTier.STEAM.euCostForBoost(GTValues.LV, 16) == 0L,
                "steam vial must not require EU");
        long mvCost = ChronosTier.MK1.euCostForBoost(GTValues.MV, 8);
        long ivCost = ChronosTier.MK1.euCostForBoost(GTValues.IV, 8);
        helper.assertTrue(mvCost > 0L && ivCost > mvCost,
                "mk1 EU cost must scale with machine tier");
        long omegaIv = ChronosTier.OMEGA.euCostForBoost(GTValues.IV, 32);
        helper.assertTrue(omegaIv > ivCost,
                "omega EU cost must exceed mk1 at higher speeds");

        // Stored time/EU helpers
        ChronosBottleItem.setStoredTime(steam, 1200L);
        helper.assertTrue(ChronosBottleItem.getStoredTime(steam) == 1200L, "stored time round-trip");
        long accepted = ((ChronosBottleItem) mk1.getItem()).addEu(mk1, 5_000L);
        helper.assertTrue(accepted == 5_000L && ChronosBottleItem.getStoredEu(mk1) == 5_000L,
                "stored EU round-trip");

        // Upgrade recipe preserves StoredTime and StoredEU
        net.minecraft.world.item.crafting.ShapedRecipe shaped = new net.minecraft.world.item.crafting.ShapedRecipe(
                TypeOmegaMod.id("test_chronos_upgrade"), "",
                net.minecraft.world.item.crafting.CraftingBookCategory.MISC, 1, 1,
                net.minecraft.core.NonNullList.of(net.minecraft.world.item.crafting.Ingredient.EMPTY,
                        net.minecraft.world.item.crafting.Ingredient.of(TypeOmegaItems.STEAM_CHRONOS_VIAL.get())),
                TypeOmegaItems.CHRONOS_BOTTLE_MK1.asStack());
        com.typeomega.core.chronos.ChronosUpgradeRecipe upgrade =
                new com.typeomega.core.chronos.ChronosUpgradeRecipe(shaped);
        net.minecraft.world.inventory.CraftingContainer grid =
                new net.minecraft.world.inventory.TransientCraftingContainer(
                        new net.minecraft.world.inventory.AbstractContainerMenu(null, -1) {
                            @Override
                            public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p, int i) {
                                return ItemStack.EMPTY;
                            }
                            @Override
                            public boolean stillValid(net.minecraft.world.entity.player.Player p) {
                                return true;
                            }
                        }, 1, 1);
        ItemStack oldVial = TypeOmegaItems.STEAM_CHRONOS_VIAL.asStack();
        ChronosBottleItem.setStoredTime(oldVial, 72_000L);
        grid.setItem(0, oldVial);
        ItemStack upgraded = upgrade.assemble(grid, net.minecraft.core.RegistryAccess.EMPTY);
        helper.assertTrue(ChronosBottleItem.getStoredTime(upgraded) == 72_000L,
                "upgrade recipe must carry StoredTime forward, got " + ChronosBottleItem.getStoredTime(upgraded));
        helper.succeed();
    }
}
