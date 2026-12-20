package com.typeomega.core.mega.typezero;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.client.MegaRenderConfig;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** World-stage renderer for the R02 four-bank yard and projected dispatch atlas. */
public final class NationalDispatchCenterRenderer
                                                  extends
                                                  DynamicRender<NationalDispatchCenterMachine, NationalDispatchCenterRenderer> {

    public static final Codec<NationalDispatchCenterRenderer> CODEC = Codec.unit(NationalDispatchCenterRenderer::new);
    public static final DynamicRenderType<NationalDispatchCenterMachine, NationalDispatchCenterRenderer> TYPE = DynamicRenderManager
            .register(TypeOmegaMod.id("national_dispatch_center/render"), new DynamicRenderType<>(CODEC));

    private static final Set<NationalDispatchCenterMachine> TRACKED = ConcurrentHashMap.newKeySet();

    public static void track(NationalDispatchCenterMachine machine) {
        if (FMLEnvironment.dist == Dist.CLIENT && machine.getLevel() == Minecraft.getInstance().level) {
            TRACKED.add(machine);
        }
    }

    public static void untrack(NationalDispatchCenterMachine machine) {
        TRACKED.remove(machine);
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        var stage = event.getStage();
        boolean drawMesh = stage == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
        boolean drawFx = stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS;
        if ((!drawMesh && !drawFx) || TRACKED.isEmpty()) return;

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
            AABB bounds = bounds(pos, machine.getFrontFacing());
            int distance = MegaRenderConfig.conduitDistance();
            if (bounds.distanceToSqr(cam) > (double) distance * distance || !event.getFrustum().isVisible(bounds))
                continue;

            poseStack.pushPose();
            try {
                poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
                NationalDispatchCenterShaderPass.render(machine, partialTicks, poseStack, drawMesh, drawFx);
            } finally {
                poseStack.popPose();
            }
        }
    }

    @Override
    public DynamicRenderType<NationalDispatchCenterMachine, NationalDispatchCenterRenderer> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRender(NationalDispatchCenterMachine machine, Vec3 cameraPos) {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    @Override
    public boolean shouldRenderOffScreen(NationalDispatchCenterMachine machine) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 384;
    }

    @Override
    public AABB getRenderBoundingBox(NationalDispatchCenterMachine machine) {
        return bounds(machine.getPos(), machine.getFrontFacing());
    }

    static AABB bounds(BlockPos pos, Direction front) {
        // The solid foundation starts one cell below the controller. Bus tops reach author Z=29.222.
        Direction across = front.getCounterClockWise();
        var cornerA = pos.relative(across, -27).below();
        var cornerB = pos.relative(across, 27).relative(front.getOpposite(), 47).above(28);
        return new AABB(cornerA).minmax(new AABB(cornerB));
    }

    @Override
    public void render(NationalDispatchCenterMachine machine, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        // Do not overlay a controller item or a layer-sliced block-only EMI/JEI construction preview.
        if (machine.isFormed() && machine.getLevel() == Minecraft.getInstance().level) track(machine);
    }
}
