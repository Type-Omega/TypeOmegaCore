package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.world.item.Item;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.typeomega.core.TypeOmegaMod;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/** Fase B (EV+) items and fluids of the bee system: bioactive frame, colony Data Stick, biosurfactant, nutrient. */
public final class ApiaCoreItems {

    // EN: Frames stack to 64 with no durability bar, so an ME Export Bus can keep the slot full (AE2 audit).
    // PT: Frames empilham até 64 sem barra de durabilidade, para um ME Export Bus manter o slot cheio (auditoria AE2).
    // ZH: 蜂框可堆叠至 64 且无耐久条，便于 ME 输出总线保持槽位充足（AE2 审核）。
    public static final ItemEntry<Item> BIOACTIVE_BEE_FRAME = item("bioactive_bee_frame", "Bioactive Bee Frame");
    public static final ItemEntry<Item> SPENT_BIOACTIVE_BEE_FRAME = item("spent_bioactive_bee_frame",
            "Spent Bioactive Bee Frame");
    public static final ItemEntry<ColonyDataStickItem> COLONY_DATA_STICK = TypeOmegaMod.REGISTRATE
            .item("colony_data_stick", ColonyDataStickItem::new)
            .lang("Colony Data Stick")
            .properties(p -> p.stacksTo(1))
            .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/colony_data_stick")))
            .register();

    public static Material APIARY_BIOSURFACTANT;
    public static Material ENZYMATIC_NUTRIENT;

    private ApiaCoreItems() {}

    private static ItemEntry<Item> item(String id, String lang) {
        return TypeOmegaMod.REGISTRATE.item(id, Item::new)
                .lang(lang)
                .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/" + id)))
                .register();
    }

    public static void registerMaterials() {
        APIARY_BIOSURFACTANT = new Material.Builder(TypeOmegaMod.id("apiary_biosurfactant")).liquid()
                .color(0xE8C25A).flags(DISABLE_DECOMPOSITION).buildAndRegister();
        ENZYMATIC_NUTRIENT = new Material.Builder(TypeOmegaMod.id("enzymatic_nutrient")).liquid()
                .color(0x9BD86A).flags(DISABLE_DECOMPOSITION).buildAndRegister();
    }

    public static void init() {}
}
