package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import com.typeomega.core.TypeOmegaMod;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/** Materials of the HV chemistry lines (D-281, D-508). */
public final class ChemMaterials {

    public static Material TRICHLOROSILANE;
    public static Material POLYSILICON;
    public static Material LITHIUM_SULFATE;
    public static Material LITHIUM_CARBONATE;
    public static Material SODIUM_SULFATE;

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
        LITHIUM_SULFATE = new Material.Builder(TypeOmegaMod.id("lithium_sulfate"))
                .liquid()
                .color(0xDCE8EE)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Lithium, 2, GTMaterials.Sulfur, 1, GTMaterials.Oxygen, 4)
                .buildAndRegister();
        LITHIUM_CARBONATE = new Material.Builder(TypeOmegaMod.id("lithium_carbonate"))
                .dust()
                .color(0xF0F4F6)
                .flags(DISABLE_DECOMPOSITION)
                .components(GTMaterials.Lithium, 2, GTMaterials.Carbon, 1, GTMaterials.Oxygen, 3)
                .buildAndRegister();
        SODIUM_SULFATE = new Material.Builder(TypeOmegaMod.id("sodium_sulfate"))
                .dust()
                .color(0xE8ECEF)
                .components(GTMaterials.Sodium, 2, GTMaterials.Sulfur, 1, GTMaterials.Oxygen, 4)
                .buildAndRegister();
    }
}
