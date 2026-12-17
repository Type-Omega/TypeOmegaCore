package com.typeomega.core.machine.fission;

import net.minecraft.world.item.Item;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.typeomega.core.TypeOmegaMod;

/**
 * EN: Stackable nuclear fuel rods, breeder targets, and coolant cells (AE2-friendly, no durability bar).
 * PT: Varetas de combustível nuclear, alvos de irradiação e células refrigerantes empilháveis (compatível com AE2).
 * ZH: 可堆叠核燃料棒、增殖靶件与冷却单元（无耐久条，兼容 AE2）。
 */
public final class NuclearItems {

    public static final ItemEntry<Item> NAK_COOLANT_CELL = item("nak_coolant_cell", "NaK Coolant Cell");
    public static final ItemEntry<Item> HEATED_NAK_COOLANT_CELL = item("heated_nak_coolant_cell",
            "Heated NaK Coolant Cell");
    public static final ItemEntry<Item> HELIUM4_COOLANT_CELL = item("helium4_coolant_cell", "Helium-4 Coolant Cell");
    public static final ItemEntry<Item> HEATED_HELIUM4_COOLANT_CELL = item("heated_helium4_coolant_cell",
            "Heated Helium-4 Coolant Cell");

    public static final ItemEntry<Item> U235_FUEL_ROD = item("u235_fuel_rod", "Uranium-235 Fuel Rod");
    public static final ItemEntry<Item> TH232_FUEL_ROD = item("th232_fuel_rod", "Thorium-232 Fuel Rod");
    public static final ItemEntry<Item> MOX_FUEL_ROD = item("mox_fuel_rod", "MOX Fuel Rod");
    public static final ItemEntry<Item> DEPLETED_FUEL_ROD = item("depleted_fuel_rod", "Depleted Fuel Rod");

    public static final ItemEntry<Item> LITHIUM6_TARGET = item("lithium6_target", "Lithium-6 Breeder Target");
    public static final ItemEntry<Item> BISMUTH_TARGET = item("bismuth_target", "Bismuth Breeder Target");
    public static final ItemEntry<Item> PLUTONIUM_TARGET = item("plutonium_target", "Plutonium-239 Breeder Target");

    private static ItemEntry<Item> item(String id, String lang) {
        return TypeOmegaMod.REGISTRATE.item(id, Item::new)
                .lang(lang)
                .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/" + id)))
                .register();
    }

    private NuclearItems() {}

    public static void init() {}
}
