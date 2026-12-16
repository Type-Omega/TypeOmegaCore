package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.capability.recipe.CWURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.editor.EditableMachineUI;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ui.GTRecipeTypeUI;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;

import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.lowdragmc.lowdraglib.utils.Position;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import com.google.common.collect.Tables;
import com.typeomega.core.TypeOmegaMod;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;

/**
 * Industrial Apiary (D-554, GTNH layout): a caged bee in the bee slot (never spent), water, and 4 upgrade slots for
 * Productive Bees' Productivity and Time upgrades ({@link ApiaryUpgrades}).
 */
public class IndustrialApiaryMachine extends SimpleTieredMachine {

    public static final int UPGRADE_SLOTS = 4;
    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            IndustrialApiaryMachine.class, SimpleTieredMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    public final CustomItemStackHandler upgrades;

    private ApiaryUpgrades.Effect cachedUpgrades;

    public IndustrialApiaryMachine(IMachineBlockEntity holder, int tier) {
        super(holder, tier, GTMachineUtils.defaultTankSizeFunction);
        upgrades = new CustomItemStackHandler(UPGRADE_SLOTS) {

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                cachedUpgrades = ApiaryUpgrades.combine(this);
            }
        };
        upgrades.setFilter(ApiaryUpgrades::isUpgrade);
    }

    /** Cached upgrade effect, recomputed only when an upgrade slot changes. */
    public ApiaryUpgrades.Effect cachedUpgrades() {
        if (cachedUpgrades == null) cachedUpgrades = ApiaryUpgrades.combine(upgrades);
        return cachedUpgrades;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new ApiaryRecipeLogic(this);
    }

    private static final class ApiaryRecipeLogic extends RecipeLogic {

        private ApiaryRecipeLogic(IRecipeLogicMachine machine) {
            super(machine);
        }

        @Override
        public void onRecipeFinish() {
            super.onRecipeFinish();
            if (!(machine instanceof IndustrialApiaryMachine apiary)) return;
            var level = apiary.getLevel();
            if (level == null || level.isClientSide) return;
            // EN: Stackable catalytic frames have a 2% chance per cycle to become spent (90% recoverable, D-547).
            // PT: Frames catalíticos empilháveis têm 2% de chance por ciclo de virar gasto (90% recuperável, D-547).
            // ZH: 可堆叠催化蜂框每周期有 2% 概率耗尽（90% 可再生，D-547）。
            for (int i = 0; i < apiary.importItems.getSlots(); i++) {
                var stack = apiary.importItems.getStackInSlot(i);
                if (stack.isEmpty()) continue;
                var spentId = spentFrameFor(ForgeRegistries.ITEMS.getKey(stack.getItem()));
                if (spentId == null) continue;
                if (level.random.nextFloat() < 0.02f) {
                    var spentItem = ForgeRegistries.ITEMS.getValue(spentId);
                    apiary.importItems.extractItem(i, 1, false);
                    if (spentItem != null) {
                        var rem = new ItemStack(spentItem, 1);
                        for (int o = 0; o < apiary.exportItems.getSlots() && !rem.isEmpty(); o++) {
                            rem = apiary.exportItems.insertItem(o, rem, false);
                        }
                    }
                }
                break;
            }
        }

        private static ResourceLocation spentFrameFor(ResourceLocation id) {
            if (id == null || !"typeomega".equals(id.getNamespace())) return null;
            return switch (id.getPath()) {
                case "waxed_bee_frame" -> TypeOmegaMod.id("spent_waxed_bee_frame");
                case "metabolic_bee_frame" -> TypeOmegaMod.id("spent_metabolic_bee_frame");
                case "bioactive_bee_frame" -> TypeOmegaMod.id("spent_bioactive_bee_frame");
                default -> null;
            };
        }
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public void onMachineRemoved() {
        super.onMachineRemoved();
        clearInventory(upgrades);
    }

    /** GTCEu's simple machine screen with a row of 4 upgrade slots and the battery slot under it. */
    public static EditableMachineUI ui() {
        var recipeType = TypeOmegaRecipeTypes.INDUSTRIAL_APIARY;
        return new EditableMachineUI("simple", TypeOmegaMod.id("industrial_apiary"), () -> {
            WidgetGroup template = recipeType.getRecipeUI().createEditableUITemplate(false, false).createDefault();
            int width = Math.max(template.getSize().width, 18 * (UPGRADE_SLOTS + 1) + 8);
            WidgetGroup group = new WidgetGroup(0, 0, width, template.getSize().height + 24);
            template.setSelfPosition(new Position((width - template.getSize().width) / 2, 0));
            group.addWidget(template);
            int y = template.getSize().height + 4;
            int x0 = (width - 18 * (UPGRADE_SLOTS + 1) - 8) / 2;
            for (int i = 0; i < UPGRADE_SLOTS; i++) {
                var slot = new SlotWidget();
                slot.setId("apiary_upgrade_" + i);
                slot.setBackground(GuiTextures.SLOT);
                slot.setSelfPosition(new Position(x0 + 18 * i, y));
                group.addWidget(slot);
            }
            var battery = createBatterySlot().createDefault();
            battery.setSelfPosition(new Position(x0 + 18 * UPGRADE_SLOTS + 8, y));
            group.addWidget(battery);
            return group;
        }, (template, machine) -> {
            if (!(machine instanceof IndustrialApiaryMachine apiary)) return;
            var storages = Tables.newCustomTable(new EnumMap<IO, java.util.Map<RecipeCapability<?>, Object>>(IO.class),
                    LinkedHashMap<RecipeCapability<?>, Object>::new);
            storages.put(IO.IN, ItemRecipeCapability.CAP, apiary.importItems.storage);
            storages.put(IO.OUT, ItemRecipeCapability.CAP, apiary.exportItems.storage);
            storages.put(IO.IN, FluidRecipeCapability.CAP, apiary.importFluids);
            storages.put(IO.OUT, FluidRecipeCapability.CAP, apiary.exportFluids);
            storages.put(IO.IN, CWURecipeCapability.CAP, apiary.importComputation);
            storages.put(IO.OUT, CWURecipeCapability.CAP, apiary.exportComputation);
            recipeType.getRecipeUI().createEditableUITemplate(false, false).setupUI(template,
                    new GTRecipeTypeUI.RecipeHolder(apiary.recipeLogic::getProgressPercent, storages,
                            new CompoundTag(), Collections.emptyList(), false, false));
            createBatterySlot().setupUI(template, apiary);
            for (int i = 0; i < UPGRADE_SLOTS; i++) {
                int slot = i;
                template.getWidgetsById(java.util.regex.Pattern.compile("^apiary_upgrade_" + i + "$"))
                        .forEach(w -> {
                            if (w instanceof SlotWidget s) {
                                s.setHandlerSlot(apiary.upgrades, slot);
                                s.setCanPutItems(true);
                                s.setCanTakeItems(true);
                                s.setHoverTooltips(Component.translatable("typeomega.apiary.upgrade_slot"));
                            }
                        });
            }
        });
    }
}
