package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaItems;

import java.util.function.Consumer;

import static com.typeomega.core.chem.ExoMetallurgyMaterials.*;

/**
 * EN: Block 2 recipes: Molten-Salt & Carbonyl PGE separation (EV-IV) and Polymer/Fuel catalysis (Ziegler-Natta PE,
 * Glycerol Epoxy, DMAc PBI loop, catalyzed HOG-Ω).
 * PT: Receitas do Bloco 2: separação de PGE por Sal Fundido & Carbonil (EV-IV) e catálise de Polímeros/Combustíveis
 * (PE Ziegler-Natta, Epóxi Glicerol, loop PBI/DMAc, HOG-Ω catalisado).
 * ZH: 第二阶段配方：熔盐与羰基 PGE 分离（EV-IV）及聚合物/燃料催化（Ziegler-Natta PE、甘油环氧、DMAc PBI 循环）。
 */
public final class PgeAndPolymerRecipes {

    private static final int HV = GTValues.VA[GTValues.HV];
    private static final int EV = GTValues.VA[GTValues.EV];
    private static final int IV = GTValues.VA[GTValues.IV];

    private PgeAndPolymerRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        pgeLine(provider);
        polymersAndFuels(provider);
    }

    private static void pgeLine(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("pge/molten_salt_chlorination"))
                .inputItems(TagPrefix.dust, GTMaterials.PlatinumGroupSludge, 6)
                .inputItems(TagPrefix.dust, GTMaterials.Salt, 2)
                .inputItems(TagPrefix.dust, GTMaterials.RockSalt, 2)
                .inputFluids(GTMaterials.Chlorine.getFluid(4000))
                .outputFluids(PGE_CHLORIDE_MELT.getFluid(2000))
                .outputItems(TagPrefix.dust, PGE_REFRACTORY_RESIDUE, 2)
                .blastFurnaceTemp(1800).duration(300).EUt(EV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("pge/tbp_pt_pd_extraction"))
                .inputFluids(PGE_CHLORIDE_MELT.getFluid(2000), TBP_SOLVENT.getFluid(1000))
                .inputItems(TagPrefix.dust, GTMaterials.AmmoniumChloride, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Platinum, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Palladium, 2)
                .outputFluids(TBP_SOLVENT.getFluid(950), GTMaterials.HydrochloricAcid.getFluid(2000))
                .duration(240).EUt(EV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("pge/alkali_fusion"))
                .inputItems(TagPrefix.dust, PGE_REFRACTORY_RESIDUE, 2)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 4)
                .inputFluids(GTMaterials.Oxygen.getFluid(2000))
                .outputFluids(PGE_TETROXIDE_VAPOR.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Rhodium, 1)
                .outputItems(TagPrefix.dust, GTMaterials.Iridium, 1)
                .duration(260).EUt(IV).save(provider);

        GTRecipeTypes.DISTILLATION_RECIPES.recipeBuilder(TypeOmegaMod.id("pge/tetroxide_distillation"))
                .inputFluids(PGE_TETROXIDE_VAPOR.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Osmium, 1)
                .outputItems(TagPrefix.dust, GTMaterials.Ruthenium, 1)
                .outputFluids(GTMaterials.Oxygen.getFluid(2000))
                .duration(200).EUt(IV).save(provider);
    }

    private static void polymersAndFuels(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("polymer/pe_ziegler_natta"))
                .inputFluids(GTMaterials.Ethylene.getFluid(2000), GTMaterials.TitaniumTetrachloride.getFluid(100))
                .inputItems(TagPrefix.dust, GTMaterials.Aluminium, 1)
                .outputFluids(GTMaterials.Polyethylene.getFluid(576))
                .duration(160).EUt(HV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("polymer/epoxy_glycerol"))
                .inputFluids(GTMaterials.Glycerol.getFluid(1000), GTMaterials.Phenol.getFluid(1000),
                        GTMaterials.Acetone.getFluid(1000), GTMaterials.Chlorine.getFluid(1000))
                .outputFluids(GTMaterials.Epoxy.getFluid(1500), GTMaterials.HydrochloricAcid.getFluid(1000))
                .duration(240).EUt(EV).save(provider);

        // EN: 5% fixed DMAc loss (1000 -> 950 mB) + spent Pt-Re catalyst.
        // PT: Perda fixa de 5% no DMAc (1000 -> 950 mB) + catalisador Pt-Re gasto.
        // ZH: 5% 固定 DMAc 损耗（1000 -> 950 mB）+ 耗尽 Pt-Re 催化剂。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("polymer/pbi_dmac_loop"))
                .inputFluids(DMAC_SOLVENT.getFluid(1000), GTMaterials.Benzene.getFluid(1000),
                        GTMaterials.Ammonia.getFluid(1000))
                .inputItems(TypeOmegaItems.PT_RE_CATALYST.asStack())
                .outputFluids(GTMaterials.Polybenzimidazole.getFluid(1000), DMAC_SOLVENT.getFluid(950))
                .outputItems(TypeOmegaItems.SPENT_PT_RE_CATALYST.asStack())
                .duration(300).EUt(IV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("polymer/hog_catalyzed"))
                .inputFluids(GTMaterials.Gasoline.getFluid(4000), GTMaterials.Toluene.getFluid(1000),
                        GTMaterials.NitricOxide.getFluid(500))
                .inputItems(TypeOmegaItems.PT_RE_CATALYST.asStack())
                .outputFluids(FluorineAndFuelMaterials.OMEGA_HOG.getFluid(6500))
                .outputItems(TypeOmegaItems.SPENT_PT_RE_CATALYST.asStack())
                .duration(160).EUt(EV).save(provider);
    }
}
