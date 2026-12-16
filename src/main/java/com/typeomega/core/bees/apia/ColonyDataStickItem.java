package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Colony Data Stick: right-click an Apia-Core to save its colony as a preset (with telemetry), sneak-right-click
 * another to apply the preset as that dome's accept list, so it only takes in the bees of the preset.
 */
public class ColonyDataStickItem extends Item {

    public static final String PRESET = "apia_preset";

    public ColonyDataStickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof IMachineBlockEntity be) ||
                !(be.getMetaMachine() instanceof ApiaCoreMachine dome))
            return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        var stack = context.getItemInHand();
        var player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            var preset = stack.getTagElement(PRESET);
            if (preset == null) return InteractionResult.FAIL;
            dome.applyPreset(preset.getCompound("bees"));
            player.displayClientMessage(Component.translatable("typeomega.apia_core.stick.applied"), true);
        } else {
            stack.getOrCreateTag().put(PRESET, dome.preset());
            if (player != null)
                player.displayClientMessage(Component.translatable("typeomega.apia_core.stick.saved"), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag preset = stack.getTagElement(PRESET);
        if (preset == null) {
            tooltip.add(Component.translatable("typeomega.apia_core.stick.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        var bees = preset.getCompound("bees");
        tooltip.add(Component.translatable("typeomega.apia_core.stick.colony", preset.getInt("size"),
                preset.getInt("unique")).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("typeomega.apia_core.stick.bonus",
                Math.round(preset.getDouble("bonus") * 100)).withStyle(ChatFormatting.GREEN));
        for (String id : bees.getAllKeys())
            tooltip.add(Component.literal(" " + id.replace("#", " Mk ") + " ×" + bees.getInt(id))
                    .withStyle(ChatFormatting.GRAY));
    }
}
