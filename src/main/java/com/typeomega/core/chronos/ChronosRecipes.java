package com.typeomega.core.chronos;

import com.google.gson.JsonObject;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaItems;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Recipes for the three Chronos Bottle tiers:
 * - Steam Chronos Vial: mid-Steam crafting table recipe so players enjoy it early.
 * - Chronos Bottle Mk.I: MV upgrade preserving StoredTime and StoredEU via {@link ChronosUpgradeRecipe}.
 * - Chronos Bottle Mk.Ω: IV+ endgame upgrade preserving StoredTime and StoredEU.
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

        Consumer<FinishedRecipe> upgradeWrapper = recipe -> provider.accept(new UpgradeFinishedRecipe(recipe));

        VanillaRecipeHelper.addShapedRecipe(upgradeWrapper, true,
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

        VanillaRecipeHelper.addShapedRecipe(upgradeWrapper, true,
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

    private record UpgradeFinishedRecipe(FinishedRecipe delegate) implements FinishedRecipe {

        @Override
        public void serializeRecipeData(JsonObject json) {
            delegate.serializeRecipeData(json);
        }

        @Override
        public ResourceLocation getId() {
            return delegate.getId();
        }

        @Override
        public RecipeSerializer<?> getType() {
            return ChronosUpgradeRecipe.SERIALIZER.get();
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return delegate.serializeAdvancement();
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return delegate.getAdvancementId();
        }
    }
}
