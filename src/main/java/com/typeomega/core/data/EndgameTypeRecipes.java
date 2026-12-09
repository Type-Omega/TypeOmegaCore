package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.MegaMaterials;

import java.util.function.Consumer;

/**
 * // EN: Canonical Type Omega endgame recipe types introduced in D-535 using existing pack materials.
 * // PT: Receitas canônicas dos tipos de receita de endgame introduzidos na D-535 com materiais existentes.
 * // ZH: D-535 引入的终局自定义配方类型，仅使用既有材料与物品。
 */
public final class EndgameTypeRecipes {

    private EndgameTypeRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        orbitalBioSynthesis(provider);
        stellarNucleosynthesis(provider);
        quantumComputation(provider);
        causalInversion(provider);
        negentropyHarvest(provider);
    }

    private static void orbitalBioSynthesis(Consumer<FinishedRecipe> provider) {
        TypeOmegaRecipeTypes.ORBITAL_BIO_SYNTHESIS.recipeBuilder(TypeOmegaMod.id("orbital/bio_silicone"))
                .inputItems(GTItems.BIO_CHAFF.asStack(2))
                .inputItems(TagPrefix.dust, GTMaterials.Silicon, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Sulfur, 1)
                .inputFluids(GTMaterials.Biomass.getFluid(1000))
                .inputFluids(GTMaterials.Oxygen.getFluid(1000))
                .outputItems(TagPrefix.ingot, GTMaterials.SiliconeRubber, 6)
                .outputFluids(GTMaterials.Methane.getFluid(250))
                .EUt(GTValues.VA[GTValues.IV]).duration(160).save(provider);

        TypeOmegaRecipeTypes.ORBITAL_BIO_SYNTHESIS.recipeBuilder(TypeOmegaMod.id("orbital/bio_ptfe"))
                .inputItems(GTItems.BIO_CHAFF.asStack(4))
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 4)
                .inputFluids(GTMaterials.Fluorine.getFluid(1000))
                .inputFluids(GTMaterials.Biomass.getFluid(1000))
                .outputItems(TagPrefix.ingot, GTMaterials.Polytetrafluoroethylene, 8)
                .outputFluids(GTMaterials.Methane.getFluid(500))
                .EUt(GTValues.VA[GTValues.EV]).duration(200).save(provider);

        TypeOmegaRecipeTypes.ORBITAL_BIO_SYNTHESIS.recipeBuilder(TypeOmegaMod.id("orbital/bio_pbi"))
                .inputItems(GTItems.PLANT_BALL.asStack(4))
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 8)
                .inputItems(TagPrefix.dust, GTMaterials.Silicon, 2)
                .inputFluids(GTMaterials.Biomass.getFluid(2000))
                .inputFluids(GTMaterials.NitricAcid.getFluid(1000))
                .outputItems(TagPrefix.ingot, GTMaterials.Polybenzimidazole, 4)
                .outputFluids(GTMaterials.FermentedBiomass.getFluid(1000))
                .EUt(GTValues.VA[GTValues.LuV]).duration(300).save(provider);
    }

    private static void stellarNucleosynthesis(Consumer<FinishedRecipe> provider) {
        TypeOmegaRecipeTypes.STELLAR_NUCLEOSYNTHESIS.recipeBuilder(TypeOmegaMod.id("stellar/heavy_metals"))
                .inputItems(TagPrefix.dust, GTMaterials.Iron, 8)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 4)
                .inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 1000))
                .inputFluids(GTMaterials.Oxygen.getFluid(FluidStorageKeys.PLASMA, 500))
                .inputFluids(GTMaterials.Nitrogen.getFluid(FluidStorageKeys.PLASMA, 500))
                .outputItems(TagPrefix.dust, GTMaterials.Osmium, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Iridium, 2)
                .outputFluids(GTMaterials.Iron.getFluid(FluidStorageKeys.PLASMA, 1152))
                .outputFluids(GTMaterials.Argon.getFluid(FluidStorageKeys.PLASMA, 500))
                .blastFurnaceTemp(120_000)
                .EUt(GTValues.VA[GTValues.ZPM]).duration(240).save(provider);

        TypeOmegaRecipeTypes.STELLAR_NUCLEOSYNTHESIS.recipeBuilder(TypeOmegaMod.id("stellar/neutron_condensation"))
                .inputItems(TagPrefix.dust, GTMaterials.Tungsten, 8)
                .inputItems(TagPrefix.dust, GTMaterials.Naquadah, 4)
                .inputFluids(GTMaterials.Nickel.getFluid(FluidStorageKeys.PLASMA, 1152))
                .inputFluids(GTMaterials.Americium.getFluid(FluidStorageKeys.PLASMA, 288))
                .inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 1000))
                .outputItems(TagPrefix.dust, GTMaterials.Neutronium, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Duranium, 4)
                .outputFluids(GTMaterials.Americium.getFluid(FluidStorageKeys.PLASMA, 144))
                .outputFluids(GTMaterials.Helium.getFluid(1000))
                .blastFurnaceTemp(180_000)
                .EUt(GTValues.VA[GTValues.UV]).duration(320).save(provider);
    }

    private static void quantumComputation(Consumer<FinishedRecipe> provider) {
        TypeOmegaRecipeTypes.QUANTUM_COMPUTATION.recipeBuilder(TypeOmegaMod.id("quantum/data_module_synthesis"))
                .inputItems(GTItems.TOOL_DATA_ORB.asStack())
                .inputItems(GTItems.QUANTUM_STAR.asStack())
                .inputItems(TagPrefix.plate, GTMaterials.IndiumGalliumPhosphide, 4)
                .inputItems(TagPrefix.wireFine, GTMaterials.NiobiumTitanium, 16)
                .inputFluids(MegaMaterials.SUPERFLUID_HELIUM.getFluid(2000))
                .inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.LIQUID, 4000))
                .outputItems(GTItems.TOOL_DATA_MODULE.asStack())
                .addData("psi_cost", 1_048_576L)
                .EUt(GTValues.VA[GTValues.UV]).duration(400).save(provider);

        TypeOmegaRecipeTypes.QUANTUM_COMPUTATION.recipeBuilder(TypeOmegaMod.id("quantum/gravi_star_collapse"))
                .inputItems(GTItems.QUANTUM_STAR.asStack(2))
                .inputItems(GTItems.TOOL_DATA_MODULE.asStack())
                .inputItems(TagPrefix.dust, GTMaterials.Neutronium, 2)
                .inputFluids(MegaMaterials.SUPERFLUID_HELIUM.getFluid(4000))
                .inputFluids(GTMaterials.Americium.getFluid(FluidStorageKeys.PLASMA, 576))
                .outputItems(GTItems.GRAVI_STAR.asStack(2))
                .addData("psi_cost", 4_194_304L)
                .EUt(GTValues.VA[GTValues.UHV]).duration(300).save(provider);
    }

    private static void causalInversion(Consumer<FinishedRecipe> provider) {
        TypeOmegaRecipeTypes.CAUSAL_INVERSION.recipeBuilder(TypeOmegaMod.id("causal/retro_neutronium"))
                .inputItems(GTItems.GRAVI_STAR.asStack())
                .inputItems(TagPrefix.plate, GTMaterials.Duranium, 8)
                .inputItems(TagPrefix.dust, GTMaterials.Naquadria, 4)
                .inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 2000))
                .inputFluids(GTMaterials.Neutronium.getFluid(576))
                .outputItems(TagPrefix.ingot, GTMaterials.Neutronium, 8)
                .outputItems(GTItems.QUANTUM_STAR.asStack())
                .outputFluids(MegaMaterials.SUPERFLUID_HELIUM.getFluid(1000))
                .addData("causal_debt", GTValues.V[GTValues.OpV] * 100L)
                .EUt(GTValues.VA[GTValues.OpV]).duration(100).save(provider);

        TypeOmegaRecipeTypes.CAUSAL_INVERSION.recipeBuilder(TypeOmegaMod.id("causal/retro_field_core"))
                .inputItems(GTItems.FIELD_GENERATOR_UV.asStack())
                .inputItems(GTItems.EMITTER_UV.asStack(2))
                .inputItems(GTItems.GRAVI_STAR.asStack(2))
                .inputFluids(GTMaterials.Neutronium.getFluid(1152))
                .inputFluids(MegaMaterials.SUPERFLUID_HELIUM.getFluid(2000))
                .outputItems(GTItems.FIELD_GENERATOR_UV.asStack(2))
                .outputItems(TagPrefix.ingot, GTMaterials.Neutronium, 4)
                .outputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 1000))
                .addData("causal_debt", GTValues.V[GTValues.MAX] * 120L)
                .EUt(GTValues.VA[GTValues.MAX]).duration(120).save(provider);
    }

    private static void negentropyHarvest(Consumer<FinishedRecipe> provider) {
        TypeOmegaRecipeTypes.NEGENTROPY_HARVEST.recipeBuilder(TypeOmegaMod.id("negentropy/quasar_focus"))
                .inputItems(GTItems.GRAVI_STAR.asStack())
                .inputFluids(GTMaterials.Americium.getFluid(FluidStorageKeys.PLASMA, 1000))
                .inputFluids(MegaMaterials.SUPERFLUID_HELIUM.getFluid(2000))
                .outputItems(GTItems.ULTIMATE_BATTERY.asStack())
                .addData("negentropy_yield", 4)
                .EUt(GTValues.VA[GTValues.MAX]).duration(200).save(provider);
    }
}
