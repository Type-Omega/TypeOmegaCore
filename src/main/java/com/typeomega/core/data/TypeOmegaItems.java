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

    private TypeOmegaItems() {}

    public static void init() {}
}
