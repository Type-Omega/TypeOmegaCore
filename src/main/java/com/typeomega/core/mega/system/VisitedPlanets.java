package com.typeomega.core.mega.system;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.List;

/**
 * EN: Tracks which Ad Astra planets each player has visited, so the Nexus sky adds them as the player reaches them.
 * Reads both dimension changes and Ad Astra advancements (for existing worlds).
 * PT: Registra quais planetas do Ad Astra cada jogador já visitou, para o céu do Nexus mostrá-los conforme o jogador
 * os alcança. Lê tanto trocas de dimensão quanto conquistas do Ad Astra (para mundos existentes).
 * ZH: 记录每位玩家已访问的 Ad Astra 星球，使连结星系的天空随玩家到达而显现这些星球。同时读取维度切换与 Ad Astra 进度（兼容已有存档）。
 */
public final class VisitedPlanets {

    public static final String TAG = "typeomega.visited_planets";

    public record Entry(ResourceLocation dimension, ResourceLocation advancement, int bit) {}

    public static final List<Entry> PLANETS = List.of(
            new Entry(new ResourceLocation("ad_astra", "moon"), new ResourceLocation("ad_astra", "moon"), 1 << 0),
            new Entry(new ResourceLocation("ad_astra", "mars"), new ResourceLocation("ad_astra", "mars"), 1 << 1),
            new Entry(new ResourceLocation("ad_astra", "venus"), new ResourceLocation("ad_astra", "venus"), 1 << 2),
            new Entry(new ResourceLocation("ad_astra", "mercury"), new ResourceLocation("ad_astra", "mercury"), 1 << 3),
            new Entry(new ResourceLocation("ad_astra", "glacio"), new ResourceLocation("ad_astra", "interstellar"),
                    1 << 4));

    private VisitedPlanets() {}

    public static int mask(ServerPlayer player) {
        return player.getPersistentData().getInt(TAG);
    }

    public static void mark(ServerPlayer player, ResourceLocation dimension) {
        for (var e : PLANETS) {
            if (e.dimension().equals(dimension)) {
                int prev = player.getPersistentData().getInt(TAG);
                if ((prev & e.bit()) == 0) player.getPersistentData().putInt(TAG, prev | e.bit());
                return;
            }
        }
    }

    public static void syncFromAdvancements(ServerPlayer player) {
        var server = player.getServer();
        if (server == null) return;
        int mask = player.getPersistentData().getInt(TAG);
        var advs = server.getAdvancements();
        var tracker = player.getAdvancements();
        for (var e : PLANETS) {
            if ((mask & e.bit()) != 0) continue;
            var adv = advs.getAdvancement(e.advancement());
            if (adv != null && tracker.getOrStartProgress(adv).isDone()) mask |= e.bit();
        }
        player.getPersistentData().putInt(TAG, mask);
    }

    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            mark(player, event.getTo().location());
            SkyStarNetwork.sync(player);
        }
    }

    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            mark(player, player.level().dimension().location());
            syncFromAdvancements(player);
            SkyStarNetwork.sync(player);
        }
    }

    public static void onClone(PlayerEvent.Clone event) {
        int prev = event.getOriginal().getPersistentData().getInt(TAG);
        if (prev != 0) event.getEntity().getPersistentData().putInt(TAG, prev);
    }
}
