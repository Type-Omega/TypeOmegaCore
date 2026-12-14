package com.typeomega.core.route;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.model.generators.ModelFile;

import com.raishxn.gtna.common.data.GTNARecipeType;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.typeomega.core.TypeOmegaMod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * D-468: single-block machines come from family hulls. A family hull of a tier turns into any machine of its family
 * and tier in the vanilla Stonecutter, and the machines' crafting-table recipes go. Pilot: LV only, made in the GTNA
 * Steam Manufacturer.
 * <p>
 * EN: Each hull carries the typical parts of its family, so a machine's cost now sits in the hull; the signature
 * parts (grinder, saw, anvil, filters) are dropped because the Stonecutter takes a single item.
 * <p>
 * PT: Cada hull leva as peças típicas da família, então o custo da máquina fica no hull; as peças-assinatura
 * (grinder, serra, bigorna, filtros) somem porque o Stonecutter aceita um item só.
 * <p>
 * ZH: 每种机壳包含该家族的典型部件，机器的成本由机壳承担；由于切石机只接受一个物品，标志性部件（研磨头、锯片、铁砧、
 * 过滤器）被移除。
 */
public final class FamilyHulls {

    public enum Family {

        MECHANICAL("Mechanical"),
        THERMAL("Thermal"),
        FLUID("Fluid"),
        PRECISION("Precision"),
        ELECTROMAGNETIC("Electromagnetic");

        public final String english;

        Family(String english) {
            this.english = english;
        }

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** The LV hulls, one per family, in {@link Family} order. */
    public static final List<ItemEntry<HullItem>> LV = new ArrayList<>();

    static {
        for (Family family : Family.values()) {
            String name = "lv_" + family.id() + "_hull";
            LV.add(TypeOmegaMod.REGISTRATE.item(name, p -> new HullItem(p, family))
                    .lang("LV " + family.english + " Hull")
                    .model((ctx, prov) -> prov.getBuilder(ctx.getName())
                            .parent(new ModelFile.UncheckedModelFile(
                                    TypeOmegaMod.id("block/family_hull/" + family.id()))))
                    .register());
        }
    }

    private FamilyHulls() {}

    public static void init() {
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.family_hull.tooltip",
                "Use in a Stonecutter to turn it into one of these machines:");
    }

    public static boolean active() {
        return SteamManufacturerGates.active();
    }

    /** The LV machines of a family. Missing definitions (a tier the machine does not have) are skipped. */
    public static List<MachineDefinition> machines(Family family) {
        List<MachineDefinition[]> rows = switch (family) {
            case MECHANICAL -> List.of(GTMachines.MACERATOR, GTMachines.LATHE, GTMachines.ROCK_CRUSHER,
                    GTMachines.BENDER, GTMachines.COMPRESSOR, GTMachines.FORMING_PRESS, GTMachines.FORGE_HAMMER,
                    GTMachines.WIREMILL, GTMachines.CENTRIFUGE, GTMachines.CUTTER, GTMachines.SIFTER);
            case THERMAL -> List.of(GTMachines.ELECTRIC_FURNACE, GTMachines.ALLOY_SMELTER, GTMachines.EXTRUDER,
                    GTMachines.THERMAL_CENTRIFUGE, GTMachines.FLUID_HEATER, GTMachines.ARC_FURNACE,
                    com.typeomega.core.chem.ReactionFurnace.MACHINES);
            case FLUID -> List.of(GTMachines.CANNER, GTMachines.EXTRACTOR, GTMachines.FLUID_SOLIDIFIER,
                    GTMachines.BREWERY, GTMachines.DISTILLERY, GTMachines.FERMENTER, GTMachines.CHEMICAL_BATH,
                    GTMachines.AUTOCLAVE, GTMachines.MIXER, GTMachines.ORE_WASHER, GTMachines.CHEMICAL_REACTOR,
                    GTMachines.PUMP, GTMachines.GAS_COLLECTOR);
            case PRECISION -> List.of(GTMachines.ASSEMBLER, GTMachines.PACKER, GTMachines.LASER_ENGRAVER);
            case ELECTROMAGNETIC -> List.of(GTMachines.ELECTROLYZER, GTMachines.POLARIZER,
                    GTMachines.ELECTROMAGNETIC_SEPARATOR);
        };
        List<MachineDefinition> out = new ArrayList<>();
        for (MachineDefinition[] row : rows) {
            if (row.length > GTValues.LV && row[GTValues.LV] != null) out.add(row[GTValues.LV]);
        }
        return out;
    }

    public static void removeRecipes(Consumer<ResourceLocation> consumer) {
        if (!active()) return;
        for (Family family : Family.values()) {
            for (MachineDefinition machine : machines(family)) {
                consumer.accept(new ResourceLocation("gtceu", "shaped/" + machine.getName()));
            }
        }
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        if (!active()) return;
        for (Family family : Family.values()) {
            Item hull = LV.get(family.ordinal()).get();
            var builder = GTNARecipeType.HYDRAULIC_MANUFACTURING
                    .recipeBuilder(TypeOmegaMod.id("steam_manufacturer/lv_" + family.id() + "_hull"))
                    .inputItems(GTMachines.HULL[GTValues.LV].asStack())
                    .inputItems(CustomTags.LV_CIRCUITS, 2)
                    .inputItems(TagPrefix.cableGtSingle, GTMaterials.Tin, 2);
            switch (family) {
                case MECHANICAL -> builder.inputItems(GTItems.ELECTRIC_MOTOR_LV.asStack(2))
                        .inputItems(GTItems.ELECTRIC_PISTON_LV.asStack());
                case THERMAL -> builder.inputItems(TagPrefix.wireGtDouble, GTMaterials.Copper, 4);
                case FLUID -> builder.inputItems(GTItems.ELECTRIC_PUMP_LV.asStack(2)).inputItems(Items.GLASS, 2);
                // EN: No emitter: the LV Assembler closes chapter 0.2 and must not wait for brass and quartzite.
                // PT: Sem emissor: a LV Assembler fecha o capítulo 0,2 e não pode esperar o latão e o quartzito.
                // ZH: 不含发射器：LV 组装机是 0.2 章的结尾，不能等待黄铜和石英岩。
                case PRECISION -> builder.inputItems(GTItems.ROBOT_ARM_LV.asStack())
                        .inputItems(GTItems.CONVEYOR_MODULE_LV.asStack());
                case ELECTROMAGNETIC -> builder.inputItems(TagPrefix.wireGtDouble, GTMaterials.Tin, 2)
                        .inputItems(TagPrefix.rod, GTMaterials.IronMagnetic);
            }
            builder.outputItems(new ItemStack(hull)).duration(200).EUt(16).save(provider);

            for (MachineDefinition machine : machines(family)) {
                SingleItemRecipeBuilder.stonecutting(Ingredient.of(hull), RecipeCategory.MISC, machine.getItem())
                        .unlockedBy("has_hull", InventoryChangeTrigger.TriggerInstance.hasItems(hull))
                        .save(provider, TypeOmegaMod.id("stonecutting/" + machine.getName()));
            }
        }
    }

    /** A family hull; its tooltip lists what it can become. */
    public static final class HullItem extends Item {

        private final Family family;

        HullItem(Properties properties, Family family) {
            super(properties);
            this.family = family;
        }

        public Family family() {
            return family;
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines,
                                    TooltipFlag flag) {
            lines.add(Component.translatable("typeomega.family_hull.tooltip").withStyle(s -> s.withColor(0xAAAAAA)));
            for (MachineDefinition machine : machines(family)) {
                lines.add(Component.literal(" - ").append(machine.getItem().getDescription())
                        .withStyle(s -> s.withColor(0x55FFFF)));
            }
        }
    }
}
