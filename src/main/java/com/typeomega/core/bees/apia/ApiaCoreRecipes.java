package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.fml.ModList;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaBeeMachines;
import com.typeomega.core.data.TypeOmegaBeeRecipes;
import com.typeomega.core.data.TypeOmegaBeeSpecies;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.function.Consumer;

/** Fase B recipes: biosurfactant, enzymatic nutrient, bioactive frame, Mk III, assisted leaching, Apia-Core. */
public final class ApiaCoreRecipes {

    private static final int HV = GTValues.HV, EV = GTValues.EV;

    // EN: Assisted leaching (optional route): 100 mB of biosurfactant cuts the acid by 38 % and the time by 25 %.
    // PT: Lixiviação assistida (rota opcional): 100 mB de biossurfactante cortam 38 % do ácido e 25 % do tempo.
    // ZH: 辅助浸出（可选路线）：100 mB 生物表面活性剂可减少 38% 的酸用量和 25% 的时间。
    public static final double ASSISTED_ACID = 0.62, ASSISTED_TIME = 0.75;

    private ApiaCoreRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        var biosurfactant = ApiaCoreItems.APIARY_BIOSURFACTANT;
        var frame = ApiaCoreItems.BIOACTIVE_BEE_FRAME.asStack();
        ItemStack wax = ApiaCoreMachine.item("productivebees:wax", 1);
        ItemStack jelly = ApiaCoreMachine.item("typeomega:royal_jelly", 1);

        // EN: Biosurfactant needs Fase A's royal jelly; until it is registered the recipe is skipped.
        // PT: O biossurfactante pede a geleia real da Fase A; enquanto ela não existir a receita é pulada.
        // ZH: 生物表面活性剂需要 A 阶段的蜂王浆；在其注册之前跳过该配方。
        if (jelly != null && wax != null) {
            GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/apia/apiary_biosurfactant"))
                    .inputItems(jelly).inputItems(wax.copyWithCount(2))
                    .inputFluids(GTMaterials.Bacteria.getFluid(100))
                    .outputFluids(biosurfactant.getFluid(1000))
                    .duration(200).EUt(GTValues.VA[HV]).save(provider);
        }
        GTRecipeTypes.MIXER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/apia/enzymatic_nutrient"))
                .inputItems(new ItemStack(Items.SUGAR, 2))
                .inputFluids(biosurfactant.getFluid(250)).inputFluids(GTMaterials.DistilledWater.getFluid(750))
                .outputFluids(ApiaCoreItems.ENZYMATIC_NUTRIENT.getFluid(1000))
                .duration(100).EUt(GTValues.VA[EV]).save(provider);
        if (wax != null) {
            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/apia/bioactive_bee_frame"))
                    .inputItems(TagPrefix.frameGt, GTMaterials.Titanium).inputItems(wax.copyWithCount(4))
                    .inputFluids(biosurfactant.getFluid(250))
                    .outputItems(frame.copyWithCount(8))
                    .duration(200).EUt(GTValues.VA[EV]).save(provider);
        }
        // EN: Spent frame back at 90 % (D-547), so the closed loop loses a little every turn.
        // PT: Frame gasto volta a 90 % (D-547), então o ciclo fechado perde um pouco a cada volta.
        // ZH: 废框以 90% 概率再生（D-547），闭环每轮都会损失少量。
        GTRecipeTypes.CHEMICAL_BATH_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/apia/regenerate_bioactive_bee_frame"))
                .inputItems(ApiaCoreItems.SPENT_BIOACTIVE_BEE_FRAME.asStack())
                .inputFluids(biosurfactant.getFluid(50))
                .chancedOutput(frame.copy(), 9000, 0)
                .duration(100).EUt(GTValues.VA[EV]).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/apia/colony_data_stick"))
                .inputItems(GTItems.TOOL_DATA_STICK.asStack()).inputItems(CustomTags.EV_CIRCUITS, 2)
                .inputItems(new ItemStack(Items.HONEYCOMB, 4))
                .outputItems(ApiaCoreItems.COLONY_DATA_STICK.asStack())
                .duration(200).EUt(GTValues.VA[EV]).save(provider);
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/apia/apia_core"))
                .inputItems(TypeOmegaBeeMachines.INDUSTRIAL_APIARY[EV].asStack(4))
                .inputItems(GTMachines.HULL[EV].asStack()).inputItems(CustomTags.EV_CIRCUITS, 4)
                .inputItems(GTItems.FIELD_GENERATOR_EV.asStack(2)).inputItems(GTItems.ROBOT_ARM_EV.asStack(2))
                .outputItems(ApiaCoreStructure.APIA_CORE.asStack())
                .duration(1200).EUt(GTValues.VA[EV]).save(provider);

        if (!ModList.get().isLoaded("productivebees")) return;
        ItemStack combStack = ApiaCoreMachine.item("productivebees:configurable_honeycomb", 1);
        for (var s : TypeOmegaBeeSpecies.all()) {
            if (s.cross() == null) continue;
            mk3(provider, s.id());
            if (combStack != null && s.ore() != null && s.ore().hasProperty(PropertyKey.ORE))
                assistedLeach(provider, s, combStack);
        }
    }

    // EN: Lineage Mk III: a Mk II bee (grade 2) with biosurfactant and Bacteria becomes grade 3 (+75 % combs).
    // PT: Linhagem Mk III: abelha Mk II (grade 2) com biossurfactante e Bacteria vira grade 3 (+75 % de favos).
    // ZH: 血统 Mk III：Mk II 蜜蜂（grade 2）加生物表面活性剂与细菌，升级为 grade 3（蜂巢 +75%）。
    private static void mk3(Consumer<FinishedRecipe> provider, String id) {
        var in = ApiaCoreMachine.cage(id, 2, 1);
        if (in.isEmpty()) return;
        var match = TypeOmegaBeeRecipes.caged("productivebees:" + id);
        match.putInt("grade", 2);
        var out = ApiaCoreMachine.cage(id, 3, 1);
        out.getOrCreateTag().putString("name", TypeOmegaBeeRecipes.displayName(id));
        TypeOmegaRecipeTypes.MUTATION_CHAMBER.recipeBuilder(TypeOmegaMod.id("bees/apia/mk3_" + id))
                .inputItems(PartialNBTIngredient.of(in.getItem(), match))
                .inputFluids(ApiaCoreItems.APIARY_BIOSURFACTANT.getFluid(500))
                .inputFluids(GTMaterials.Bacteria.getFluid(250))
                .outputItems(out)
                .duration(1200).EUt(GTValues.VA[EV]).save(provider);
    }

    // shortcut: repeats the acid table of TypeOmegaBeeRecipes.leach (Fase A file, private); move it to a shared
    // table after the Fase A merge.
    private static void assistedLeach(Consumer<FinishedRecipe> provider, TypeOmegaBeeSpecies.Species s,
                                      ItemStack combStack) {
        var tag = new CompoundTag();
        var entity = new CompoundTag();
        entity.putString("type", "productivebees:" + s.id());
        tag.put("EntityTag", entity);
        // EN: In the Mixer, not the Chemical Reactor: GT's lookup sorts inputs by frequency, so the base comb + acid
        // recipe would be a prefix of this one and block it.
        // PT: No Mixer, não no Chemical Reactor: a busca do GT ordena as entradas por frequência, então a receita base
        // favo + ácido seria prefixo desta e a bloquearia.
        // ZH: 放在搅拌机而非化学反应釜：GT 的配方查找按输入频率排序，基础的蜂巢 + 酸配方会成为本配方的前缀并将其阻挡。
        var b = GTRecipeTypes.MIXER_RECIPES.recipeBuilder(TypeOmegaMod.id("bees/apia/comb_ore_assisted_" + s.id()))
                .inputItems(PartialNBTIngredient.of(combStack.getItem(), tag), 4)
                .inputFluids(ApiaCoreItems.APIARY_BIOSURFACTANT.getFluid(100))
                .outputItems(TagPrefix.crushedPurified, s.ore(), 4);
        int duration = switch (s.tier()) {
            case GTValues.LV -> {
                b.inputFluids(GTMaterials.HydrochloricAcid.getFluid(acid(384)))
                        .outputFluids(GTMaterials.DilutedHydrochloricAcid.getFluid(acid(384)));
                yield 96;
            }
            case GTValues.MV -> {
                b.inputFluids(GTMaterials.SulfuricAcid.getFluid(acid(768)))
                        .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(acid(768)));
                yield 128;
            }
            case GTValues.HV -> {
                b.inputFluids(GTMaterials.HydrofluoricAcid.getFluid(acid(1152)));
                yield 160;
            }
            default -> {
                b.inputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(acid(1000)));
                yield 192;
            }
        };
        b.duration((int) Math.round(duration * ASSISTED_TIME)).EUt(GTValues.VA[s.tier()]).save(provider);
    }

    private static int acid(int base) {
        return (int) Math.round(base * ASSISTED_ACID);
    }
}
