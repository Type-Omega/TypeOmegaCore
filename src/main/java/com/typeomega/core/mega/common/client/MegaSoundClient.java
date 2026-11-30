package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.TypeOmegaMegaSounds;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages active {@link MegaLoopSound} instances on the client and enforces
 * {@link MegaRenderConfig#megaSoundsEnabled()}.
 */
@OnlyIn(Dist.CLIENT)
public final class MegaSoundClient {

    private static final Map<BlockPos, MegaLoopSound> ACTIVE_LOOPS = new HashMap<>();

    private MegaSoundClient() {}

    /** Called by {@link MegaRenderer} for visible megastructures; starts the per-mega loop when running. */
    public static void observe(MegaMachine machine) {
        if (!MegaRenderConfig.megaSoundsEnabled() || !machine.isRunning()) return;
        BlockPos pos = machine.getPos();
        MegaLoopSound existing = ACTIVE_LOOPS.get(pos);
        if (existing != null && !existing.isStopped()) return;
        var event = TypeOmegaMegaSounds.loopFor(machine.shapeName());
        if (event == null) return;
        var sound = new MegaLoopSound(machine, event);
        ACTIVE_LOOPS.put(pos.immutable(), sound);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (Minecraft.getInstance().level == null) {
            ACTIVE_LOOPS.values().forEach(s -> Minecraft.getInstance().getSoundManager().stop(s));
            ACTIVE_LOOPS.clear();
            return;
        }
        ACTIVE_LOOPS.values().removeIf(MegaLoopSound::isStopped);
    }

    public static void onPlaySound(PlaySoundEvent event) {
        if (MegaRenderConfig.megaSoundsEnabled() || event.getSound() == null) return;
        var id = event.getSound().getLocation();
        if (TypeOmegaMod.MOD_ID.equals(id.getNamespace()) && id.getPath().startsWith("mega.")) {
            event.setSound(null);
        }
    }
}
