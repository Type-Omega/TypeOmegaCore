package com.typeomega.core.route;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;

/**
 * The Nether stays closed for all of Type 0 (D-453): a portal does not light and nobody travels there until the
 * player has landed on Mars, which opens Type I (D-418). The mark is kept on the player and survives death.
 */
public final class NetherGate {

    public static final String OPENED = "typeomega.type_one_opened";
    static final ResourceKey<Level> MARS = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
            new ResourceLocation("ad_astra", "mars"));
    private static final double PORTAL_REACH = 16.0;

    private NetherGate() {}

    public static boolean opened(Player player) {
        return player.getPersistentData().getBoolean(OPENED);
    }

    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo() == MARS) event.getEntity().getPersistentData().putBoolean(OPENED, true);
    }

    public static void onClone(PlayerEvent.Clone event) {
        if (opened(event.getOriginal())) event.getEntity().getPersistentData().putBoolean(OPENED, true);
    }

    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (event.getDimension() != Level.NETHER) return;
        if (event.getEntity() instanceof ServerPlayer player && opened(player)) return;
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player)
            player.displayClientMessage(Component.translatable("typeomega.nether_gate.closed"), true);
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
}
