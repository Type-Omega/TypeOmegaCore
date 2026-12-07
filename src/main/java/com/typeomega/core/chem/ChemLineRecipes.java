package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaAlloys;
import com.typeomega.core.data.TypeOmegaItems;

import java.util.function.Consumer;

/**
 * The Steam to MV chemistry lines (D-229) as recipes in GTCEu machines, with no machine of their own
 * (D-335): wood and lime in the Coke Oven, wood cuts in the Distillery, chlor-alkali in the Electrolyzer,
 * Bayer, Contact, Haber-Bosch and Solvay in the Chemical Reactor, Hall-Heroult in the Electric Blast Furnace.
 */
public final class ChemLineRecipes {

    private static final int LV = 30;
    private static final int MV = 120;
    private static final int HV = 480;
    private static final int EV = 1920;

    private ChemLineRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        steam(provider);
        lv(provider);
        lvAluminium(provider);
        mv(provider);
        tungsten(provider);
    }

    private static void steam(Consumer<FinishedRecipe> provider) {
        // EN: Dry distillation of wood: about a third of the wood stays as charcoal. Replaces GTCEu's log → charcoal.
        // PT: Destilação seca da madeira: cerca de um terço fica como carvão. Substitui o tora → carvão do GTCEu.
        // ZH: 木材干馏：约三分之一的木材留作木炭。取代 GTCEu 的原木 → 木炭配方。
        GTRecipeTypes.COKE_OVEN_RECIPES.recipeBuilder(TypeOmegaMod.id("wood_retort_logs"))
                .inputItems(ItemTags.LOGS_THAT_BURN, 4)
                .outputItems(new ItemStack(Items.CHARCOAL, 3))
                .outputFluids(GTMaterials.CharcoalByproducts.getFluid(1000))
                .duration(600).save(provider);
        // CaCO3 -> CaO + CO2 (the CO2 is vented)
        GTRecipeTypes.COKE_OVEN_RECIPES.recipeBuilder(TypeOmegaMod.id("quicklime"))
                .inputItems(TagPrefix.dust, GTMaterials.Calcite, 4)
                .outputItems(TagPrefix.dust, GTMaterials.Quicklime, 4)
                .duration(400).save(provider);

        // Fluxed steel: lime carries sulfur and silica off into the slag
        for (var fuel : new ItemStack[] { new ItemStack(Items.CHARCOAL, 2), new ItemStack(Items.COAL, 2) }) {
            String name = fuel.is(Items.CHARCOAL) ? "charcoal" : "coal";
            GTRecipeTypes.PRIMITIVE_BLAST_FURNACE_RECIPES.recipeBuilder(TypeOmegaMod.id("steel_fluxed_" + name))
                    .inputItems(TagPrefix.ingot, GTMaterials.WroughtIron, 2)
                    .inputItems(fuel)
                    .inputItems(TagPrefix.dust, GTMaterials.Quicklime)
                    .outputItems(TagPrefix.ingot, GTMaterials.Steel, 2)
                    .outputItems(TagPrefix.dustTiny, GTMaterials.DarkAsh)
                    .duration(1000).save(provider);
        }
    }

    private static void lv(Consumer<FinishedRecipe> provider) {
        // EN: LV wood cuts, one fraction per circuit (11+, clear of the MV cuts GTCEu derives from its tower).
        // PT: Cortes da madeira no LV, uma fração por circuito (11+, fora dos cortes MV que o GTCEu tira da torre).
        // ZH: LV 木材馏分，每个电路一种馏分（11 起，避开 GTCEu 从蒸馏塔派生的 MV 馏分）。
        distill(provider, "charcoal_byproducts_tar", 11, GTMaterials.CharcoalByproducts.getFluid(1000),
                GTMaterials.WoodTar.getFluid(250));
        distill(provider, "charcoal_byproducts_vinegar", 12, GTMaterials.CharcoalByproducts.getFluid(1000),
                GTMaterials.WoodVinegar.getFluid(400));
        distill(provider, "wood_vinegar_acetic_acid", 11, GTMaterials.WoodVinegar.getFluid(1000),
                GTMaterials.AceticAcid.getFluid(100));
        distill(provider, "wood_vinegar_methanol", 12, GTMaterials.WoodVinegar.getFluid(1000),
                GTMaterials.Methanol.getFluid(40));
        distill(provider, "wood_tar_creosote", 11, GTMaterials.WoodTar.getFluid(1000),
                GTMaterials.Creosote.getFluid(400));

        // EN: C6H12O6 -> 2 C2H5OH + 2 CO2: the LV ethanol (GTCEu's own comes from MV distillation).
        // PT: C6H12O6 -> 2 C2H5OH + 2 CO2: o etanol do LV (o do GTCEu sai da destilação MV).
        // ZH: C6H12O6 -> 2 C2H5OH + 2 CO2：LV 阶段的乙醇（GTCEu 自带的来自 MV 蒸馏）。
        GTRecipeTypes.FERMENTING_RECIPES.recipeBuilder(TypeOmegaMod.id("ethanol_from_sugar"))
                .inputItems(new ItemStack(Items.SUGAR, 2))
                .inputFluids(GTMaterials.Water.getFluid(100))
                .outputFluids(GTMaterials.Ethanol.getFluid(50))
                .duration(300).EUt(7).save(provider);

        // Catalytic dehydration: C2H5OH -> C2H4 + H2O; steam in the feed halves the time
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("ethanol_to_ethylene"))
                .circuitMeta(1)
                .inputFluids(GTMaterials.Ethanol.getFluid(225))
                .outputFluids(GTMaterials.Ethylene.getFluid(225), GTMaterials.Water.getFluid(225))
                .duration(400).EUt(LV).save(provider);
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("ethanol_to_ethylene_with_steam"))
                .circuitMeta(2)
                .inputFluids(GTMaterials.Ethanol.getFluid(225), GTMaterials.Steam.getFluid(100))
                .outputFluids(GTMaterials.Ethylene.getFluid(225), GTMaterials.Water.getFluid(225))
                .duration(200).EUt(LV).save(provider);

        // Chlor-alkali: 2 NaCl + 2 H2O -> 2 NaOH + Cl2 + H2, the soda leaving as a salty cell liquor
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("asbestos_diaphragm"),
                TypeOmegaItems.ASBESTOS_DIAPHRAGM.asStack(), " A ", "ARA", " A ",
                'A', new MaterialEntry(TagPrefix.dust, GTMaterials.Asbestos),
                'R', new MaterialEntry(TagPrefix.rod, GTMaterials.Steel));
        GTRecipeTypes.ELECTROLYZER_RECIPES.recipeBuilder(TypeOmegaMod.id("chlor_alkali"))
                .inputFluids(GTMaterials.SaltWater.getFluid(4000))
                .chancedInput(Ingredient.of(TypeOmegaItems.ASBESTOS_DIAPHRAGM.get()), 100, 0)
                .outputFluids(GTMaterials.Chlorine.getFluid(2000), GTMaterials.Hydrogen.getFluid(2000),
                        TypeOmegaAlloys.CELL_LIQUOR.getFluid(4000))
                .duration(300).EUt(LV).save(provider);
        // The salt crystallises out as the soda concentrates; it goes back to the brine
        GTRecipeTypes.CENTRIFUGE_RECIPES.recipeBuilder(TypeOmegaMod.id("cell_liquor_separation"))
                .inputFluids(TypeOmegaAlloys.CELL_LIQUOR.getFluid(2000))
                .outputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide)
                .outputItems(TagPrefix.dust, GTMaterials.Salt)
                .outputFluids(GTMaterials.Water.getFluid(1000))
                .duration(150).EUt(LV).save(provider);
    }

    /**
     * EN: LV entry to the aluminium line (D-408, D-417), 30 EU/t at a lower yield, so the MV route at 120 EU/t
     * stays the efficient one: the raw cell liquor digests the bauxite (half the aluminate), CO2 precipitates the
     * hydroxide (the soda leaves as soda ash instead of coming back) and the liquor makes the cryolite half the time.
     * The inputs differ from the MV recipes because GTCEu's lookup refuses a recipe whose inputs contain another's.
     * PT: Entrada LV na linha do alumínio (D-408, D-417), 30 EU/t com rendimento menor, e a rota MV a 120 EU/t
     * continua a eficiente: o licor bruto da célula digere a bauxita (metade do aluminato), o CO2 precipita o
     * hidróxido (a soda sai como barrilha em vez de voltar) e o licor faz a criolita em metade das vezes. As entradas
     * diferem das receitas MV porque o lookup do GTCEu recusa receita cujas entradas contêm as de outra.
     * ZH: 铝生产线的 LV 入口（D-408、D-417），30 EU/t、产率更低，MV 120 EU/t 路线仍是高效路线：电解槽原液溶出
     * 铝土矿（铝酸钠减半），CO2 沉淀氢氧化铝（碱以纯碱形式离开而不回收），原液制冰晶石只有一半产出。输入与 MV
     * 配方不同，因为 GTCEu 的配方查找会拒绝输入包含另一配方输入的配方。
     */
    private static void lvAluminium(Consumer<FinishedRecipe> provider) {
        var digest = GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bayer_digestion_lv"))
                .inputItems(TagPrefix.dust, GTMaterials.Bauxite)
                .inputFluids(TypeOmegaAlloys.CELL_LIQUOR.getFluid(2000), GTMaterials.Steam.getFluid(1000))
                .outputFluids(TypeOmegaAlloys.SODIUM_ALUMINATE.getFluid(500));
        var redMud = ForgeRegistries.FLUIDS.getValue(new ResourceLocation("gtna", "red_mud"));
        if (redMud != null && redMud != Fluids.EMPTY) digest.outputFluids(new FluidStack(redMud, 250));
        digest.duration(300).EUt(LV).save(provider);
        // 2 NaAlO2 + CO2 + 3 H2O -> 2 Al(OH)3 + Na2CO3
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bayer_precipitation_lv"))
                .inputFluids(TypeOmegaAlloys.SODIUM_ALUMINATE.getFluid(1000), GTMaterials.CarbonDioxide.getFluid(500))
                .outputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINIUM_HYDROXIDE, 2)
                .outputItems(TagPrefix.dust, GTMaterials.SodaAsh)
                .duration(200).EUt(LV).save(provider);
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("cryolite_lv"))
                .inputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINIUM_HYDROXIDE)
                .inputFluids(TypeOmegaAlloys.CELL_LIQUOR.getFluid(6000), GTMaterials.HydrofluoricAcid.getFluid(6000))
                .chancedOutput(TagPrefix.dust, TypeOmegaAlloys.CRYOLITE, 5000, 0)
                .outputFluids(GTMaterials.Water.getFluid(6000))
                .duration(400).EUt(LV).save(provider);
        // 2 NaOH -> 2 Na + O2 + H2, the GTCEu recipe at 30 EU/t instead of 60 (same outputs and time)
        GTRecipeTypes.ELECTROLYZER_RECIPES.recipeBuilder(TypeOmegaMod.id("sodium_hydroxide_electrolysis"))
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 3)
                .outputItems(TagPrefix.dust, GTMaterials.Sodium)
                .outputFluids(GTMaterials.Oxygen.getFluid(1000), GTMaterials.Hydrogen.getFluid(1000))
                .duration(150).EUt(LV).save(provider);
    }

    private static void mv(Consumer<FinishedRecipe> provider) {
        // Bayer: bauxite (Al2O3) digested in hot caustic soda; the red mud is what stays behind
        var digest = GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bayer_digestion"))
                .inputItems(TagPrefix.dust, GTMaterials.Bauxite)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide)
                .inputFluids(GTMaterials.Water.getFluid(1000), GTMaterials.Steam.getFluid(1000))
                .outputFluids(TypeOmegaAlloys.SODIUM_ALUMINATE.getFluid(1000));
        var redMud = ForgeRegistries.FLUIDS.getValue(new ResourceLocation("gtna", "red_mud"));
        if (redMud != null && redMud != Fluids.EMPTY) digest.outputFluids(new FluidStack(redMud, 250));
        digest.duration(300).EUt(MV).save(provider);
        // The first seed: aluminium dissolves in hot caustic soda, as in a lab (2 Al + 6 H2O -> 2 Al(OH)3 + 3 H2)
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("aluminium_hydroxide_seed"))
                .inputItems(TagPrefix.dust, GTMaterials.Aluminium)
                .notConsumable(TagPrefix.dust, GTMaterials.SodiumHydroxide)
                .inputFluids(GTMaterials.Water.getFluid(3000))
                .outputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINIUM_HYDROXIDE)
                .outputFluids(GTMaterials.Hydrogen.getFluid(3000))
                .duration(200).EUt(LV).save(provider);
        // Seeded precipitation; most of the soda comes back (the rest leaves with the red mud)
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bayer_precipitation"))
                .notConsumable(TagPrefix.dust, TypeOmegaAlloys.ALUMINIUM_HYDROXIDE)
                .inputFluids(TypeOmegaAlloys.SODIUM_ALUMINATE.getFluid(1000))
                .outputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINIUM_HYDROXIDE, 2)
                .chancedOutput(TagPrefix.dust, GTMaterials.SodiumHydroxide, 9000, 0)
                .outputFluids(GTMaterials.Water.getFluid(1000))
                .duration(200).EUt(MV).save(provider);
        // Calcination: 2 Al(OH)3 -> Al2O3 + 3 H2O; 2 NaHCO3 -> Na2CO3 + H2O + CO2
        GTRecipeTypes.COKE_OVEN_RECIPES.recipeBuilder(TypeOmegaMod.id("alumina"))
                .inputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINIUM_HYDROXIDE, 2)
                .outputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINA)
                .duration(400).save(provider);
        GTRecipeTypes.COKE_OVEN_RECIPES.recipeBuilder(TypeOmegaMod.id("soda_ash"))
                .inputItems(TagPrefix.dust, GTMaterials.SodiumBicarbonate, 2)
                .outputItems(TagPrefix.dust, GTMaterials.SodaAsh)
                .duration(400).save(provider);
        // Cryolite, the molten bath: Al(OH)3 + 3 NaOH + 6 HF
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("cryolite"))
                .inputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINIUM_HYDROXIDE)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 3)
                .inputFluids(GTMaterials.HydrofluoricAcid.getFluid(6000))
                .outputItems(TagPrefix.dust, TypeOmegaAlloys.CRYOLITE)
                .outputFluids(GTMaterials.Water.getFluid(6000))
                .duration(400).EUt(MV).save(provider);
        // Carbon anodes: coke bound with wood tar from the Steam Age
        GTRecipeTypes.MIXER_RECIPES.recipeBuilder(TypeOmegaMod.id("carbon_anode"))
                .inputItems(TagPrefix.dust, GTMaterials.Coke, 4)
                .inputFluids(GTMaterials.WoodTar.getFluid(500))
                .outputItems(TypeOmegaItems.CARBON_ANODE.asStack())
                .duration(200).EUt(LV).save(provider);
        // EN: Hall-Heroult: 2 Al2O3 + 3 C -> 4 Al + 3 CO2 in molten cryolite at 960 °C (1,233 K); the bath is slowly
        // lost.
        // PT: Hall-Héroult: 2 Al2O3 + 3 C -> 4 Al + 3 CO2 em criolita fundida a 960 °C (1.233 K); o banho se perde aos
        // poucos.
        // ZH: 霍尔-埃鲁法：2 Al2O3 + 3 C -> 4 Al + 3 CO2，于 960 °C（1233 K）熔融冰晶石中进行；电解浴缓慢损耗。
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("hall_heroult_aluminium"))
                .inputItems(TagPrefix.dust, TypeOmegaAlloys.ALUMINA, 2)
                .inputItems(TypeOmegaItems.CARBON_ANODE.asStack())
                .chancedInput(Ingredient.of(ChemicalHelper.get(TagPrefix.dust, TypeOmegaAlloys.CRYOLITE)), 500, 0)
                .outputItems(TagPrefix.ingot, GTMaterials.Aluminium, 4)
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                .blastFurnaceTemp(1233).duration(600).EUt(MV).save(provider);

        // Vanadium pentoxide, the Contact catalyst
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("vanadium_pentoxide"))
                .inputItems(TagPrefix.dust, GTMaterials.Vanadium, 2)
                .inputFluids(GTMaterials.Oxygen.getFluid(5000))
                .outputItems(TagPrefix.dust, TypeOmegaAlloys.VANADIUM_PENTOXIDE)
                .duration(200).EUt(LV).save(provider);
        // Contact: S + 3 O + H2O -> H2SO4, and the heat leaves as steam
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("contact_sulfuric_acid"))
                .inputItems(TagPrefix.dust, GTMaterials.Sulfur)
                .notConsumable(TagPrefix.dust, TypeOmegaAlloys.VANADIUM_PENTOXIDE)
                .inputFluids(GTMaterials.Oxygen.getFluid(3000), GTMaterials.Water.getFluid(1000))
                .outputFluids(GTMaterials.SulfuricAcid.getFluid(1000), ChemRecipes.steam(2000))
                .duration(160).EUt(MV).save(provider);
        // Haber-Bosch: N2 + 3 H2 -> 2 NH3 over iron (magnetite); also exothermic
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("haber_bosch_ammonia"))
                .notConsumable(TagPrefix.dust, GTMaterials.Magnetite)
                .inputFluids(GTMaterials.Nitrogen.getFluid(1000), GTMaterials.Hydrogen.getFluid(3000))
                .outputFluids(GTMaterials.Ammonia.getFluid(1000), ChemRecipes.steam(500))
                .duration(400).EUt(MV).save(provider);
        // Solvay: NaCl + NH3 + CO2 + H2O -> NaHCO3 + NH4Cl (GTCEu turns 2 NH4Cl back into 1000 mB of ammonia with lime)
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("solvay_sodium_bicarbonate"))
                .inputFluids(GTMaterials.SaltWater.getFluid(1000), GTMaterials.Ammonia.getFluid(1000),
                        GTMaterials.CarbonDioxide.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.SodiumBicarbonate)
                .outputItems(TagPrefix.dust, GTMaterials.AmmoniumChloride, 2)
                .duration(200).EUt(MV).save(provider);
    }

    private static void tungsten(Consumer<FinishedRecipe> provider) {
        // EN: CaWO4 + 2 NaOH -> Na2WO4 + Ca(OH)2: alkaline digestion of scheelite (6 dust = 1 mol CaWO4 in GTCEu)
        // at MV, feeding 1000 mB sodium tungstate per batch; tungstate (wolframite) follows the same path.
        // PT: CaWO4 + 2 NaOH -> Na2WO4 + Ca(OH)2: digestão alcalina da scheelita (6 pós = 1 mol de CaWO4 no GTCEu)
        // no MV, gerando 1.000 mB de tungstato de sódio por batelada; tungstato (wolframita) segue o mesmo caminho.
        // ZH: CaWO4 + 2 NaOH -> Na2WO4 + Ca(OH)2：白钨矿在 MV 碱法浸出（GTCEu 中 6 份粉为 1 摩尔 CaWO4），每批产出 1000 mB 钨酸钠；黑钨矿走相同路线。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("tungsten_scheelite_leaching"))
                .inputItems(TagPrefix.dust, GTMaterials.Scheelite, 6)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 2)
                .inputFluids(GTMaterials.Water.getFluid(1000))
                .outputFluids(ChemMaterials.SODIUM_TUNGSTATE.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.CalciumHydroxide)
                .duration(200).EUt(MV).save(provider);
        var wolframite = GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("tungsten_wolframite_leaching"))
                .inputItems(TagPrefix.dust, GTMaterials.Tungstate, 7)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 2)
                .inputFluids(GTMaterials.Water.getFluid(1000))
                .outputFluids(ChemMaterials.SODIUM_TUNGSTATE.getFluid(1000));
        var lithiumOxide = ForgeRegistries.ITEMS.getValue(new ResourceLocation("gtceu", "lithium_oxide_dust"));
        if (lithiumOxide != null && lithiumOxide != Items.AIR) wolframite.outputItems(new ItemStack(lithiumOxide));
        wolframite.duration(200).EUt(MV).save(provider);

        // EN: Sodium tungstate + 2 NH4Cl -> APT + 2 NaCl (HV): crystallisation of ammonium paratungstate,
        // consuming ammonium chloride from Solvay and returning salt to chlor-alkali.
        // PT: Tungstato de sódio + 2 NH4Cl -> APT + 2 NaCl (HV): cristalização do paratungstato de amônio,
        // consumindo cloreto de amônio do Solvay e devolvendo sal ao cloro-álcali.
        // ZH: 钨酸钠 + 2 NH4Cl -> APT + 2 NaCl（HV）：仲钨酸铵结晶，消耗索尔维法副产氯化铵并将盐返回氯碱法。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("tungsten_ammonium_paratungstate"))
                .inputFluids(ChemMaterials.SODIUM_TUNGSTATE.getFluid(1000))
                .inputItems(TagPrefix.dust, GTMaterials.AmmoniumChloride, 2)
                .outputItems(TagPrefix.dust, ChemMaterials.AMMONIUM_PARATUNGSTATE)
                .outputItems(TagPrefix.dust, GTMaterials.Salt, 2)
                .duration(240).EUt(HV).save(provider);

        // EN: Thermal decomposition of APT at 1,200 K (HV): produces WO3 and recycles 500 mB ammonia to Ostwald.
        // PT: Calcinação do APT a 1.200 K (HV): gera WO3 e recicla 500 mB de amônia para o processo Ostwald.
        // ZH: APT 在 1200 K（HV）热分解：生成三氧化钨（WO3）并回收 500 mB 氨用于奥斯特瓦尔德法。
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("tungsten_trioxide_calcination"))
                .inputItems(TagPrefix.dust, ChemMaterials.AMMONIUM_PARATUNGSTATE)
                .outputItems(TagPrefix.dust, ChemMaterials.TUNGSTEN_TRIOXIDE)
                .outputFluids(GTMaterials.Ammonia.getFluid(500))
                .blastFurnaceTemp(1200).duration(300).EUt(HV).save(provider);

        // EN: WO3 + 3 H2 -> W + 3 H2O at 2,500 K (EV): hydrogen reduction gates tungsten dust behind EV EBF.
        // PT: WO3 + 3 H2 -> W + 3 H2O a 2.500 K (EV): redução com hidrogênio coloca o pó de tungstênio atrás do EBF EV.
        // ZH: WO3 + 3 H2 -> W + 3 H2O，于 2500 K（EV）进行：氢还原将钨粉置于 EV 电高炉之后。
        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("tungsten_hydrogen_reduction"))
                .inputItems(TagPrefix.dust, ChemMaterials.TUNGSTEN_TRIOXIDE)
                .inputFluids(GTMaterials.Hydrogen.getFluid(3000))
                .outputItems(TagPrefix.dust, GTMaterials.Tungsten)
                .outputFluids(GTMaterials.Steam.getFluid(3000))
                .blastFurnaceTemp(2500).duration(400).EUt(EV).save(provider);
    }

    private static void distill(Consumer<FinishedRecipe> provider, String name, int circuit, FluidStack in,
                                FluidStack out) {
        GTRecipeTypes.DISTILLERY_RECIPES.recipeBuilder(TypeOmegaMod.id(name))
                .circuitMeta(circuit)
                .inputFluids(in)
                .outputFluids(out)
                .duration(200).EUt(LV).save(provider);
    }
}
