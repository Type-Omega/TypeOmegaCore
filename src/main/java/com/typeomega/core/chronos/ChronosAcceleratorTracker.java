package com.typeomega.core.chronos;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.typeomega.core.TypeOmegaMod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Tracks active Chronos Bottle boosts across server levels and executes extra block-entity ticks
 * at the end of each server tick without freezing the main loop.
 */
@Mod.EventBusSubscriber(modid = TypeOmegaMod.MOD_ID)
public final class ChronosAcceleratorTracker {

    private static final Map<ResourceKey<Level>, Map<BlockPos, ActiveBoost>> ACTIVE = new HashMap<>();
    private static boolean ticking = false;

    private ChronosAcceleratorTracker() {}

    public static final class ActiveBoost {
        public int multiplier;
        public int ticksRemaining;

        ActiveBoost(int multiplier, int ticksRemaining) {
            this.multiplier = multiplier;
            this.ticksRemaining = ticksRemaining;
        }
    }

    /**
     * Gets the current active multiplier at {@code pos}, or 1 if not boosted.
     */
    public static int getCurrentMultiplier(ServerLevel level, BlockPos pos) {
        Map<BlockPos, ActiveBoost> map = ACTIVE.get(level.dimension());
        if (map == null) {
            return 1;
        }
        ActiveBoost boost = map.get(pos);
        return boost == null ? 1 : boost.multiplier;
    }

    /**
     * Sets or refreshes an active boost at {@code pos} for {@code durationTicks}.
     */
    public static void applyBoost(ServerLevel level, BlockPos pos, int multiplier, int durationTicks) {
        ACTIVE.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(pos.immutable(), new ActiveBoost(multiplier, durationTicks));
    }

    public static void clearAll() {
        ACTIVE.clear();
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE.isEmpty() || ticking) {
            return;
        }
        MinecraftServer server = event.getServer();
        ticking = true;
        try {
            Iterator<Map.Entry<ResourceKey<Level>, Map<BlockPos, ActiveBoost>>> dimIt = ACTIVE.entrySet().iterator();
            while (dimIt.hasNext()) {
                Map.Entry<ResourceKey<Level>, Map<BlockPos, ActiveBoost>> dimEntry = dimIt.next();
                ServerLevel level = server.getLevel(dimEntry.getKey());
                if (level == null) {
                    dimIt.remove();
                    continue;
                }
                Map<BlockPos, ActiveBoost> boosts = dimEntry.getValue();
                Iterator<Map.Entry<BlockPos, ActiveBoost>> it = boosts.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<BlockPos, ActiveBoost> entry = it.next();
                    BlockPos pos = entry.getKey();
                    ActiveBoost boost = entry.getValue();
                    if (--boost.ticksRemaining <= 0 || !level.isLoaded(pos)) {
                        it.remove();
                        continue;
                    }
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be == null || be.isRemoved()) {
                        it.remove();
                        continue;
                    }
                    tickBlockEntityExtra(level, pos, be, boost.multiplier - 1);
                }
                if (boosts.isEmpty()) {
                    dimIt.remove();
                }
            }
        } finally {
            ticking = false;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void tickBlockEntityExtra(
            ServerLevel level, BlockPos pos, T be, int extraTicks) {
        if (extraTicks <= 0) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        BlockEntityTicker<T> ticker = (BlockEntityTicker<T>) state.getTicker(level, be.getType());
        if (ticker == null) {
            return;
        }
        for (int i = 0; i < extraTicks; i++) {
            if (be.isRemoved()) {
                return;
            }
            ticker.tick(level, pos, state, be);
        }
    }
}
