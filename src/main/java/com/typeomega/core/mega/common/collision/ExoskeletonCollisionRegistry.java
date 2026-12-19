package com.typeomega.core.mega.common.collision;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * // EN: Level-indexed registry for air-only TOCV v1 half-voxel collisions with volatile fast-path.
 * // PT: Registro por nível para colisões half-voxel TOCV v1 apenas no ar, com fast-path volatile.
 * // ZH: 按维度索引的 TOCV v1 仅空气半体素碰撞注册表，带 volatile 快速路径。
 */
public final class ExoskeletonCollisionRegistry {

    private static volatile boolean anyActive;
    private static final Map<Level, Map<BlockPos, Entry>> LEVELS = new WeakHashMap<>();
    private static final Map<Level, Entry[]> SNAPSHOTS = new WeakHashMap<>();

    private static final class ShapesHolder {

        static final VoxelShape[] SHAPES = buildShapes();

        private static VoxelShape[] buildShapes() {
            var shapes = new VoxelShape[256];
            shapes[0] = Shapes.empty();
            for (int mask = 1; mask < 256; mask++) {
                int bit = Integer.numberOfTrailingZeros(mask);
                double x = (bit & 1) * 0.5;
                double y = ((bit >> 1) & 1) * 0.5;
                double z = ((bit >> 2) & 1) * 0.5;
                shapes[mask] = Shapes.join(shapes[mask & (mask - 1)],
                        Shapes.box(x, y, z, x + 0.5, y + 0.5, z + 0.5), BooleanOp.OR);
            }
            return shapes;
        }
    }

    private record Entry(
                         ExoskeletonCollisionGrid grid,
                         BlockPos pivotWorld,
                         float[] invAxes,
                         int[] rotatedMasks,
                         AABB worldBounds) {}

    private ExoskeletonCollisionRegistry() {}

    public static boolean anyActive() {
        return anyActive;
    }

    public static synchronized void update(MegaMachine m) {
        Level level = m.getLevel();
        if (level == null || !m.isFormed() || level.getClass().getName().endsWith("TrackedDummyWorld")) {
            remove(m);
            return;
        }
        var grid = ExoskeletonCollisionGrid.get(m.shapeName());
        var shape = m.shape();
        if (grid == null || shape == null) return;

        Direction front = m.getFrontFacing();
        float[] a = MegaShape.axes(front);
        // Transpose of orthonormal 3x3 is its inverse
        float[] inv = { a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8] };
        BlockPos pivotWorld = shape.world(m.getPos(), front, Math.round(shape.pivotX), Math.round(shape.pivotY),
                Math.round(shape.pivotZ));
        double maxR = Math.max(Math.abs(grid.max[0]), Math.abs(grid.min[0])) +
                Math.max(Math.abs(grid.max[1]), Math.abs(grid.min[1])) +
                Math.max(Math.abs(grid.max[2]), Math.abs(grid.min[2])) + 2.0;
        AABB bounds = new AABB(pivotWorld).inflate(maxR);
        var entry = new Entry(grid, pivotWorld, inv, ExoskeletonCollisionGrid.rotateMasks(front), bounds);

        LEVELS.computeIfAbsent(level, l -> new HashMap<>()).put(m.getPos().immutable(), entry);
        rebuildSnapshot(level);
    }

    public static synchronized void remove(MegaMachine m) {
        Level level = m.getLevel();
        if (level == null) return;
        var map = LEVELS.get(level);
        if (map == null || map.remove(m.getPos()) == null) return;
        if (map.isEmpty()) LEVELS.remove(level);
        rebuildSnapshot(level);
    }

    private static void rebuildSnapshot(Level level) {
        var map = LEVELS.get(level);
        if (map == null || map.isEmpty()) {
            SNAPSHOTS.remove(level);
        } else {
            SNAPSHOTS.put(level, map.values().toArray(Entry[]::new));
        }
        anyActive = !SNAPSHOTS.isEmpty();
    }

    @Nullable
    public static VoxelShape collision(Level level, BlockPos pos, BlockState state) {
        if (!anyActive || !state.isAir()) return null;
        Entry[] entries;
        synchronized (ExoskeletonCollisionRegistry.class) {
            entries = SNAPSHOTS.get(level);
        }
        if (entries == null) return null;

        int mask = 0;
        for (var e : entries) {
            if (!e.worldBounds.contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) continue;
            int dx = pos.getX() - e.pivotWorld.getX();
            int dy = pos.getY() - e.pivotWorld.getY();
            int dz = pos.getZ() - e.pivotWorld.getZ();
            int lx = Math.round(e.invAxes[0] * dx + e.invAxes[1] * dy + e.invAxes[2] * dz);
            int ly = Math.round(e.invAxes[3] * dx + e.invAxes[4] * dy + e.invAxes[5] * dz);
            int lz = Math.round(e.invAxes[6] * dx + e.invAxes[7] * dy + e.invAxes[8] * dz);
            int raw = e.grid.mask(lx, ly, lz);
            if (raw != 0) mask |= e.rotatedMasks[raw];
        }
        return mask == 0 ? null : ShapesHolder.SHAPES[mask];
    }

    public static boolean intersects(Level level, AABB box) {
        if (!anyActive) return false;
        Entry[] entries;
        synchronized (ExoskeletonCollisionRegistry.class) {
            entries = SNAPSHOTS.get(level);
        }
        if (entries == null) return false;
        for (var e : entries) {
            if (e.worldBounds.intersects(box)) return true;
        }
        return false;
    }
}
