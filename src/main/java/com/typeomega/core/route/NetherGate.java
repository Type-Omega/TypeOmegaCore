package com.typeomega.core.route;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;

import com.typeomega.core.organ.OrganData;

/**
 * The Nether (D-453, D-454): closed for all of Type 0; landing on Mars opens it, and the implant set decides how long
 * the player stands the heat. Set tier 0 cannot go in, tier 1 has 30 minutes, tier 2 and up stay as long as they want.
 * The heat drains outside the Nether at the rate it built up; past the limit the heat burns until the player leaves.
 */
public final class NetherGate {

    public static final String OPENED = "typeomega.type_one_opened";
    public static final String HEAT = "typeomega.nether_heat";
    static final ResourceKey<Level> MARS = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
            new ResourceLocation("ad_astra", "mars"));
    private static final double PORTAL_REACH = 16.0;
    // EN: 30 minutes for set tier 1 (D-454 N3); checked once a second.
    // PT: 30 minutos para o conjunto tier 1 (D-454 N3); conferido uma vez por segundo.
    // ZH: 套装 1 级可停留 30 分钟（D-454 N3）；每秒检查一次。
    public static final int TIER_ONE_SECONDS = 30 * 60;
    private static final int WARN_FIVE = 5 * 60, WARN_ONE = 60;
    private static final float BURN_PER_SECOND = 2.0F;

    private NetherGate() {}

    public static boolean opened(Player player) {
        return player.getPersistentData().getBoolean(OPENED);
    }

    /** Seconds the player can stay in the Nether with this set tier; -1 is no limit. */
    public static int limitSeconds(int setTier) {
        if (setTier >= 2) return -1;
        return setTier == 1 ? TIER_ONE_SECONDS : 0;
    }

    public static int heat(Player player) {
        return player.getPersistentData().getInt(HEAT);
    }

    static int setTier(Player player) {
        return OrganData.setTier(OrganData.load(player));
    }

    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo() == MARS) event.getEntity().getPersistentData().putBoolean(OPENED, true);
    }

    public static void onClone(PlayerEvent.Clone event) {
        var from = event.getOriginal().getPersistentData();
        var to = event.getEntity().getPersistentData();
        if (from.getBoolean(OPENED)) to.putBoolean(OPENED, true);
        to.putInt(HEAT, from.getInt(HEAT));
    }

    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (event.getDimension() != Level.NETHER) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            event.setCanceled(true);
            return;
        }
        String refusal = null;
        if (!opened(player)) refusal = "typeomega.nether_gate.closed";
        else if (limitSeconds(setTier(player)) == 0) refusal = "typeomega.nether_gate.no_implants";
        if (refusal == null) return;
        event.setCanceled(true);
        player.displayClientMessage(Component.translatable(refusal), true);
    }

    public static void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        if (!(event.getLevel() instanceof Level level)) return;
        var pos = event.getPos();
        // EN: The portal event carries no player, so the nearest player who lit it decides.
        // PT: O evento do portal não traz o jogador, então decide o jogador mais próximo que o acendeu.
        // ZH: 传送门事件不包含玩家，因此由点燃它的最近玩家决定。
        Player nearest = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, PORTAL_REACH,
                false);
        if (nearest != null && opened(nearest)) return;
        event.setCanceled(true);
        if (nearest != null)
            nearest.displayClientMessage(Component.translatable("typeomega.nether_gate.closed"), true);
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0 || player.isCreative() || player.isSpectator()) return;
        int tier = setTier(player);
        int left = second(player, player.level().dimension() == Level.NETHER, tier);
        if (left == NO_LIMIT) return;
        if (left <= 0) {
            player.hurt(player.damageSources().hotFloor(), BURN_PER_SECOND);
            player.displayClientMessage(Component.translatable("typeomega.nether_gate.burning")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (left == WARN_FIVE || left == WARN_ONE)
            player.sendSystemMessage(Component.translatable("typeomega.nether_gate.warning", left / 60)
                    .withStyle(ChatFormatting.GOLD));
        player.displayClientMessage(bar(heat(player), limitSeconds(tier), left), true);
    }

    /** Returned by {@link #second} when nothing shows: outside the Nether or a set with no limit. */
    public static final int NO_LIMIT = Integer.MIN_VALUE;

    /** One second of heat: builds up in the Nether, drains outside it. Returns the seconds left (0 = burning). */
    public static int second(Player player, boolean inNether, int setTier) {
        var data = player.getPersistentData();
        int heat = data.getInt(HEAT);
        int limit = limitSeconds(setTier);
        if (!inNether) {
            if (heat > 0) data.putInt(HEAT, heat - 1);
            return NO_LIMIT;
        }
        if (limit < 0) return NO_LIMIT;
        heat = Math.min(heat + 1, Math.max(limit, 1));
        data.putInt(HEAT, heat);
        return Math.max(0, limit - heat);
    }

    static Component bar(int heat, int limit, int left) {
        int filled = Math.round(20f * heat / limit);
        var color = left <= WARN_ONE ? ChatFormatting.RED : left <= WARN_FIVE ? ChatFormatting.GOLD :
                ChatFormatting.YELLOW;
        return Component.translatable("typeomega.nether_gate.heat",
                Component.literal("|".repeat(filled)).withStyle(color)
                        .append(Component.literal("|".repeat(20 - filled)).withStyle(ChatFormatting.DARK_GRAY)),
                String.format(java.util.Locale.ROOT, "%d:%02d", left / 60, left % 60));
    }
}
