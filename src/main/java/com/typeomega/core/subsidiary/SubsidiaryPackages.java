package com.typeomega.core.subsidiary;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The starting supplies of chapter 0.0, per subsidiary mode (playtest 01). Normal is the former kit: steel tools and a
 * small stock. Easy swaps the tools for neutronium ones (GTCEu has no neutronium mortar, so the mortar stays steel)
 * and gives four times the stock plus iron, copper and tin.
 */
public final class SubsidiaryPackages {

    /** The charged HV prospector: 1,600,000 EU, its full charge. */
    private static final String CHARGED_HV = "{Charge:1600000L}";

    private record Entry(String item, int count, String nbt) {

        static Entry of(String item) {
            return new Entry(item, 1, null);
        }

        static Entry of(String item, int count) {
            return new Entry(item, count, null);
        }
    }

    private static final Map<String, List<Entry>> NORMAL = Map.of(
            "prospector", List.of(new Entry("gtceu:prospector.hv", 1, CHARGED_HV)),
            "hand_tools", List.of(Entry.of("gtceu:steel_hammer"), Entry.of("gtceu:steel_file"),
                    Entry.of("gtceu:steel_mortar")),
            "wrench", List.of(Entry.of("gtceu:steel_wrench")),
            "saw", List.of(Entry.of("gtceu:steel_saw")),
            "screwdriver", List.of(Entry.of("gtceu:steel_screwdriver")),
            "wire_tools", List.of(Entry.of("gtceu:steel_wire_cutter"), Entry.of("gtceu:steel_knife"),
                    Entry.of("gtceu:steel_crowbar"), Entry.of("gtceu:rubber_mallet")),
            "coke", List.of(Entry.of("gtceu:coke_block", 16)),
            "bronze", List.of(Entry.of("gtceu:bronze_ingot", 16)));

    private static final Map<String, List<Entry>> EASY = Map.of(
            "prospector", List.of(new Entry("gtceu:prospector.hv", 1, CHARGED_HV)),
            "hand_tools", List.of(Entry.of("gtceu:neutronium_hammer"), Entry.of("gtceu:neutronium_file"),
                    Entry.of("gtceu:steel_mortar")),
            "wrench", List.of(Entry.of("gtceu:neutronium_wrench")),
            "saw", List.of(Entry.of("gtceu:neutronium_saw")),
            "screwdriver", List.of(Entry.of("gtceu:neutronium_screwdriver")),
            "wire_tools", List.of(Entry.of("gtceu:neutronium_wire_cutter"), Entry.of("gtceu:neutronium_knife"),
                    Entry.of("gtceu:neutronium_crowbar"), Entry.of("gtceu:rubber_mallet")),
            "coke", List.of(Entry.of("gtceu:coke_block", 64)),
            "bronze", List.of(Entry.of("gtceu:bronze_ingot", 64), Entry.of("minecraft:iron_ingot", 32),
                    Entry.of("minecraft:copper_ingot", 32), Entry.of("gtceu:tin_ingot", 16)));

    private SubsidiaryPackages() {}

    public static Set<String> names() {
        return NORMAL.keySet();
    }

    /** The stacks of package {@code name} for {@code mode}; empty for an unknown name. */
    public static List<ItemStack> stacks(String name, SubsidiaryData.Mode mode) {
        List<ItemStack> out = new ArrayList<>();
        for (Entry entry : (mode == SubsidiaryData.Mode.EASY ? EASY : NORMAL).getOrDefault(name, List.of())) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(entry.item()));
            if (item == null) continue;
            ItemStack stack = new ItemStack(item, entry.count());
            if (entry.nbt() != null) {
                try {
                    stack.setTag(net.minecraft.nbt.TagParser.parseTag(entry.nbt()));
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                    stack.setTag(new CompoundTag());
                }
            }
            out.add(stack);
        }
        return out;
    }
}
