package com.typeomega.core.client.render.conduit;

import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.client.MegaRenderConfig;
import com.typeomega.lib.client.render.RenderStateGuard;
import com.typeomega.lib.client.render.ShaderPackBridge;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.List;

/**
 * // EN: Renders depth-tested camera-facing optical ribbons along a multiblock's structure paths (D-567 Wave 1).
 * // PT: Renderiza fitas ópticas billboard com depth-test ao longo das trilhas da estrutura do multibloco (D-567 Onda
 * 1).
 * // ZH: 沿多方块结构路径绘制带深度测试的面向相机光带（D-567 第一波）。
 */
@OnlyIn(Dist.CLIENT)
public final class StructureConduitRenderer {

    @Nullable
    private static ShaderInstance shader;
    private static final BufferBuilder SCRATCH = new BufferBuilder(64 * 1024);
    private static final Vector3f EYE = new Vector3f();
    private static final Vector3f TANGENT = new Vector3f();
    private static final Vector3f TO_EYE = new Vector3f();
    private static final Vector3f SIDE = new Vector3f();

    private StructureConduitRenderer() {}

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                TypeOmegaMod.id("structure_conduit"), DefaultVertexFormat.POSITION_COLOR_TEX),
                loaded -> shader = loaded);
    }

    public static void draw(StructureConduitData data, Matrix4f fieldView, Matrix4f projection,
                            double seconds, double distance, int phases, boolean active, float load, boolean preview) {
        if (shader == null || data == null) return;
        var quality = MegaRenderConfig.conduitQuality();
        if (quality == MegaRenderConfig.ConduitQuality.OFF) return;

        double maxDist = preview ? 512.0 : MegaRenderConfig.conduitDistance();
        float vis = preview ? 1.0f : StructureConduitData.visibility(distance, maxDist);
        if (vis <= 0.002f) return;

        if (Math.abs(fieldView.determinant()) < 1e-7f) return;
        new Matrix4f(fieldView).invert().transformPosition(EYE.set(0, 0, 0));

        int stride = StructureConduitData.stride(distance);
        if (quality == MegaRenderConfig.ConduitQuality.LOW) stride *= 2;
        int detail = (quality == MegaRenderConfig.ConduitQuality.HIGH && distance < 150.0) ? 1 : 0;
        float gain = (!preview && ShaderPackBridge.inUse()) ? 0.35f : 1.0f;

        try (var guard = RenderStateGuard.capture()) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

            shader.safeGetUniform("ProjMat").set(projection);
            shader.safeGetUniform("FieldViewMat").set(fieldView);
            shader.safeGetUniform("PhaseTime").set((float) seconds);
            shader.safeGetUniform("Load").set(load);
            shader.safeGetUniform("Detail").set(detail);
            shader.safeGetUniform("Gain").set(gain);

            drawGroup(data.arcs, 0, stride, vis, phases, active);
            drawGroup(data.feeds, 1, 1, vis, phases, active);
            drawGroup(data.channels, 2, 1, vis, phases, active);
            drawGroup(data.waves, 3, 1, vis, phases, active);
            shader.clear();
        }
    }

    private static void drawGroup(List<StructureConduitData.Path> paths, int kind, int stride,
                                  float vis, int phases, boolean active) {
        if (paths.isEmpty()) return;
        shader.safeGetUniform("Kind").set(kind);
        shader.apply();
        SCRATCH.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        for (var path : paths) {
            if (path.phase() > phases || (path.activeOnly() && !active)) continue;
            float[] c = path.color();
            float alpha = c[3] * vis * (active ? 1.0f : 0.45f);
            if (alpha <= 0.004f) continue;
            emitRibbon(path.points(), path.width(), c[0], c[1], c[2], alpha, stride);
        }
        var rendered = SCRATCH.end();
        if (rendered.drawState().vertexCount() > 0) {
            BufferUploader.draw(rendered);
        } else {
            rendered.release();
        }
    }

    private static void emitRibbon(List<float[]> points, float width, float r, float g, float b, float a, int stride) {
        float dist = 0.0f;
        int n = points.size();
        for (int i = 0; i < n - 1;) {
            int next = Math.min(n - 1, i + stride);
            float[] p0 = points.get(i);
            float[] p1 = points.get(next);
            TANGENT.set(p1[0] - p0[0], p1[1] - p0[1], p1[2] - p0[2]);
            float segLen = TANGENT.length();
            if (segLen < 1e-5f) {
                i = next;
                continue;
            }
            TO_EYE.set(EYE.x - p0[0], EYE.y - p0[1], EYE.z - p0[2]);
            SIDE.set(TANGENT).cross(TO_EYE);
            if (SIDE.lengthSquared() < 1e-9f) SIDE.set(0, 1, 0).cross(TANGENT);
            if (SIDE.lengthSquared() < 1e-9f) SIDE.set(1, 0, 0);
            SIDE.normalize(width);

            float stop = dist + segLen;
            SCRATCH.vertex(p0[0] - SIDE.x, p0[1] - SIDE.y, p0[2] - SIDE.z).color(r, g, b, a).uv(dist, -1.0f)
                    .endVertex();
            SCRATCH.vertex(p0[0] + SIDE.x, p0[1] + SIDE.y, p0[2] + SIDE.z).color(r, g, b, a).uv(dist, 1.0f)
                    .endVertex();
            SCRATCH.vertex(p1[0] + SIDE.x, p1[1] + SIDE.y, p1[2] + SIDE.z).color(r, g, b, a).uv(stop, 1.0f)
                    .endVertex();
            SCRATCH.vertex(p1[0] - SIDE.x, p1[1] - SIDE.y, p1[2] - SIDE.z).color(r, g, b, a).uv(stop, -1.0f)
                    .endVertex();
            dist = stop;
            i = next;
        }
    }
}
