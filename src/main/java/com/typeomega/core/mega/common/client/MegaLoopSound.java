package com.typeomega.core.mega.common.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.typeomega.core.mega.common.MegaMachine;

/**
 * Continuous per-megastructure working loop bound to a formed {@link MegaMachine} controller position.
 */
@OnlyIn(Dist.CLIENT)
public final class MegaLoopSound extends AbstractTickableSoundInstance {

    private final MegaMachine machine;

    public MegaLoopSound(MegaMachine machine, SoundEvent event) {
        super(event, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.machine = machine;
        this.x = machine.getPos().getX() + 0.5;
        this.y = machine.getPos().getY() + 0.5;
        this.z = machine.getPos().getZ() + 0.5;
        this.looping = true;
        this.delay = 0;
        // EN: Minecraft scales linear attenuation radius as 16 * volume (up to ~72 blocks at 4.5); cap audible gain via
        // config.
        // PT: O Minecraft escala o raio de atenuação linear como 16 * volume; o ganho audível fica limitado pela
        // config.
        // ZH: Minecraft 按 16 * volume 缩放线性衰减半径；实际可听音量由客户端配置控制。
        this.volume = MegaRenderConfig.megaLoopVolume();
        this.pitch = 1.0f;
        this.attenuation = Attenuation.LINEAR;
    }

    @Override
    public void tick() {
        if (!MegaRenderConfig.megaSoundsEnabled() || machine.isInValid() || !machine.isRunning() ||
                machine.getLevel() == null) {
            stop();
            return;
        }
        this.volume = MegaRenderConfig.megaLoopVolume();
    }
}
