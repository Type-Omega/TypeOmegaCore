package com.typeomega.core.data.rocket;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagLoader;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * EN: Unifies duplicate Ad Astra metal items to GTCEu by removing them from forge material tags and hiding them in EMI.
 * PT: Unifica itens metálicos duplicados do Ad Astra no GTCEu, removendo-os das tags forge e escondendo-os no EMI.
 * ZH: 通过从 forge 材料标签中移除并在 EMI 中隐藏，将 Ad Astra 重复金属物品统一为 GTCEu。
 */
public final class AdAstraTagUnifier {

    static final Set<ResourceLocation> DUPLICATE_ITEMS = Set.of(
            new ResourceLocation("ad_astra", "iron_rod"),
            new ResourceLocation("ad_astra", "iron_plate"),
            new ResourceLocation("ad_astra", "steel_plate"),
            new ResourceLocation("ad_astra", "steel_rod"),
            new ResourceLocation("ad_astra", "steel_ingot"),
            new ResourceLocation("ad_astra", "steel_nugget"),
            new ResourceLocation("ad_astra", "steel_block"));

    private static final List<String> MATERIAL_PREFIXES = List.of(
            "rods", "plates", "ingots", "nuggets", "storage_blocks");

    private AdAstraTagUnifier() {}

    public static void apply(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags) {
        for (var entry : tags.entrySet()) {
            ResourceLocation tagId = entry.getKey();
            if (!"forge".equals(tagId.getNamespace())) continue;
            String path = tagId.getPath();
            boolean match = false;
            for (String prefix : MATERIAL_PREFIXES) {
                if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                    match = true;
                    break;
                }
            }
            if (!match) continue;
            entry.getValue().removeIf(ews -> {
                String raw = ews.entry().toString();
                for (ResourceLocation dup : DUPLICATE_ITEMS) {
                    if (raw.contains(dup.toString())) return true;
                }
                return false;
            });
        }
    }

    public static boolean hiddenInEmi(ResourceLocation id) {
        return id != null && DUPLICATE_ITEMS.contains(id);
    }
}
