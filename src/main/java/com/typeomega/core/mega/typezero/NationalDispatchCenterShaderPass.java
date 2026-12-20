package com.typeomega.core.mega.typezero;

import com.mojang.blaze3d.vertex.PoseStack;
import com.typeomega.core.client.render.mesh.TypeZeroScene;
import com.typeomega.core.mega.common.client.MegaRenderConfig;
import com.typeomega.lib.client.render.ShaderPackBridge;

import java.util.function.Predicate;

/** Draws only the exported R02 groups: physical bus/projector in idle, a logical atlas and routed pulses on work. */
public final class NationalDispatchCenterShaderPass {

    private static final Predicate<String> HARDWARE = name -> name.equals("bus") || name.equals("lens");
    private static final Predicate<String> PROJECTION = HARDWARE.negate();

    private NationalDispatchCenterShaderPass() {}

    public static void render(NationalDispatchCenterMachine machine, float partialTick, PoseStack poseStack,
                              boolean hardware, boolean projection) {
        var level = machine.getLevel();
        if (level == null || ShaderPackBridge.shadowPass() || !MegaRenderConfig.modelOverlayEnabled()) return;
        boolean effects = MegaRenderConfig.conduitQuality() != MegaRenderConfig.ConduitQuality.OFF;
        // 120 frame intervals at 24 fps; modulo before float conversion keeps the clock precise in older worlds.
        float frame = 1f + ((Math.floorMod(level.getGameTime(), 100L) + partialTick) * 1.2f);
        if (hardware) {
            TypeZeroScene.draw(NationalDispatchCenter.ID, poseStack, machine.getFrontFacing(), level, machine.getPos(),
                    frame, effects, HARDWARE);
        }
        if (projection && effects && machine.getRecipeLogic().isWorking()) {
            TypeZeroScene.draw(NationalDispatchCenter.ID, poseStack, machine.getFrontFacing(), level, machine.getPos(),
                    frame, true, PROJECTION);
        }
    }
}
