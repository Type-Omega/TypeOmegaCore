package com.typeomega.core.data;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import com.typeomega.core.TypeOmegaMod;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A hot ingot: burns the holder while carried anywhere in the inventory (excluding Creative/Spectator), half a heart
 * a second.
 */
public class HotIngotItem extends Item {

    public static final String TOOLTIP = "item.typeomega.hot_ingot.tooltip";
    private static final int PERIOD_TICKS = 20;
    private static final float DAMAGE = 1.0f;

    public HotIngotItem(Properties properties) {
        super(properties);
    }

    public static void registerLang() {
        TypeOmegaMod.REGISTRATE.addRawLang(TOOLTIP, "Hot! Burns you while carried in your inventory.");
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof LivingEntity holder)) return;
        if (holder instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        if (holder.tickCount % PERIOD_TICKS != 0) return;
        burn(holder);
    }

    /** Burns the holder once; public so a GameTest can check it without waiting for the tick. */
    public static boolean burn(LivingEntity holder) {
        return holder.hurt(holder.level().damageSources().hotFloor(), DAMAGE);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.empty().withStyle(ChatFormatting.RED)
                .append(com.typeomega.lib.tooltip.TooltipIcon.HEAT.glyph())
                .append(Component.translatable(TOOLTIP)));
    }
}
