package com.typeomega.core.processing.client;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.Arrays;

/** Shared samples inside a machine, not a controller-wide light value. No chunk is requested or force-loaded. */
final class WorkshopLight {

    private static final int X = 35, Y = 15, Z = 25;
    private final int[] light = new int[X * Y * Z];
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    private BlockPos origin = BlockPos.ZERO;
    private Direction front = Direction.NORTH;
    private int fallback;
    private long epoch = Long.MIN_VALUE;
    private java.lang.ref.WeakReference<Level> world = new java.lang.ref.WeakReference<>(null);

    void update(Level current, BlockPos controller, Direction facing, int packed) {
        long slice = current.getGameTime() >> 2;
        if (current != world.get() || slice != epoch || !controller.equals(origin) || front != facing ||
                fallback != packed) {
            Arrays.fill(light, -1);
            origin = controller;
            front = facing;
            epoch = slice;
            if (world.get() != current) world = new java.lang.ref.WeakReference<>(current);
            fallback = packed;
        }
    }

    int at(float x, float y, float z) {
        // Coordinates are relative to the controller centre in the north-facing pose.
        int cx = (int) Math.floor(x + .5f), cy = (int) Math.floor(y + .5f), cz = (int) Math.floor(z + .5f);
        int ix = cx + 17, iy = cy + 3, iz = cz + 8;
        if (ix < 0 || ix >= X || iy < 0 || iy >= Y || iz < 0 || iz >= Z) return fallback;
        int slot = (iz * Y + iy) * X + ix;
        if (light[slot] != -1) return light[slot];
        int dx = -front.getStepZ() * cx - front.getStepX() * cz;
        int dz = front.getStepX() * cx - front.getStepZ() * cz;
        cursor.set(origin.getX() + dx, origin.getY() + cy, origin.getZ() + dz);
        Level level = world.get();
        return light[slot] = level != null && level.hasChunkAt(cursor) ? LevelRenderer.getLightColor(level, cursor) :
                fallback;
    }
}
