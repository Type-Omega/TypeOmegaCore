package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.BlastProperty;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaMaterialIconSets;

/**
 * EN: Block 2 materials: solvents (POCl3, TBP, DMAc), planetary exo-metallurgy (Moon Zr/Hf, Mars Re, Venus Ge/Sc),
 * PGE molten salt intermediates, and IV-LuV fictional bridge (Astralium, Aetherium Quiral).
 * PT: Materiais do Bloco 2: solventes (POCl3, TBP, DMAc), exo-metalurgia planetária (Lua Zr/Hf, Marte Re, Vênus
 * Ge/Sc), intermediários de PGE em sal fundido e ponte ficcional IV-LuV (Astralium, Aetherium Quiral).
 * ZH: 第二阶段材料：溶剂（POCl3、TBP、DMAc）、行星外冶金（月球 Zr/Hf、火星 Re、金星 Ge/Sc）、
 * 熔盐 PGE 中间体及 IV-LuV 虚构桥梁（星辰金、手性以太）。
 */
public final class ExoMetallurgyMaterials {

    public static Material PHOSPHORUS_OXYCHLORIDE;
    public static Material TBP_SOLVENT;
    public static Material DMAC_SOLVENT;

    public static Material LUNAR_ZIRCON;
    public static Material ZIRCONIUM_DIOXIDE;
    public static Material HAFNIUM_DIOXIDE;
    public static Material ZIRCALOY;
    public static Material HAFNIUM_CARBIDE;

    public static Material MARTIAN_MOLYBDENITE;
    public static Material AMMONIUM_PERRHENATE;
    public static Material RHENIUM_TUNGSTENSTEEL;

    public static Material GERMANITE;
    public static Material SCANDITE;
    public static Material GERMANIUM_DIOXIDE;
    public static Material SCANDIUM_OXIDE;
    public static Material SILICON_GERMANIUM;
    public static Material ALUMINIUM_SCANDIUM;

    public static Material PGE_CHLORIDE_MELT;
    public static Material PGE_REFRACTORY_RESIDUE;
    public static Material PGE_TETROXIDE_VAPOR;

    public static Material ASTRALIUM;
    public static Material AETHERIUM_QUIRAL;

    private ExoMetallurgyMaterials() {}

    public static void register() {
        PHOSPHORUS_OXYCHLORIDE = new Material.Builder(TypeOmegaMod.id("phosphorus_oxychloride"))
                .fluid().color(0xE6E2B8).formula("POCl3").buildAndRegister();
        TBP_SOLVENT = new Material.Builder(TypeOmegaMod.id("tbp_solvent"))
                .langValue("Tributyl Phosphate Solvent")
                .fluid().color(0xD4C27A).formula("(C4H9O)3PO").buildAndRegister();
        DMAC_SOLVENT = new Material.Builder(TypeOmegaMod.id("dmac_solvent"))
                .langValue("Dimethylacetamide Solvent")
                .fluid().color(0x9CC8E0).formula("CH3CON(CH3)2").buildAndRegister();

        LUNAR_ZIRCON = new Material.Builder(TypeOmegaMod.id("lunar_zircon"))
                .ore().dust().color(0xB89B72).iconSet(MaterialIconSet.ROUGH).formula("ZrHfSiO4").buildAndRegister();
        ZIRCONIUM_DIOXIDE = new Material.Builder(TypeOmegaMod.id("zirconium_dioxide"))
                .dust().color(0xE5E8EC).iconSet(MaterialIconSet.DULL).formula("ZrO2").buildAndRegister();
        HAFNIUM_DIOXIDE = new Material.Builder(TypeOmegaMod.id("hafnium_dioxide"))
                .dust().color(0x9AA6B8).iconSet(MaterialIconSet.DULL).formula("HfO2").buildAndRegister();
        ZIRCALOY = new Material.Builder(TypeOmegaMod.id("zircaloy"))
                .ingot().dust().fluid().color(0x8FA8B8).iconSet(MaterialIconSet.METALLIC)
                .blastTemp(2100, BlastProperty.GasTier.LOW, GTValues.VA[GTValues.HV], 600)
                .flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_FRAME, MaterialFlags.GENERATE_FOIL)
                .formula("Zr4SnFe").buildAndRegister();
        HAFNIUM_CARBIDE = new Material.Builder(TypeOmegaMod.id("hafnium_carbide"))
                .ingot().dust().color(0x525A68).iconSet(MaterialIconSet.METALLIC)
                .blastTemp(3400, BlastProperty.GasTier.MID, GTValues.VA[GTValues.EV], 800)
                .flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_ROD, MaterialFlags.GENERATE_RING)
                .formula("HfC").buildAndRegister();

        MARTIAN_MOLYBDENITE = new Material.Builder(TypeOmegaMod.id("martian_molybdenite"))
                .ore().dust().color(0x6E5B68).iconSet(MaterialIconSet.METALLIC).formula("MoReS2").buildAndRegister();
        AMMONIUM_PERRHENATE = new Material.Builder(TypeOmegaMod.id("ammonium_perrhenate"))
                .dust().color(0xDCE4ED).iconSet(MaterialIconSet.FINE).formula("NH4ReO4").buildAndRegister();
        RHENIUM_TUNGSTENSTEEL = new Material.Builder(TypeOmegaMod.id("rhenium_tungstensteel"))
                .ingot().dust().fluid().color(0x4B5578).iconSet(MaterialIconSet.METALLIC)
                .blastTemp(3800, BlastProperty.GasTier.MID, GTValues.VA[GTValues.EV], 900)
                .flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_FINE_WIRE, MaterialFlags.GENERATE_FRAME)
                .formula("W4Fe4Re").buildAndRegister();

        GERMANITE = new Material.Builder(TypeOmegaMod.id("germanite"))
                .ore().dust().color(0x7A6870).iconSet(MaterialIconSet.METALLIC).formula("Cu13Fe2Ge2S16")
                .buildAndRegister();
        SCANDITE = new Material.Builder(TypeOmegaMod.id("scandite"))
                .ore().dust().color(0x88A69E).iconSet(MaterialIconSet.ROUGH).formula("Sc2Si2O7").buildAndRegister();
        GERMANIUM_DIOXIDE = new Material.Builder(TypeOmegaMod.id("germanium_dioxide"))
                .dust().color(0xC8CDD6).iconSet(MaterialIconSet.FINE).formula("GeO2").buildAndRegister();
        SCANDIUM_OXIDE = new Material.Builder(TypeOmegaMod.id("scandium_oxide"))
                .dust().color(0xE8F0EC).iconSet(MaterialIconSet.FINE).formula("Sc2O3").buildAndRegister();
        SILICON_GERMANIUM = new Material.Builder(TypeOmegaMod.id("silicon_germanium"))
                .ingot().dust().fluid().color(0x68829E).iconSet(MaterialIconSet.SHINY)
                .blastTemp(2700, BlastProperty.GasTier.MID, GTValues.VA[GTValues.EV], 600)
                .flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_FOIL, MaterialFlags.GENERATE_FINE_WIRE)
                .formula("SiGe").buildAndRegister();
        ALUMINIUM_SCANDIUM = new Material.Builder(TypeOmegaMod.id("aluminium_scandium"))
                .ingot().dust().fluid().color(0xA6D4E8).iconSet(MaterialIconSet.METALLIC)
                .blastTemp(2400, BlastProperty.GasTier.MID, GTValues.VA[GTValues.EV], 500)
                .flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_FINE_WIRE, MaterialFlags.GENERATE_FRAME)
                .formula("Al3Sc").buildAndRegister();

        PGE_CHLORIDE_MELT = new Material.Builder(TypeOmegaMod.id("pge_chloride_melt"))
                .langValue("Platinum Group Chloride Melt")
                .fluid().color(0xC47F38).formula("PtPdClx").buildAndRegister();
        PGE_REFRACTORY_RESIDUE = new Material.Builder(TypeOmegaMod.id("pge_refractory_residue"))
                .langValue("Platinum Group Refractory Residue")
                .dust().color(0x5C534E).iconSet(MaterialIconSet.DULL).formula("RhRuOsIr").buildAndRegister();
        PGE_TETROXIDE_VAPOR = new Material.Builder(TypeOmegaMod.id("pge_tetroxide_vapor"))
                .langValue("Platinum Group Tetroxide Vapor")
                .fluid().color(0x9E7BB5).formula("OsRuO4").buildAndRegister();

        ASTRALIUM = new Material.Builder(TypeOmegaMod.id("astralium"))
                .ingot().dust().fluid().color(0x7CE8FF).iconSet(TypeOmegaMaterialIconSets.ASTRALIUM)
                .blastTemp(4500, BlastProperty.GasTier.HIGH, GTValues.VA[GTValues.IV], 1000)
                .flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_FRAME)
                .formula("As*").buildAndRegister();
        AETHERIUM_QUIRAL = new Material.Builder(TypeOmegaMod.id("aetherium_quiral"))
                .ingot().dust().fluid().color(0xC278FF).iconSet(TypeOmegaMaterialIconSets.AETHERIUM_QUIRAL)
                .blastTemp(5400, BlastProperty.GasTier.HIGH, GTValues.VA[GTValues.LuV], 1200)
                .flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_FRAME)
                .formula("Ae*").buildAndRegister();
    }
}
