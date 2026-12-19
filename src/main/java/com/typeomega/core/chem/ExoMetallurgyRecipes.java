package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaAlloys;
import com.typeomega.core.data.TypeOmegaItems;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.function.Consumer;

import static com.typeomega.core.chem.ExoMetallurgyMaterials.*;

/**
 * EN: Block 2 recipes: solvents (POCl3, TBP, DMAc), Moon Zr/Hf, Mars Re + Pt-Re catalyst, Venus Ge/Sc, and IV-LuV
 * fictional bridge (Astralium, Aetherium Quiral).
 * PT: Receitas do Bloco 2: solventes (POCl3, TBP, DMAc), Lua Zr/Hf, Marte Re + catalisador Pt-Re, Vênus Ge/Sc e
 * ponte ficcional IV-LuV (Astralium, Aetherium Quiral).
 * ZH: 第二阶段配方：溶剂（POCl3、TBP、DMAc）、月球 Zr/Hf、火星 Re 与 Pt-Re 催化剂、金星 Ge/Sc 及 IV-LuV 虚构桥梁。
 */
public final class ExoMetallurgyRecipes {

    private static final int MV = GTValues.VA[GTValues.MV];
    private static final int HV = GTValues.VA[GTValues.HV];
    private static final int EV = GTValues.VA[GTValues.EV];
    private static final int IV = GTValues.VA[GTValues.IV];
    private static final int LuV = GTValues.VA[GTValues.LuV];

    private ExoMetallurgyRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        solvents(provider);
        lunarZircon(provider);
        martianRhenium(provider);
        venusianGeSc(provider);
        fictionalBridge(provider);
    }

    private static void solvents(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/pocl3"))
                .inputItems(TagPrefix.dust, GTMaterials.Phosphorus)
                .inputFluids(GTMaterials.Chlorine.getFluid(3000), GTMaterials.Oxygen.getFluid(1000))
                .outputFluids(PHOSPHORUS_OXYCHLORIDE.getFluid(1000))
                .duration(200).EUt(MV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/tbp_solvent"))
                .inputFluids(PHOSPHORUS_OXYCHLORIDE.getFluid(1000), GTMaterials.Ethanol.getFluid(3000))
                .outputFluids(TBP_SOLVENT.getFluid(1000), GTMaterials.HydrochloricAcid.getFluid(3000))
                .duration(240).EUt(HV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/dmac_solvent"))
                .inputFluids(GTMaterials.AceticAcid.getFluid(1000), GTMaterials.Dimethylamine.getFluid(1000))
                .outputFluids(DMAC_SOLVENT.getFluid(1000), GTMaterials.Water.getFluid(1000))
                .duration(200).EUt(IV).save(provider);
    }

    private static void lunarZircon(Consumer<FinishedRecipe> provider) {
        // EN: 5% fixed TBP loss (1000 -> 950 mB) keeps the loop passivable without creating free solvent.
        // PT: Perda fixa de 5% no TBP (1000 -> 950 mB) mantém o loop passivável sem criar solvente grátis.
        // ZH: 5% 固定 TBP 损耗（1000 -> 950 mB）使循环可被动化且不会凭空产生溶剂。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/tbp_zircon_separation"))
                .inputItems(TagPrefix.dust, LUNAR_ZIRCON, 4)
                .inputFluids(GTMaterials.NitricAcid.getFluid(2000), TBP_SOLVENT.getFluid(1000))
                .outputItems(TagPrefix.dust, ZIRCONIUM_DIOXIDE, 2)
                .outputItems(TagPrefix.dust, HAFNIUM_DIOXIDE, 1)
                .outputFluids(TBP_SOLVENT.getFluid(950))
                .duration(300).EUt(EV).save(provider);

        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/zircaloy_ebf"))
                .inputItems(TagPrefix.dust, ZIRCONIUM_DIOXIDE, 4)
                .inputItems(TagPrefix.dust, GTMaterials.Tin, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Iron, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 8)
                .outputItems(TagPrefix.ingot, ZIRCALOY, 6)
                .outputFluids(GTMaterials.CarbonMonoxide.getFluid(8000))
                .blastFurnaceTemp(2100).duration(400).EUt(EV).save(provider);

        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/hafnium_carbide_ebf"))
                .inputItems(TagPrefix.dust, HAFNIUM_DIOXIDE, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                .outputItems(TagPrefix.ingot, HAFNIUM_CARBIDE, 1)
                .outputFluids(GTMaterials.CarbonMonoxide.getFluid(2000))
                .blastFurnaceTemp(3400).duration(400).EUt(EV).save(provider);
    }

    private static void martianRhenium(Consumer<FinishedRecipe> provider) {
        TypeOmegaRecipeTypes.REACTION_FURNACE.recipeBuilder(TypeOmegaMod.id("exo/martian_molybdenite_roast"))
                .inputItems(TagPrefix.dust, MARTIAN_MOLYBDENITE, 4)
                .inputFluids(GTMaterials.Oxygen.getFluid(6000), GTMaterials.Ammonia.getFluid(1000))
                .outputItems(TagPrefix.dust, AMMONIUM_PERRHENATE, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Molybdenum, 2)
                .outputFluids(GTMaterials.SulfurDioxide.getFluid(4000))
                .duration(300).EUt(EV).save(provider);

        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/rhenium_tungstensteel_ebf"))
                .inputItems(TagPrefix.dust, AMMONIUM_PERRHENATE, 2)
                .inputItems(TagPrefix.dust, GTMaterials.TungstenSteel, 4)
                .inputFluids(GTMaterials.Hydrogen.getFluid(4000))
                .outputItems(TagPrefix.ingot, RHENIUM_TUNGSTENSTEEL, 5)
                .outputFluids(GTMaterials.Ammonia.getFluid(2000), GTMaterials.Steam.getFluid(4000))
                .blastFurnaceTemp(3800).duration(500).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/pt_re_catalyst"))
                .inputItems(TagPrefix.dust, AMMONIUM_PERRHENATE, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Platinum, 1)
                .inputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINA, 2)
                .inputItems(TagPrefix.foil, ZIRCALOY, 4)
                .inputFluids(GTMaterials.HydrochloricAcid.getFluid(250))
                .outputItems(TypeOmegaItems.PT_RE_CATALYST.asStack(2))
                .duration(200).EUt(EV).save(provider);

        TypeOmegaRecipeTypes.REACTION_FURNACE.recipeBuilder(TypeOmegaMod.id("exo/regen_pt_re_catalyst"))
                .inputItems(TypeOmegaItems.SPENT_PT_RE_CATALYST.asStack())
                .inputFluids(GTMaterials.Oxygen.getFluid(1000))
                .chancedOutput(TypeOmegaItems.PT_RE_CATALYST.asStack(), 9000, 0)
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(250))
                .duration(200).EUt(EV).save(provider);
    }

    private static void venusianGeSc(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/germanite_leach"))
                .inputItems(TagPrefix.dust, GERMANITE, 4)
                .inputFluids(GTMaterials.SulfuricAcid.getFluid(2000))
                .outputItems(TagPrefix.dust, GERMANIUM_DIOXIDE, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Copper, 4)
                .outputFluids(GTMaterials.HydrogenSulfide.getFluid(2000))
                .duration(240).EUt(IV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/scandite_leach"))
                .inputItems(TagPrefix.dust, SCANDITE, 4)
                .inputFluids(GTMaterials.HydrofluoricAcid.getFluid(2000))
                .outputItems(TagPrefix.dust, SCANDIUM_OXIDE, 2)
                .outputItems(TagPrefix.dust, GTMaterials.SiliconDioxide, 2)
                .duration(240).EUt(IV).save(provider);

        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/silicon_germanium_ebf"))
                .inputItems(TagPrefix.dust, GERMANIUM_DIOXIDE, 1)
                .inputItems(TagPrefix.dust, FluorineAndFuelMaterials.OPTICAL_SILICA, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 4)
                .outputItems(TagPrefix.ingot, SILICON_GERMANIUM, 2)
                .outputFluids(GTMaterials.CarbonMonoxide.getFluid(4000))
                .blastFurnaceTemp(2700).duration(360).EUt(IV).save(provider);

        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/aluminium_scandium_ebf"))
                .inputItems(TagPrefix.dust, SCANDIUM_OXIDE, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Aluminium, 3)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                .outputItems(TagPrefix.ingot, ALUMINIUM_SCANDIUM, 4)
                .outputFluids(GTMaterials.CarbonMonoxide.getFluid(3000))
                .blastFurnaceTemp(2400).duration(360).EUt(IV).save(provider);
    }

    private static void fictionalBridge(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/astralium_synthesis"))
                .inputItems(TagPrefix.dust, FluorineAndFuelMaterials.FLUORITE, 4)
                .inputItems(TypeOmegaItems.PT_RE_CATALYST.asStack())
                .inputFluids(GTMaterials.HydrofluoricAcid.getFluid(2000), ZipDMaterials.DIBORANE.getFluid(1000))
                .outputItems(TagPrefix.dust, ASTRALIUM, 2)
                .outputItems(TypeOmegaItems.SPENT_PT_RE_CATALYST.asStack())
                .duration(400).EUt(IV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/astralium_catalyst"))
                .inputItems(TagPrefix.dust, ASTRALIUM, 2)
                .inputItems(TagPrefix.dust, RHENIUM_TUNGSTENSTEEL, 2)
                .outputItems(TypeOmegaItems.ASTRALIUM_CATALYST.asStack(2))
                .duration(240).EUt(IV).save(provider);

        TypeOmegaRecipeTypes.REACTION_FURNACE.recipeBuilder(TypeOmegaMod.id("exo/regen_astralium_catalyst"))
                .inputItems(TypeOmegaItems.SPENT_ASTRALIUM_CATALYST.asStack())
                .inputFluids(GTMaterials.Oxygen.getFluid(1000))
                .chancedOutput(TypeOmegaItems.ASTRALIUM_CATALYST.asStack(), 9000, 0)
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(250))
                .duration(240).EUt(IV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("exo/aetherium_quiral_synthesis"))
                .inputItems(TagPrefix.dust, ASTRALIUM, 2)
                .inputItems(TagPrefix.dust, Type0LineMaterials.RARE_EARTH_OXIDE, 2)
                .inputFluids(PHOSPHORUS_OXYCHLORIDE.getFluid(1000), GTMaterials.HydrofluoricAcid.getFluid(1000))
                .outputItems(TagPrefix.dust, AETHERIUM_QUIRAL, 2)
                .duration(400).EUt(LuV).save(provider);
    }
}
