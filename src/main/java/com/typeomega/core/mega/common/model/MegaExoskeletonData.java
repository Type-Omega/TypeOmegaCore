package com.typeomega.core.mega.common.model;

import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.GZIPInputStream;

/**
 * // EN: TOMM v2 ("TOM2") exoskeleton 3D model loader: 28-byte packed vertices, node hierarchy, LOD0/LOD1, <= 3 MB.
 * // PT: Carregador TOMM v2 ("TOM2") de exoesqueleto 3D: vértices compactos de 28 bytes, hierarquia, LOD0/LOD1, <= 3
 * MB.
 * // ZH: TOMM v2 ("TOM2") 外骨骼 3D 模型加载器：28 字节紧凑顶点、节点层级、LOD0/LOD1，上限 3 MB。
 */
public final class MegaExoskeletonData {

    public static final int MAGIC = 0x544F4D32; // "TOM2"
    public static final int VERSION = 2;
    public static final int VERTEX_STRIDE = 28;
    public static final int MAX_COMPRESSED_BYTES = 3 * 1024 * 1024;

    private static final Logger LOGGER = Logger.getLogger(MegaExoskeletonData.class.getName());
    private static final Map<String, Optional<MegaExoskeletonData>> CACHE = new ConcurrentHashMap<>();

    public record Mesh(
                       float[] min,
                       float[] max,
                       int vertexCount,
                       byte[] vertexBytes,
                       int[] lod0Indices,
                       int[] lod1Indices) {}

    public record Node(
                       int parent,
                       int mesh,
                       int phase,
                       int flags,
                       @Nullable String track,
                       float[] pos,
                       float[] rot,
                       float[] scale) {}

    public final String name;
    public final List<Mesh> meshes;
    public final List<Node> nodes;

    private MegaExoskeletonData(String name, List<Mesh> meshes, List<Node> nodes) {
        this.name = name;
        this.meshes = List.copyOf(meshes);
        this.nodes = List.copyOf(nodes);
    }

    @Nullable
    public static MegaExoskeletonData get(String shapeName) {
        if (shapeName == null || shapeName.isEmpty()) return null;
        return CACHE.computeIfAbsent(shapeName, n -> {
            String path = "typeomega_mega/" + n + "/exoskeleton.tom2.gz";
            try (var in = MegaExoskeletonData.class.getClassLoader().getResourceAsStream(path)) {
                return Optional.ofNullable(read(n, in));
            } catch (IOException | RuntimeException e) {
                LOGGER.log(Level.SEVERE, "Failed to load TOMM v2 exoskeleton for " + n, e);
                return Optional.empty();
            }
        }).orElse(null);
    }

    @Nullable
    public static MegaExoskeletonData read(String name, @Nullable InputStream raw) throws IOException {
        if (raw == null) return null;
        try (var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw)))) {
            if (in.readInt() != MAGIC) throw new IOException("Invalid TOMM v2 magic");
            int version = in.readUnsignedShort();
            if (version != VERSION) throw new IOException("Unsupported TOMM v2 version: " + version);
            int meshCount = in.readUnsignedShort();
            int nodeCount = in.readUnsignedShort();
            if (meshCount > 1024 || nodeCount > 4096) throw new IOException("Excessive TOMM v2 counts");

            var meshes = new ArrayList<Mesh>(meshCount);
            for (int i = 0; i < meshCount; i++) {
                float[] min = { in.readFloat(), in.readFloat(), in.readFloat() };
                float[] max = { in.readFloat(), in.readFloat(), in.readFloat() };
                int vCount = in.readInt();
                int lod0Count = in.readInt();
                int lod1Count = in.readInt();
                if (vCount <= 0 || vCount > 2_000_000) throw new IOException("Invalid vertexCount: " + vCount);
                if (lod0Count <= 0 || lod0Count > 6_000_000 || lod0Count % 3 != 0)
                    throw new IOException("Invalid lod0Count: " + lod0Count);
                if (lod1Count < 0 || lod1Count > 6_000_000 || lod1Count % 3 != 0)
                    throw new IOException("Invalid lod1Count: " + lod1Count);
                byte[] vBytes = in.readNBytes(vCount * VERTEX_STRIDE);
                if (vBytes.length != vCount * VERTEX_STRIDE) throw new IOException("Truncated vertex buffer");
                int[] lod0 = readIndices(in, lod0Count, vCount);
                int[] lod1 = lod1Count == 0 ? new int[0] : readIndices(in, lod1Count, vCount);
                meshes.add(new Mesh(min, max, vCount, vBytes, lod0, lod1));
            }

            var nodes = new ArrayList<Node>(nodeCount);
            for (int i = 0; i < nodeCount; i++) {
                int parent = in.readShort();
                int mesh = in.readShort();
                int phase = in.readUnsignedByte();
                int flags = in.readUnsignedByte();
                String trackRaw = in.readUTF();
                String track = trackRaw.isEmpty() ? null : trackRaw;
                float[] pos = { in.readFloat(), in.readFloat(), in.readFloat() };
                float[] rot = { in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat() };
                float[] scale = { in.readFloat(), in.readFloat(), in.readFloat() };
                nodes.add(new Node(parent, mesh, phase, flags, track, pos, rot, scale));
            }
            return new MegaExoskeletonData(name, meshes, nodes);
        }
    }

    private static int[] readIndices(DataInputStream in, int count, int vertexCount) throws IOException {
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            int idx = in.readInt();
            if (idx < 0 || idx >= vertexCount) throw new IOException("Index out of bounds: " + idx);
            out[i] = idx;
        }
        return out;
    }
}
