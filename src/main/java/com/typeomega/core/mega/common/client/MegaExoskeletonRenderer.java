package com.typeomega.core.mega.common.client;

import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.MegaFxSource;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.model.MegaExoskeletonData;
import com.typeomega.core.mega.nidavellir.NidavellirRegia;
import com.typeomega.core.mega.nidavellir.NidavellirVisualCycle;
import com.typeomega.lib.client.render.RenderStateGuard;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * // EN: Instanced GPU renderer for TOMM v2 exoskeleton overlays (D-567 Wave 2). Uses RenderStateGuard and LOD0/LOD1.
 * // PT: Renderizador GPU instanciado para exoesqueletos TOMM v2 (D-567 Onda 2). Usa RenderStateGuard e LOD0/LOD1.
 * // ZH: TOMM v2 外骨骼实例化 GPU 渲染器（D-567 第二波）。使用 RenderStateGuard 与 LOD0/LOD1。
 */
@OnlyIn(Dist.CLIENT)
public final class MegaExoskeletonRenderer {

    public static final double MAX_DISTANCE = 512.0;
    public static final double LOD1_DISTANCE = 220.0;
    private static final int BATCH = 32;

    @Nullable
    private static ShaderInstance shader;
    private static int partsUniform = -1;
    private static final Map<String, GpuExoskeleton> MODELS = new HashMap<>();
    private static final FloatBuffer MATRIX_SCRATCH = MemoryUtil.memAllocFloat(BATCH * 16);

    private static final class GpuMesh implements AutoCloseable {

        final int vao, vbo, ebo0, ebo1;
        final int count0, count1;
        final Vector3f min, max;

        GpuMesh(MegaExoskeletonData.Mesh src) {
            min = new Vector3f(src.min()[0], src.min()[1], src.min()[2]);
            max = new Vector3f(src.max()[0], src.max()[1], src.max()[2]);
            count0 = src.lod0Indices().length;
            count1 = src.lod1Indices().length;
            vao = GlStateManager._glGenVertexArrays();
            vbo = GlStateManager._glGenBuffers();
            ebo0 = GlStateManager._glGenBuffers();
            ebo1 = count1 > 0 ? GlStateManager._glGenBuffers() : 0;

            GlStateManager._glBindVertexArray(vao);
            uploadBytes(GL15.GL_ARRAY_BUFFER, vbo, src.vertexBytes());
            uploadInts(ebo0, src.lod0Indices());

            GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 28, 0L);
            GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, 28, 12L);
            GL20.glVertexAttribPointer(2, 4, GL11.GL_UNSIGNED_BYTE, true, 28, 20L);
            GL20.glVertexAttribPointer(3, 3, GL11.GL_BYTE, true, 28, 24L);
            for (int i = 0; i < 4; i++) GL20.glEnableVertexAttribArray(i);

            if (ebo1 != 0) {
                uploadInts(ebo1, src.lod1Indices());
            }
            GlStateManager._glBindVertexArray(0);
        }

        private static void uploadBytes(int target, int buffer, byte[] data) {
            ByteBuffer buf = MemoryUtil.memAlloc(data.length);
            try {
                buf.put(data).flip();
                GlStateManager._glBindBuffer(target, buffer);
                GL15.glBufferData(target, buf, GL15.GL_STATIC_DRAW);
            } finally {
                MemoryUtil.memFree(buf);
            }
        }

        private static void uploadInts(int buffer, int[] indices) {
            IntBuffer buf = MemoryUtil.memAllocInt(indices.length);
            try {
                buf.put(indices).flip();
                GlStateManager._glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, buffer);
                GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, buf, GL15.GL_STATIC_DRAW);
            } finally {
                MemoryUtil.memFree(buf);
            }
        }

        void drawInstanced(boolean useLod1, int instances) {
            int ebo = (useLod1 && ebo1 != 0) ? ebo1 : ebo0;
            int count = (useLod1 && ebo1 != 0) ? count1 : count0;
            GlStateManager._glBindVertexArray(vao);
            GlStateManager._glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, ebo);
            GL31.glDrawElementsInstanced(GL11.GL_TRIANGLES, count, GL11.GL_UNSIGNED_INT, 0L, instances);
        }

        @Override
        public void close() {
            GlStateManager._glDeleteVertexArrays(vao);
            GlStateManager._glDeleteBuffers(vbo);
            GlStateManager._glDeleteBuffers(ebo0);
            if (ebo1 != 0) GlStateManager._glDeleteBuffers(ebo1);
        }
    }

    private static final class GpuExoskeleton implements AutoCloseable {

        final MegaExoskeletonData data;
        final List<GpuMesh> meshes;
        final Matrix4f[] nodeWorlds;
        final int[] counts;
        final Matrix4f[][] batches;

        GpuExoskeleton(MegaExoskeletonData data) {
            this.data = data;
            this.meshes = new ArrayList<>(data.meshes.size());
            for (var m : data.meshes) this.meshes.add(new GpuMesh(m));
            int n = data.nodes.size();
            this.nodeWorlds = new Matrix4f[n];
            for (int i = 0; i < n; i++) this.nodeWorlds[i] = new Matrix4f();
            this.counts = new int[data.meshes.size()];
            this.batches = new Matrix4f[data.meshes.size()][Math.max(1, n)];
        }

        @Override
        public void close() {
            meshes.forEach(GpuMesh::close);
        }
    }

    private MegaExoskeletonRenderer() {}

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                TypeOmegaMod.id("mega_exoskeleton"), DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), loaded -> {
                    shader = loaded;
                    partsUniform = GL20.glGetUniformLocation(loaded.getId(), "Parts[0]");
                });
    }

    public static void closeAll() {
        MODELS.values().forEach(GpuExoskeleton::close);
        MODELS.clear();
    }

    public static void draw(MegaMachine m, Vec3 pivot, Matrix3f axes, MegaMotion motion, PoseStack pose, Vec3 cam,
                            Matrix4f projection, @Nullable Frustum frustum, double seconds, float exposure) {
        var pivotView = new Matrix4f(pose.last().pose())
                .translate((float) (pivot.x - cam.x), (float) (pivot.y - cam.y), (float) (pivot.z - cam.z));
        draw((MegaFxSource) m, pivotView, axes, motion, projection, seconds, cam.distanceTo(pivot), exposure, false);
    }

    public static void draw(MegaFxSource m, Matrix4f pivotView, Matrix3f axes, @Nullable MegaMotion motion,
                            Matrix4f projection, double seconds, double distance, float exposure, boolean preview) {
        if (shader == null || partsUniform < 0 || !MegaRenderConfig.modelOverlayEnabled()) return;
        var data = MegaExoskeletonData.get(m.shapeName());
        if (data == null) return;

        if (!preview && distance > MAX_DISTANCE) return;
        boolean useLod1 = !preview && distance > LOD1_DISTANCE;

        var gpu = MODELS.get(m.shapeName());
        if (gpu == null) {
            try (var guard = RenderStateGuard.capture()) {
                gpu = new GpuExoskeleton(data);
                MODELS.put(m.shapeName(), gpu);
            }
        }
        Arrays.fill(gpu.counts, 0);

        int phases = Math.max(1, m.phases());
        var regiaCycle = m instanceof NidavellirVisualCycle.Source source ?
                source.regiaCycle(net.minecraft.client.Minecraft.getInstance().getFrameTime()) : null;
        double animSeconds = regiaCycle != null ? regiaCycle.seconds() :
                ((preview || m.isRunning()) ? seconds : 0.0);
        int pulsarIndex = NidavellirRegia.PULSAR_NODE;
        boolean special = NidavellirPulsarPass.canDraw(m.shapeName()) && data.nodes.size() == pulsarIndex + 1 &&
                data.nodes.get(pulsarIndex).mesh() == pulsarIndex &&
                data.nodes.get(pulsarIndex).phase() <= phases;
        Matrix4f pulsar = null;
        var q = new Quaternionf();
        var shift = new Vector3f();
        var identity = new Matrix4f();

        for (int i = 0; i < data.nodes.size(); i++) {
            var node = data.nodes.get(i);
            var world = gpu.nodeWorlds[i];
            world.set(node.parent() < 0 ? identity : gpu.nodeWorlds[node.parent()]);
            world.translate(node.pos()[0], node.pos()[1], node.pos()[2])
                    .rotate(q.set(node.rot()[0], node.rot()[1], node.rot()[2], node.rot()[3]))
                    .scale(node.scale()[0], node.scale()[1], node.scale()[2]);

            if (node.track() != null && motion != null) {
                var tr = motion.tracks.get(node.track());
                if (tr != null) {
                    tr.at(animSeconds, q, shift);
                    world.translate(shift).rotate(q);
                }
            }
            if (node.mesh() < 0 || node.mesh() >= gpu.meshes.size() || node.phase() > phases) continue;
            if (special && i == pulsarIndex) {
                pulsar = world;
                continue;
            }
            int meshIdx = node.mesh();
            gpu.batches[meshIdx][gpu.counts[meshIdx]++] = world;
        }

        var modelView = new Matrix4f(pivotView).mul(new Matrix4f().set(axes));

        try (var guard = RenderStateGuard.capture()) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.disableCull();

            shader.safeGetUniform("ModelViewMat").set(modelView);
            shader.safeGetUniform("ProjMat").set(projection);
            shader.safeGetUniform("NormalToWorld").set(axes);
            shader.safeGetUniform("Exposure").set(exposure);
            shader.safeGetUniform("PhaseTime").set((float) (seconds % 3600.0));
            shader.safeGetUniform("Load").set(preview ? 0.85f : (m.isRunning() ? 1.0f : 0.25f));
            shader.apply();

            for (int meshIdx = 0; meshIdx < gpu.meshes.size(); meshIdx++) {
                int count = gpu.counts[meshIdx];
                if (count == 0) continue;
                var mesh = gpu.meshes.get(meshIdx);
                for (int offset = 0; offset < count; offset += BATCH) {
                    int batchSize = Math.min(BATCH, count - offset);
                    MATRIX_SCRATCH.clear();
                    for (int k = 0; k < batchSize; k++) {
                        gpu.batches[meshIdx][offset + k].get(k * 16, MATRIX_SCRATCH);
                    }
                    MATRIX_SCRATCH.limit(batchSize * 16);
                    GL20.glUniformMatrix4fv(partsUniform, false, MATRIX_SCRATCH);
                    mesh.drawInstanced(useLod1, batchSize);
                }
            }
            shader.clear();
            if (pulsar != null) {
                var pulsarView = new Matrix4f(modelView).mul(pulsar);
                var pulsarNormal = new Matrix3f(axes).mul(new Matrix3f(pulsar).invert().transpose());
                float time = regiaCycle == null ? (float) (animSeconds % 6.0) : (float) regiaCycle.seconds();
                boolean active = regiaCycle == null ? preview || m.isRunning() : regiaCycle.active();
                float load = active && !MegaFxRenderer.hidden(2048) ? 1 : 0;
                var mesh = gpu.meshes.get(pulsarIndex);
                NidavellirPulsarPass.draw(pulsarView, projection, pulsarNormal, exposure, time, load,
                        () -> mesh.drawInstanced(useLod1, 1));
            }
        }
    }
}
