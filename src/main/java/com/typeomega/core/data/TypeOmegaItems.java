package com.typeomega.core.data;

import net.minecraft.world.item.Item;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.typeomega.core.TypeOmegaMod;

public final class TypeOmegaItems {

    /**
     * Wears out slowly in the chlor-alkali Electrolyzer recipe (a chanced input). Placeholder texture until the author
     * draws one.
     */
    public static final ItemEntry<Item> ASBESTOS_DIAPHRAGM = TypeOmegaMod.REGISTRATE
            .item("asbestos_diaphragm", Item::new)
            .lang("Asbestos Diaphragm")
            .model((context, provider) -> provider.generated(context,
                    TypeOmegaMod.id("item/asbestos_diaphragm")))
            .register();

    /**
     * Consumed by the Hall-Heroult recipe in the Electric Blast Furnace: real anodes burn away into CO2. Placeholder
     * texture.
     */
    public static final ItemEntry<Item> CARBON_ANODE = TypeOmegaMod.REGISTRATE.item("carbon_anode", Item::new)
            .lang("Carbon Anode")
            .model((context, provider) -> provider.generated(context,
                    TypeOmegaMod.id("item/carbon_anode")))
            .register();

    /**
     * Iron ingot heated in a furnace; hammered on the crafting grid it becomes wrought iron, the 0.0 route before any
     * compressor or alloy smelter (D-455, after GTO). Placeholder texture tinted from the GTCEu ingot.
     */
    public static final ItemEntry<HotIngotItem> HOT_IRON_INGOT = TypeOmegaMod.REGISTRATE
            .item("hot_iron_ingot", HotIngotItem::new)
            .lang("Hot Iron Ingot")
            .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/hot_iron_ingot")))
            .register();

    /** Records a bedrock vein for the Entangled Miner (D-310). Placeholder texture until the author draws one. */
    public static final ItemEntry<com.typeomega.core.miner.VeinCardItem> VEIN_CARD = TypeOmegaMod.REGISTRATE
            .item("vein_card", com.typeomega.core.miner.VeinCardItem::new)
            .lang("Vein Card")
            .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/vein_card")))
            .register();

    /**
     * World Fragments (D-354, D-362): a piece of a dimension that lets the Fragment Collectors reach its veins.
     */
    public static final ItemEntry<net.minecraft.world.item.Item> WORLD_FRAGMENT_OVERWORLD = fragment("overworld",
            "Overworld");
    public static final ItemEntry<net.minecraft.world.item.Item> WORLD_FRAGMENT_NETHER = fragment("nether",
            "Nether");
    public static final ItemEntry<net.minecraft.world.item.Item> WORLD_FRAGMENT_END = fragment("end", "End");

    private static ItemEntry<net.minecraft.world.item.Item> fragment(String dim, String name) {
        return TypeOmegaMod.REGISTRATE.item("world_fragment_" + dim, net.minecraft.world.item.Item::new)
                .lang("World Fragment (" + name + ")")
                .model((context, provider) -> provider.generated(context,
                        TypeOmegaMod.id("item/world_fragment_" + dim)))
                .register();
    }

    // EN: Phase A apiculture items (stackable 64, no durability bar for AE2 compatibility).
    // PT: Itens apícolas da Fase A (empilháveis até 64, sem barra de durabilidade para compatibilidade com AE2).
    // ZH: A 阶段养蜂物品（可堆叠 64，无耐久条以兼容 AE2）。
    public static final ItemEntry<Item> ROYAL_JELLY = simpleItem("royal_jelly", "Royal Jelly");

    private record ConsumablePair(ItemEntry<Item> fresh, ItemEntry<Item> spent) {}

    private static ConsumablePair consumablePair(
                                                 String freshId, String freshLang, String spentId, String spentLang) {
        return new ConsumablePair(simpleItem(freshId, freshLang), simpleItem(spentId, spentLang));
    }

    private static final ConsumablePair WAXED_BEE_FRAME_PAIR = consumablePair(
            "waxed_bee_frame", "Waxed Bee Frame", "spent_waxed_bee_frame", "Spent Waxed Bee Frame");
    public static final ItemEntry<Item> WAXED_BEE_FRAME = WAXED_BEE_FRAME_PAIR.fresh();
    public static final ItemEntry<Item> SPENT_WAXED_BEE_FRAME = WAXED_BEE_FRAME_PAIR.spent();

    private static final ConsumablePair METABOLIC_BEE_FRAME_PAIR = consumablePair(
            "metabolic_bee_frame", "Metabolic Bee Frame",
            "spent_metabolic_bee_frame", "Spent Metabolic Bee Frame");
    public static final ItemEntry<Item> METABOLIC_BEE_FRAME = METABOLIC_BEE_FRAME_PAIR.fresh();
    public static final ItemEntry<Item> SPENT_METABOLIC_BEE_FRAME = METABOLIC_BEE_FRAME_PAIR.spent();

    // EN: Block 2 catalysis & planetary survey items.
    // PT: Itens de catálise e dados planetários do Bloco 2.
    // ZH: 第二阶段催化与行星勘测物品。
    private static final ConsumablePair PT_RE_CATALYST_PAIR = consumablePair(
            "pt_re_catalyst", "Pt-Re Reforming Catalyst", "spent_pt_re_catalyst", "Spent Pt-Re Catalyst");
    public static final ItemEntry<Item> PT_RE_CATALYST = PT_RE_CATALYST_PAIR.fresh();
    public static final ItemEntry<Item> SPENT_PT_RE_CATALYST = PT_RE_CATALYST_PAIR.spent();

    private static final ConsumablePair ASTRALIUM_CATALYST_PAIR = consumablePair(
            "astralium_catalyst", "Astralium Super-Catalyst",
            "spent_astralium_catalyst", "Spent Astralium Catalyst");
    public static final ItemEntry<Item> ASTRALIUM_CATALYST = ASTRALIUM_CATALYST_PAIR.fresh();
    public static final ItemEntry<Item> SPENT_ASTRALIUM_CATALYST = ASTRALIUM_CATALYST_PAIR.spent();

    public static final ItemEntry<Item> VENUS_SURVEY_DATA = simpleItem("venus_survey_data", "Venus Survey Data");

    // EN: Tiered Time in a Bottle (Chronos Bottles) exclusive to Type Omega.
    // PT: Time in a Bottle em tiers (Chronos Bottles) exclusivo do Type Omega.
    // ZH: Type Omega 专属分级时间之瓶（时空之瓶）。
    public static final ItemEntry<com.typeomega.core.chronos.ChronosBottleItem> STEAM_CHRONOS_VIAL = chronosBottle(
            com.typeomega.core.chronos.ChronosTier.STEAM);
    public static final ItemEntry<com.typeomega.core.chronos.ChronosBottleItem> CHRONOS_BOTTLE_MK1 = chronosBottle(
            com.typeomega.core.chronos.ChronosTier.MK1);
    public static final ItemEntry<com.typeomega.core.chronos.ChronosBottleItem> CHRONOS_BOTTLE_OMEGA = chronosBottle(
            com.typeomega.core.chronos.ChronosTier.OMEGA);

    private static ItemEntry<com.typeomega.core.chronos.ChronosBottleItem> chronosBottle(
            com.typeomega.core.chronos.ChronosTier tier) {
        return TypeOmegaMod.REGISTRATE
                .item(tier.id(), props -> new com.typeomega.core.chronos.ChronosBottleItem(tier, props))
                .lang(tier.displayName())
                .model((context, provider) -> provider.generated(context,
                        net.minecraft.resources.ResourceLocation.tryBuild("minecraft", "item/experience_bottle")))
                .register();
    }

    private static ItemEntry<Item> simpleItem(String id, String lang) {
        return TypeOmegaMod.REGISTRATE.item(id, Item::new)
                .lang(lang)
                .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/" + id)))
                .register();
    }

    private TypeOmegaItems() {}

    public static void init() {}
}
