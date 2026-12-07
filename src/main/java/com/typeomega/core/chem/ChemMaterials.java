package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import com.typeomega.core.TypeOmegaMod;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/** Materials of the HV chemistry lines (D-281, D-508). */
public final class ChemMaterials {

    public static Material TRICHLOROSILANE;
    public static Material POLYSILICON;
    public static Material AOD_GAS;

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
        AOD_GAS = new Material.Builder(TypeOmegaMod.id("aod_gas"))
                .gas()
                .color(0xC0DCE8)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Oxygen, 2, GTMaterials.Argon, 1)
                .buildAndRegister();
    }
}
