package com.typeomega.core.chronos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.Items;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaItems;

import java.util.function.Consumer;

/**
 * Recipes for the three Chronos Bottle tiers:
 * - Steam Chronos Vial: mid-Steam crafting table recipe so players enjoy it early.
 * - Chronos Bottle Mk.I: MV Assembler.
 * - Chronos Bottle Mk.Ω: IV Assembly Line (scanned from Mk.I).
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
                'P', new MaterialEntry(TagPrefix.plate, GTMaterials.Bronze),
                'B', Items.GLASS_BOTTLE,
                'R', new MaterialEntry(TagPrefix.gear, GTMaterials.Bronze));

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("chronos_bottle_mk1"))
                .inputItems(TypeOmegaItems.STEAM_CHRONOS_VIAL.asStack())
                .inputItems(CustomTags.MV_CIRCUITS, 2)
                .inputItems(TagPrefix.plate, GTMaterials.Aluminium, 4)
                .inputItems(TagPrefix.wireFine, GTMaterials.Electrum, 8)
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.EMITTER_MV, 1)
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.SENSOR_MV, 1)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(288))
                .outputItems(TypeOmegaItems.CHRONOS_BOTTLE_MK1.asStack())
                .duration(400)
                .EUt(GTValues.VA[GTValues.MV])
                .save(provider);

        GTRecipeTypes.ASSEMBLY_LINE_RECIPES.recipeBuilder(TypeOmegaMod.id("chronos_bottle_omega"))
                .inputItems(TypeOmegaItems.CHRONOS_BOTTLE_MK1.asStack())
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.FIELD_GENERATOR_IV, 2)
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.EMITTER_IV, 2)
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.SENSOR_IV, 2)
                .inputItems(TagPrefix.plateDouble, GTMaterials.TungstenSteel, 4)
                .inputItems(Items.NETHER_STAR, 1)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(1152))
                .inputFluids(GTMaterials.Lubricant.getFluid(500))
                .outputItems(TypeOmegaItems.CHRONOS_BOTTLE_OMEGA.asStack())
                .scannerResearch(b -> b.researchStack(TypeOmegaItems.CHRONOS_BOTTLE_MK1.asStack())
                        .duration(1200)
                        .EUt(GTValues.VA[GTValues.IV]))
                .duration(800)
                .EUt(GTValues.VA[GTValues.IV])
                .save(provider);
    }
}
