package com.typeomega.core.machine.fission;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;

/**
 * // EN: DynamicRender hook for the Cryo-Fissile Reactor's 3D Cryo-Cherenkov core (works in-world and in EMI preview).
 * // PT: Hook DynamicRender do núcleo 3D Crio-Cherenkov do Reator Criofíssil (funciona no mundo e na prévia do EMI).
 * // ZH: 低温裂变反应堆 3D 切伦科夫核心动态渲染钩子（支持世界内与 EMI 预览）。
 */
public final class CryoCherenkovRenderer extends DynamicRender<CryoFissileReactorMachine, CryoCherenkovRenderer> {

    public static final Codec<CryoCherenkovRenderer> CODEC = Codec.unit(CryoCherenkovRenderer::new);
    public static final DynamicRenderType<CryoFissileReactorMachine, CryoCherenkovRenderer> TYPE = DynamicRenderManager
            .register(TypeOmegaMod.id("cryo_fissile_reactor/render"),
                    new DynamicRenderType<>(CODEC));

    @Override
    public DynamicRenderType<CryoFissileReactorMachine, CryoCherenkovRenderer> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRender(CryoFissileReactorMachine machine, Vec3 cameraPos) {
        boolean inWorld = machine.getLevel() == net.minecraft.client.Minecraft.getInstance().level;
        return !inWorld || machine.isFormed();
    }

    @Override
    public boolean shouldRenderOffScreen(CryoFissileReactorMachine machine) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(CryoFissileReactorMachine machine) {
        var front = machine.getFrontFacing();
        var center = machine.getPos().offset(-front.getStepX() * 18, 20, -front.getStepZ() * 18);
        return new AABB(center).inflate(64);
    }

    @Override
    public void render(CryoFissileReactorMachine machine, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        boolean inWorld = machine.getLevel() == net.minecraft.client.Minecraft.getInstance().level;
        if (!inWorld || machine.isFormed()) {
            CryoCherenkovShaderPass.render(machine, partialTicks, poseStack);
        }
    }
}
