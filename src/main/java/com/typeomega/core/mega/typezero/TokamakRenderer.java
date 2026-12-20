package com.typeomega.core.mega.typezero;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.client.render.mesh.TypeZeroScene;
import com.typeomega.core.mega.common.client.MegaRenderConfig;
import com.typeomega.lib.client.render.ShaderPackBridge;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Opaque hardware is present when formed; only an operating recipe lights and rotates the plasma. */
public final class TokamakRenderer extends DynamicRender<TokamakMachine, TokamakRenderer> {

    private static final Codec<TokamakRenderer> CODEC = Codec.unit(TokamakRenderer::new);
    public static final DynamicRenderType<TokamakMachine, TokamakRenderer> TYPE = DynamicRenderManager.register(
            TypeOmegaMod.id("tokamak_hv/render"), new DynamicRenderType<>(CODEC));
    private static final Set<TokamakMachine> TRACKED = ConcurrentHashMap.newKeySet();

    static void track(TokamakMachine machine) {
        if (machine.getLevel() == Minecraft.getInstance().level) TRACKED.add(machine);
    }

    static void untrack(TokamakMachine machine) {
        TRACKED.remove(machine);
    }

    @Override
    public DynamicRenderType<TokamakMachine, TokamakRenderer> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRenderOffScreen(TokamakMachine machine) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(TokamakMachine machine) {
        var center = machine.getPos().relative(machine.getFrontFacing().getOpposite(), 23).above(12);
        return new AABB(center).inflate(24, 16, 24);
    }

    @Override
    public void render(TokamakMachine machine, float partial, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (machine.isFormed()) track(machine);
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        boolean hardware = event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
        if ((!hardware && event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) ||
                TRACKED.isEmpty())
            return;
        var level = Minecraft.getInstance().level;
        if (level == null) {
            TRACKED.clear();
            return;
        }
        if (!MegaRenderConfig.modelOverlayEnabled() || ShaderPackBridge.shadowPass()) return;
        boolean fx = MegaRenderConfig.conduitQuality() != MegaRenderConfig.ConduitQuality.OFF;
        var camera = event.getCamera().getPosition();
        var pose = event.getPoseStack();
        for (var it = TRACKED.iterator(); it.hasNext();) {
            var machine = it.next();
            if (machine.isInValid() || machine.getLevel() != level || !machine.isFormed()) {
                it.remove();
                continue;
            }
            if (!hardware && (!fx || !machine.getRecipeLogic().isWorking())) continue;
            var pos = machine.getPos();
            var center = pos.relative(machine.getFrontFacing().getOpposite(), 23).above(12);
            if (camera.distanceToSqr(Vec3.atCenterOf(center)) > 256.0 * 256.0 ||
                    !event.getFrustum().isVisible(new AABB(center).inflate(24, 16, 24)))
                continue;
            pose.pushPose();
            try {
                pose.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
                float frame = 1 + ((level.getGameTime() % 100) + event.getPartialTick()) * 1.2f;
                TypeZeroScene.draw(Tokamak.ID, pose, machine.getFrontFacing(), level, pos, frame, fx,
                        part -> hardware != part.equals("plasma"));
            } finally {
                pose.popPose();
            }
        }
    }
}
