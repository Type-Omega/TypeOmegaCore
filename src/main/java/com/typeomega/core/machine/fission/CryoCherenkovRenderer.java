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
 * // In-world opaque meshes (vessel, rods, rings) run at AFTER_BLOCK_ENTITIES so tempered glass never occludes the rods;
 * // the translucent Cherenkov volume/particles run at AFTER_TRANSLUCENT_BLOCKS (both skip BlockEntity frustum culling).
 * // Preview rendering (EMI/GuideME) runs both passes from DynamicRender.render() at full visibility.
 * // PT: Hook DynamicRender do núcleo 3D Crio-Cherenkov do Reator Criofíssil.
 * // Malhas opacas (vaso, hastes, anéis) rodam em AFTER_BLOCK_ENTITIES para o vidro temperado não ocultar as hastes;
 * // o volume/partículas translúcidos rodam em AFTER_TRANSLUCENT_BLOCKS (sem culling de BlockEntity).
 * // Prévias (EMI/GuideME) desenham ambos os passes em DynamicRender.render() com visibilidade total.
 * // ZH: 低温裂变反应堆 3D 切伦科夫核心渲染钩子。不透明网格（容器、控制棒、磁环）在 AFTER_BLOCK_ENTITIES 阶段绘制以避免钢化玻璃遮挡控制棒；
 * // 半透明切伦科夫体积/粒子在 AFTER_TRANSLUCENT_BLOCKS 阶段绘制（均避免视锥裁剪）。预览（EMI/GuideME）在 DynamicRender 中完整绘制。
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
        var stage = event.getStage();
        boolean drawMesh = stage == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
        boolean drawField = stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS;
        if ((!drawMesh && !drawField) || TRACKED.isEmpty()) {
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
            CryoCherenkovShaderPass.render(machine, partialTicks, poseStack, drawMesh, drawField);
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
        CryoCherenkovShaderPass.render(machine, partialTicks, poseStack, true, true);
    }
}
