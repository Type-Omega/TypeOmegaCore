package com.typeomega.core.mega;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.blocks.OmegaBlocks;

import java.util.function.Consumer;

/**
 * Tier-appropriate crafting recipes for Omega casings and glasses.
 */
final class OmegaBlockRecipes {

    private OmegaBlockRecipes() {}

    static void add(Consumer<FinishedRecipe> provider) {
        // Type 0 support casings (HV tier)
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_substation_casing"))
                .inputItems(TagPrefix.plate, GTMaterials.StainlessSteel, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.Steel)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_SUBSTATION_CASING.asStack(2))
                .duration(100)
                .EUt(GTValues.VA[GTValues.HV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_tokamak_cryo_casing"))
                .inputItems(TagPrefix.plate, GTMaterials.Aluminium, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.StainlessSteel)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_TOKAMAK_CRYO_CASING.asStack(2))
                .duration(100)
                .EUt(GTValues.VA[GTValues.HV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_microwave_dish_casing"))
                .inputItems(TagPrefix.plate, GTMaterials.Titanium, 4)
                .inputItems(TagPrefix.plate, GTMaterials.Silver, 2)
                .inputItems(TagPrefix.frameGt, GTMaterials.Aluminium)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_MICROWAVE_DISH_CASING.asStack(2))
                .duration(100)
                .EUt(GTValues.VA[GTValues.HV])
                .save(provider);

        // Stellaris-ported megastructure casings & glasses (UV tier)
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_stellar_casing"))
                .inputItems(TagPrefix.plate, GTMaterials.Neutronium, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.Tritanium)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_STELLAR_CASING.asStack(2))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_dark_matter_casing"))
                .inputItems(TagPrefix.plate, GTMaterials.NaquadahAlloy, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.Neutronium)
                .circuitMeta(7)
                .outputItems(OmegaBlocks.OMEGA_DARK_MATTER_CASING.asStack(2))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_hyperglass"))
                .inputItems(GTBlocks.CASING_LAMINATED_GLASS.asStack(4))
                .inputItems(TagPrefix.plate, GTMaterials.Neutronium, 2)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_HYPERGLASS.asStack(4))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_stellar_coil"))
                .inputItems(TagPrefix.wireGtOctal, GTMaterials.Tritanium, 4)
                .inputItems(TagPrefix.frameGt, GTMaterials.Neutronium)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_STELLAR_COIL.asStack(2))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_void_hull"))
                .inputItems(TagPrefix.plate, GTMaterials.Darmstadtium, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.Tritanium)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_VOID_HULL.asStack(2))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_photonic_casing"))
                .inputItems(TagPrefix.plate, GTMaterials.Naquadria, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.Neutronium)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_PHOTONIC_CASING.asStack(2))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_hyper_alloy_casing"))
                .inputItems(TagPrefix.plate, GTMaterials.Tritanium, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.NaquadahAlloy)
                .circuitMeta(6)
                .outputItems(OmegaBlocks.OMEGA_HYPER_ALLOY_CASING.asStack(2))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("omega_matrioshka_computronium"))
                .inputItems(TagPrefix.plate, GTMaterials.Neutronium, 4)
                .inputItems(TagPrefix.wireGtSingle, GTMaterials.NaquadahAlloy, 16)
                .inputItems(TagPrefix.frameGt, GTMaterials.Neutronium)
                .circuitMeta(8)
                .outputItems(OmegaBlocks.OMEGA_MATRIOSHKA_COMPUTRONIUM.asStack(2))
                .duration(200)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);
    }
}
