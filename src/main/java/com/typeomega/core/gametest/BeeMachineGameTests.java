package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaBeeMachines;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

/** Industrial Apiary exists from HV to UV and never earlier (D-259). */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class BeeMachineGameTests {

    private BeeMachineGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void apiaryStartsAtHv(GameTestHelper helper) {
        for (int tier = GTValues.ULV; tier < TypeOmegaBeeMachines.FIRST_TIER; tier++)
            helper.assertTrue(TypeOmegaBeeMachines.INDUSTRIAL_APIARY[tier] == null,
                    "no Industrial Apiary before HV, found one at " + GTValues.VN[tier]);
        for (int tier = GTValues.HV; tier <= GTValues.UV; tier++) {
            var machine = TypeOmegaBeeMachines.INDUSTRIAL_APIARY[tier];
            helper.assertTrue(machine != null, "missing Industrial Apiary at " + GTValues.VN[tier]);
            helper.assertTrue(machine.getRecipeTypes()[0] == TypeOmegaRecipeTypes.INDUSTRIAL_APIARY,
                    "apiary must use the industrial_apiary recipe type");
        }
        helper.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void beesOnlyComeFromTheTypeOmegaLine(GameTestHelper helper) {
        if (!ModList.get().isLoaded("productivebees")) {
            helper.succeed();
            return;
        }
        var recipes = helper.getLevel().getServer().getRecipeManager().getRecipes();
        long pb = recipes.stream().filter(r -> "productivebees".equals(r.getId().getNamespace())).count();
        helper.assertTrue(pb == 0, pb + " Productive Bees recipes are still loaded");
        for (String step : new String[] { "breed_iron", "apiary_iron", "comb_dust_iron", "comb_ore_iron",
                "mutate_titanium", "apiary_titanium" })
            helper.assertTrue(
                    recipes.stream()
                            .anyMatch(r -> "typeomega".equals(r.getId().getNamespace()) &&
                                    r.getId().getPath().endsWith("bees/" + step)),
                    "missing Type Omega bee recipe " + step);
        helper.assertTrue(recipes.stream().noneMatch(r -> r.getId().getPath().endsWith("bees/breed_titanium")),
                "EV species must not be breedable from a wild bee directly");
        helper.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void seedAnalyzerRetired(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.RECIPE_TYPE.getOptional(TypeOmegaMod.id("seed_analyzer")).isEmpty(),
                "typeomega:seed_analyzer recipe type was retired (D-535)");
        for (int tier = GTValues.LV; tier <= GTValues.HV; tier++) {
            String id = GTValues.VN[tier].toLowerCase(java.util.Locale.ROOT) + "_seed_analyzer";
            helper.assertTrue(GTRegistries.MACHINES.get(TypeOmegaMod.id(id)) == null,
                    id + " machine was retired (D-535)");
        }
        helper.succeed();
    }
}
