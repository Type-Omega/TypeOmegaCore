package com.typeomega.core.integration;

import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Sends the player's active effects again after any dimension change.
 */
public final class EffectResync {

    private EffectResync() {}

    // EN: Mods that move players between dimensions with ServerPlayer.teleportTo (FTB Essentials /home, /back...)
    // skip the effect resend that changeDimension does: the client drops infinite night vision while the server keeps
    // it and refuses to apply it again (playtest, D-561).
    // PT: Mods que levam o jogador a outra dimensão com ServerPlayer.teleportTo (/home, /back do FTB Essentials...)
    // pulam o reenvio de efeitos do changeDimension: o cliente perde a visão noturna infinita, o servidor mantém e
    // recusa aplicá-la de novo (playtest, D-561).
    // ZH: 用 ServerPlayer.teleportTo 跨维度传送的模组（FTB Essentials 的 /home、/back 等）不会像 changeDimension
    // 那样重发药水效果：客户端丢失无限夜视，服务端却仍保留并拒绝再次施加（试玩反馈，D-561）。
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        for (var effect : player.getActiveEffects()) {
            player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effect));
        }
    }
}
