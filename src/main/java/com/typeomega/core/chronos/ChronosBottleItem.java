package com.typeomega.core.chronos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.SimpleGeneratorMachine;
import com.gregtechceu.gtceu.api.machine.feature.ITieredMachine;
import com.gregtechceu.gtceu.api.machine.steam.SteamBoilerMachine;
import com.gregtechceu.gtceu.api.machine.steam.SteamMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Tiered Time in a Bottle item exclusive to Type Omega.
 * Accumulates time passively in the player's inventory and accelerates machines within its tier range.
 */
public class ChronosBottleItem extends Item {

    public static final String TAG_STORED_TIME = "StoredTime";
    public static final String TAG_STORED_EU = "StoredEU";

    private final ChronosTier tier;

    public ChronosBottleItem(ChronosTier tier, Properties properties) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public ChronosTier getTier() {
        return tier;
    }

    public static long getStoredTime(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getLong(TAG_STORED_TIME) : 0L;
    }

    public static void setStoredTime(ItemStack stack, long ticks) {
        stack.getOrCreateTag().putLong(TAG_STORED_TIME, Math.max(0L, ticks));
    }

    public static long getStoredEu(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getLong(TAG_STORED_EU) : 0L;
    }

    public static void setStoredEu(ItemStack stack, long eu) {
        stack.getOrCreateTag().putLong(TAG_STORED_EU, Math.max(0L, eu));
    }

    public long addEu(ItemStack stack, long amount) {
        if (!tier.usesEnergy() || amount <= 0L) {
            return 0L;
        }
        long current = getStoredEu(stack);
        long accepted = Math.min(amount, tier.maxEnergy() - current);
        if (accepted > 0L) {
            setStoredEu(stack, current + accepted);
        }
        return accepted;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player)) {
            return;
        }
        long stored = getStoredTime(stack);
        long max = tier.maxStoredTicks();
        if (stored < max) {
            setStoredTime(stack, Math.min(max, stored + 1L));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        MetaMachine machine = MetaMachine.getMachine(level, pos);

        if (machine == null) {
            // Non-GT blocks (furnaces, crops, etc.) are allowed at tier 0 (Steam-LV bottle only or any bottle).
            return tryBoostBlock(serverLevel, pos, stack, player, GTValues.ULV);
        }

        if (isGeneratorOrBoiler(machine)) {
            player.displayClientMessage(
                    Component.translatable("item.typeomega.chronos.msg.no_generator")
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.FAIL;
        }

        int machineTier = resolveMachineTier(machine);
        if (!tier.supportsMachineTier(machineTier)) {
            player.displayClientMessage(
                    Component.translatable("item.typeomega.chronos.msg.wrong_tier",
                            GTValues.VN[Math.min(machineTier, GTValues.MAX)],
                            tier.tierLabel())
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.FAIL;
        }

        return tryBoostBlock(serverLevel, pos, stack, player, machineTier);
    }

    private InteractionResult tryBoostBlock(
            ServerLevel level, BlockPos pos, ItemStack stack, Player player, int machineTier) {
        int currentMult = ChronosAcceleratorTracker.getCurrentMultiplier(level, pos);
        int nextMult = Math.min(tier.maxSpeed(), currentMult < 2 ? 2 : currentMult * 2);
        if (nextMult == currentMult) {
            // Refresh duration at max speed.
            nextMult = tier.maxSpeed();
        }

        long timeNeeded = tier.timeCostTicks(nextMult);
        long storedTime = getStoredTime(stack);
        if (!player.getAbilities().instabuild && storedTime < timeNeeded) {
            player.displayClientMessage(
                    Component.translatable("item.typeomega.chronos.msg.no_time",
                            formatDuration(timeNeeded / 20L))
                            .withStyle(ChatFormatting.YELLOW),
                    true);
            return InteractionResult.FAIL;
        }

        long euNeeded = tier.euCostForBoost(machineTier, nextMult);
        long storedEu = getStoredEu(stack);
        if (!player.getAbilities().instabuild && tier.usesEnergy() && storedEu < euNeeded) {
            player.displayClientMessage(
                    Component.translatable("item.typeomega.chronos.msg.no_eu",
                            FormattingUtil.formatNumbers(euNeeded))
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.FAIL;
        }

        if (!player.getAbilities().instabuild) {
            setStoredTime(stack, storedTime - timeNeeded);
            if (tier.usesEnergy()) {
                setStoredEu(stack, storedEu - euNeeded);
            }
        }

        ChronosAcceleratorTracker.applyBoost(level, pos, nextMult, ChronosTier.BOOST_DURATION_TICKS);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8f,
                0.8f + (Math.min(nextMult, 256) / 256.0f));
        player.displayClientMessage(
                Component.translatable("item.typeomega.chronos.msg.boosted", nextMult, 30)
                        .withStyle(ChatFormatting.AQUA),
                true);
        return InteractionResult.SUCCESS;
    }

    public static int resolveMachineTier(MetaMachine machine) {
        if (machine instanceof SteamMachine || machine instanceof SteamBoilerMachine) {
            return GTValues.ULV;
        }
        if (machine instanceof ITieredMachine tiered) {
            return Math.max(GTValues.ULV, tiered.getTier());
        }
        return GTValues.ULV;
    }

    public static boolean isGeneratorOrBoiler(MetaMachine machine) {
        return machine instanceof SteamBoilerMachine || machine instanceof SimpleGeneratorMachine;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return tier.usesEnergy();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (!tier.usesEnergy()) {
            return 0;
        }
        return Math.round(13.0f * Math.min(1.0f, (float) getStoredEu(stack) / (float) tier.maxEnergy()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return tier == ChronosTier.OMEGA ? 0xA855F7 : 0x38BDF8;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        long seconds = getStoredTime(stack) / 20L;
        tooltip.add(Component.translatable("item.typeomega.chronos.tooltip.tiers", tier.tierLabel())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.typeomega.chronos.tooltip.speed", tier.maxSpeed())
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("item.typeomega.chronos.tooltip.time",
                formatDuration(seconds), formatDuration(tier.maxStoredSeconds()))
                .withStyle(ChatFormatting.GOLD));
        if (tier.usesEnergy()) {
            tooltip.add(Component.translatable("item.typeomega.chronos.tooltip.eu",
                    FormattingUtil.formatNumbers(getStoredEu(stack)),
                    FormattingUtil.formatNumbers(tier.maxEnergy()))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.translatable("item.typeomega.chronos.tooltip.no_eu")
                    .withStyle(ChatFormatting.GREEN));
        }
        tooltip.add(Component.translatable("item.typeomega.chronos.tooltip.use")
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    public static String formatDuration(long totalSeconds) {
        long h = totalSeconds / 3600L;
        long m = (totalSeconds % 3600L) / 60L;
        long s = totalSeconds % 60L;
        if (h > 0) {
            return String.format("%dh %02dm %02ds", h, m, s);
        }
        return String.format("%02dm %02ds", m, s);
    }
}
