package com.typeomega.core.chem;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.fluids.FluidBuilder;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;

import com.typeomega.core.TypeOmegaMod;

/**
 * EN: Block 1 materials for the Fluorine/Optical Silica cycle and HV-IV Omega Fuels.
 * PT: Materiais do Bloco 1 para o ciclo do Flúor/Sílica Óptica e Combustíveis Ômega HV-IV.
 * ZH: 第一阶段材料：氟/光学二氧化硅循环与 HV-IV 欧米茄燃料。
 */
public final class FluorineAndFuelMaterials {

    public static Material FLUORITE;
    public static Material SILICON_TETRAFLUORIDE;
    public static Material OPTICAL_SILICA;
    public static Material ETHYL_NITRATE;
    public static Material OMEGA_CBD;
    public static Material OMEGA_HOG;
    public static Material HYDRAZINE;
    public static Material HYPERGOLIC_FUEL;

    private FluorineAndFuelMaterials() {}

    public static void register() {
        FLUORITE = new Material.Builder(TypeOmegaMod.id("fluorite"))
                .ore().gem().dust()
                .color(0x7A5CC8).iconSet(MaterialIconSet.GEM_VERTICAL)
                .formula("CaF2")
                .buildAndRegister();

        SILICON_TETRAFLUORIDE = new Material.Builder(TypeOmegaMod.id("silicon_tetrafluoride"))
                .fluid(FluidStorageKeys.GAS, new FluidBuilder())
                .color(0xD8F2F0)
                .formula("SiF4")
                .buildAndRegister();

        OPTICAL_SILICA = new Material.Builder(TypeOmegaMod.id("optical_silica"))
                .dust().flags(MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_LENS)
                .color(0xCCF6FF).iconSet(MaterialIconSet.GLASS)
                .formula("SiO2*")
                .buildAndRegister();

        ETHYL_NITRATE = new Material.Builder(TypeOmegaMod.id("ethyl_nitrate"))
                .fluid()
                .color(0xE8B84B)
                .formula("C2H5NO3")
                .buildAndRegister();

        OMEGA_CBD = new Material.Builder(TypeOmegaMod.id("omega_cbd"))
                .langValue("Omega Cetane-Boosted Diesel")
                .fluid()
                .color(0xD9962B)
                .formula("CBD-Ω")
                .buildAndRegister();

        OMEGA_HOG = new Material.Builder(TypeOmegaMod.id("omega_hog"))
                .langValue("Omega High-Octane Gasoline")
                .fluid()
                .color(0xE56A2C)
                .formula("HOG-Ω")
                .buildAndRegister();

        HYDRAZINE = new Material.Builder(TypeOmegaMod.id("hydrazine"))
                .fluid()
                .color(0xC6D8E8)
                .formula("N2H4")
                .buildAndRegister();

        HYPERGOLIC_FUEL = new Material.Builder(TypeOmegaMod.id("hypergolic_fuel"))
                .fluid()
                .color(0xFF4F2B)
                .formula("N2H4·N2O4")
                .buildAndRegister();
    }
}
