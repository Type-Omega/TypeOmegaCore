package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.fml.ModList;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaBeeSpecies.Species;

import java.util.List;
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

        // EN: The vanilla bee is the LV entry: it fills bottles with honey for the treats and gives wax.
        // PT: A abelha vanilla é a entrada do LV: enche garrafas de mel para os petiscos e dá cera.
        // ZH: 原版蜜蜂是 LV 入口：为零食灌装蜂蜜瓶并产出蜂蜡。
        TypeOmegaRecipeTypes.INDUSTRIAL_APIARY.recipeBuilder(TypeOmegaMod.id("bees/apiary_wild"))
                .notConsumable(WILD)
                .inputItems(new ItemStack(Items.GLASS_BOTTLE, 4))
                .inputFluids(FluidIngredient.of(APIARY_NUTRIENTS, 400))
                .outputItems(new ItemStack(Items.HONEY_BOTTLE, 4)).outputItems(new ItemStack(Items.HONEYCOMB, 4))
                .duration(CYCLE).EUt(GTValues.VA[LV] / 2).save(provider);
        if (wax != null) {
            GTRecipeTypes.CENTRIFUGE_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/comb_dust_wild"))
                    .inputItems(new ItemStack(Items.HONEYCOMB)).outputItems(wax.copy())
                    .duration(128).EUt(GTValues.VA[GTValues.ULV]).save(provider);
        }

        upgrades(provider);
        phaseAByproductsAndFrames(provider, wax);

        for (Species s : TypeOmegaBeeSpecies.all()) {
            if (s.cross() == null) continue;
            String type = "productivebees:" + s.id();
            var cagedTag = caged(type);
            var caged = new ItemStack(cage);
            caged.setTag(named(cagedTag, displayName(s.id())));
            var combTag = new CompoundTag();
            var entityTag = new CompoundTag();
            entityTag.putString("type", type);
            combTag.put("EntityTag", entityTag);
            var combItem = new ItemStack(comb);
            combItem.setTag(combTag);
            var combIn = PartialNBTIngredient.of(comb, combTag);

            if (s.isRoot()) {
                cross(GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/breed_" + s.id()))
                        .inputItems(WILD), s.cross(), 4)
                        .inputFluids(GTMaterials.SeedOil.getFluid(500))
                        .outputItems(caged).duration(600).EUt(GTValues.VA[LV]).save(provider);
            } else {
                cross(TypeOmegaRecipeTypes.MUTATION_CHAMBER.recipeBuilder(TypeOmegaMod.id("bees/mutate_" + s.id()))
                        .notConsumable(parent(s.parents()[0]))
                        .notConsumable(parent(s.parents()[1]))
                        .inputItems(WILD)
                        .inputItems(treatStack.copy()), s.cross(), 2)
                        .outputItems(caged).duration(1200).EUt(GTValues.VA[s.tier()]).save(provider);
            }

            // EN: 4 combs per 160 s at the species' tier (1 per 40 s, D-554), so Productivity upgrades add whole
            // combs; a bigger apiary overclocks it (2x per tier).
            // PT: 4 favos a cada 160 s no tier da espécie (1 a cada 40 s, D-554), para os upgrades de Produtividade
            // somarem favos inteiros; um apiário maior faz overclock (2x por tier).
            // ZH: 在物种所属等级每 160 秒产出 4 个蜂巢（即每 40 秒 1 个，D-554），使生产力升级能增加整数个蜂巢；
            // 更高等级的蜂箱可超频（每级 2 倍）。
            // EN: Half the tier's VA leaves room for one or two upgrades before the next tier's apiary is needed.
            // PT: Metade do VA do tier deixa espaço para um ou dois upgrades antes de precisar do apiário do tier
            // seguinte.
            // ZH: 使用该等级一半的 VA，在需要下一级蜂箱之前可容纳一到两个升级。
            combItem.setCount(4);
            TypeOmegaRecipeTypes.INDUSTRIAL_APIARY.recipeBuilder(TypeOmegaMod.id("bees/apiary_" + s.id()))
                    .notConsumable(parent(s.id()))
                    .inputFluids(FluidIngredient.of(APIARY_NUTRIENTS, 400))
                    .outputItems(combItem.copy()).duration(CYCLE).EUt(GTValues.VA[s.tier()] / 2)
                    .save(provider);

            // Lineage Mk II (grade 2) and cloning (Mk I / Mk II) in the Mutation Chamber
            int evoTier = Math.max(MV, s.tier());
            var cagedMk2 = BeeCageIngredient.withGrade(caged.copy(), 2);
            TypeOmegaRecipeTypes.MUTATION_CHAMBER.recipeBuilder(TypeOmegaMod.id("bees/upgrade_mk2_" + s.id()))
                    .inputItems(BeeCageIngredient.speciesWithGrade(type, displayName(s.id()), 1))
                    .inputItems(treatStack.copy())
                    .inputItems(TypeOmegaItems.ROYAL_JELLY.asStack())
                    .inputFluids(TypeOmegaAlloys.HONEY_SOLUTION.getFluid(500))
                    .outputItems(cagedMk2.copy())
                    .duration(600).EUt(GTValues.VA[evoTier]).save(provider);

            TypeOmegaRecipeTypes.MUTATION_CHAMBER.recipeBuilder(TypeOmegaMod.id("bees/clone_" + s.id()))
                    .notConsumable(BeeCageIngredient.speciesWithGrade(type, displayName(s.id()), 1))
                    .inputItems(WILD)
                    .inputItems(TypeOmegaItems.ROYAL_JELLY.asStack(2))
                    .outputItems(caged.copy())
                    .duration(800).EUt(GTValues.VA[evoTier]).save(provider);

            TypeOmegaRecipeTypes.MUTATION_CHAMBER.recipeBuilder(TypeOmegaMod.id("bees/clone_mk2_" + s.id()))
                    .notConsumable(BeeCageIngredient.speciesWithGrade(type, displayName(s.id()), 2))
                    .inputItems(WILD)
                    .inputItems(TypeOmegaItems.ROYAL_JELLY.asStack(2))
                    .outputItems(cagedMk2)
                    .duration(800).EUt(GTValues.VA[evoTier]).save(provider);

            if (!s.centrifuge().isEmpty()) centrifuge(provider, s, combIn, wax);
            if (s.extract() != null) {
                GTRecipeTypes.EXTRACTOR_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/comb_fluid_" + s.id()))
                        .inputItems(combIn).outputFluids(s.extract())
                        .duration(128).EUt(GTValues.VA[s.tier()]).save(provider);
            }
            if (s.ore() != null && s.ore().hasProperty(PropertyKey.ORE)) leach(provider, s, combIn);
        }
    }

    // EN: Apiary upgrades get Assembler recipes that grow with their power: each Productivity level asks the
    // previous one, its tier's circuits, plates and component (ApiaryUpgrades has the effects).
    // PT: Os upgrades do apiário ganham receitas no Assembler que crescem com a força: cada nível de Produtividade
    // pede o anterior, os circuitos, as placas e o componente do seu tier (os efeitos estão em ApiaryUpgrades).
    // ZH: 蜂箱升级使用随强度增长的组装机配方：每级生产力需要上一级，以及对应等级的电路、板材和组件（效果见 ApiaryUpgrades）。
    private record Level(String id, String previous, int tier, TagKey<Item> circuits, Material plate,
                         ItemLike component) {}

    private static void upgrades(Consumer<FinishedRecipe> provider) {
        var base = TypeOmegaBeeSpecies.modItem("productivebees:upgrade_base", 1);
        if (base == null) return;
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/upgrade_base"))
                .inputItems(TagPrefix.plate, GTMaterials.Steel, 4).inputItems(new ItemStack(Items.HONEYCOMB, 2))
                .inputItems(CustomTags.LV_CIRCUITS)
                .outputItems(base.copy()).duration(200).EUt(GTValues.VA[LV]).save(provider);
        for (var l : List.of(
                new Level("upgrade_productivity", "upgrade_base", LV, CustomTags.LV_CIRCUITS, GTMaterials.Tin,
                        GTItems.ELECTRIC_PISTON_LV),
                new Level("upgrade_productivity_2", "upgrade_productivity", MV, CustomTags.MV_CIRCUITS,
                        GTMaterials.Aluminium, GTItems.ELECTRIC_PUMP_MV),
                new Level("upgrade_productivity_3", "upgrade_productivity_2", HV, CustomTags.HV_CIRCUITS,
                        GTMaterials.StainlessSteel, GTItems.ROBOT_ARM_HV),
                new Level("upgrade_productivity_4", "upgrade_productivity_3", EV, CustomTags.EV_CIRCUITS,
                        GTMaterials.Titanium, GTItems.FIELD_GENERATOR_EV))) {
            var out = TypeOmegaBeeSpecies.modItem("productivebees:" + l.id(), 1);
            var in = TypeOmegaBeeSpecies.modItem("productivebees:" + l.previous(), 1);
            if (out == null || in == null) continue;
            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/" + l.id()))
                    .inputItems(in).inputItems(l.circuits(), 2).inputItems(TagPrefix.plate, l.plate(), 4)
                    .inputItems(new ItemStack(l.component())).outputItems(out)
                    .duration(400).EUt(GTValues.VA[l.tier()]).save(provider);
        }
        var time = TypeOmegaBeeSpecies.modItem("productivebees:upgrade_time", 1);
        if (time != null) {
            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/upgrade_time"))
                    .inputItems(base.copy()).inputItems(CustomTags.MV_CIRCUITS, 2)
                    .inputItems(TagPrefix.plate, GTMaterials.Aluminium, 4)
                    .inputItems(GTItems.ELECTRIC_MOTOR_MV.asStack(2))
                    .outputItems(time).duration(400).EUt(GTValues.VA[MV]).save(provider);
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
                .circuitMeta(1)
                .inputItems(comb, 4).outputItems(TagPrefix.crushedPurified, s.ore(), 4);
        int duration = leachFluid(b, s.tier(), 1.0);
        b.duration(duration).EUt(GTValues.VA[s.tier()]).save(provider);
    }

    /** Shared acid-ladder fluid I/O for base leaching (scale 1.0) and assisted leaching (Circuit 2). */
    public static int leachFluid(GTRecipeBuilder b, int tier, double acidScale) {
        int hcl = (int) Math.round(384 * acidScale);
        int h2so4 = (int) Math.round(768 * acidScale);
        int hf = (int) Math.round(1152 * acidScale);
        int evAcid = (int) Math.round(1000 * acidScale);
        return switch (tier) {
            case LV -> {
                b.inputFluids(GTMaterials.HydrochloricAcid.getFluid(hcl))
                        .outputFluids(GTMaterials.DilutedHydrochloricAcid.getFluid(hcl));
                yield 96;
            }
            case MV -> {
                b.inputFluids(GTMaterials.SulfuricAcid.getFluid(h2so4))
                        .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(h2so4));
                yield 128;
            }
            case HV -> {
                b.inputFluids(GTMaterials.HydrofluoricAcid.getFluid(hf));
                yield 160;
            }
            default -> {
                b.inputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(evAcid))
                        .inputFluids(GTMaterials.Bacteria.getFluid(100))
                        .outputFluids(GTMaterials.Bacteria.getFluid(90));
                yield 192;
            }
        };
    }

    private static final TagKey<Fluid> APIARY_NUTRIENTS = TagKey.create(Registries.FLUID,
            TypeOmegaMod.id("apiary_nutrients"));

    private static void phaseAByproductsAndFrames(Consumer<FinishedRecipe> provider, ItemStack wax) {
        GTRecipeTypes.MIXER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/honey_solution"))
                .inputItems(new ItemStack(Items.HONEY_BOTTLE, 2))
                .inputFluids(GTMaterials.DistilledWater.getFluid(1000))
                .outputItems(new ItemStack(Items.GLASS_BOTTLE, 2))
                .outputFluids(TypeOmegaAlloys.HONEY_SOLUTION.getFluid(1000))
                .duration(100).EUt(GTValues.VA[MV]).save(provider);

        GTRecipeTypes.BREWING_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/honey_to_biomass"))
                .inputItems(new ItemStack(Items.HONEY_BOTTLE))
                .inputFluids(GTMaterials.Water.getFluid(250))
                .outputFluids(GTMaterials.Biomass.getFluid(250))
                .duration(160).EUt(GTValues.VA[MV]).save(provider);

        if (wax != null) {
            GTRecipeTypes.EXTRACTOR_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/wax_to_oil"))
                    .inputItems(wax.copy())
                    .outputFluids(GTMaterials.Oil.getFluid(250))
                    .duration(128).EUt(GTValues.VA[LV]).save(provider);

            GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/wax_saponification"))
                    .inputItems(wax.copyWithCount(4))
                    .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 3)
                    .inputFluids(GTMaterials.Water.getFluid(1000))
                    .outputFluids(GTMaterials.Glycerol.getFluid(500))
                    .duration(200).EUt(GTValues.VA[MV]).save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/waxed_bee_frame"))
                    .inputItems(ItemTags.PLANKS, 4)
                    .inputItems(wax.copyWithCount(4))
                    .inputItems(TagPrefix.plate, GTMaterials.Steel, 2)
                    .inputItems(Items.STRING, 4)
                    .inputFluids(GTMaterials.SeedOil.getFluid(100))
                    .outputItems(TypeOmegaItems.WAXED_BEE_FRAME.asStack(2))
                    .duration(200).EUt(GTValues.VA[LV]).save(provider);

            GTRecipeTypes.CHEMICAL_BATH_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/regen_waxed_bee_frame"))
                    .inputItems(TypeOmegaItems.SPENT_WAXED_BEE_FRAME.asStack())
                    .inputFluids(GTMaterials.SeedOil.getFluid(200))
                    .chancedOutput(TypeOmegaItems.WAXED_BEE_FRAME.asStack(), 9000, 0)
                    .duration(160).EUt(GTValues.VA[LV]).save(provider);

            GTRecipeTypes.CHEMICAL_BATH_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/regen_metabolic_bee_frame"))
                    .inputItems(TypeOmegaItems.SPENT_METABOLIC_BEE_FRAME.asStack())
                    .inputFluids(TypeOmegaAlloys.HONEY_SOLUTION.getFluid(250))
                    .chancedOutput(TypeOmegaItems.METABOLIC_BEE_FRAME.asStack(), 9000, 0)
                    .duration(200).EUt(GTValues.VA[HV]).save(provider);
        }

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/metabolic_bee_frame"))
                .inputItems(TypeOmegaItems.WAXED_BEE_FRAME.asStack())
                .inputItems(TagPrefix.plate, GTMaterials.StainlessSteel, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Redstone, 4)
                .inputItems(TagPrefix.wireFine, GTMaterials.Gold, 4)
                .inputItems(com.gregtechceu.gtceu.data.recipe.CustomTags.MV_CIRCUITS, 1)
                .inputFluids(TypeOmegaAlloys.HONEY_SOLUTION.getFluid(250))
                .outputItems(TypeOmegaItems.METABOLIC_BEE_FRAME.asStack())
                .duration(300).EUt(GTValues.VA[HV]).save(provider);
    }

    private static final Ingredient WILD = new BeeCageIngredient("minecraft:bee", null, "Bee");

    /** Apiary cycle: 4 combs, 1 every 40 s. */
    public static final int CYCLE = 3200;

    private static Ingredient parent(String id) {
        return BeeCageIngredient.species("productivebees:" + id, displayName(id));
    }

    /** The {@code name} Productive Bees writes when it catches a bee; the cage tooltip shows it. */
    private static CompoundTag named(CompoundTag tag, String name) {
        var copy = tag.copy();
        copy.putString("name", name);
        return copy;
    }

    /** One named cage per species (the vanilla bee first), for the EMI list. */
    public static List<ItemStack> cagedBees() {
        var list = new java.util.ArrayList<ItemStack>();
        list.add(BeeCageIngredient.shown("minecraft:bee", null, "Bee"));
        for (Species s : TypeOmegaBeeSpecies.all()) {
            list.add(BeeCageIngredient.shown("productivebees:configurable_bee", "productivebees:" + s.id(),
                    displayName(s.id())));
        }
        return list;
    }

    /** English name of a species, as Productive Bees shows it ({@code sticky_resin} -> Sticky Resin Bee). */
    public static String displayName(String id) {
        var words = new StringBuilder();
        for (String w : id.split("_")) words.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1))
                .append(' ');
        return words + "Bee";
    }

    public static CompoundTag caged(String type) {
        var tag = new CompoundTag();
        tag.putString("entity", "productivebees:configurable_bee");
        tag.putString("type", type);
        return tag;
    }
}
