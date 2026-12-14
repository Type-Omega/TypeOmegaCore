package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaAlloys;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.function.Consumer;

/**
 * The catalyst cycle (D-547): spent catalysts are regenerated, and the lines that can run without one do so slowly.
 */
public final class CatalystCycle {

    private static final int LV = GTValues.VA[GTValues.LV];
    private static final int MV = GTValues.VA[GTValues.MV];

    // EN: Regeneration returns 90% of the catalyst; the missing 10% is the real cost of running a catalysed line.
    // PT: A regeneração devolve 90% do catalisador; os 10% que faltam são o custo real de rodar uma linha catalisada.
    // ZH: 再生返还 90% 的催化剂；缺少的 10% 是运行催化路线的真实成本。
    static final int REGEN_CHANCE = 9000;

    private CatalystCycle() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        regenerate(provider);
        uncatalysed(provider);
    }

    private static void regenerate(Consumer<FinishedRecipe> provider) {
        // EN: Cobalt oxide and alumina are cleaned by burning off the coke in the Reaction Furnace, from LV.
        // PT: Óxido de cobalto e alumina se limpam queimando o coque no Forno de Reação, desde o LV.
        // ZH: 氧化钴和氧化铝在反应炉中烧掉积炭即可再生，LV 起可用。
        TypeOmegaRecipeTypes.REACTION_FURNACE.recipeBuilder(TypeOmegaMod.id("regenerate_cobalt_catalyst"))
                .inputItems(TagPrefix.dust, ChemMaterials.SPENT_COBALT_CATALYST)
                .inputFluids(GTMaterials.Oxygen.getFluid(1000))
                .chancedOutput(TagPrefix.dust, GTMaterials.CobaltOxide, REGEN_CHANCE, 0)
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(250))
                .duration(200).EUt(LV).save(provider);
        TypeOmegaRecipeTypes.REACTION_FURNACE.recipeBuilder(TypeOmegaMod.id("regenerate_alumina_catalyst"))
                .inputItems(TagPrefix.dust, ChemMaterials.SPENT_ALUMINA_CATALYST)
                .inputFluids(GTMaterials.Air.getFluid(2000))
                .chancedOutput(TagPrefix.dust, TypeOmegaAlloys.ALUMINA, REGEN_CHANCE, 0)
                .outputFluids(GTMaterials.SulfurDioxide.getFluid(250))
                .duration(200).EUt(LV).save(provider);
        // EN: V2O5 is leached with caustic soda and precipitated again; the Pt gauze is redissolved in aqua regia.
        // PT: O V2O5 é lixiviado com soda cáustica e precipitado de novo; a tela de Pt é redissolvida em água-régia.
        // ZH: V2O5 用烧碱浸出后重新沉淀；铂网用王水重新溶解。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("regenerate_vanadium_catalyst"))
                .inputItems(TagPrefix.dust, ChemMaterials.SPENT_VANADIUM_CATALYST)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide)
                .inputFluids(GTMaterials.Water.getFluid(1000))
                .chancedOutput(TagPrefix.dust, TypeOmegaAlloys.VANADIUM_PENTOXIDE, REGEN_CHANCE, 0)
                .outputFluids(GTMaterials.SaltWater.getFluid(1000))
                .duration(200).EUt(MV).save(provider);
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("regenerate_platinum_catalyst"))
                .inputItems(TagPrefix.dust, ChemMaterials.SPENT_PLATINUM_CATALYST)
                .inputFluids(GTMaterials.AquaRegia.getFluid(250))
                .chancedOutput(TagPrefix.wireFine, GTMaterials.Platinum, REGEN_CHANCE, 0)
                .outputFluids(GTMaterials.NitrogenDioxide.getFluid(100))
                .duration(300).EUt(MV).save(provider);
    }

    private static void uncatalysed(Consumer<FinishedRecipe> provider) {
        // EN: Without a catalyst: 3x the time and 2x the EU/t, capped at the tier's voltage so the line stays in it.
        // PT: Sem catalisador: 3x o tempo e 2x o EU/t, limitado à voltagem do tier para a linha não subir de tier.
        // ZH: 无催化剂：时间 3 倍、EU/t 2 倍，但不超过该电压等级上限，路线不会因此升级。
        slow(GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("contact_sulfuric_acid_uncatalysed"))
                .circuitMeta(9)
                .inputItems(TagPrefix.dust, GTMaterials.Sulfur)
                .inputFluids(GTMaterials.Oxygen.getFluid(3000), GTMaterials.Water.getFluid(1000))
                .outputFluids(GTMaterials.SulfuricAcid.getFluid(1000), ChemRecipes.steam(2000)), 160, GTValues.MV)
                .save(provider);
        // EN: The thermal Claus stage alone: the same sulfur, slower, without the alumina bed.
        // PT: Só o estágio térmico do Claus: o mesmo enxofre, mais devagar, sem o leito de alumina.
        // ZH: 仅克劳斯热反应段：产出相同的硫，但更慢，不需要氧化铝床层。
        slow(GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("claus_sulfur_recovery_uncatalysed"))
                .circuitMeta(15)
                .inputFluids(GTMaterials.HydrogenSulfide.getFluid(3000), GTMaterials.Oxygen.getFluid(1500))
                .outputItems(TagPrefix.dust, GTMaterials.Sulfur, 3)
                .outputFluids(GTMaterials.Water.getFluid(3000), ChemRecipes.steam(2000)), 160, GTValues.HV)
                .save(provider);
    }

    static GTRecipeBuilder slow(GTRecipeBuilder builder, int catalysedDuration, int tier) {
        long eut = Math.min(2L * GTValues.VA[tier], GTValues.V[tier]);
        return builder.duration(catalysedDuration * 3).EUt(eut);
    }

    /** The spent forms, for tests and quests. */
    public static Material[] spentCatalysts() {
        return new Material[] { ChemMaterials.SPENT_COBALT_CATALYST, ChemMaterials.SPENT_PLATINUM_CATALYST,
                ChemMaterials.SPENT_ALUMINA_CATALYST, ChemMaterials.SPENT_VANADIUM_CATALYST };
    }
}
