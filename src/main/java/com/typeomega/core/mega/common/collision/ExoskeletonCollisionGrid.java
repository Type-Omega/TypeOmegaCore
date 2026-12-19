package com.typeomega.core.mega.common.collision;

import net.minecraft.core.Direction;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.GZIPInputStream;

/**
 * // EN: TOCV v1 ("TOC1") sparse 8x8x8 half-voxel collision grid for exoskeletons in air blocks (D-567 Wave 2).
 * // PT: Grade esparsa TOCV v1 ("TOC1") 8x8x8 de colisão half-voxel para exoesqueletos no ar (D-567 Onda 2).
 * // ZH: TOCV v1 ("TOC1") 稀疏 8x8x8 半体素空气碰撞网格，用于外骨骼外部区域（D-567 第二波）。
 */
public final class ExoskeletonCollisionGrid {

    public static final int MAGIC = 0x544F4331; // "TOC1"
    public static final int VERSION = 1;

    private static final Logger LOGGER = Logger.getLogger(ExoskeletonCollisionGrid.class.getName());
    private static final Map<String, Optional<ExoskeletonCollisionGrid>> CACHE = new ConcurrentHashMap<>();

    public final int[] min;
    public final int[] max;
    private final Int2ObjectOpenHashMap<byte[]> pages;

    private ExoskeletonCollisionGrid(int[] min, int[] max, Int2ObjectOpenHashMap<byte[]> pages) {
        this.min = min;
        this.max = max;
        this.pages = pages;
    }

    @Nullable
    public static ExoskeletonCollisionGrid get(String shapeName) {
        if (shapeName == null || shapeName.isEmpty()) return null;
        return CACHE.computeIfAbsent(shapeName, n -> {
            String path = "typeomega_mega/" + n + "/collision.toc1.gz";
            try (var in = ExoskeletonCollisionGrid.class.getClassLoader().getResourceAsStream(path)) {
                return Optional.ofNullable(read(in));
            } catch (IOException | RuntimeException e) {
                LOGGER.log(Level.SEVERE, "Failed to load TOCV v1 collision for " + n, e);
                return Optional.empty();
            }
        }).orElse(null);
    }

    @Nullable
    public static ExoskeletonCollisionGrid read(@Nullable InputStream raw) throws IOException {
        if (raw == null) return null;
        try (var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw)))) {
            if (in.readInt() != MAGIC) throw new IOException("Invalid TOCV v1 magic");
            int version = in.readUnsignedShort();
            if (version != VERSION) throw new IOException("Unsupported TOCV v1 version: " + version);
            int[] min = { in.readShort(), in.readShort(), in.readShort() };
            int[] max = { in.readShort(), in.readShort(), in.readShort() };
            int pageCount = in.readUnsignedShort();
            var pages = new Int2ObjectOpenHashMap<byte[]>(pageCount);
            for (int i = 0; i < pageCount; i++) {
                int key = pageKey(in.readByte(), in.readByte(), in.readByte());
                byte[] data = new byte[512];
                in.readFully(data);
                pages.put(key, data);
            }
            return new ExoskeletonCollisionGrid(min, max, pages);
        }
    }

    public int pageCount() {
        return pages.size();
    }

    public boolean hasPage(int px, int py, int pz) {
        return pages.containsKey(pageKey(px, py, pz));
    }

    public int mask(int x, int y, int z) {
        byte[] page = pages.get(pageKey(x >> 3, y >> 3, z >> 3));
        if (page == null) return 0;
        return page[((x & 7) << 6) | ((y & 7) << 3) | (z & 7)] & 255;
    }

    /**
     * // EN: Precomputes the 256-entry octant remapping table for a controller facing {@code front}.
     * // PT: Pré-computa a tabela de remapeamento de 256 entradas dos octantes para o controlador voltado a
     * {@code front}.
     * // ZH: 为朝向 {@code front} 的控制器预计算 256 项八分体掩码重映射表。
     */
    public static int[] rotateMasks(Direction front) {
        return rotateMasks(front.getStepX(), front.getStepZ());
    }

    public static int[] rotateMasks(int frontStepX, int frontStepZ) {
        // left = counter-clockwise of front in XZ: (frontZ, -frontX)
        int leftX = frontStepZ;
        int leftZ = -frontStepX;
        float[] a = { leftX, 0, frontStepX, 0, 1, 0, leftZ, 0, frontStepZ };
        int[] bitMap = new int[8];
        for (int b = 0; b < 8; b++) {
            int lx = (b & 1) * 2 - 1;
            int ly = ((b >> 1) & 1) * 2 - 1;
            int lz = ((b >> 2) & 1) * 2 - 1;
            int wx = Math.round(a[0] * lx + a[1] * ly + a[2] * lz);
            int wy = Math.round(a[3] * lx + a[4] * ly + a[5] * lz);
            int wz = Math.round(a[6] * lx + a[7] * ly + a[8] * lz);
            int outBit = ((wx > 0 ? 1 : 0)) | ((wy > 0 ? 1 : 0) << 1) | ((wz > 0 ? 1 : 0) << 2);
            bitMap[b] = 1 << outBit;
        }
        int[] table = new int[256];
        for (int m = 1; m < 256; m++) {
            int rotated = 0;
            for (int b = 0; b < 8; b++) {
                if ((m & (1 << b)) != 0) rotated |= bitMap[b];
            }
            table[m] = rotated;
        }
        return table;
    }

    private static int pageKey(int px, int py, int pz) {
        return ((px & 255) << 16) | ((py & 255) << 8) | (pz & 255);
    }
}
