package com.typeomega.core.route;

import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaAlloys;

import java.util.List;
import java.util.function.Consumer;

/**
 * EN: Type 0 component changes (D-537): Pulsating Alloy rods replace the brass and electrum rods of the LV and MV
 * emitters and sensors, and the MV Field Generator takes ender pearls instead of the Eye of Ender, which D-352 moved
 * to the HV Assembler.
 * PT: Mudanças de componentes do Tipo 0 (D-537): hastes de Pulsating Alloy substituem as de latão e electrum nos
 * emissores e sensores LV e MV, e o Field Generator MV usa pérolas do Ender no lugar do Olho do Ender, que a D-352
 * levou para o Assembler HV.
 * ZH: 0 型组件调整（D-537）：脉冲合金杆取代 LV 和 MV 发射器与传感器中的黄铜杆和琥珀金杆；MV 力场发生器改用末影珍珠，
 * 不再使用 D-352 移到 HV 组装机的末影之眼。
 */
public final class Type0ComponentGates {

    static final List<String> REMOVED = List.of(
            "gtceu:shaped/emitter_lv", "gtceu:assembler/emitter_lv",
            "gtceu:shaped/emitter_mv", "gtceu:assembler/emitter_mv",
            "gtceu:shaped/sensor_lv", "gtceu:assembler/sensor_lv",
            "gtceu:shaped/sensor_mv", "gtceu:assembler/sensor_mv",
            "gtceu:shaped/field_generator_mv", "gtceu:assembler/field_generator_mv");

    private Type0ComponentGates() {}

    public static void removeRecipes(Consumer<ResourceLocation> consumer) {
        REMOVED.forEach(id -> consumer.accept(new ResourceLocation(id)));
    }

    public static List<ResourceLocation> ids() {
        return REMOVED.stream().map(ResourceLocation::new).toList();
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        var pulsating = TypeOmegaAlloys.PULSATING_ALLOY;
        // LV
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("emitter_lv"),
                GTItems.EMITTER_LV.asStack(), "WRC", "RGR", "CRW",
                'W', new MaterialEntry(TagPrefix.cableGtSingle, GTMaterials.Tin),
                'R', new MaterialEntry(TagPrefix.rod, pulsating),
                'C', CustomTags.LV_CIRCUITS,
                'G', new MaterialEntry(TagPrefix.gem, GTMaterials.Quartzite));
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("emitter_lv"))
                .inputItems(TagPrefix.rod, pulsating, 4)
                .inputItems(TagPrefix.cableGtSingle, GTMaterials.Tin, 2)
                .inputItems(CustomTags.LV_CIRCUITS, 2)
                .inputItems(TagPrefix.gem, GTMaterials.Quartzite)
                .circuitMeta(1)
                .outputItems(GTItems.EMITTER_LV.asStack())
                .duration(100).EUt(30).save(provider);
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("sensor_lv"),
                GTItems.SENSOR_LV.asStack(), "P G", "PR ", "CPP",
                'P', new MaterialEntry(TagPrefix.plate, GTMaterials.Steel),
                'G', new MaterialEntry(TagPrefix.gem, GTMaterials.Quartzite),
                'R', new MaterialEntry(TagPrefix.rod, pulsating),
                'C', CustomTags.LV_CIRCUITS);
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("sensor_lv"))
                .inputItems(TagPrefix.rod, pulsating)
                .inputItems(TagPrefix.plate, GTMaterials.Steel, 4)
                .inputItems(CustomTags.LV_CIRCUITS)
                .inputItems(TagPrefix.gem, GTMaterials.Quartzite)
                .outputItems(GTItems.SENSOR_LV.asStack())
                .duration(100).EUt(30).save(provider);
        // MV
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("emitter_mv"),
                GTItems.EMITTER_MV.asStack(), "WRC", "RGR", "CRW",
                'W', new MaterialEntry(TagPrefix.cableGtSingle, GTMaterials.Copper),
                'R', new MaterialEntry(TagPrefix.rod, pulsating),
                'C', CustomTags.MV_CIRCUITS,
                'G', new MaterialEntry(TagPrefix.gemFlawless, GTMaterials.Emerald));
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("emitter_mv"))
                .inputItems(TagPrefix.rod, pulsating, 4)
                .inputItems(TagPrefix.cableGtSingle, GTMaterials.Copper, 2)
                .inputItems(CustomTags.MV_CIRCUITS, 2)
                .inputItems(TagPrefix.gemFlawless, GTMaterials.Emerald)
                .circuitMeta(1)
                .outputItems(GTItems.EMITTER_MV.asStack())
                .duration(100).EUt(30).save(provider);
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("sensor_mv"),
                GTItems.SENSOR_MV.asStack(), "P G", "PR ", "CPP",
                'P', new MaterialEntry(TagPrefix.plate, GTMaterials.Aluminium),
                'G', new MaterialEntry(TagPrefix.gemFlawless, GTMaterials.Emerald),
                'R', new MaterialEntry(TagPrefix.rod, pulsating),
                'C', CustomTags.MV_CIRCUITS);
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("sensor_mv"))
                .inputItems(TagPrefix.rod, pulsating)
                .inputItems(TagPrefix.plate, GTMaterials.Aluminium, 4)
                .inputItems(CustomTags.MV_CIRCUITS)
                .inputItems(TagPrefix.gemFlawless, GTMaterials.Emerald)
                .outputItems(GTItems.SENSOR_MV.asStack())
                .duration(100).EUt(30).save(provider);
        // EN: Two pearls stand in for the eye: the MV field generator stays in MV (D-537, open since D-352).
        // PT: Duas pérolas fazem o papel do olho: o field generator MV fica no MV (D-537, aberto desde a D-352).
        // ZH: 用两颗末影珍珠代替末影之眼：MV 力场发生器留在 MV（D-537，自 D-352 起悬而未决）。
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("field_generator_mv"),
                GTItems.FIELD_GENERATOR_MV.asStack(), "WPW", "CEC", "WPW",
                'W', new MaterialEntry(TagPrefix.wireGtQuadruple, GTMaterials.MagnesiumDiboride),
                'P', new MaterialEntry(TagPrefix.plate, GTMaterials.Aluminium),
                'C', CustomTags.MV_CIRCUITS,
                'E', Items.ENDER_PEARL);
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("field_generator_mv"))
                .inputItems(Items.ENDER_PEARL, 2)
                .inputItems(TagPrefix.plate, GTMaterials.Aluminium, 2)
                .inputItems(CustomTags.MV_CIRCUITS, 2)
                .inputItems(TagPrefix.wireGtQuadruple, GTMaterials.MagnesiumDiboride, 4)
                .outputItems(GTItems.FIELD_GENERATOR_MV.asStack())
                .duration(100).EUt(30).save(provider);
    }
}
