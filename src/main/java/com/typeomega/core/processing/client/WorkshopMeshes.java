package com.typeomega.core.processing.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.typeomega.core.TypeOmegaMod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** Indexed, immutable authored meshes. Only the transformed scratch arrays are reused between submissions. */
final class WorkshopMeshes {

    static final Map<String, WorkshopMeshes> CACHE = new HashMap<>();
    final Map<String, Part> parts = new LinkedHashMap<>();
    final Map<String, float[]> translations = new HashMap<>();
    final RenderType layer;

    private WorkshopMeshes(String id) {
        layer = RenderType.entityCutoutNoCull(TypeOmegaMod.id("textures/workshop/" + id + ".png"));
        String dir = "models/workshop/" + id + "/";
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        try (var in = rm.openAsReader(TypeOmegaMod.id(dir + "scene.json"))) {
            var scene = JsonParser.parseReader(in).getAsJsonObject();
            if (scene.get("format").getAsInt() != 1) throw new IOException("unsupported workshop format");
            int slots = scene.get("materialSlots").getAsInt();
            if (slots <= 0 || slots > 128) throw new IOException("invalid material count");
            for (var entry : scene.getAsJsonObject("parts").entrySet()) {
                var ref = entry.getValue().getAsJsonObject();
                var file = TypeOmegaMod.id(dir + entry.getKey() + ".mesh.gz");
                parts.put(entry.getKey(), new Part(rm, file, slots, ref.get("triangles").getAsInt(),
                        ref.get("vertices").getAsInt()));
            }
            for (var entry : scene.getAsJsonObject("tracks").entrySet()) {
                var track = entry.getValue().getAsJsonArray();
                if (track.size() != 121) throw new IOException("incomplete GLB motion track");
                float[] data = new float[363];
                for (int i = 0; i <= 120; i++) {
                    for (int c = 0; c < 3; c++) {
                        data[i * 3 + c] = track.get(i).getAsJsonArray().get(c).getAsFloat();
                        if (!Float.isFinite(data[i * 3 + c])) throw new IOException("nonfinite translation");
                    }
                }
                translations.put(entry.getKey(), data);
            }
        } catch (IOException | RuntimeException ex) {
            TypeOmegaMod.LOGGER.error("Workshop mesh unavailable for {}: block structure remains visible", id, ex);
            parts.clear();
            translations.clear();
        }
    }

    static WorkshopMeshes get(String id) {
        return CACHE.computeIfAbsent(id, WorkshopMeshes::new);
    }

    static final class Part {

        private final float[] x, y, z, nx, ny, nz, u;
        private final float[] tx, ty, tz, tnx, tny, tnz;
        private final int[] light;
        private final char[] indices;
        private final float tileOffset;

        Part(ResourceManager rm, ResourceLocation file, int slots, int triangles, int vertices) throws IOException {
            tileOffset = .12f / slots;
            if (triangles < 1 || triangles > 80000 || vertices < 3 || vertices > 65535)
                throw new IOException("out of bounds mesh count");
            try (var raw = rm.open(file);
                    var in = new DataInputStream(new java.io.BufferedInputStream(
                            new GZIPInputStream(raw)))) {
                if (in.readInt() != 0x4f575231 || in.readInt() != vertices || in.readInt() != triangles * 3)
                    throw new IOException("manifest/OWR1 count mismatch");
                x = new float[vertices];
                y = new float[vertices];
                z = new float[vertices];
                nx = new float[vertices];
                ny = new float[vertices];
                nz = new float[vertices];
                u = new float[vertices];
                for (int i = 0; i < vertices; i++) {
                    x[i] = in.readFloat();
                    y[i] = in.readFloat();
                    z[i] = in.readFloat();
                    if (!(Math.abs(x[i]) <= 32 && Math.abs(y[i]) <= 32 && Math.abs(z[i]) <= 32))
                        throw new IOException("nonfinite or out-of-range workshop vertex");
                    nx[i] = in.readByte() / 127f;
                    ny[i] = in.readByte() / 127f;
                    nz[i] = in.readByte() / 127f;
                    int material = in.readUnsignedByte();
                    if (material >= slots) throw new IOException("unknown material slot");
                    u[i] = (material + .5f) / slots;
                }
                indices = new char[triangles * 3];
                for (int i = 0; i < indices.length; i++) {
                    indices[i] = in.readChar();
                    if (indices[i] >= vertices) throw new IOException("invalid mesh index");
                }
                if (in.read() != -1) throw new IOException("unexpected trailing data");
            }
            tx = new float[vertices];
            ty = new float[vertices];
            tz = new float[vertices];
            tnx = new float[vertices];
            tny = new float[vertices];
            tnz = new float[vertices];
            light = new int[vertices];
        }

        void draw(PoseStack.Pose pose, Matrix4f movement, VertexConsumer out, WorkshopLight grid, int overlay,
                  boolean emissive) {
            Matrix4f m = pose.pose();
            Matrix3f n = pose.normal();
            for (int i = 0; i < x.length; i++) {
                float a = x[i], b = y[i], c = z[i];
                tx[i] = m.m00() * a + m.m10() * b + m.m20() * c + m.m30();
                ty[i] = m.m01() * a + m.m11() * b + m.m21() * c + m.m31();
                tz[i] = m.m02() * a + m.m12() * b + m.m22() * c + m.m32();
                light[i] = emissive ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : grid.at(
                        movement.m00() * a + movement.m10() * b + movement.m20() * c + movement.m30(),
                        movement.m01() * a + movement.m11() * b + movement.m21() * c + movement.m31(),
                        movement.m02() * a + movement.m12() * b + movement.m22() * c + movement.m32());
                a = nx[i];
                b = ny[i];
                c = nz[i];
                tnx[i] = n.m00() * a + n.m10() * b + n.m20() * c;
                tny[i] = n.m01() * a + n.m11() * b + n.m21() * c;
                tnz[i] = n.m02() * a + n.m12() * b + n.m22() * c;
            }
            // Standard Minecraft entity pass expects quads. Repeating C makes the second triangle degenerate.
            // Noncollinear UVs within each constant-color material tile also give Oculus valid surface tangents.
            // It retains native world depth, lightmap, fog and the shader pack's entity path.
            for (int i = 0; i < indices.length; i += 3) {
                emit(out, indices[i], overlay, -tileOffset, .38f);
                emit(out, indices[i + 1], overlay, tileOffset, .38f);
                emit(out, indices[i + 2], overlay, -tileOffset, .62f);
                emit(out, indices[i + 2], overlay, -tileOffset, .62f);
            }
        }

        private void emit(VertexConsumer out, int i, int overlay, float du, float v) {
            out.vertex(tx[i], ty[i], tz[i], 1f, 1f, 1f, 1f, u[i] + du, v, overlay, light[i], tnx[i], tny[i], tnz[i]);
        }
    }
}
