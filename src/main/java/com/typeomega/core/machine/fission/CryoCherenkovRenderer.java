package com.typeomega.core.machine.fission;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * // EN: DynamicRender hook for the Cryo-Fissile Reactor's 3D Cryo-Cherenkov core.
 * // In-world rendering runs from RenderLevelStageEvent (no BlockEntity frustum culling when climbing above Y=-44).
 * // Preview rendering (EMI/GuideME) runs from DynamicRender.render() at full visibility.
 * // PT: Hook DynamicRender do núcleo 3D Crio-Cherenkov do Reator Criofíssil.
 * // No mundo, desenha pelo RenderLevelStageEvent (sem culling de BlockEntity ao subir acima de Y=-44).
 * // Na prévia (EMI/GuideME), desenha pelo DynamicRender.render() com visibilidade total.
 * // ZH: 低温裂变反应堆 3D 切伦科夫核心渲染钩子。世界内由 RenderLevelStageEvent 绘制以防视锥裁剪，预览（EMI/GuideME）由 DynamicRender 绘制。
 */
public final class CryoCherenkovRenderer extends DynamicRender<CryoFissileReactorMachine, CryoCherenkovRenderer> {

    public static final Codec<CryoCherenkovRenderer> CODEC = Codec.unit(CryoCherenkovRenderer::new);
    public static final DynamicRenderType<CryoFissileReactorMachine, CryoCherenkovRenderer> TYPE = DynamicRenderManager
            .register(TypeOmegaMod.id("cryo_fissile_reactor/render"),
                    new DynamicRenderType<>(CODEC));

    private static final Set<CryoFissileReactorMachine> TRACKED = ConcurrentHashMap.newKeySet();

    public static void track(CryoFissileReactorMachine machine) {
        if (FMLEnvironment.dist == Dist.CLIENT && machine.getLevel() == Minecraft.getInstance().level) {
            TRACKED.add(machine);
        }
    }

    public static void untrack(CryoFissileReactorMachine machine) {
        TRACKED.remove(machine);
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || TRACKED.isEmpty()) {
            return;
        }
        var mc = Minecraft.getInstance();
        if (mc.level == null) {
            TRACKED.clear();
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        float partialTicks = event.getPartialTick();

        var it = TRACKED.iterator();
        while (it.hasNext()) {
            var machine = it.next();
            if (machine.isInValid() || machine.getLevel() != mc.level || !machine.isFormed()) {
                it.remove();
                continue;
            }
            BlockPos pos = machine.getPos();
            if (cam.distanceToSqr(Vec3.atCenterOf(pos)) > 256.0 * 256.0) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
            CryoCherenkovShaderPass.render(machine, partialTicks, poseStack);
            poseStack.popPose();
        }
    }

    @Override
    public DynamicRenderType<CryoFissileReactorMachine, CryoCherenkovRenderer> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRender(CryoFissileReactorMachine machine, Vec3 cameraPos) {
        return FMLEnvironment.dist == Dist.CLIENT;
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
        boolean inWorld = machine.getLevel() == Minecraft.getInstance().level;
        if (inWorld) {
            if (machine.isFormed()) {
                track(machine);
            }
            // In-world rendering is drawn from onRenderLevelStage to avoid BlockEntity frustum culling.
            return;
        }
        CryoCherenkovShaderPass.render(machine, partialTicks, poseStack);
    }
}
