package com.typeomega.core.chronos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.Items;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaItems;

import java.util.function.Consumer;

/**
 * Recipes for the three Chronos Bottle tiers:
 * - Steam Chronos Vial: mid-Steam crafting table recipe so players enjoy it early.
 * - Chronos Bottle Mk.I: MV-HV upgrade with circuit and field-level components.
 * - Chronos Bottle Mk.Ω: IV+ endgame upgrade.
 */
public final class ChronosRecipes {

    private ChronosRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        VanillaRecipeHelper.addShapedRecipe(provider, false,
                TypeOmegaMod.id("steam_chronos_vial"),
                TypeOmegaItems.STEAM_CHRONOS_VIAL.asStack(),
                "GCG",
                "PBP",
                "RPR",
                'G', Items.GLASS,
                'C', Items.CLOCK,
                'P', new com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry(
                        TagPrefix.plate, GTMaterials.Bronze),
                'B', Items.GLASS_BOTTLE,
                'R', new com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry(
                        TagPrefix.gear, GTMaterials.Bronze));

        VanillaRecipeHelper.addShapedRecipe(provider, true,
                TypeOmegaMod.id("chronos_bottle_mk1"),
                TypeOmegaItems.CHRONOS_BOTTLE_MK1.asStack(),
                "CEC",
                "SBS",
                "PSP",
                'C', GTCraftingComponents.CIRCUIT.get(GTValues.MV),
                'E', GTCraftingComponents.EMITTER.get(GTValues.MV),
                'S', GTCraftingComponents.SENSOR.get(GTValues.MV),
                'B', TypeOmegaItems.STEAM_CHRONOS_VIAL.asStack(),
                'P', GTCraftingComponents.PLATE.get(GTValues.MV));

        VanillaRecipeHelper.addShapedRecipe(provider, true,
                TypeOmegaMod.id("chronos_bottle_omega"),
                TypeOmegaItems.CHRONOS_BOTTLE_OMEGA.asStack(),
                "CFC",
                "EBE",
                "PXP",
                'C', GTCraftingComponents.CIRCUIT.get(GTValues.IV),
                'F', GTCraftingComponents.FIELD_GENERATOR.get(GTValues.IV),
                'E', GTCraftingComponents.EMITTER.get(GTValues.IV),
                'B', TypeOmegaItems.CHRONOS_BOTTLE_MK1.asStack(),
                'P', GTCraftingComponents.PLATE.get(GTValues.IV),
                'X', Items.NETHER_STAR);
    }
}
