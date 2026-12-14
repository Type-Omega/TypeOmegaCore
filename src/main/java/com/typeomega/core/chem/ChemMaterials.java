package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import com.typeomega.core.TypeOmegaMod;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/** Materials of the HV chemistry lines (D-281). */
public final class ChemMaterials {

    public static Material TRICHLOROSILANE;
    public static Material POLYSILICON;
    public static Material SPENT_COBALT_CATALYST;
    public static Material SPENT_PLATINUM_CATALYST;
    public static Material SPENT_ALUMINA_CATALYST;
    public static Material SPENT_VANADIUM_CATALYST;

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
        // EN: Spent catalysts (D-547): what a worn catalyst leaves behind; regenerated back to 90% of the catalyst.
        // PT: Catalisadores gastos (D-547): o que sobra do catalisador desgastado; regenera 90% do catalisador.
        // ZH: 废催化剂（D-547）：磨损后留下的残余；再生可回收 90% 的催化剂。
        SPENT_COBALT_CATALYST = spent("spent_cobalt_catalyst", 0x2A2F45);
        SPENT_PLATINUM_CATALYST = spent("spent_platinum_catalyst", 0x8E8A80);
        SPENT_ALUMINA_CATALYST = spent("spent_alumina_catalyst", 0x6E6A5E);
        SPENT_VANADIUM_CATALYST = spent("spent_vanadium_catalyst", 0x6B4A12);
    }

    private static Material spent(String name, int color) {
        return new Material.Builder(TypeOmegaMod.id(name))
                .dust()
                .color(color)
                .flags(DISABLE_DECOMPOSITION)
                .buildAndRegister();
    }
}
