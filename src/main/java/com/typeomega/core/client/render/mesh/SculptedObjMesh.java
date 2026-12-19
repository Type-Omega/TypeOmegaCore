package com.typeomega.core.client.render.mesh;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.typeomega.core.TypeOmegaMod;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * // EN: Lightweight reusable Wavefront .obj mesh loader & cache for sculpted multiblock/megastructure VFX.
 * // PT: Carregador e cache reutilizável de malhas Wavefront .obj para VFX esculpidos de multiblocos e megas.
 * // ZH: 轻量级可复用 Wavefront .obj 网格加载器与缓存，用于多方块和巨型结构雕刻特效。
 */
@OnlyIn(Dist.CLIENT)
public final class SculptedObjMesh {

    private static final Map<ResourceLocation, SculptedObjMesh> CACHE = new ConcurrentHashMap<>();
    private static final SculptedObjMesh EMPTY = new SculptedObjMesh(new float[0]);

    // Interleaved [px, py, pz, u, v, nx, ny, nz] per triangle vertex.
    private final float[] vertices;

    private SculptedObjMesh(float[] vertices) {
        this.vertices = vertices;
    }

    public static SculptedObjMesh get(ResourceLocation location) {
        return CACHE.computeIfAbsent(location, SculptedObjMesh::load);
    }

    public boolean isEmpty() {
        return vertices.length == 0;
    }

    public void draw(Matrix4f transform, Matrix3f normalMat, RenderType renderType) {
        if (vertices.length == 0) return;
        renderType.setupRenderState();
        try {
            BufferBuilder buf = Tesselator.getInstance().getBuilder();
            buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
            Vector3f pos = new Vector3f();
            Vector3f nrm = new Vector3f();
            for (int i = 0; i < vertices.length; i += 8) {
                pos.set(vertices[i], vertices[i + 1], vertices[i + 2]).mulPosition(transform);
                nrm.set(vertices[i + 5], vertices[i + 6], vertices[i + 7]).mul(normalMat).normalize();
                buf.vertex(pos.x, pos.y, pos.z)
                        .uv(vertices[i + 3], vertices[i + 4])
                        .color(255, 255, 255, 255)
                        .normal(nrm.x, nrm.y, nrm.z)
                        .endVertex();
            }
            BufferUploader.drawWithShader(buf.end());
        } finally {
            renderType.clearRenderState();
        }
    }

    private static SculptedObjMesh load(ResourceLocation location) {
        var resOpt = Minecraft.getInstance().getResourceManager().getResource(location);
        if (resOpt.isEmpty()) {
            TypeOmegaMod.LOGGER.warn("Missing sculpted OBJ mesh: {}", location);
            return EMPTY;
        }

        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();
        List<Float> out = new ArrayList<>();

        try (var reader = new BufferedReader(
                new InputStreamReader(resOpt.get().open(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                switch (parts[0]) {
                    case "v" -> {
                        if (parts.length >= 4) {
                            positions.add(new float[] {
                                    Float.parseFloat(parts[1]),
                                    Float.parseFloat(parts[2]),
                                    Float.parseFloat(parts[3])
                            });
                        }
                    }
                    case "vt" -> {
                        if (parts.length >= 3) {
                            uvs.add(new float[] {
                                    Float.parseFloat(parts[1]),
                                    Float.parseFloat(parts[2])
                            });
                        }
                    }
                    case "vn" -> {
                        if (parts.length >= 4) {
                            normals.add(new float[] {
                                    Float.parseFloat(parts[1]),
                                    Float.parseFloat(parts[2]),
                                    Float.parseFloat(parts[3])
                            });
                        }
                    }
                    case "f" -> {
                        if (parts.length >= 4) {
                            int n = parts.length - 1;
                            for (int i = 1; i + 1 < n; i++) {
                                emitVertex(parts[1], positions, uvs, normals, out);
                                emitVertex(parts[i + 1], positions, uvs, normals, out);
                                emitVertex(parts[i + 2], positions, uvs, normals, out);
                            }
                        }
                    }
                    default -> {}
                }
            }
        } catch (Exception e) {
            TypeOmegaMod.LOGGER.error("Failed to parse sculpted OBJ mesh: {}", location, e);
            return EMPTY;
        }

        float[] arr = new float[out.size()];
        for (int i = 0; i < out.size(); i++) {
            arr[i] = out.get(i);
        }
        return new SculptedObjMesh(arr);
    }

    private static void emitVertex(String token, List<float[]> positions, List<float[]> uvs,
                                   List<float[]> normals, List<Float> out) {
        String[] idx = token.split("/");
        int vi = parseIndex(idx[0], positions.size());
        float[] p = (vi >= 0 && vi < positions.size()) ? positions.get(vi) : new float[] { 0, 0, 0 };

        float[] uv = new float[] { 0, 0 };
        if (idx.length >= 2 && !idx[1].isEmpty()) {
            int ti = parseIndex(idx[1], uvs.size());
            if (ti >= 0 && ti < uvs.size()) uv = uvs.get(ti);
        }

        float[] n = new float[] { 0, 1, 0 };
        if (idx.length >= 3 && !idx[2].isEmpty()) {
            int ni = parseIndex(idx[2], normals.size());
            if (ni >= 0 && ni < normals.size()) n = normals.get(ni);
        }

        out.add(p[0]);
        out.add(p[1]);
        out.add(p[2]);
        out.add(uv[0]);
        out.add(uv[1]);
        out.add(n[0]);
        out.add(n[1]);
        out.add(n[2]);
    }

    private static int parseIndex(@Nullable String s, int size) {
        if (s == null || s.isEmpty()) return -1;
        int raw = Integer.parseInt(s);
        return raw > 0 ? raw - 1 : size + raw;
    }
}
