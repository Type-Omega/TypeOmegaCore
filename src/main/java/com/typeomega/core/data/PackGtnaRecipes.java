package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraftforge.registries.ForgeRegistries;

import com.raishxn.gtna.common.data.GTNARecipeType;
import com.raishxn.gtna.common.machine.multiblock.electric.HyperReactorMachine;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ChemMaterials;

import java.util.function.Consumer;

/**
 * // EN: Pack recipes for the five GTNA skeleton recipe types activated under D-535 (CVD, PVD, sintering,
 * // EN: rare earths and the Hyper Reactor).
 * // PT: Receitas do pack para os cinco tipos do GTNA ativados na D-535 (CVD, PVD, sinterização, terras raras
 * // PT: e Hyper Reactor).
 * // ZH: 为 D-535 启用的五个 GTNA 配方类型（CVD、PVD、烧结、稀土离心、超能反应堆）添加整合包配方。
 */
public final class PackGtnaRecipes {

    private PackGtnaRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        vaporDeposition(provider);
        sintering(provider);
        rareEarthCentrifugal(provider);
        hyperReactor(provider);
    }

    private static void vaporDeposition(Consumer<FinishedRecipe> provider) {
        GTNARecipeType.CHEMICAL_VAPOR_DEPOSITION_RECIPES.recipeBuilder(TypeOmegaMod.id("cvd/silicon_wafer_coating"))
                .inputItems(GTItems.SILICON_WAFER.asStack())
                .inputItems(TagPrefix.dust, GTMaterials.GalliumArsenide, 2)
                .inputFluids(ChemMaterials.TRICHLOROSILANE.getFluid(250))
                .inputFluids(GTMaterials.Hydrogen.getFluid(250))
                .inputFluids(GTMaterials.Argon.getFluid(100))
                .outputItems(GTItems.NAQUADAH_WAFER.asStack())
                .outputFluids(GTMaterials.HydrochloricAcid.getFluid(750))
                .EUt(GTValues.VA[GTValues.IV]).duration(240).save(provider);

        GTNARecipeType.CHEMICAL_VAPOR_DEPOSITION_RECIPES.recipeBuilder(TypeOmegaMod.id("cvd/polybenzimidazole_film"))
                .inputItems(TagPrefix.foil, GTMaterials.Polytetrafluoroethylene, 4)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 4)
                .inputFluids(GTMaterials.Ammonia.getFluid(500))
                .inputFluids(GTMaterials.Nitrogen.getFluid(500))
                .outputItems(TagPrefix.foil, GTMaterials.Polybenzimidazole, 4)
                .EUt(GTValues.VA[GTValues.EV]).duration(200).save(provider);

        GTNARecipeType.PHYSICAL_VAPOR_DEPOSITION_RECIPES.recipeBuilder(TypeOmegaMod.id("pvd/neutronium_wafer_sputter"))
                .inputItems(GTItems.NAQUADAH_WAFER.asStack())
                .inputItems(TagPrefix.dust, GTMaterials.Neutronium, 1)
                .inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 250))
                .inputFluids(GTMaterials.Argon.getFluid(200))
                .outputItems(GTItems.NEUTRONIUM_WAFER.asStack())
                .outputFluids(GTMaterials.Helium.getFluid(250))
                .EUt(GTValues.VA[GTValues.LuV]).duration(320).save(provider);

        GTNARecipeType.PHYSICAL_VAPOR_DEPOSITION_RECIPES.recipeBuilder(TypeOmegaMod.id("pvd/tritanium_mirror_foil"))
                .inputItems(TagPrefix.foil, GTMaterials.TungstenSteel, 4)
                .inputItems(TagPrefix.dust, GTMaterials.Tritanium, 2)
                .inputFluids(GTMaterials.Argon.getFluid(250))
                .outputItems(TagPrefix.foil, GTMaterials.Tritanium, 4)
                .EUt(GTValues.VA[GTValues.IV]).duration(180).save(provider);
    }

    private static void sintering(Consumer<FinishedRecipe> provider) {
        GTNARecipeType.SINTERING_FURNACE_RECIPES.recipeBuilder(TypeOmegaMod.id("sinter/tungsten_carbide_pellet"))
                .inputItems(TagPrefix.dust, GTMaterials.Tungsten, 4)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 4)
                .inputFluids(GTMaterials.Argon.getFluid(200))
                .outputItems(TagPrefix.ingot, GTMaterials.TungstenCarbide, 8)
                .blastFurnaceTemp(3600)
                .EUt(GTValues.VA[GTValues.EV]).duration(220).save(provider);

        GTNARecipeType.SINTERING_FURNACE_RECIPES.recipeBuilder(TypeOmegaMod.id("sinter/samarium_magnet_blank"))
                .inputItems(TagPrefix.dust, GTMaterials.Samarium, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Cobalt, 5)
                .inputFluids(GTMaterials.Nitrogen.getFluid(250))
                .outputItems(TagPrefix.ingot, GTMaterials.SamariumMagnetic, 4)
                .blastFurnaceTemp(4500)
                .EUt(GTValues.VA[GTValues.IV]).duration(260).save(provider);
    }

    private static void rareEarthCentrifugal(Consumer<FinishedRecipe> provider) {
        GTNARecipeType.RARE_EARTH_CENTRIFUGAL_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/monazite_extraction"))
                .inputItems(TagPrefix.dust, GTMaterials.Monazite, 4)
                .inputFluids(GTMaterials.SulfuricAcid.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Cerium, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Lanthanum, 1)
                .outputItems(TagPrefix.dust, GTMaterials.Neodymium, 2)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Samarium, 3)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Europium, 2)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Gadolinium, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Thorium, 1)
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1000))
                .EUt(GTValues.VA[GTValues.IV]).duration(240).save(provider);

        GTNARecipeType.RARE_EARTH_CENTRIFUGAL_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/bastnasite_extraction"))
                .inputItems(TagPrefix.dust, GTMaterials.Bastnasite, 4)
                .inputFluids(GTMaterials.HydrochloricAcid.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Cerium, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Lanthanum, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Neodymium, 1)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Yttrium, 3)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Samarium, 2)
                .outputFluids(GTMaterials.Water.getFluid(500))
                .EUt(GTValues.VA[GTValues.EV]).duration(200).save(provider);
    }

    private static void hyperReactor(Consumer<FinishedRecipe> provider) {
        hyperRecipe(provider, "hyper/enriched_naquadah",
                GTMaterials.NaquadahEnriched.getFluid(100),
                GTMaterials.Oxygen.getFluid(FluidStorageKeys.PLASMA, 50),
                GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA), 16,
                GTValues.V[GTValues.UHV], 200);

        hyperRecipe(provider, "hyper/naquadria_core",
                GTMaterials.Naquadria.getFluid(100),
                GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 100),
                GTMaterials.Americium.getFluid(FluidStorageKeys.PLASMA), 16,
                GTValues.V[GTValues.UEV], 240);
    }

    private static void hyperRecipe(Consumer<FinishedRecipe> provider, String id,
                                    net.minecraftforge.fluids.FluidStack fuel,
                                    net.minecraftforge.fluids.FluidStack reactant,
                                    net.minecraft.world.level.material.Fluid boosterFluid,
                                    int parallel, long eutOut, int duration) {
        var b = GTNARecipeType.HYPER_REACTOR_RECIPES.recipeBuilder(TypeOmegaMod.id(id))
                .inputFluids(fuel)
                .inputFluids(reactant)
                .EUt(-eutOut)
                .duration(duration);
        var key = ForgeRegistries.FLUIDS.getKey(boosterFluid);
        if (key != null) {
            CompoundTag booster = new CompoundTag();
            booster.putString("fluid", key.toString());
            booster.putInt("amount", 1);
            booster.putInt("parallel", parallel);
            ListTag list = new ListTag();
            list.add(booster);
            b.addData(HyperReactorMachine.BOOSTERS, list);
        }
        b.save(provider);
    }
}
