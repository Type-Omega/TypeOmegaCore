package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import com.typeomega.core.TypeOmegaMod;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/** Materials of the HV/EV chemistry lines (D-281, D-508). */
public final class ChemMaterials {

    public static Material TRICHLOROSILANE;
    public static Material POLYSILICON;
    public static Material OXALIC_ACID;
    public static Material RARE_EARTH_LEACH;
    public static Material RARE_EARTH_SULFATE;
    public static Material RARE_EARTH_OXALATE;
    public static Material RARE_EARTH_OXIDE;

    private ChemMaterials() {}

    public static void register() {
        TRICHLOROSILANE = new Material.Builder(TypeOmegaMod.id("trichlorosilane"))
                .liquid()
                .color(0xD8E4E0)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Silicon, 1, GTMaterials.Hydrogen, 1, GTMaterials.Chlorine, 3)
                .buildAndRegister();
        POLYSILICON = new Material.Builder(TypeOmegaMod.id("polysilicon"))
                .dust()
                .color(0x5A6470)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Silicon, 1)
                .buildAndRegister();
        OXALIC_ACID = new Material.Builder(TypeOmegaMod.id("oxalic_acid"))
                .liquid()
                .color(0xE8F0E8)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Hydrogen, 2, GTMaterials.Carbon, 2, GTMaterials.Oxygen, 4)
                .buildAndRegister();
        RARE_EARTH_LEACH = new Material.Builder(TypeOmegaMod.id("rare_earth_leach"))
                .liquid()
                .color(0x9C8868)
                .flags(DISABLE_DECOMPOSITION)
                .formula("(RE)2(SO4)3(aq)", true)
                .buildAndRegister();
        RARE_EARTH_SULFATE = new Material.Builder(TypeOmegaMod.id("rare_earth_sulfate"))
                .dust()
                .color(0xC8B89A)
                .flags(DISABLE_DECOMPOSITION)
                .formula("(RE)2(SO4)3", true)
                .buildAndRegister();
        RARE_EARTH_OXALATE = new Material.Builder(TypeOmegaMod.id("rare_earth_oxalate"))
                .dust()
                .color(0xD8D0B8)
                .flags(DISABLE_DECOMPOSITION)
                .formula("(RE)2(C2O4)3", true)
                .buildAndRegister();
        RARE_EARTH_OXIDE = new Material.Builder(TypeOmegaMod.id("rare_earth_oxide"))
                .dust()
                .color(0xA89070)
                .flags(DISABLE_DECOMPOSITION)
                .formula("(RE)2O3", true)
                .buildAndRegister();
    }
}
