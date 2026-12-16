package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import com.typeomega.core.data.ApiaryUpgrades;
import com.typeomega.core.data.BeeCageIngredient;
import com.typeomega.core.data.IndustrialApiaryMachine;
import com.typeomega.core.data.TypeOmegaAlloys;
import com.typeomega.core.data.TypeOmegaBeeMachines;
import com.typeomega.core.data.TypeOmegaBeeRecipes;
import com.typeomega.core.data.TypeOmegaItems;

/** The Industrial Apiary runs on a bee caught in the world, keeps it, and applies its upgrades (D-554). */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class ApiaryGameTests {

    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private ApiaryGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void apiaryRunsOnACaughtBee(GameTestHelper h) {
        if (!ModList.get().isLoaded("productivebees")) {
            h.succeed();
            return;
        }
        var apiary = place(h, GTValues.LV);
        apiary.importItems.setStackInSlot(0, caught("copper"));
        apiary.recipeLogic.findAndHandleRecipe();
        h.assertTrue(apiary.recipeLogic.getLastRecipe() != null, "a caught Copper Bee runs in the LV apiary");
        h.assertTrue(apiary.recipeLogic.getDuration() == TypeOmegaBeeRecipes.CYCLE,
                "4 combs per 160 s at LV, got " + apiary.recipeLogic.getDuration());
        apiary.recipeLogic.onRecipeFinish();
        h.assertTrue(combs(apiary) == 4, "one cycle gives 4 combs, got " + combs(apiary));
        h.assertTrue(!apiary.importItems.getStackInSlot(0).isEmpty(), "the bee is not spent");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void productivityUpgradeAddsCombs(GameTestHelper h) {
        if (!ModList.get().isLoaded("productivebees")) {
            h.succeed();
            return;
        }
        var apiary = place(h, GTValues.LV);
        apiary.importItems.setStackInSlot(0, caught("copper"));
        apiary.upgrades.setStackInSlot(0, item("upgrade_productivity"));
        h.assertTrue(apiary.upgrades.getStackInSlot(0).getCount() == 1, "the slot takes a Productivity upgrade");
        apiary.recipeLogic.findAndHandleRecipe();
        h.assertTrue(apiary.recipeLogic.getLastRecipe() != null, "Productivity I still fits in an LV apiary");
        apiary.recipeLogic.onRecipeFinish();
        h.assertTrue(combs(apiary) == 5, "Productivity I: 5 combs, got " + combs(apiary));
        var e = ApiaryUpgrades.combine(apiary.upgrades);
        h.assertTrue(Math.abs(e.energy() - 1.4) < 1e-9, "Productivity I costs x1.4 energy");
        h.assertFalse(ApiaryUpgrades.isUpgrade(item("upgrade_breeding")), "breeding is not an apiary upgrade");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void apiaryRefusesABeeAboveItsTier(GameTestHelper h) {
        if (!ModList.get().isLoaded("productivebees")) {
            h.succeed();
            return;
        }
        var apiary = place(h, GTValues.LV);
        apiary.importItems.setStackInSlot(0, caught("ruby"));
        apiary.recipeLogic.findAndHandleRecipe();
        h.assertTrue(apiary.recipeLogic.getLastRecipe() == null, "an HV Ruby Bee does not run in an LV apiary");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void apiaryClampsDurationAt100TicksAndScalesCombs(GameTestHelper h) {
        if (!ModList.get().isLoaded("productivebees")) {
            h.succeed();
            return;
        }
        var apiary = place(h, GTValues.UV);
        apiary.importItems.setStackInSlot(0, caught("copper"));
        apiary.recipeLogic.findAndHandleRecipe();
        h.assertTrue(apiary.recipeLogic.getLastRecipe() != null, "Copper Bee runs in UV apiary");
        h.assertTrue(apiary.recipeLogic.getDuration() >= ApiaryUpgrades.MIN_CYCLE_TICKS,
                "duration clamped to >= 100 ticks, got " + apiary.recipeLogic.getDuration());
        apiary.recipeLogic.onRecipeFinish();
        h.assertTrue(combs(apiary) > 4, "excess overclock converts to extra combs, got " + combs(apiary));
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void apiaryFeedstockAndFrameAndGradeBoostOutput(GameTestHelper h) {
        if (!ModList.get().isLoaded("productivebees")) {
            h.succeed();
            return;
        }
        var apiary = place(h, GTValues.MV);
        apiary.importFluids.setFluidInTank(0, TypeOmegaAlloys.HONEY_SOLUTION.getFluid(4000));
        apiary.importItems.setStackInSlot(0, BeeCageIngredient.withGrade(caught("copper"), 2));
        apiary.importItems.setStackInSlot(1, TypeOmegaItems.WAXED_BEE_FRAME.asStack());
        apiary.recipeLogic.findAndHandleRecipe();
        h.assertTrue(apiary.recipeLogic.getLastRecipe() != null, "Copper Bee Mk II runs with honey_solution + frame");
        apiary.recipeLogic.onRecipeFinish();
        // Base 4 * (1 + 0.35 grade + 0.25 honey_solution + 0.25 waxed_frame) = 7.4 -> 7 or 8 combs
        h.assertTrue(combs(apiary) >= 7, "boosted output should be >= 7 combs, got " + combs(apiary));
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void beeMachineScreensHaveNoOverlaps(GameTestHelper h) {
        var apiary = IndustrialApiaryMachine.ui().createDefault();
        h.assertTrue(apiary.getWidgetsById("^apiary_upgrade_[0-3]$").size() == IndustrialApiaryMachine.UPGRADE_SLOTS,
                "the apiary screen has 4 upgrade slots");
        noOverlaps(h, "apiary", apiary);
        var chamber = com.gregtechceu.gtceu.api.machine.SimpleTieredMachine.EDITABLE_UI_CREATOR
                .apply(com.typeomega.core.TypeOmegaMod.id("mutation_chamber"),
                        com.typeomega.core.data.TypeOmegaRecipeTypes.MUTATION_CHAMBER)
                .createDefault();
        noOverlaps(h, "mutation chamber", chamber);
        h.succeed();
    }

    /** Every slot sits inside the screen and no two slots share a pixel. */
    private static void noOverlaps(GameTestHelper h, String name,
                                   com.lowdragmc.lowdraglib.gui.widget.WidgetGroup root) {
        var slots = new java.util.ArrayList<int[]>();
        collect(root, 0, 0, slots);
        for (int[] a : slots) {
            h.assertTrue(a[0] >= 0 && a[1] >= 0 && a[0] + a[2] <= root.getSizeWidth() + 1 &&
                    a[1] + a[3] <= root.getSizeHeight() + 1,
                    name + ": a slot leaves the screen at " + a[0] + "," + a[1]);
            for (int[] b : slots) {
                if (a == b) continue;
                boolean overlap = a[0] < b[0] + b[2] - 1 && b[0] < a[0] + a[2] - 1 && a[1] < b[1] + b[3] - 1 &&
                        b[1] < a[1] + a[3] - 1;
                h.assertFalse(overlap, name + ": slots overlap at " + a[0] + "," + a[1] + " and " + b[0] + "," + b[1]);
            }
        }
    }

    private static void collect(com.lowdragmc.lowdraglib.gui.widget.Widget w, int x, int y, java.util.List<int[]> out) {
        int wx = x + w.getSelfPosition().x, wy = y + w.getSelfPosition().y;
        if (w instanceof com.lowdragmc.lowdraglib.gui.widget.SlotWidget ||
                w instanceof com.lowdragmc.lowdraglib.gui.widget.TankWidget) {
            out.add(new int[] { wx, wy, w.getSizeWidth(), w.getSizeHeight() });
        }
        if (w instanceof com.lowdragmc.lowdraglib.gui.widget.WidgetGroup g) {
            for (var child : g.widgets) collect(child, wx, wy, out);
        }
    }

    /** A cage as Productive Bees fills it in the world: type, name and the bee's own data. */
    private static ItemStack caught(String species) {
        var stack = BeeCageIngredient.species("productivebees:" + species, "x").getItems()[0].copy();
        var tag = stack.getOrCreateTag();
        tag.putString("name", TypeOmegaBeeRecipes.displayName(species));
        tag.putFloat("Health", 10f);
        tag.putBoolean("isProductiveBee", true);
        tag.putString("mod", "Productive Bees");
        return stack;
    }

    private static ItemStack item(String path) {
        return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("productivebees", path)));
    }

    private static int combs(IndustrialApiaryMachine apiary) {
        int n = 0;
        for (int i = 0; i < apiary.exportItems.getSlots(); i++) n += apiary.exportItems.getStackInSlot(i).getCount();
        return n;
    }

    private static IndustrialApiaryMachine place(GameTestHelper h, int tier) {
        h.setBlock(POS, TypeOmegaBeeMachines.INDUSTRIAL_APIARY[tier].getBlock());
        var apiary = (IndustrialApiaryMachine) ((MetaMachineBlockEntity) h.getBlockEntity(POS)).getMetaMachine();
        apiary.energyContainer.setEnergyStored(apiary.energyContainer.getEnergyCapacity());
        apiary.importFluids.setFluidInTank(0, GTMaterials.Water.getFluid(4000));
        return apiary;
    }
}
