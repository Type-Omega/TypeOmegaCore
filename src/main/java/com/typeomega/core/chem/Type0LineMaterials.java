package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import com.typeomega.core.TypeOmegaMod;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/**
 * EN: Intermediates of the lines that close Type 0 (D-520 to D-523, D-537, D-538): tungsten by APT, lithium from
 * spodumene, lunar rare earths by oxalate, and electrolytic copper refining. All with decomposition disabled so no
 * electrolyzer shortcut skips the line.
 * PT: Intermediários das linhas que fecham o Tipo 0 (D-520 a D-523, D-537, D-538): tungstênio pelo APT, lítio do
 * espodumênio, terras raras lunares por oxalato e refino eletrolítico do cobre. Todos sem decomposição, para nenhum
 * atalho de eletrolisador pular a linha.
 * ZH: 关闭 0 型的工艺线中间体（D-520 至 D-523、D-537、D-538）：APT 制钨、锂辉石提锂、草酸盐法月球稀土，以及铜的
 * 电解精炼。全部禁用分解，避免电解机捷径跳过工艺线。
 */
public final class Type0LineMaterials {

    public static Material SODIUM_TUNGSTATE;
    public static Material AMMONIUM_PARATUNGSTATE;
    public static Material TUNGSTEN_TRIOXIDE;
    public static Material LITHIUM_SULFATE;
    public static Material LITHIUM_CARBONATE;
    public static Material OXALIC_ACID;
    public static Material RARE_EARTH_LEACH;
    public static Material RARE_EARTH_SULFATE;
    public static Material RARE_EARTH_OXALATE;
    public static Material RARE_EARTH_OXIDE;
    public static Material BLISTER_COPPER;
    public static Material ANODE_SLIME;

    private Type0LineMaterials() {}

    public static void register() {
        SODIUM_TUNGSTATE = liquid("sodium_tungstate", 0xC8D2A0, "Na2WO4(H2O)");
        AMMONIUM_PARATUNGSTATE = dust("ammonium_paratungstate", 0xEDEFE6, "(NH4)10H2W12O42");
        TUNGSTEN_TRIOXIDE = dust("tungsten_trioxide", 0xC9D14A, null, GTMaterials.Tungsten, 1, GTMaterials.Oxygen,
                3);
        LITHIUM_SULFATE = liquid("lithium_sulfate", 0xE4E8EC, "Li2SO4(H2O)");
        LITHIUM_CARBONATE = dust("lithium_carbonate", 0xF6F6F6, null, GTMaterials.Lithium, 2, GTMaterials.Carbon, 1,
                GTMaterials.Oxygen, 3);
        OXALIC_ACID = dust("oxalic_acid", 0xF4F7F7, null, GTMaterials.Hydrogen, 2, GTMaterials.Carbon, 2,
                GTMaterials.Oxygen, 4);
        RARE_EARTH_LEACH = liquid("rare_earth_leach", 0x9DA86A, "?(SO4)(H2O)");
        RARE_EARTH_SULFATE = dust("rare_earth_sulfate", 0xD9D2B4, "?2(SO4)3");
        RARE_EARTH_OXALATE = dust("rare_earth_oxalate", 0xEDE6DA, "?2(C2O4)3");
        RARE_EARTH_OXIDE = dust("rare_earth_oxide", 0xCFC6A8, "?2O3");
        // EN: Blister copper is ~98% copper: an ingot to cast into anodes, not a usable metal.
        // PT: Cobre blister tem ~98% de cobre: lingote para fundir em ânodo, não metal de uso.
        // ZH: 粗铜含铜约 98%：用于铸造阳极的锭，而不是可用金属。
        BLISTER_COPPER = new Material.Builder(TypeOmegaMod.id("blister_copper")).ingot().color(0xB0623A)
                .iconSet(MaterialIconSet.ROUGH).flags(DISABLE_DECOMPOSITION).formula("Cu(Fe,S)")
                .buildAndRegister();
        ANODE_SLIME = dust("anode_slime", 0x4A4A3E, "Ag?Au?");
    }

    private static Material liquid(String name, int color, String formula) {
        return new Material.Builder(TypeOmegaMod.id(name)).liquid().color(color).flags(DISABLE_DECOMPOSITION)
                .formula(formula).buildAndRegister();
    }

    private static Material dust(String name, int color, String formula, Object... components) {
        var b = new Material.Builder(TypeOmegaMod.id(name)).dust().color(color).flags(DISABLE_DECOMPOSITION);
        if (components.length > 0) b.components(components);
        if (formula != null) b.formula(formula);
        return b.buildAndRegister();
    }
}
