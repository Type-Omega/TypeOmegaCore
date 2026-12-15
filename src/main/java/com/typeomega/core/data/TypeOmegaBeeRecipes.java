package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.fml.ModList;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaBeeSpecies.Species;

import java.util.function.Consumer;

/**
 * Bee line from LV (D-554): catch a vanilla bee in a cage, breed Clay and Stone in the Chemical Reactor, cross the
 * rest in the Mutation Chamber, keep them in the Industrial Apiary and process the combs by their route. Productive
 * Bees' own recipes are dropped by {@link ProductiveBeesRecipeFilter}, so this is the only way in.
 */
public final class TypeOmegaBeeRecipes {

    private static final int LV = GTValues.LV, MV = GTValues.MV, HV = GTValues.HV, EV = GTValues.EV;

    private TypeOmegaBeeRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        if (!ModList.get().isLoaded("productivebees")) return;
        ItemStack cageStack = TypeOmegaBeeSpecies.modItem("productivebees:bee_cage", 1);
        ItemStack combStack = TypeOmegaBeeSpecies.modItem("productivebees:configurable_honeycomb", 1);
        ItemStack treatStack = TypeOmegaBeeSpecies.modItem("productivebees:honey_treat", 4);
        if (cageStack == null || combStack == null || treatStack == null) return;
        Item cage = cageStack.getItem(), comb = combStack.getItem();
        ItemStack wax = TypeOmegaBeeSpecies.modItem("productivebees:wax", 1);
        // EN: Productive Bees' own recipes are dropped (D-268), so the empty cage and the Honey Treat get GT ones;
        // without them no bee can be caught and the Mutation Chamber has no treats.
        // PT: As receitas do Productive Bees são descartadas (D-268), então a gaiola vazia e o Honey Treat ganham
        // receitas do GT; sem elas nenhuma abelha é capturada e a Câmara de mutação fica sem petisco.
        // ZH: Productive Bees 自带配方已被移除（D-268），因此空蜂笼和蜂蜜零食改用 GT 配方；否则无法捕捉蜜蜂，突变室也没有零食。
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("bee_cage"), new ItemStack(cage, 2), "RBR",
                "B B", "RBR",
                'R', new MaterialEntry(TagPrefix.rod, GTMaterials.Steel),
                'B', Items.IRON_BARS);
        GTRecipeTypes.MIXER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/honey_treat"))
                .inputItems(new ItemStack(Items.HONEY_BOTTLE)).inputItems(new ItemStack(Items.WHEAT, 2))
                .inputItems(new ItemStack(Items.SUGAR))
                .outputItems(treatStack.copy())
                .duration(100).EUt(GTValues.VA[LV]).save(provider);

        var wildBee = new CompoundTag();
        wildBee.putString("entity", "minecraft:bee");
        // EN: The vanilla bee is the LV entry: it fills bottles with honey for the treats and gives wax.
        // PT: A abelha vanilla é a entrada do LV: enche garrafas de mel para os petiscos e dá cera.
        // ZH: 原版蜜蜂是 LV 入口：为零食灌装蜂蜜瓶并产出蜂蜡。
        TypeOmegaRecipeTypes.INDUSTRIAL_APIARY.recipeBuilder(TypeOmegaMod.id("bees/apiary_wild"))
                .notConsumable(PartialNBTIngredient.of(cage, wildBee))
                .inputItems(new ItemStack(Items.GLASS_BOTTLE)).inputFluids(GTMaterials.Water.getFluid(100))
                .outputItems(new ItemStack(Items.HONEY_BOTTLE)).outputItems(new ItemStack(Items.HONEYCOMB))
                .duration(800).EUt(GTValues.VA[LV]).save(provider);
        if (wax != null) {
            GTRecipeTypes.CENTRIFUGE_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/comb_dust_wild"))
                    .inputItems(new ItemStack(Items.HONEYCOMB)).outputItems(wax.copy())
                    .duration(128).EUt(GTValues.VA[GTValues.ULV]).save(provider);
        }

        for (Species s : TypeOmegaBeeSpecies.all()) {
            if (s.cross() == null) continue;
            String type = "productivebees:" + s.id();
            var cagedTag = caged(type);
            var caged = new ItemStack(cage);
            caged.setTag(cagedTag.copy());
            var combTag = new CompoundTag();
            var entityTag = new CompoundTag();
            entityTag.putString("type", type);
            combTag.put("EntityTag", entityTag);
            var combItem = new ItemStack(comb);
            combItem.setTag(combTag);
            var combIn = PartialNBTIngredient.of(comb, combTag);

            if (s.isRoot()) {
                cross(GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/breed_" + s.id()))
                        .inputItems(PartialNBTIngredient.of(cage, wildBee)), s.cross(), 4)
                        .inputFluids(GTMaterials.SeedOil.getFluid(500))
                        .outputItems(caged).duration(600).EUt(GTValues.VA[LV]).save(provider);
            } else {
                cross(TypeOmegaRecipeTypes.MUTATION_CHAMBER.recipeBuilder(TypeOmegaMod.id("bees/mutate_" + s.id()))
                        .notConsumable(PartialNBTIngredient.of(cage, caged("productivebees:" + s.parents()[0])))
                        .notConsumable(PartialNBTIngredient.of(cage, caged("productivebees:" + s.parents()[1])))
                        .inputItems(PartialNBTIngredient.of(cage, wildBee))
                        .inputItems(treatStack.copy()), s.cross(), 2)
                        .outputItems(caged).duration(1200).EUt(GTValues.VA[s.tier()]).save(provider);
            }

            // EN: 1 comb per 40 s at the species' tier; a bigger apiary overclocks it (2x per tier, D-554).
            // PT: 1 favo a cada 40 s no tier da espécie; um apiário maior faz overclock (2x por tier, D-554).
            // ZH: 在物种所属等级每 40 秒产出 1 个蜂巢；更高等级的蜂箱可超频（每级 2 倍，D-554）。
            TypeOmegaRecipeTypes.INDUSTRIAL_APIARY.recipeBuilder(TypeOmegaMod.id("bees/apiary_" + s.id()))
                    .notConsumable(PartialNBTIngredient.of(cage, cagedTag))
                    .inputFluids(GTMaterials.Water.getFluid(100))
                    .outputItems(combItem.copy()).duration(800).EUt(GTValues.VA[s.tier()])
                    .save(provider);

            if (!s.centrifuge().isEmpty()) centrifuge(provider, s, combIn, wax);
            if (s.extract() != null) {
                GTRecipeTypes.EXTRACTOR_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/comb_fluid_" + s.id()))
                        .inputItems(combIn).outputFluids(s.extract())
                        .duration(128).EUt(GTValues.VA[s.tier()]).save(provider);
            }
            if (s.ore() != null && s.ore().hasProperty(PropertyKey.ORE)) leach(provider, s, combIn);
        }
    }

    private static GTRecipeBuilder cross(GTRecipeBuilder builder, Object cross, int blocks) {
        return cross instanceof Material m ? builder.inputItems(TagPrefix.block, m, blocks) :
                builder.inputItems(((ItemStack) cross).copy());
    }

    private static void centrifuge(Consumer<FinishedRecipe> provider, Species s, Ingredient comb,
                                   ItemStack wax) {
        // EN: GTNH's simple route: LV combs spin at 7 EU/t, higher tiers need their own centrifuge.
        // PT: A rota simples do GTNH: favos do LV giram a 7 EU/t; tiers acima pedem a centrífuga do tier.
        // ZH: GTNH 的简单路线：LV 蜂巢以 7 EU/t 离心，更高等级需要对应等级的离心机。
        var b = GTRecipeTypes.CENTRIFUGE_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/comb_dust_" + s.id()))
                .inputItems(comb);
        for (var out : s.centrifuge()) {
            if (out.stack() == null && out.prefix() == null) continue;
            if (out.stack() != null) b.chancedOutput(out.stack().copy(), out.chance(), 0);
            else b.chancedOutput(out.prefix(), out.material(), out.chance(), 0);
        }
        if (wax != null) b.chancedOutput(wax.copy(), 3000, 0);
        int tier = s.tier();
        b.duration(128 * Math.max(1, tier)).EUt(tier == LV ? GTValues.VA[GTValues.ULV] : GTValues.VA[tier])
                .save(provider);
    }

    // EN: Type Omega's acid ladder (D-554): LV and MV return the diluted acid for the Distillery (optional closed
    // cycle, D-547), HV hydrofluoric acid is spent, EV is bioleaching with Bacteria as a 90 % catalyst.
    // PT: A escada de ácidos do Type Omega (D-554): LV e MV devolvem o ácido diluído para a Destilaria (ciclo
    // fechado opcional, D-547), o fluorídrico do HV é gasto, o EV é biolixiviação com Bacteria como catalisador (90 %).
    // ZH: Type Omega 的酸阶梯（D-554）：LV 与 MV 返还稀酸供蒸馏室再生（可选闭环，D-547），HV 的氢氟酸被消耗，
    // EV 为细菌浸出，细菌作为 90% 回收的催化剂。
    private static void leach(Consumer<FinishedRecipe> provider, Species s, Ingredient comb) {
        var b = GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/comb_ore_" + s.id()))
                .inputItems(comb, 4).outputItems(TagPrefix.crushedPurified, s.ore(), 4);
        switch (s.tier()) {
            case LV -> b.inputFluids(GTMaterials.HydrochloricAcid.getFluid(384))
                    .outputFluids(GTMaterials.DilutedHydrochloricAcid.getFluid(384)).duration(96);
            case MV -> b.inputFluids(GTMaterials.SulfuricAcid.getFluid(768))
                    .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(768)).duration(128);
            case HV -> b.inputFluids(GTMaterials.HydrofluoricAcid.getFluid(1152)).duration(160);
            default -> b.inputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1000))
                    .inputFluids(GTMaterials.Bacteria.getFluid(100))
                    .outputFluids(GTMaterials.Bacteria.getFluid(90)).duration(192);
        }
        b.EUt(GTValues.VA[s.tier()]).save(provider);
    }

    private static CompoundTag caged(String type) {
        var tag = new CompoundTag();
        tag.putString("entity", "productivebees:configurable_bee");
        tag.putString("type", type);
        return tag;
    }
}
