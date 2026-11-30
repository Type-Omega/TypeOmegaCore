package com.typeomega.core.infohud.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Server ticks per second as the client sees them.
 * <p>
 * EN: In single player the integrated server gives its own average tick time. On a server the client only sees the
 * world clock, so TPS is the game time that passed over the last two real seconds; MSPT is unknown there.
 * <p>
 * PT: No singleplayer o servidor integrado dá o próprio tempo médio de tick. Num servidor o cliente só vê o relógio do
 * mundo, então o TPS é o tempo de jogo que passou nos últimos dois segundos reais; lá o MSPT não é conhecido.
 * <p>
 * ZH: 单人游戏中由内置服务器直接给出平均 tick 时间。连接服务器时客户端只能看到世界时钟，因此 TPS 取最近两秒
 * 真实时间内经过的游戏时间；此时 MSPT 未知。
 */
@OnlyIn(Dist.CLIENT)
final class InfoHudTps {

    private static final long WINDOW_NANOS = 2_000_000_000L;
    private static long startNanos = -1;
    private static long startTicks;
    private static double tps = 20.0;

    private InfoHudTps() {}

    /** TPS, at most 20. */
    static double tps() {
        var mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (server != null) {
            double mspt = server.getAverageTickTime();
            return mspt <= 0 ? 20.0 : Math.min(20.0, 1000.0 / mspt);
        }
        var level = mc.level;
        if (level == null) return tps;
        long now = System.nanoTime();
        long ticks = level.getGameTime();
        if (startNanos < 0 || ticks < startTicks) {
            startNanos = now;
            startTicks = ticks;
        } else if (now - startNanos >= WINDOW_NANOS) {
            tps = Math.min(20.0, (ticks - startTicks) * 1e9 / (now - startNanos));
            startNanos = now;
            startTicks = ticks;
        }
        return tps;
    }

    /** Average milliseconds per tick of the integrated server, or a negative number on a remote server. */
    static double mspt() {
        var server = Minecraft.getInstance().getSingleplayerServer();
        return server == null ? -1 : server.getAverageTickTime();
    }
}
