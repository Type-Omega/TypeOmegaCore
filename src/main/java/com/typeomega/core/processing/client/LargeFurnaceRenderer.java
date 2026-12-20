package com.typeomega.core.processing.client;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.client.MegaRenderConfig;
import com.typeomega.lib.client.render.ShaderPackBridge;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class LargeFurnaceRenderer extends DynamicRender<WorkableElectricMultiblockMachine, LargeFurnaceRenderer> {

    public static final DynamicRenderType<WorkableElectricMultiblockMachine, LargeFurnaceRenderer> TYPE = DynamicRenderManager
            .register(TypeOmegaMod.id("large_furnace/render"),
                    new DynamicRenderType<>(Codec.unit(LargeFurnaceRenderer::new)));
    private static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");
    private static final int CYCLE_TICKS = 100;
    private static final int RANGE = 64;

    @Override
    public DynamicRenderType<WorkableElectricMultiblockMachine, LargeFurnaceRenderer> getType() {
        return TYPE;
    }

    @Override
    public int getViewDistance() {
        return RANGE;
    }

    @Override
    public AABB getRenderBoundingBox(WorkableElectricMultiblockMachine machine) {
        var frame = Frame.of(machine);
        var p0 = frame.position(new FurnaceHeaters.Point(0, 0, 0));
        var p1 = frame.position(new FurnaceHeaters.Point(17, 7, 8));
        return new AABB(p0.x(), p0.y(), p0.z(), p1.x(), p1.y(), p1.z()).move(machine.getPos());
    }

    @Override
    public void render(WorkableElectricMultiblockMachine machine, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        var level = machine.getLevel();
        if (!machine.isFormed() || level == null || ShaderPackBridge.shadowPass() ||
                MegaRenderConfig.conduitQuality() == MegaRenderConfig.ConduitQuality.OFF)
            return;

        // EN: A world-clock front keeps moving through consecutive recipes; WAITING/SUSPEND are cold.
        // PT: O relógio do mundo mantém a frente entre receitas seguidas; WAITING/SUSPEND ficam frios.
        // ZH: 世界时钟使光带连续运动；等待与暂停时不发光。
        var frame = Frame.of(machine);
        float phase = (Math.floorMod(level.getGameTime(), CYCLE_TICKS) + partialTick) / CYCLE_TICKS;
        float front = 17.0f * phase;
        boolean heating = machine.getRecipeLogic().isWorking();
        var pose = poseStack.last();
        var vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        drawFaces(FurnaceHeaters.FACES, vertices, pose, frame, heating, front, packedLight, packedOverlay);
        for (var duct : FurnaceDucts.DUCTS) {
            if (isClear(level, machine.getPos(), frame, duct)) {
                drawFaces(duct.faces(), vertices, pose, frame, false, front, packedLight, packedOverlay);
            }
        }
    }

    private static boolean isClear(Level level, BlockPos machinePos, Frame frame, FurnaceDucts.Duct duct) {
        for (var cell : duct.clearance()) {
            var p = frame.position(cell);
            var pos = BlockPos.containing(p.x(), p.y(), p.z()).offset(machinePos);
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).isAir()) return false;
        }
        return true;
    }

    private static void drawFaces(List<FurnaceHeaters.Face> faces, VertexConsumer vertices, PoseStack.Pose pose,
                                  Frame frame, boolean heating, float front, int packedLight, int packedOverlay) {
        for (var face : faces) {
            var normal = frame.direction(face.normal());
            boolean hot = heating && face.filament();
            int light = hot ? LightTexture.FULL_BRIGHT : packedLight;
            int left = hot ? heatColor(face.a().x(), front) : face.rgb();
            int right = hot ? heatColor(face.c().x(), front) : face.rgb();
            draw(vertices, pose, frame, face.a(), normal, left, light, packedOverlay);
            draw(vertices, pose, frame, face.b(), normal, left, light, packedOverlay);
            draw(vertices, pose, frame, face.c(), normal, right, light, packedOverlay);
            draw(vertices, pose, frame, face.d(), normal, right, light, packedOverlay);
        }
    }

    private static int heatColor(float x, float front) {
        float d = (x - front) / 2.2f;
        float h = (float) Math.exp(-(d * d));
        return ((144 + Math.round(108 * h)) << 16) | ((36 + Math.round(140 * h)) << 8) | (9 + Math.round(65 * h));
    }

    private static void draw(VertexConsumer out, PoseStack.Pose pose, Frame frame, FurnaceHeaters.Point local,
                             FurnaceHeaters.Point n, int rgb, int light, int overlay) {
        var p = frame.position(local);
        out.vertex(pose.pose(), p.x(), p.y(), p.z()).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255)
                .uv(0.5f, 0.5f).overlayCoords(overlay).uv2(light)
                .normal(pose.normal(), n.x(), n.y(), n.z()).endVertex();
    }

    private record Frame(Direction width, Direction height, Direction depth) {

        private static Frame of(WorkableElectricMultiblockMachine machine) {
            Direction front = machine.getFrontFacing(), up = machine.getUpwardsFacing();
            boolean flipped = machine.isFlipped();
            return new Frame(RelativeDirection.LEFT.getRelative(front, up, flipped),
                    RelativeDirection.UP.getRelative(front, up, flipped),
                    RelativeDirection.BACK.getRelative(front, up, flipped));
        }

        private FurnaceHeaters.Point position(FurnaceHeaters.Point p) {
            var offset = direction(new FurnaceHeaters.Point(p.x() - 8.5f, p.y() - 1.5f, p.z() - 0.5f));
            return new FurnaceHeaters.Point(offset.x() + 0.5f, offset.y() + 0.5f, offset.z() + 0.5f);
        }

        private FurnaceHeaters.Point direction(FurnaceHeaters.Point p) {
            return new FurnaceHeaters.Point(
                    width.getStepX() * p.x() + height.getStepX() * p.y() + depth.getStepX() * p.z(),
                    width.getStepY() * p.x() + height.getStepY() * p.y() + depth.getStepY() * p.z(),
                    width.getStepZ() * p.x() + height.getStepZ() * p.y() + depth.getStepZ() * p.z());
        }
    }
}
