package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.machine.boost.KardashevBoostHatchMachine;

import java.util.function.Consumer;

import static com.typeomega.core.chem.FluorineAndFuelMaterials.*;

/**
 * EN: Fluorine & Optical Silica cycle (HV, 5% fixed HF loss) and HV-IV Omega Fuels (CBD-Ω, HOG-Ω, Hypergolic-IV).
 * PT: Ciclo do Flúor & Sílica Óptica (HV, perda fixa de 5% no HF) e Combustíveis Ômega HV-IV (CBD-Ω, HOG-Ω,
 * Hipergólico-IV).
 * ZH: 氟与光学二氧化硅循环（HV，5% 固定 HF 损耗）及 HV-IV 欧米茄燃料（CBD-Ω、HOG-Ω、自燃推进剂-IV）。
 */
public final class FluorineAndFuelRecipes {

    private static final int MV = GTValues.VA[GTValues.MV];
    private static final int HV = GTValues.VA[GTValues.HV];
    private static final int EV = GTValues.VA[GTValues.EV];
    private static final int IV = GTValues.VA[GTValues.IV];

    private FluorineAndFuelRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        fluorineCycle(provider);
        fuels(provider);
    }

    private static void fluorineCycle(Consumer<FinishedRecipe> provider) {
        // CaF2 + H2SO4 -> CaSO4 (Gypsum) + 2 HF
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fluorine/hf_from_fluorite"))
                .inputItems(TagPrefix.dust, FLUORITE)
                .inputFluids(GTMaterials.SulfuricAcid.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Gypsum)
                .outputFluids(GTMaterials.HydrofluoricAcid.getFluid(2000))
                .duration(200).EUt(HV).save(provider);

        // SiO2 + 4 HF -> SiF4 + 2 H2O
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fluorine/sif4_from_silica"))
                .addData(KardashevBoostHatchMachine.FIXED_FLUID_RETURNS, true)
                .inputItems(TagPrefix.dust, GTMaterials.SiliconDioxide)
                .inputFluids(GTMaterials.HydrofluoricAcid.getFluid(4000))
                .outputFluids(SILICON_TETRAFLUORIDE.getFluid(1000), GTMaterials.Water.getFluid(2000))
                .duration(160).EUt(HV).save(provider);

        // EN: Hydrolysis returns 3800 mB HF (5% fixed loss vs 4000 mB input), preventing infinite loops.
        // PT: Hidrólise devolve 3800 mB de HF (perda fixa de 5% contra 4000 mB de entrada), evitando loop infinito.
        // ZH: 水解返还 3800 mB HF（相比 4000 mB 输入有 5% 固定损耗），防止无限循环。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fluorine/optical_silica_loop"))
                .addData(KardashevBoostHatchMachine.FIXED_FLUID_RETURNS, true)
                .inputFluids(SILICON_TETRAFLUORIDE.getFluid(1000), GTMaterials.Water.getFluid(2000))
                .outputItems(TagPrefix.dust, OPTICAL_SILICA, 2)
                .outputFluids(GTMaterials.HydrofluoricAcid.getFluid(3800))
                .duration(200).EUt(HV).save(provider);

        if (ModList.get().isLoaded("ae2")) {
            var qGlass = ForgeRegistries.ITEMS.getValue(new ResourceLocation("ae2", "quartz_glass"));
            if (qGlass != null) {
                GTRecipeTypes.ALLOY_SMELTER_RECIPES
                        .recipeBuilder(TypeOmegaMod.id("fluorine/optical_silica_to_quartz_glass"))
                        .inputItems(TagPrefix.dust, OPTICAL_SILICA)
                        .inputItems(TagPrefix.dust, GTMaterials.Glass, 2)
                        .outputItems(new ItemStack(qGlass, 4))
                        .duration(120).EUt(MV).save(provider);
            }
        }

        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("fluorine/optical_silica_to_silicon"))
                .inputItems(TagPrefix.dust, OPTICAL_SILICA)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 2)
                .outputItems(TagPrefix.ingot, GTMaterials.Silicon, 2)
                .outputFluids(GTMaterials.CarbonMonoxide.getFluid(2000))
                .blastFurnaceTemp(1700).duration(200).EUt(HV).save(provider);
    }

    private static void fuels(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fuel/ethyl_nitrate"))
                .inputFluids(GTMaterials.Ethanol.getFluid(1000), GTMaterials.NitricAcid.getFluid(1000))
                .outputFluids(ETHYL_NITRATE.getFluid(1000), GTMaterials.Water.getFluid(1000))
                .duration(160).EUt(MV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fuel/omega_cbd"))
                .inputFluids(GTMaterials.Diesel.getFluid(4000), ETHYL_NITRATE.getFluid(500))
                .inputItems(TagPrefix.dust, GTMaterials.Borax)
                .outputFluids(OMEGA_CBD.getFluid(4500))
                .duration(200).EUt(HV).save(provider);

        GTRecipeTypes.COMBUSTION_GENERATOR_FUELS.recipeBuilder(TypeOmegaMod.id("fuel/burn_omega_cbd"))
                .inputFluids(OMEGA_CBD.getFluid(1))
                .duration(6).EUt(-GTValues.V[GTValues.HV]).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fuel/omega_hog"))
                .inputFluids(GTMaterials.Gasoline.getFluid(4000), GTMaterials.Toluene.getFluid(1000),
                        GTMaterials.NitricOxide.getFluid(500))
                .outputFluids(OMEGA_HOG.getFluid(5000))
                .duration(200).EUt(EV).save(provider);

        GTRecipeTypes.COMBUSTION_GENERATOR_FUELS.recipeBuilder(TypeOmegaMod.id("fuel/burn_omega_hog"))
                .inputFluids(OMEGA_HOG.getFluid(1))
                .duration(4).EUt(-GTValues.V[GTValues.EV]).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fuel/hydrazine"))
                .inputFluids(GTMaterials.Ammonia.getFluid(2000), GTMaterials.HypochlorousAcid.getFluid(1000))
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide)
                .outputFluids(HYDRAZINE.getFluid(1000), GTMaterials.Water.getFluid(2000))
                .outputItems(TagPrefix.dust, GTMaterials.Salt)
                .duration(200).EUt(IV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("fuel/hypergolic_iv"))
                .inputFluids(HYDRAZINE.getFluid(2000), GTMaterials.DinitrogenTetroxide.getFluid(1000))
                .inputItems(TagPrefix.dust, GTMaterials.Boron)
                .outputFluids(HYPERGOLIC_FUEL.getFluid(3000))
                .duration(240).EUt(IV).save(provider);

        GTRecipeTypes.COMBUSTION_GENERATOR_FUELS.recipeBuilder(TypeOmegaMod.id("fuel/burn_hypergolic_iv"))
                .inputFluids(HYPERGOLIC_FUEL.getFluid(1))
                .duration(120).EUt(-32).save(provider);
    }
}
