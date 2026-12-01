package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.route.FamilyHulls;

/** D-468 pilot: LV single-block machines come from family hulls in the Stonecutter. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class FamilyHullGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private FamilyHullGameTests() {}

    @GameTest(template = TEMPLATE, batch = "family_hull", timeoutTicks = 20)
    public static void everyFamilyMachineComesFromItsHullInTheStonecutter(GameTestHelper h) {
        var manager = h.getLevel().getRecipeManager();
        var access = h.getLevel().registryAccess();
        for (var family : FamilyHulls.Family.values()) {
            var hull = FamilyHulls.LV.get(family.ordinal()).get();
            var machines = FamilyHulls.machines(family);
            h.assertTrue(!machines.isEmpty(), family + " has LV machines");
            h.assertTrue(
                    manager.byKey(
                            TypeOmegaMod.id("hydraulic_manufacturing/steam_manufacturer/lv_" + family.id() + "_hull"))
                            .isPresent(),
                    family + " hull is made in the Steam Manufacturer");
            for (var machine : machines) {
                var cut = manager.byKey(TypeOmegaMod.id("stonecutting/" + machine.getName()));
                h.assertTrue(cut.isPresent() && cut.get().getType() == RecipeType.STONECUTTING,
                        machine.getName() + " has a stonecutting recipe");
                h.assertTrue(cut.get().getIngredients().get(0).test(hull.getDefaultInstance()) &&
                        cut.get().getResultItem(access).is(machine.getItem()),
                        machine.getName() + " is cut from the " + family + " hull");
                h.assertTrue(manager.byKey(new ResourceLocation("gtceu", "shaped/" + machine.getName())).isEmpty(),
                        machine.getName() + " no longer has a crafting-table recipe");
            }
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "family_hull", timeoutTicks = 20)
    public static void machinesOutsideTheFamiliesKeepTheirRecipe(GameTestHelper h) {
        var manager = h.getLevel().getRecipeManager();
        for (var machine : new com.gregtechceu.gtceu.api.machine.MachineDefinition[] {
                GTMachines.SCANNER[GTValues.LV], GTMachines.CIRCUIT_ASSEMBLER[GTValues.LV] }) {
            h.assertTrue(manager.byKey(new ResourceLocation("gtceu", "shaped/" + machine.getName())).isPresent(),
                    machine.getName() + " keeps its crafting-table recipe");
            h.assertTrue(manager.byKey(TypeOmegaMod.id("stonecutting/" + machine.getName())).isEmpty(),
                    machine.getName() + " is not in a family");
        }
        h.succeed();
    }
}
