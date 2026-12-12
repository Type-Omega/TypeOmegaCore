package com.typeomega.core.route;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import com.raishxn.gtna.common.data.GTNARecipeType;
import com.typeomega.core.TypeOmegaMod;

import java.util.List;
import java.util.function.Consumer;

/**
 * D-461: the GTNA Steam Manufacturer is the bridge from steam to LV. The first electric parts leave the crafting
 * table and are made in it: vacuum tube, resistor, LV electronic circuit, LV electric motor and LV machine hull.
 * <p>
 * EN: Same inputs as the crafting-table recipes they replace, so nothing new must be found; the vacuum tube and the
 * resistor come out two at a time, the reason to build the machine early. The LV Assembler and Circuit Assembler
 * recipes stay, so the electric route takes over later.
 * <p>
 * PT: Os mesmos ingredientes das receitas de bancada que substituem, para não exigir nada novo; a válvula e o
 * resistor saem de dois em dois, o motivo para montar a máquina cedo. As receitas do Assembler e do Circuit
 * Assembler LV continuam, para a rota elétrica assumir depois.
 * <p>
 * ZH: 输入与被替换的工作台配方相同，不需要寻找新材料；真空管和电阻一次产出两个，这是尽早建造该机器的理由。
 * LV 组装机和电路组装机的配方保留，之后由电力路线接手。
 */
public final class SteamManufacturerGates {

    /** The crafting-table recipes that move into the Steam Manufacturer. */
    public static final List<String> REMOVED_IDS = List.of(
            "gtceu:shaped/vacuum_tube",
            "gtceu:shaped/resistor_wire", "gtceu:shaped/resistor_wire_fine",
            "gtceu:shaped/resistor_wire_carbon", "gtceu:shaped/resistor_wire_fine_carbon",
            "gtceu:shaped/resistor_wire_charcoal", "gtceu:shaped/resistor_wire_fine_charcoal",
            "gtceu:shaped/electronic_circuit_lv",
            "gtceu:shaped/electric_motor_lv_steel", "gtceu:shaped/electric_motor_lv_iron",
            "gtceu:shaped/lv_machine_hull");

    /** Steam-age power: the Manufacturer runs on steam at this EU/t equivalent. */
    private static final int EUT = 16;

    private SteamManufacturerGates() {}

    public static boolean active() {
        return ModList.get().isLoaded("gtna");
    }

    public static void removeRecipes(Consumer<ResourceLocation> consumer) {
        if (active()) REMOVED_IDS.forEach(id -> consumer.accept(new ResourceLocation(id)));
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        if (!active()) return;
        var type = GTNARecipeType.HYDRAULIC_MANUFACTURING;
        type.recipeBuilder(TypeOmegaMod.id("steam_manufacturer/vacuum_tube"))
                .inputItems(GTItems.GLASS_TUBE.asStack())
                .inputItems(TagPrefix.bolt, GTMaterials.Steel, 2)
                .inputItems(TagPrefix.wireGtSingle, GTMaterials.Copper, 3)
                .outputItems(GTItems.VACUUM_TUBE.asStack(2))
                .duration(160).EUt(EUT).save(provider);
        type.recipeBuilder(TypeOmegaMod.id("steam_manufacturer/resistor"))
                .inputItems(GTItems.STICKY_RESIN.asStack(2))
                .inputItems(Items.PAPER, 2)
                .inputItems(TagPrefix.wireGtSingle, GTMaterials.Copper, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Coal)
                .outputItems(GTItems.RESISTOR.asStack(2))
                .duration(160).EUt(EUT).save(provider);
        type.recipeBuilder(TypeOmegaMod.id("steam_manufacturer/electronic_circuit_lv"))
                .inputItems(item("gtceu:resin_printed_circuit_board"))
                .inputItems(GTItems.RESISTOR.asStack(2))
                .inputItems(GTItems.VACUUM_TUBE.asStack(2))
                .inputItems(TagPrefix.plate, GTMaterials.Steel)
                .inputItems(TagPrefix.cableGtSingle, GTMaterials.RedAlloy, 3)
                .outputItems(GTItems.ELECTRONIC_CIRCUIT_LV.asStack())
                .duration(200).EUt(EUT).save(provider);
        type.recipeBuilder(TypeOmegaMod.id("steam_manufacturer/electric_motor_lv"))
                .inputItems(TagPrefix.cableGtSingle, GTMaterials.Tin, 2)
                .inputItems(TagPrefix.wireGtSingle, GTMaterials.Copper, 4)
                .inputItems(TagPrefix.rod, GTMaterials.Steel, 2)
                .inputItems(TagPrefix.rod, GTMaterials.SteelMagnetic)
                .outputItems(GTItems.ELECTRIC_MOTOR_LV.asStack())
                .duration(200).EUt(EUT).save(provider);
        // EN: Iron variant first: the magnetic iron rod is hand-crafted (iron rod + 4 redstone), while the magnetic
        // steel rod needs the LV Polarizer, which needs this motor. Without it the first motor is a deadlock.
        // PT: Variante de ferro primeiro: a haste de ferro magnética é feita à mão (haste de ferro + 4 redstone), e a
        // de aço magnética pede o Polarizador LV, que pede este motor. Sem ela o primeiro motor fica travado.
        // ZH: 先提供铁版本：磁化铁杆可手工合成（铁杆 + 4 红石），而磁化钢杆需要 LV 两极磁化器，后者又需要此电动机。
        // 没有它，第一台电动机就会陷入死锁。
        type.recipeBuilder(TypeOmegaMod.id("steam_manufacturer/electric_motor_lv_iron"))
                .inputItems(TagPrefix.cableGtSingle, GTMaterials.Tin, 2)
                .inputItems(TagPrefix.wireGtSingle, GTMaterials.Copper, 4)
                .inputItems(TagPrefix.rod, GTMaterials.Iron, 2)
                .inputItems(TagPrefix.rod, GTMaterials.IronMagnetic)
                .outputItems(GTItems.ELECTRIC_MOTOR_LV.asStack())
                .duration(200).EUt(EUT).save(provider);
        type.recipeBuilder(TypeOmegaMod.id("steam_manufacturer/lv_machine_hull"))
                .inputItems(GTBlocks.MACHINE_CASING_LV.asStack())
                .inputItems(TagPrefix.plate, GTMaterials.WroughtIron, 2)
                .inputItems(TagPrefix.plate, GTMaterials.Steel)
                .inputItems(TagPrefix.cableGtSingle, GTMaterials.Tin, 2)
                .outputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[com.gregtechceu.gtceu.api.GTValues.LV]
                        .asStack())
                .duration(200).EUt(EUT).save(provider);
    }

    private static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
    }
}
