package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.raishxn.gtna.common.data.GTNARecipeType;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.List;

/** Verifies D-535: the 5 new Core types and 5 activated GTNA types all carry loaded recipes. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class CoreD535RecipesGameTests {

    private CoreD535RecipesGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "recipes", timeoutTicks = 40)
    public static void d535RecipeTypesHaveLoadedRecipes(GameTestHelper helper) {
        var mgr = helper.getLevel().getRecipeManager();
        for (GTRecipeType type : List.of(
                TypeOmegaRecipeTypes.ORBITAL_BIO_SYNTHESIS,
                TypeOmegaRecipeTypes.STELLAR_NUCLEOSYNTHESIS,
                TypeOmegaRecipeTypes.QUANTUM_COMPUTATION,
                TypeOmegaRecipeTypes.CAUSAL_INVERSION,
                TypeOmegaRecipeTypes.NEGENTROPY_HARVEST,
                GTNARecipeType.CHEMICAL_VAPOR_DEPOSITION_RECIPES,
                GTNARecipeType.PHYSICAL_VAPOR_DEPOSITION_RECIPES,
                GTNARecipeType.SINTERING_FURNACE_RECIPES,
                GTNARecipeType.RARE_EARTH_CENTRIFUGAL_RECIPES,
                GTNARecipeType.HYPER_REACTOR_RECIPES)) {
            long count = mgr.getAllRecipesFor(type).stream()
                    .filter(r -> TypeOmegaMod.MOD_ID.equals(r.id.getNamespace()))
                    .count();
            helper.assertTrue(count > 0, "expected typeomega recipes for " + type.registryName + ", got 0");
        }
        helper.succeed();
    }
}
