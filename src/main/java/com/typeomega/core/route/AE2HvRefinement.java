package com.typeomega.core.route;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.typeomega.core.chem.FluorineAndFuelMaterials;

import java.util.function.Consumer;

import static com.typeomega.core.route.AE2Gates.assembler;
import static com.typeomega.core.route.AE2Gates.item;

/**
 * HV refinement found by the AE2 audit (TO-11): blocks that still had plain crafting recipes and skipped the HV gate.
 * <p>
 * EN: quantum bridges, spatial storage (the Spatial Anchor also loads chunks), ExtendedAE's wireless connectors and
 * the extended drive, I/O port, assembler and oversize interface are refinement: the network leaving the base or
 * scaling up, which the plan puts in HV. Infinity cells (endless water and cobblestone) join them.
 * PT: pontes quânticas, armazenamento espacial (a Spatial Anchor também carrega chunks), os conectores sem fio do
 * ExtendedAE e o drive, a porta de E/S, o montador e a interface gigante estendidos são refino: a rede saindo da
 * base ou crescendo, que o plano põe no HV. As células infinitas (água e pedregulho sem fim) entram junto.
 * ZH: 量子桥、空间存储（空间锚还会加载区块）、ExtendedAE 的无线连接器以及扩展驱动器、扩展 I/O 端口、扩展分子装配室和
 * 超大接口都属于精炼：网络走出基地或扩大规模，计划把它们放在 HV。无限元件（无尽的水和圆石）也一并归入。
 */
final class AE2HvRefinement {

    private static final int HV = GTValues.VA[GTValues.HV];

    private AE2HvRefinement() {}

    static void ae2(Consumer<FinishedRecipe> provider) {
        assembler(provider, "quantum_ring", HV, item("ae2:quantum_ring", 1))
                .inputItems(item("ae2:engineering_processor", 1)).inputItems(item("ae2:logic_processor", 2))
                .inputItems(item("ae2:energy_cell", 1)).inputItems(item("ae2:white_smart_dense_cable", 1))
                .inputItems(TagPrefix.plate, GTMaterials.StainlessSteel, 4).inputItems(CustomTags.HV_CIRCUITS)
                .save(provider);
        assembler(provider, "quantum_link", HV, item("ae2:quantum_link", 1))
                .inputItems(item("ae2:fluix_pearl", 4)).inputItems(item("ae2:quartz_glass", 4))
                .inputItems(TagPrefix.plate, FluorineAndFuelMaterials.OPTICAL_SILICA, 2)
                .inputItems(GTItems.EMITTER_HV.asStack()).inputItems(CustomTags.HV_CIRCUITS).save(provider);
        assembler(provider, "spatial_pylon", HV, item("ae2:spatial_pylon", 1))
                .inputItems(item("ae2:quartz_glass", 4)).inputItems(item("ae2:fluix_glass_cable", 2))
                .inputItems(TagPrefix.plate, FluorineAndFuelMaterials.OPTICAL_SILICA, 1)
                .inputItems(item("ae2:fluix_crystal", 1)).inputItems(CustomTags.HV_CIRCUITS).save(provider);
        assembler(provider, "spatial_io_port", HV, item("ae2:spatial_io_port", 1))
                .inputItems(item("ae2:io_port", 1)).inputItems(item("ae2:engineering_processor", 1))
                .inputItems(TagPrefix.plate, GTMaterials.StainlessSteel, 2).inputItems(CustomTags.HV_CIRCUITS)
                .save(provider);
        assembler(provider, "spatial_anchor", HV, item("ae2:spatial_anchor", 1))
                .inputItems(item("ae2:spatial_pylon", 3)).inputItems(item("ae2:spatial_cell_component_128", 1))
                .inputItems(item("ae2:engineering_processor", 1)).inputItems(GTItems.FIELD_GENERATOR_HV.asStack())
                .inputItems(CustomTags.HV_CIRCUITS).save(provider);
        assembler(provider, "spatial_cell_component_2", HV, item("ae2:spatial_cell_component_2", 1))
                .inputItems(item("ae2:fluix_pearl", 4)).inputItems(item("ae2:engineering_processor", 1))
                .inputItems(TagPrefix.dust, GTMaterials.Glowstone, 4).inputItems(CustomTags.HV_CIRCUITS)
                .save(provider);
        assembler(provider, "spatial_cell_component_16", HV, item("ae2:spatial_cell_component_16", 1))
                .inputItems(item("ae2:spatial_cell_component_2", 4)).inputItems(item("ae2:engineering_processor", 1))
                .inputItems(TagPrefix.dust, GTMaterials.Glowstone, 4).inputItems(CustomTags.HV_CIRCUITS)
                .save(provider);
        assembler(provider, "spatial_cell_component_128", HV, item("ae2:spatial_cell_component_128", 1))
                .inputItems(item("ae2:spatial_cell_component_16", 4)).inputItems(item("ae2:engineering_processor", 1))
                .inputItems(TagPrefix.dust, GTMaterials.Glowstone, 4).inputItems(CustomTags.HV_CIRCUITS)
                .save(provider);
    }

    static void extendedAE(Consumer<FinishedRecipe> provider) {
        assembler(provider, "wireless_connect", HV, item("expatternprovider:wireless_connect", 2))
                .inputItems(item("ae2:wireless_receiver", 2)).inputItems(item("ae2:engineering_processor", 1))
                .inputItems(TagPrefix.plate, FluorineAndFuelMaterials.OPTICAL_SILICA, 2)
                .inputItems(GTItems.EMITTER_HV.asStack()).inputItems(CustomTags.HV_CIRCUITS).save(provider);
        assembler(provider, "wireless_hub", HV, item("expatternprovider:wireless_hub", 1))
                .inputItems(item("expatternprovider:wireless_connect", 1)).inputItems(item("ae2:quantum_link", 1))
                .inputItems(TagPrefix.plate, FluorineAndFuelMaterials.OPTICAL_SILICA, 4)
                .inputItems(item("ae2:engineering_processor", 3)).inputItems(CustomTags.HV_CIRCUITS).save(provider);
        assembler(provider, "infinity_cell", HV, item("expatternprovider:infinity_cell", 1))
                .inputItems(item("ae2:cell_component_16k", 1)).inputItems(item("ae2:quartz_glass", 2))
                .inputItems(GTItems.ELECTRIC_PUMP_HV.asStack()).inputItems(new ItemStack(Items.WATER_BUCKET, 2))
                .inputItems(CustomTags.HV_CIRCUITS).save(provider);
        assembler(provider, "ex_drive", HV, item("expatternprovider:ex_drive", 1))
                .inputItems(item("ae2:drive", 1)).inputItems(item("ae2:capacity_card", 1))
                .inputItems(TagPrefix.plate, GTMaterials.StainlessSteel, 4).inputItems(CustomTags.HV_CIRCUITS)
                .inputFluids(GTMaterials.Polyethylene.getFluid(288)).save(provider);
        assembler(provider, "ex_io_port", HV, item("expatternprovider:ex_io_port", 1))
                .inputItems(item("ae2:io_port", 1)).inputItems(item("ae2:speed_card", 4))
                .inputItems(item("ae2:engineering_processor", 2)).inputItems(CustomTags.HV_CIRCUITS)
                .inputFluids(GTMaterials.Polyethylene.getFluid(144)).save(provider);
        assembler(provider, "ex_molecular_assembler", HV, item("expatternprovider:ex_molecular_assembler", 1))
                .inputItems(item("ae2:molecular_assembler", 4)).inputItems(GTItems.ROBOT_ARM_HV.asStack())
                .inputItems(CustomTags.HV_CIRCUITS)
                .inputFluids(GTMaterials.Polyethylene.getFluid(288)).save(provider);
        assembler(provider, "oversize_interface", HV, item("expatternprovider:oversize_interface", 1))
                .inputItems(item("expatternprovider:ex_interface", 1))
                .inputItems(item("expatternprovider:ingredient_buffer", 1))
                .inputItems(GTItems.CONVEYOR_MODULE_HV.asStack()).inputItems(CustomTags.HV_CIRCUITS)
                .inputFluids(GTMaterials.Polyethylene.getFluid(288)).save(provider);
    }
}
