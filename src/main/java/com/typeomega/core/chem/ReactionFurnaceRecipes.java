package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

/** LV acids the old way (D-547): sulfide roasting, the lead chamber and arc nitric oxide. */
public final class ReactionFurnaceRecipes {

    private static final int LV = 30;

    private ReactionFurnaceRecipes() {}

    private record Roast(Material ore, Material oxide, int so2, Material extra, int extraCount) {}

    // EN: Same stoichiometry as the GTCEu EBF roasting (MV); here at LV, slower. Air works too, at 3x the time:
    // EN: the route without the better input always exists (D-547).
    // PT: Mesma estequiometria da ustulação no EBF do GTCEu (MV); aqui no LV, mais lenta. Ar também serve, em 3x
    // PT: o tempo: a rota sem o insumo melhor sempre existe (D-547).
    // ZH: 与 GTCEu 电力高炉焙烧（MV）化学计量相同；此处为 LV，速度更慢。也可用空气，耗时 3 倍：
    // ZH: 不依赖更优原料的路线始终存在（D-547）。
    private static final Roast[] ROASTS = {
            new Roast(Pyrite, Hematite, 2000, null, 0),
            new Roast(Sphalerite, Zincite, 1000, null, 0),
            new Roast(Galena, Massicot, 1000, Silver, 6),
            new Roast(Stibnite, AntimonyTrioxide, 1500, null, 0),
    };

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        for (Roast r : ROASTS) {
            String name = r.ore().getName();
            for (boolean air : new boolean[] { false, true }) {
                var b = TypeOmegaRecipeTypes.REACTION_FURNACE
                        .recipeBuilder(TypeOmegaMod.id(name + (air ? "_in_air" : "_in_oxygen")))
                        .inputItems(TagPrefix.dust, r.ore())
                        .inputFluids(air ? Air.getFluid(10000) : Oxygen.getFluid(3000))
                        .outputItems(TagPrefix.dust, r.oxide())
                        .outputFluids(SulfurDioxide.getFluid(r.so2()));
                if (r.extra() != null) b.outputItems(TagPrefix.nugget, r.extra(), r.extraCount());
                b.duration(air ? 720 : 240).EUt(LV).save(provider);
            }
        }

        // EN: Lead chamber: SO2 + NO2 + H2O -> H2SO4 (diluted) + NO. NO2 is the catalyst; 95% comes back as NO, the
        // EN: GTCEu NO + O -> NO2 recipe (the Gay-Lussac tower) closes the loop.
        // PT: Câmara de chumbo: SO2 + NO2 + H2O -> H2SO4 (diluído) + NO. O NO2 é o catalisador; 95% volta como NO, e a
        // PT: receita NO + O -> NO2 do GTCEu (a torre de Gay-Lussac) fecha o ciclo.
        // ZH: 铅室法：SO2 + NO2 + H2O -> 稀硫酸 + NO。NO2 为催化剂，95% 以 NO 回收，GTCEu 的 NO + O -> NO2
        // ZH: 配方（盖-吕萨克塔）闭合循环。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("lead_chamber_sulfuric_acid"))
                .inputFluids(SulfurDioxide.getFluid(1000))
                .inputFluids(NitrogenDioxide.getFluid(1000))
                .inputFluids(Water.getFluid(1000))
                .outputFluids(DilutedSulfuricAcid.getFluid(1000))
                .outputFluids(NitricOxide.getFluid(950))
                .duration(400).EUt(LV).save(provider);

        // EN: Birkeland-Eyde: nitric oxide from air in the arc. Expensive on purpose; Ostwald (MV) is the relief.
        // PT: Birkeland-Eyde: óxido nítrico do ar no arco. Caro de propósito; o Ostwald (MV) é o alívio.
        // ZH: 伯克兰-艾德法：电弧中由空气制取一氧化氮。刻意高耗能；MV 的奥斯特瓦尔德法是缓解手段。
        GTRecipeTypes.ARC_FURNACE_RECIPES.recipeBuilder(TypeOmegaMod.id("birkeland_eyde_nitric_oxide"))
                .circuitMeta(1)
                .inputFluids(Air.getFluid(4000))
                .outputItems(TagPrefix.dustTiny, Ash)
                .outputFluids(NitricOxide.getFluid(1000))
                .duration(600).EUt(LV).save(provider);

        // EN: LV comes from the Thermal family hull (D-468); MV and up use the GT tiered pattern.
        // PT: O LV vem do hull da família Térmica (D-468); do MV para cima, padrão por tier do GT.
        // ZH: LV 由热能家族机壳制作（D-468）；MV 及以上采用 GT 分级配方。
        for (int tier : GTValues.tiersBetween(GTValues.MV, ReactionFurnace.LAST_TIER)) {
            VanillaRecipeHelper.addShapedRecipe(provider, true,
                    TypeOmegaMod.id(ReactionFurnace.MACHINES[tier].getName()),
                    ReactionFurnace.MACHINES[tier].asStack(), "WCW", "PMP", "WCW",
                    'W', GTCraftingComponents.COIL_HEATING_DOUBLE.get(tier),
                    'C', GTCraftingComponents.CIRCUIT.get(tier),
                    'P', GTCraftingComponents.PUMP.get(tier),
                    'M', GTCraftingComponents.HULL.get(tier));
        }
    }
}
