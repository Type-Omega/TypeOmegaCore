package com.typeomega.core.mega.typezero;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.AABB;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;

/** R02: draw once through the machine BER; bounds include the entire one-shot survey animation. */
public final class CosmodromeRenderer extends DynamicRender<CosmodromeMachine, CosmodromeRenderer> {

    public static final Codec<CosmodromeRenderer> CODEC = Codec.unit(CosmodromeRenderer::new);
    public static final DynamicRenderType<CosmodromeMachine, CosmodromeRenderer> TYPE = DynamicRenderManager
            .register(TypeOmegaMod.id("cosmodrome/render"), new DynamicRenderType<>(CODEC));

    @Override
    public DynamicRenderType<CosmodromeMachine, CosmodromeRenderer> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRenderOffScreen(CosmodromeMachine machine) {
        // The tower can be visible while the controller's 16-block render section is not.
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(CosmodromeMachine machine) {
        // Centre on the shaft, not K (25 blocks away); works identically in all four orientations.
        var axis = machine.getPos().relative(machine.getFrontFacing().getOpposite(), 25);
        return new AABB(axis.getX() - 26, axis.getY() - 12, axis.getZ() - 26,
                axis.getX() + 27, axis.getY() + 99, axis.getZ() + 27);
    }

    @Override
    public void render(CosmodromeMachine machine, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (machine.isFormed() && machine.getLevel() != null) {
            CosmodromeShaderPass.render(machine, partialTicks, poseStack);
        }
    }
}
