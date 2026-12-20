package com.typeomega.core.mega.typezero;

import com.mojang.blaze3d.vertex.PoseStack;
import com.typeomega.core.client.render.mesh.TypeZeroScene;
import com.typeomega.core.mega.common.client.MegaRenderConfig;

/** The supported artwork replaces the old dish/beam pass. No tracked-world state is kept on the client. */
final class CosmodromeShaderPass {

    private CosmodromeShaderPass() {}

    static void render(CosmodromeMachine machine, float partialTicks, PoseStack pose) {
        if (!MegaRenderConfig.modelOverlayEnabled()) return;
        var world = machine.getLevel();
        if (world == null) return;
        long start = machine.launchTick();
        boolean armed = start == CosmodromeMachine.NOT_LAUNCHED;
        float frame = CosmodromeMachine.visualFrame(start, world.getGameTime(), partialTicks);
        boolean flying = !armed && frame > 0;
        boolean effects = MegaRenderConfig.conduitQuality() != MegaRenderConfig.ConduitQuality.OFF;
        TypeZeroScene.draw(Cosmodrome.ID, pose, machine.getFrontFacing(), world, machine.getPos(),
                frame, effects, part -> switch (part) {
                    case "vehicle" -> armed || flying;
                    case "flame" -> flying && effects && frame >= 21f;
                    default -> true;
                });
    }
}
