package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.Items;

import com.typeomega.core.TypeOmegaMod;

import java.util.function.Consumer;

public final class TypeOmegaRecipes {

    private TypeOmegaRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.ALLOY_SMELTER_RECIPES.recipeBuilder(TypeOmegaMod.id("pulsating_alloy_from_ender_pearl"))
                .inputItems(TagPrefix.ingot, GTMaterials.Iron)
                .inputItems(Items.ENDER_PEARL)
                .outputItems(TagPrefix.ingot, TypeOmegaAlloys.PULSATING_ALLOY)
                .duration(300).EUt(7).save(provider);

        // EN: Mob-free route (pillar 2) now that the phase matrix ore is gone (D-537); slower than the pearl.
        // PT: Rota sem mob (pilar 2) agora que o minério de matriz de fase saiu (D-537); mais lenta que a pérola.
        // ZH: 相位基质矿移除后（D-537）的无怪物路线（支柱 2）；比末影珍珠路线慢。
        GTRecipeTypes.ALLOY_SMELTER_RECIPES.recipeBuilder(TypeOmegaMod.id("pulsating_alloy_from_redstone"))
                .inputItems(TagPrefix.ingot, GTMaterials.Iron)
                .inputItems(TagPrefix.dust, GTMaterials.Redstone, 4)
                .outputItems(TagPrefix.ingot, TypeOmegaAlloys.PULSATING_ALLOY)
                .duration(600).EUt(7).save(provider);

        GTRecipeTypes.ALLOY_SMELTER_RECIPES.recipeBuilder(TypeOmegaMod.id("conductive_alloy_from_pulsating_alloy"))
                .inputItems(TagPrefix.ingot, GTMaterials.RedAlloy)
                .inputItems(TagPrefix.ingot, TypeOmegaAlloys.PULSATING_ALLOY)
                .outputItems(TagPrefix.ingot, TypeOmegaAlloys.CONDUCTIVE_ALLOY, 2)
                .duration(300).EUt(7).save(provider);

        // EN: Farm machines (D-259, D-271) in GT's tiered pattern: the Apiary watches the bees (sensor) and
        // pumps water, the Mutation Chamber forces the mutation with emitters. Seed Analyzers left in D-535.
        // PT: Máquinas de fazenda (D-259, D-271) no padrão por tier do GT: o Apiário observa as abelhas
        // (sensor) e bombeia água, a Câmara de mutação força a mutação com emissores. Analisadores saíram na D-535.
        // ZH: 农场机器（D-259、D-271）采用 GT 分级配方：工业蜂箱用传感器观察蜜蜂并泵水，突变室用发射器驱动突变。种子分析仪于 D-535 移除。
        for (int tier : GTValues.tiersBetween(TypeOmegaBeeMachines.FIRST_TIER, GTValues.UV)) {
            VanillaRecipeHelper.addShapedRecipe(provider, true,
                    TypeOmegaMod.id(TypeOmegaBeeMachines.INDUSTRIAL_APIARY[tier].getName()),
                    TypeOmegaBeeMachines.INDUSTRIAL_APIARY[tier].asStack(), "GSG", "PMP", "WCW",
                    'G', GTCraftingComponents.GLASS.get(tier),
                    'S', GTCraftingComponents.SENSOR.get(tier),
                    'P', GTCraftingComponents.PUMP.get(tier),
                    'M', GTCraftingComponents.HULL.get(tier),
                    'W', GTCraftingComponents.CABLE.get(tier),
                    'C', GTCraftingComponents.CIRCUIT.get(tier));
            VanillaRecipeHelper.addShapedRecipe(provider, true,
                    TypeOmegaMod.id(TypeOmegaBeeMachines.MUTATION_CHAMBER[tier].getName()),
                    TypeOmegaBeeMachines.MUTATION_CHAMBER[tier].asStack(), "GEG", "CMC", "WPW",
                    'G', GTCraftingComponents.GLASS.get(tier),
                    'E', GTCraftingComponents.EMITTER.get(tier),
                    'C', GTCraftingComponents.CIRCUIT.get(tier),
                    'M', GTCraftingComponents.HULL.get(tier),
                    'W', GTCraftingComponents.CABLE.get(tier),
                    'P', GTCraftingComponents.PUMP.get(tier));
        }
    }
}
