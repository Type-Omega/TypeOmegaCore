package com.typeomega.core.mega.system;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.system.StarPhysics.Kind;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Tells each player the star and system sky state of the dimension they stand in, so the sky draws that star (its
 * kind, colour, size, lifting/suppression state), system seed backdrop, and visited planets.
 */
public final class SkyStarNetwork {

    private static final String VERSION = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TypeOmegaMod.MOD_ID, "sky_star"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static final Map<UUID, Sky> SENT = new HashMap<>();

    /** What the client draws: the system sky of {@link #dimension}, or {@link Sky#NONE} outside star systems. */
    public static volatile Sky current = Sky.NONE;

    private SkyStarNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, Sky.class, Sky::write, Sky::read, Sky::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 0) return;
        for (ServerPlayer player : e.getServer().getPlayerList().getPlayers()) sync(player);
        if (SENT.size() > e.getServer().getPlayerCount() * 2 + 8) SENT.keySet()
                .removeIf(id -> e.getServer().getPlayerList().getPlayer(id) == null);
    }

    /** Sends the current system sky state to {@code player} if it changed since the last packet. */
    public static void sync(ServerPlayer player) {
        var server = player.getServer();
        if (server == null) return;
        var dim = player.level().dimension();
        Sky sky;
        if (!StarSystems.isSystem(dim)) {
            sky = Sky.NONE;
        } else {
            var star = StarSystems.get(server).star(dim);
            int tick = server.getTickCount();
            long seed = star != null ? star.seed : 0L;
            int visited = dim == StarSystems.NEXUS ? VisitedPlanets.mask(player) : 0;
            if (star == null || star.kind == Kind.NONE) {
                sky = new Sky(dim.location().toString(), Kind.NONE, 0, 0, 0, seed, 0, false, visited);
            } else {
                boolean lifted = (star.kind.mainSequence() && star.mass < star.kind.mass * 0.98) ||
                        (star.liftedTick > 0 && tick - star.liftedTick <= 40);
                float suppression = star.suppressionTick > 0 && tick - star.suppressionTick <= 40 ?
                        star.suppression : 0f;
                sky = new Sky(dim.location().toString(), star.kind, (float) star.mass,
                        (float) star.temperature(), star.drawnScale(), seed, suppression, lifted, visited);
            }
        }
        if (!sky.equals(SENT.get(player.getUUID()))) {
            SENT.put(player.getUUID(), sky);
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), sky);
        }
    }

    public record Sky(String dimension, Kind kind, float mass, float temperature, float scale, long seed,
                      float suppression, boolean lifted, int visitedMask) {

        public static final Sky NONE = new Sky("", Kind.NONE, 0, 0, 0, 0, 0, false, 0);

        void write(FriendlyByteBuf buf) {
            buf.writeUtf(dimension);
            buf.writeEnum(kind);
            buf.writeFloat(mass);
            buf.writeFloat(temperature);
            buf.writeFloat(scale);
            buf.writeLong(seed);
            buf.writeFloat(suppression);
            buf.writeBoolean(lifted);
            buf.writeVarInt(visitedMask);
        }

        static Sky read(FriendlyByteBuf buf) {
            return new Sky(buf.readUtf(), buf.readEnum(Kind.class), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(), buf.readLong(), buf.readFloat(), buf.readBoolean(), buf.readVarInt());
        }

        static void handle(Sky message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> current = message);
            context.get().setPacketHandled(true);
        }
    }
}
