package com.typeomega.core.machine.fission;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.client.render.mesh.SculptedObjMesh;
import com.typeomega.lib.client.render.RenderStateGuard;
import com.typeomega.lib.client.render.ShaderPackBridge;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.IOException;

public final class CryoCherenkovShaderPass extends RenderType {

    @Nullable
    private static ShaderInstance shader;
    @Nullable
    private static ShaderInstance meshShader;

    private static final ResourceLocation VESSEL = TypeOmegaMod.id("models/obj/cryo_v2_vessel.obj");
    // EN: Leave 1/32 block between the raised rod caps and the vessel ceiling.
    // PT: Reserve 1/32 de bloco entre as hastes erguidas e o teto do vaso.
    // ZH: 升至顶端的控制棒与容器顶面之间保留 1/32 格间隙。
    private static final float ROD_TRAVEL = 5.5F - 1F / 32F;
    private static final ResourceLocation RODS = TypeOmegaMod.id("models/obj/cryo_v2_rods.obj");
    private static final ResourceLocation RING = TypeOmegaMod.id("models/obj/cryo_v2_ring.obj");
    private static final float[] RING_HEIGHTS = { -8.5F, -5, 2, 7.5F };
    private static final java.util.Map<CryoFissileReactorMachine, Long> STARTS = new java.util.WeakHashMap<>();

    private static final RenderType MESH_PASS = create("typeomega_cryo_mesh",
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL, VertexFormat.Mode.TRIANGLES, 131072, false, false,
            CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> meshShader))
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(false));

    private static final TransparencyStateShard SCATTERING = new TransparencyStateShard("cryo_scattering", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });

    private static final RenderType FIELD = create("typeomega_cryo_field",
            DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 262144, false, false,
            CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
                    .setTransparencyState(SCATTERING)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private static final float[] VOLUME_HALF_SIZE = { 4.9F, 9.5F, 4.9F };
    private static final int[][] VOLUME_FACES = {
            { 0, 2, 6, 4 }, { 1, 5, 7, 3 }, { 0, 4, 5, 1 },
            { 2, 3, 7, 6 }, { 0, 1, 3, 2 }, { 4, 6, 7, 5 }
    };

    private static final Vector3f P = new Vector3f();

    private CryoCherenkovShaderPass() {
        super("typeomega_cryo_unused", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 256,
                false, false, () -> {}, () -> {});
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                TypeOmegaMod.id("cryo_cherenkov"), DefaultVertexFormat.POSITION_COLOR_TEX), s -> shader = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                TypeOmegaMod.id("cryo_mesh"), DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), s -> meshShader = s);
    }

    public static void render(CryoFissileReactorMachine machine, float partialTicks, PoseStack poseStack,
                              boolean drawMesh, boolean drawField) {
        if ((drawField && shader == null) && !drawMesh) return;
        if (shader == null && meshShader == null) return;
        if (ShaderPackBridge.shadowPass()) return;
        Direction front = machine.getFrontFacing();
        double backX = -front.getStepX() * 18.0 + 0.5;
        double backZ = -front.getStepZ() * 18.0 + 0.5;

        poseStack.pushPose();
        poseStack.translate(backX, 20.0, backZ);
        Matrix4f fieldView = new Matrix4f(poseStack.last().pose());
        poseStack.popPose();
        if (Math.abs(fieldView.determinant()) < 1e-12F) return;

        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        long tick = machine.getLevel().getGameTime();
        boolean inWorld = machine.getLevel() == Minecraft.getInstance().level;
        if (!inWorld) {
            // EN: Preview scenes (EMI/GuideME) never set isActive(); show the live core at full visibility.
            // PT: Prévias (EMI/GuideME) nunca ligam isActive(); exibe o núcleo animado com visibilidade total.
            // ZH: 预览场景（EMI/GuideME）不会置位 isActive()；以完整可见度展示动态核心。
            float seconds = (float) ((System.nanoTime() / 1_000_000_000.0) % 1000.0);
            drawNow(fieldView, projection, seconds, 1.0F, 0.75F, drawMesh, drawField);
            return;
        }
        if (!machine.isActive()) STARTS.remove(machine);
        long elapsed = machine.isActive() ? tick - STARTS.computeIfAbsent(machine, key -> tick) : 0;
        float seconds = machine.isActive() ? (elapsed + partialTicks) / 20F : 0;
        float visibility = Math.min(1, seconds / 6);
        float load = Math.max(0.25F, Math.min(1.0F, (machine.getCoreTemp() - 300.0F) / 900.0F));
        if (ShaderPackBridge.inUse()) {
            // EN: Shader pack deferral runs after translucent blocks, so emit both passes together when deferred.
            // PT: Com shader pack, o adiamento roda após blocos translúcidos; emite os dois passes juntos uma vez.
            // ZH: 启用光影包时延迟渲染在半透明方块后执行，因此仅在 drawField 阶段合并绘制两个通道。
            if (drawField) {
                ShaderPackBridge.defer(() -> drawNow(fieldView, projection, seconds, visibility, load, true, true));
            }
        } else {
            drawNow(fieldView, projection, seconds, visibility, load, drawMesh, drawField);
        }
    }

    private static void drawNow(Matrix4f fieldView, Matrix4f projection, float seconds, float visibility,
                                float load, boolean drawMesh, boolean drawField) {
        Matrix4f inverse = new Matrix4f(fieldView).invert();
        Vector3f eye = inverse.transformPosition(new Vector3f());
        Vector3f right = inverse.transformDirection(new Vector3f(1, 0, 0)).normalize();
        Vector3f up = inverse.transformDirection(new Vector3f(0, 1, 0)).normalize();
        boolean ortho = Math.abs(projection.m33()) > 0.5F;

        try (var guard = RenderStateGuard.capture()) {
            if (drawMesh && meshShader != null) {
                meshShader.safeGetUniform("FieldViewMat").set(fieldView);
                meshShader.safeGetUniform("NormalMat").set(new Matrix3f(fieldView).invert().transpose());
                meshShader.safeGetUniform("PhaseTime").set(seconds);
                meshShader.safeGetUniform("ThermalLoad").set(load);
                meshShader.safeGetUniform("Active").set(visibility);
                SculptedObjMesh.get(VESSEL).draw(new Matrix4f(), new Matrix3f(), MESH_PASS);
                SculptedObjMesh.get(RODS).draw(new Matrix4f().translation(0, ROD_TRAVEL * visibility, 0),
                        new Matrix3f(), MESH_PASS);
                for (int i = 0; i < RING_HEIGHTS.length; i++) {
                    float angle = (i % 2 == 0 ? -1 : 1) * (i + 2) * 0.09F * seconds * visibility;
                    Matrix4f ring = new Matrix4f().translation(0, RING_HEIGHTS[i], 0).rotateY(angle);
                    SculptedObjMesh.get(RING).draw(ring, new Matrix3f(ring), MESH_PASS);
                }
            }
            if (!drawField || shader == null || visibility <= 0) return;
            shader.safeGetUniform("FieldViewMat").set(fieldView);
            shader.safeGetUniform("InverseFieldViewMat").set(inverse);
            shader.safeGetUniform("LocalEye").set(eye);
            shader.safeGetUniform("PhaseTime").set(seconds);
            shader.safeGetUniform("Visibility").set(visibility);
            shader.safeGetUniform("ThermalLoad").set(load);

            FIELD.setupRenderState();
            try {
                if (visibility > 0.5F) {
                    shader.safeGetUniform("Visibility").set((visibility * 2 - 1) * 0.42F);
                    shader.safeGetUniform("Kind").set(0);
                    BufferBuilder volume = begin();
                    volumeExitFaces(volume, eye, ortho);
                    BufferUploader.drawWithShader(volume.end());
                }
                shader.safeGetUniform("Visibility").set(visibility);
                shader.safeGetUniform("Kind").set(1);
                BufferBuilder buf = begin();
                for (int i = 0; i < 96; i++) {
                    float u = (seconds * 0.19F + i * 0.617F) % 1;
                    float x = (i % 2 == 0 ? -15 : 15) + (float) Math.sin(i * 34 + u) * u * 4;
                    P.set(x, 16.2F + u * 9, i % 4 < 2 ? 15 : -15);
                    billboard(buf, P, right, up, 2.5F, 0.66F, 0.73F, 0.96F, (1 - u) * 0.12F);
                }
                for (int i = 0; i < 170; i++) {
                    float angle = i * 3.8F + seconds * 0.7F;
                    float radius = i < 100 ? 4.6F : 6.65F;
                    float y = (i * 7.31F + seconds * (i < 100 ? 2 : 6)) % 18 - 9;
                    P.set(radius * (float) Math.sin(angle), y, radius * (float) Math.cos(angle));
                    billboard(buf, P, right, up, 0.18F, 0.45F, 0.76F, 1, 0.95F);
                }
                BufferUploader.drawWithShader(buf.end());
            } finally {
                FIELD.clearRenderState();
            }
        }
    }

    private static BufferBuilder begin() {
        BufferBuilder buf = Tesselator.getInstance().getBuilder();
        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        return buf;
    }

    private static void volumeExitFaces(BufferBuilder buf, Vector3f eye, boolean ortho) {
        for (int face = 0; face < VOLUME_FACES.length; face++) {
            int axis = face >> 1;
            int sign = (face & 1) == 0 ? -1 : 1;
            float eyeCoord = axis == 0 ? eye.x : (axis == 1 ? eye.y : eye.z);
            if (!ortho && sign * (eyeCoord - sign * VOLUME_HALF_SIZE[axis]) >= 0.0F) {
                continue;
            }
            for (int corner : VOLUME_FACES[face]) {
                float x = ((corner & 1) == 0 ? -1 : 1) * VOLUME_HALF_SIZE[0];
                float y = ((corner & 2) == 0 ? -1 : 1) * VOLUME_HALF_SIZE[1];
                float z = ((corner & 4) == 0 ? -1 : 1) * VOLUME_HALF_SIZE[2];
                buf.vertex(x, y, z).color(1.0F, 1.0F, 1.0F, 1.0F).uv(0.0F, 0.0F).endVertex();
            }
        }
    }

    private static void billboard(BufferBuilder buf, Vector3f center, Vector3f right, Vector3f up,
                                  float radius, float r, float g, float b, float a) {
        for (int i = 0; i < 4; i++) {
            float u = (i == 0 || i == 3) ? -1.0F : 1.0F;
            float v = (i < 2) ? -1.0F : 1.0F;
            buf.vertex(
                    center.x + (right.x * u + up.x * v) * radius,
                    center.y + (right.y * u + up.y * v) * radius,
                    center.z + (right.z * u + up.z * v) * radius)
                    .color(r, g, b, a)
                    .uv(u, v)
                    .endVertex();
        }
    }
}
