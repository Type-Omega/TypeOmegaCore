package com.typeomega.core.route;

import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.typeomega.core.TypeOmegaMod;

/**
 * EN: Block 3 items: 5 aerospace-grade Exo-SMD components and the 8-item Photonic circuit family (EV-ZPM).
 * PT: Itens do Bloco 3: 5 componentes Exo-SMD aeroespaciais e a família de 8 itens dos circuitos Fotônicos (EV-ZPM).
 * ZH: 第三阶段物品：5 种航天级 Exo-SMD 元件及 8 种光子电路家族物品（EV-ZPM）。
 */
public final class PhotonicCircuitItems {

    public static final ItemEntry<Item> EXO_SMD_CAPACITOR = item("exo_smd_capacitor", "Exo-SMD Capacitor");
    public static final ItemEntry<Item> EXO_SMD_RESISTOR = item("exo_smd_resistor", "Exo-SMD Resistor");
    public static final ItemEntry<Item> EXO_SMD_TRANSISTOR = item("exo_smd_transistor", "Exo-SMD Transistor");
    public static final ItemEntry<Item> EXO_SMD_DIODE = item("exo_smd_diode", "Exo-SMD Diode");
    public static final ItemEntry<Item> EXO_SMD_INDUCTOR = item("exo_smd_inductor", "Exo-SMD Inductor");

    public static final ItemEntry<Item> PHOTONIC_CIRCUIT_BOARD = item("photonic_circuit_board",
            "Photonic Circuit Board");
    public static final ItemEntry<Item> PHOTONIC_PRINTED_CIRCUIT_BOARD = item("photonic_printed_circuit_board",
            "Photonic Printed Circuit Board");
    public static final ItemEntry<Item> SIGE_OPTICAL_WAFER = item("sige_optical_wafer", "SiGe Optical Wafer");
    public static final ItemEntry<Item> OPTICAL_WAVEGUIDE_CPU = item("optical_waveguide_cpu",
            "Optical Waveguide CPU");

    public static final ItemEntry<Item> PHOTONIC_PROCESSOR = circuit("photonic_processor", "Photonic Processor",
            CustomTags.EV_CIRCUITS);
    public static final ItemEntry<Item> PHOTONIC_ASSEMBLY = circuit("photonic_assembly", "Photonic Assembly",
            CustomTags.IV_CIRCUITS);
    public static final ItemEntry<Item> PHOTONIC_SUPERCOMPUTER = circuit("photonic_supercomputer",
            "Photonic Supercomputer", CustomTags.LuV_CIRCUITS);
    public static final ItemEntry<Item> PHOTONIC_MAINFRAME = circuit("photonic_mainframe", "Photonic Mainframe",
            CustomTags.ZPM_CIRCUITS);

    private static ItemEntry<Item> item(String id, String lang) {
        return TypeOmegaMod.REGISTRATE.item(id, Item::new)
                .lang(lang)
                .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/" + id)))
                .register();
    }

    private static ItemEntry<Item> circuit(String id, String lang, TagKey<Item> tag) {
        return TypeOmegaMod.REGISTRATE.item(id, Item::new)
                .lang(lang)
                .tag(tag)
                .model((context, provider) -> provider.generated(context, TypeOmegaMod.id("item/" + id)))
                .register();
    }

    private PhotonicCircuitItems() {}

    public static void init() {}
}
