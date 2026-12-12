package com.typeomega.core.route;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import com.raishxn.gtna.common.data.GTNAMaterials;
import com.raishxn.gtna.common.data.GTNARecipeType;
import com.typeomega.core.TypeOmegaMod;

import java.util.List;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;

/**
 * D-542: GTNA multiblocks that break the early game get recipes of the era they belong to.
 * <p>
 * EN: The Primitive Stone Furnace (any smelt in 1 tick, no parallel cap) becomes a late-game toy (LuV). The two
 * "Dimensionally Transcendent" steam parodies (524,288 parallels) stay in Type I (IV) so they are still usable, not
 * from a 20 EU/t compressor. The Steam Manufacturer ignores recipe EU/t, so the high-EU/t GTNA recipes also take
 * circuits of the tier their EU/t names.
 * <p>
 * PT: A Primitive Stone Furnace (qualquer fundição em 1 tick, sem limite de paralelo) vira brinquedo de late game
 * (LuV). As duas paródias "Dimensionally Transcendent" (524.288 paralelos) ficam no Tipo I (IV), para continuarem
 * úteis, e não saem mais de um compressor a 20 EU/t. O Steam Manufacturer ignora o EU/t da receita, então as receitas
 * de EU/t alto do GTNA também pedem circuitos do tier que o EU/t indica.
 * <p>
 * ZH: 原始石炉（任意熔炼 1 tick，无并行上限）改为后期玩具（LuV）。两个"超维度"蒸汽恶搞机器（524,288 并行）留在
 * I 型（IV），保持可用，不再由 20 EU/t 压缩机制造。蒸汽制造机忽略配方 EU/t，因此高 EU/t 的 GTNA 配方也需要该 EU/t
 * 对应等级的电路。
 */
public final class GtnaEarlyGates {

    public static final List<String> REMOVED_IDS = List.of(
            "gtna:primitive_stone_furnace",
            "gtceu:compressor/dimensionally_transcendent_dirt_forge",
            "gtceu:compressor/dimensionally_transcendent_steam_oven",
            "gtceu:hydraulic_manufacturing/void_miner_steam_gate_aged",
            "gtceu:hydraulic_manufacturing/steam_mega_compressor",
            "gtceu:hydraulic_manufacturing/compact_hyper_pressure_reactor");

    /** Outputs of the replacement recipes, checked by the GameTest. */
    public static final List<String> REPLACED = List.of(
            "primitive_stone_furnace", "dimensionally_transcendent_dirt_forge",
            "dimensionally_transcendent_steam_oven", "void_miner_steam_gate_aged", "steam_mega_compressor",
            "compact_hyper_pressure_reactor");

    private GtnaEarlyGates() {}

    public static void removeRecipes(Consumer<ResourceLocation> consumer) {
        if (SteamManufacturerGates.active()) REMOVED_IDS.forEach(id -> consumer.accept(new ResourceLocation(id)));
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        if (!SteamManufacturerGates.active()) return;
        var assembler = GTRecipeTypes.ASSEMBLER_RECIPES;
        assembler.recipeBuilder(TypeOmegaMod.id("gtna_gate/primitive_stone_furnace"))
                .inputItems(item("minecraft:furnace"), 64)
                .inputItems(CustomTags.LuV_CIRCUITS, 4)
                .inputItems(GTItems.FIELD_GENERATOR_LuV.asStack(2))
                .inputItems(TagPrefix.plate, GTMaterials.HSSS, 16)
                .outputItems(item("gtna:primitive_stone_furnace"))
                .duration(1200).EUt(VA[LuV]).save(provider);
        assembler.recipeBuilder(TypeOmegaMod.id("gtna_gate/dimensionally_transcendent_dirt_forge"))
                .inputItems(item("gtna:leap_forward_one_blast_furnace"), 16)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(GTItems.FIELD_GENERATOR_IV.asStack(2))
                .inputItems(TagPrefix.plateDense, GTMaterials.TungstenSteel, 8)
                .outputItems(item("gtna:dimensionally_transcendent_dirt_forge"))
                .duration(1200).EUt(VA[IV]).save(provider);
        assembler.recipeBuilder(TypeOmegaMod.id("gtna_gate/dimensionally_transcendent_steam_oven"))
                .inputItems(item("gtna:large_steam_furnace"), 16)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(GTItems.FIELD_GENERATOR_IV.asStack(2))
                .inputItems(TagPrefix.plateDense, GTMaterials.TungstenSteel, 8)
                .outputItems(item("gtna:dimensionally_transcendent_steam_oven"))
                .duration(1200).EUt(VA[IV]).save(provider);

        var steam = GTNARecipeType.HYDRAULIC_MANUFACTURING;
        steam.recipeBuilder(TypeOmegaMod.id("gtna_gate/void_miner_steam_gate_aged"))
                .inputFluids(GTNAMaterials.DenseSupercriticalSteam.getFluid(10000),
                        GTMaterials.Lava.getFluid(10000), GTMaterials.Water.getFluid(10000))
                .inputItems(item("gtna:large_steam_furnace")).inputItems(item("gtna:large_steam_crusher"))
                .inputItems(item("gtna:breel_frame"), 9).inputItems(item("gtna:stronze_plate"), 9)
                .inputItems(item("gtna:hydraulic_motor"), 9).inputItems(item("gtna:hydraulic_steam_receiver"), 9)
                .inputItems(item("gtna:hydraulic_vapor_generator"), 9).inputItems(item("gtna:breel_screw"), 64)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(GTItems.FIELD_GENERATOR_IV.asStack())
                .outputItems(item("gtna:void_miner_steam_gate_aged"))
                .duration(2400).EUt(15000).save(provider);
        steam.recipeBuilder(TypeOmegaMod.id("gtna_gate/steam_mega_compressor"))
                .inputItems(item("gtna:large_steam_compressor"), 64).inputItems(item("gtna:hydraulic_pump"), 4)
                .inputItems(CustomTags.EV_CIRCUITS, 4)
                .inputItems(GTItems.ELECTRIC_PISTON_EV.asStack(4))
                .outputItems(item("gtna:steam_mega_compressor"))
                .duration(2400).EUt(1600).save(provider);
        steam.recipeBuilder(TypeOmegaMod.id("gtna_gate/compact_hyper_pressure_reactor"))
                .inputItems(item("gtna:hyper_pressure_reactor"), 64)
                .inputItems(item("gtna:hydraulic_vapor_generator"), 8)
                .inputItems(CustomTags.EV_CIRCUITS, 4)
                .inputItems(GTItems.ELECTRIC_PUMP_EV.asStack(4))
                .outputItems(item("gtna:compact_hyper_pressure_reactor"))
                .duration(2400).EUt(1600).save(provider);
    }

    private static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
    }
}
