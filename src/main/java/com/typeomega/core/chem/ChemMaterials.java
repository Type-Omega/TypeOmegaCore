package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import com.typeomega.core.TypeOmegaMod;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/** Materials of the HV/EV chemistry lines (D-281, D-508). */
public final class ChemMaterials {

    public static Material TRICHLOROSILANE;
    public static Material POLYSILICON;
    public static Material SODIUM_TUNGSTATE;
    public static Material AMMONIUM_PARATUNGSTATE;
    public static Material TUNGSTEN_TRIOXIDE;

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
        SODIUM_TUNGSTATE = new Material.Builder(TypeOmegaMod.id("sodium_tungstate"))
                .liquid()
                .color(0xE0E6F0)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Sodium, 2, GTMaterials.Tungsten, 1, GTMaterials.Oxygen, 4)
                .buildAndRegister();
        AMMONIUM_PARATUNGSTATE = new Material.Builder(TypeOmegaMod.id("ammonium_paratungstate"))
                .dust()
                .color(0xF2F4F8)
                .flags(DISABLE_DECOMPOSITION)
                .formula("(NH4)10W12O41", true)
                .buildAndRegister();
        TUNGSTEN_TRIOXIDE = new Material.Builder(TypeOmegaMod.id("tungsten_trioxide"))
                .dust()
                .color(0xD8C840)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Tungsten, 1, GTMaterials.Oxygen, 3)
                .buildAndRegister();
    }
}
