package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;

import java.util.function.Consumer;

import static com.typeomega.core.chem.Type0LineMaterials.*;

/**
 * EN: The lines that close Type 0 (D-537): tungsten by APT (D-520), lithium from spodumene (D-521), lunar rare
 * earths by oxalate (D-522), AOD stainless (D-523), electrolytic copper with anode slime and boric-acid borosilicate
 * (D-538). Every line takes a by-product of an existing one or gives one back: soda ash (Solvay), sulfuric acid
 * (Contact), nitric acid and nitrogen dioxide (Ostwald), argon (liquid air), alumina (Hall-Heroult), SO2 (Contact).
 * PT: As linhas que fecham o Tipo 0 (D-537): tungstênio pelo APT (D-520), lítio do espodumênio (D-521), terras
 * raras lunares por oxalato (D-522), inox por AOD (D-523), cobre eletrolítico com lama anódica e borossilicato com
 * ácido bórico (D-538). Toda linha consome um subproduto de outra ou devolve um: barrilha (Solvay), ácido sulfúrico
 * (Contato), ácido nítrico e dióxido de nitrogênio (Ostwald), argônio (ar líquido), alumina (Hall-Héroult), SO2
 * (Contato).
 * ZH: 关闭 0 型的工艺线（D-537）：APT 制钨（D-520）、锂辉石提锂（D-521）、草酸盐法月球稀土（D-522）、AOD 不锈钢
 * （D-523）、带阳极泥的电解铜和硼酸硼硅玻璃（D-538）。每条线都消耗或回馈现有工艺线的副产物：纯碱（索尔维）、
 * 硫酸（接触法）、硝酸与二氧化氮（奥斯特瓦尔德）、氩（液态空气）、氧化铝（霍尔-埃鲁）、二氧化硫（接触法）。
 */
public final class Type0LineRecipes {

    private static final int MV = 120;
    private static final int HV = 480;
    private static final int EV = 1920;

    private Type0LineRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        tungsten(provider);
        lithium(provider);
        rareEarths(provider);
        stainless(provider);
        copper(provider);
        borosilicate(provider);
    }

    private static void tungsten(Consumer<FinishedRecipe> provider) {
        // CaWO4 + Na2CO3 -> Na2WO4 + CaCO3 (soda ash from Solvay; the calcite goes back to the Coke Oven lime)
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("apt/sodium_tungstate_from_scheelite"))
                .inputItems(TagPrefix.dust, GTMaterials.Scheelite, 6)
                .inputItems(TagPrefix.dust, GTMaterials.SodaAsh, 6)
                .inputFluids(GTMaterials.Water.getFluid(1000))
                .outputFluids(SODIUM_TUNGSTATE.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Calcite, 5)
                .duration(300).EUt(MV).save(provider);
        // Li2WO4 + Na2CO3 -> Na2WO4 + Li2CO3: tungstate ore feeds the lithium line too
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("apt/sodium_tungstate_from_tungstate"))
                .inputItems(TagPrefix.dust, GTMaterials.Tungstate, 7)
                .inputItems(TagPrefix.dust, GTMaterials.SodaAsh, 6)
                .inputFluids(GTMaterials.Water.getFluid(1000))
                .outputFluids(SODIUM_TUNGSTATE.getFluid(1000))
                .outputItems(TagPrefix.dust, LITHIUM_CARBONATE, 6)
                .duration(300).EUt(MV).save(provider);
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("apt/ammonium_paratungstate"))
                .inputFluids(SODIUM_TUNGSTATE.getFluid(1000))
                .inputItems(TagPrefix.dust, GTMaterials.AmmoniumChloride, 2)
                .outputItems(TagPrefix.dust, AMMONIUM_PARATUNGSTATE)
                .outputItems(TagPrefix.dust, GTMaterials.Salt, 2)
                .duration(240).EUt(HV).save(provider);
        // EN: Calcining APT gives the ammonia back to Haber/Ostwald.
        // PT: Calcinar o APT devolve a amônia ao Haber/Ostwald.
        // ZH: 煅烧 APT 会把氨返还给哈伯法/奥斯特瓦尔德法。
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("apt/tungsten_trioxide"))
                .inputItems(TagPrefix.dust, AMMONIUM_PARATUNGSTATE)
                .outputItems(TagPrefix.dust, TUNGSTEN_TRIOXIDE, 4)
                .outputFluids(GTMaterials.Ammonia.getFluid(500))
                .blastFurnaceTemp(1200).duration(300).EUt(HV).save(provider);
        // WO3 + 3 H2 -> W + 3 H2O
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("apt/tungsten_hydrogen_reduction"))
                .inputItems(TagPrefix.dust, TUNGSTEN_TRIOXIDE, 4)
                .inputFluids(GTMaterials.Hydrogen.getFluid(3000))
                .outputItems(TagPrefix.dust, GTMaterials.Tungsten)
                .outputFluids(GTMaterials.Steam.getFluid(3000))
                .blastFurnaceTemp(2500).duration(400).EUt(EV).save(provider);
    }

    private static void lithium(Consumer<FinishedRecipe> provider) {
        // EN: Acid roast of spodumene; the alumina goes to the Hall-Heroult cell.
        // PT: Ustulação ácida do espodumênio; a alumina vai para a célula Hall-Héroult.
        // ZH: 锂辉石酸焙烧；氧化铝送往霍尔-埃鲁电解槽。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("lithium/lithium_sulfate"))
                .inputItems(TagPrefix.dust, GTMaterials.Spodumene, 4)
                .inputFluids(GTMaterials.SulfuricAcid.getFluid(1000))
                .outputFluids(LITHIUM_SULFATE.getFluid(1000))
                .outputItems(TagPrefix.dust, com.typeomega.core.data.TypeOmegaAlloys.ALUMINA)
                .outputItems(TagPrefix.dust, GTMaterials.SiliconDioxide, 2)
                .duration(300).EUt(HV).save(provider);
        // Li2SO4 + Na2CO3 -> Li2CO3 + Na2SO4
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("lithium/lithium_carbonate"))
                .inputFluids(LITHIUM_SULFATE.getFluid(1000))
                .inputItems(TagPrefix.dust, GTMaterials.SodaAsh, 6)
                .outputItems(TagPrefix.dust, LITHIUM_CARBONATE, 6)
                .outputItems(TagPrefix.dust, GTMaterials.SodiumBisulfate, 7)
                .duration(200).EUt(HV).save(provider);
        // Li2CO3 + 2 HCl -> 2 LiCl + CO2 + H2O; GTCEu electrolyzes LiCl into lithium and chlorine
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("lithium/lithium_chloride"))
                .inputItems(TagPrefix.dust, LITHIUM_CARBONATE, 6)
                .inputFluids(GTMaterials.HydrochloricAcid.getFluid(2000))
                .outputItems(TagPrefix.dust, GTMaterials.LithiumChloride, 4)
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(1000))
                .outputFluids(GTMaterials.Water.getFluid(1000))
                .duration(160).EUt(HV).save(provider);
    }

    private static void rareEarths(Consumer<FinishedRecipe> provider) {
        // EN: Monazite keeps its thorium, the first nuclear by-product of the pack.
        // PT: A monazita mantém o tório, o primeiro subproduto nuclear do pack.
        // ZH: 独居石保留钍，这是整合包中的第一个核副产物。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/leach_monazite"))
                .inputItems(TagPrefix.dust, GTMaterials.Monazite, 2)
                .inputFluids(GTMaterials.SulfuricAcid.getFluid(1000))
                .outputFluids(RARE_EARTH_LEACH.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Phosphate)
                .chancedOutput(TagPrefix.dustSmall, GTMaterials.Thorium, 2500, 0)
                .duration(300).EUt(HV).save(provider);
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/leach_bastnasite"))
                .inputItems(TagPrefix.dust, GTMaterials.Bastnasite, 2)
                .inputFluids(GTMaterials.SulfuricAcid.getFluid(1000))
                .outputFluids(RARE_EARTH_LEACH.getFluid(1000))
                .outputFluids(GTMaterials.HydrofluoricAcid.getFluid(500))
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(500))
                .duration(300).EUt(HV).save(provider);
        GTRecipeTypes.CENTRIFUGE_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/sulfate"))
                .inputFluids(RARE_EARTH_LEACH.getFluid(1000))
                .outputItems(TagPrefix.dust, RARE_EARTH_SULFATE)
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1000))
                .duration(200).EUt(HV).save(provider);
        // C12H22O11 + 18 HNO3 -> 6 H2C2O4 + 18 NO2 + 5 H2O; the NO2 goes back to Ostwald
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/oxalic_acid"))
                .inputItems(TagPrefix.dust, GTMaterials.Sugar, 2)
                .inputFluids(GTMaterials.NitricAcid.getFluid(3000))
                .outputItems(TagPrefix.dust, OXALIC_ACID)
                .outputFluids(GTMaterials.NitrogenDioxide.getFluid(3000))
                .duration(200).EUt(MV).save(provider);
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/oxalate"))
                .inputItems(TagPrefix.dust, RARE_EARTH_SULFATE)
                .inputItems(TagPrefix.dust, OXALIC_ACID)
                .inputFluids(GTMaterials.Water.getFluid(1000))
                .outputItems(TagPrefix.dust, RARE_EARTH_OXALATE)
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1000))
                .duration(200).EUt(HV).save(provider);
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/oxide"))
                .inputItems(TagPrefix.dust, RARE_EARTH_OXALATE)
                .outputItems(TagPrefix.dust, RARE_EARTH_OXIDE)
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(1000))
                .blastFurnaceTemp(1200).duration(200).EUt(HV).save(provider);
        // EN: The EV payoff: a sure neodymium source for the EV motor magnet, no more by-product luck.
        // PT: O retorno no EV: fonte certa de neodímio para o ímã do motor EV, sem depender da sorte de subproduto.
        // ZH: EV 阶段的回报：为 EV 电机磁体提供稳定的钕来源，不再依赖副产物运气。
        GTRecipeTypes.ELECTROLYZER_RECIPES.recipeBuilder(TypeOmegaMod.id("rare_earth/oxide_electrolysis"))
                .inputItems(TagPrefix.dust, RARE_EARTH_OXIDE, 2)
                .outputItems(TagPrefix.dust, GTMaterials.Neodymium)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Lanthanum, 2)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Cerium, 2)
                .outputFluids(GTMaterials.Oxygen.getFluid(3000))
                .duration(400).EUt(EV).save(provider);
    }

    private static void stainless(Consumer<FinishedRecipe> provider) {
        // EN: AOD: argon dilutes the CO so the carbon burns off before the chromium. Faster than GTCEu's nitrogen
        // recipe (737 ticks), which stays for whoever has no argon yet.
        // PT: AOD: o argônio dilui o CO e o carbono queima antes do cromo. Mais rápido que a receita com nitrogênio
        // do GTCEu (737 ticks), que fica para quem ainda não tem argônio.
        // ZH: AOD：氩气稀释 CO，使碳先于铬烧掉。比 GTCEu 的氮气配方（737 tick）更快，后者留给还没有氩气的玩家。
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("aod/stainless_steel"))
                .inputItems(TagPrefix.dust, GTMaterials.StainlessSteel)
                .inputFluids(GTMaterials.Oxygen.getFluid(500))
                .inputFluids(GTMaterials.Argon.getFluid(250))
                .circuitMeta(3)
                .outputItems(TagPrefix.ingot, GTMaterials.StainlessSteel)
                .blastFurnaceTemp(1700).duration(400).EUt(HV).save(provider);
    }

    private static void copper(Consumer<FinishedRecipe> provider) {
        // EN: Converting chalcopyrite: the SO2 feeds the Contact process.
        // PT: Conversão da calcopirita: o SO2 alimenta o processo de Contato.
        // ZH: 黄铜矿吹炼：二氧化硫供给接触法。
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("copper/blister_copper"))
                .inputItems(TagPrefix.dust, GTMaterials.Chalcopyrite, 2)
                .inputFluids(GTMaterials.Oxygen.getFluid(3000))
                .outputItems(TagPrefix.ingot, BLISTER_COPPER, 2)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Iron, 2)
                .outputFluids(GTMaterials.SulfurDioxide.getFluid(2000))
                .blastFurnaceTemp(1200).duration(300).EUt(MV).save(provider);
        GTRecipeTypes.ELECTROLYZER_RECIPES.recipeBuilder(TypeOmegaMod.id("copper/electrorefining"))
                .inputItems(TagPrefix.ingot, BLISTER_COPPER)
                .inputFluids(GTMaterials.SulfuricAcid.getFluid(50))
                .outputItems(TagPrefix.ingot, GTMaterials.Copper)
                .chancedOutput(TagPrefix.dust, ANODE_SLIME, 1500, 0)
                .duration(200).EUt(MV).save(provider);
        GTRecipeTypes.CENTRIFUGE_RECIPES.recipeBuilder(TypeOmegaMod.id("copper/anode_slime"))
                .inputItems(TagPrefix.dust, ANODE_SLIME)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Silver, 2)
                .chancedOutput(TagPrefix.dustSmall, GTMaterials.Gold, 5000, 0)
                .chancedOutput(TagPrefix.dustTiny, GTMaterials.Platinum, 1000, 0)
                .duration(200).EUt(MV).save(provider);
    }

    private static void borosilicate(Consumer<FinishedRecipe> provider) {
        // EN: Boric acid (Zip-D line) replaces raw boron dust in borosilicate (D-538).
        // PT: O ácido bórico (linha do Zip-D) substitui o pó de boro no borossilicato (D-538).
        // ZH: 硼硅玻璃改用硼酸（Zip-D 线）代替硼粉（D-538）。
        GTRecipeTypes.MIXER_RECIPES.recipeBuilder(TypeOmegaMod.id("borosilicate_from_boric_acid"))
                .inputItems(TagPrefix.dust, GTMaterials.Glass, 7)
                .inputItems(TagPrefix.dust, ZipDMaterials.BORIC_ACID, 2)
                .circuitMeta(1)
                .outputItems(TagPrefix.dust, GTMaterials.BorosilicateGlass, 8)
                .outputFluids(GTMaterials.Water.getFluid(3000))
                .duration(200).EUt(MV).save(provider);
    }
}
