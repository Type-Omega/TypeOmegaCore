package com.typeomega.core.trees;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Giant tree shape ported from GT Not Leisure's WorldGenBrickuoia (used with the author's permission):
 * a 5x5 trunk without corners, leaf rings every 5 layers, a small crown and four short branches near the top.
 */
public record GiantTreeShape(Block wood, Block leaves, int minHeight, int randomHeight) {

    /** Grows the tree with its base at {@code pos} (the sapling is expected to be gone). False if it does not fit. */
    public boolean grow(ServerLevel level, BlockPos pos, RandomSource random) {
        return grow(level, pos, random.nextInt(randomHeight) + minHeight, random);
    }

    public boolean grow(ServerLevel level, BlockPos pos, int height, RandomSource random) {
        if (pos.getY() < level.getMinBuildHeight() + 1 || pos.getY() + height + 1 > level.getMaxBuildHeight())
            return false;
        for (int y = 0; y <= height + 1; y++) {
            int r = y == 0 ? 0 : y >= height - 1 ? 2 : 1;
            for (int x = -r; x <= r; x++)
                for (int z = -r; z <= r; z++)
                    if (!replaceable(level.getBlockState(pos.offset(x, y, z)))) return false;
        }
        if (!level.getBlockState(pos.below()).is(BlockTags.DIRT)) return false;

        int top = height;
        for (int y = top - 3; y <= top; y++) {
            int i3 = y - top, r = 1 - i3;
            for (int x = -r; x <= r; x++)
                for (int z = -r; z <= r; z++)
                    if (Math.abs(x) != r || Math.abs(z) != r || (random.nextInt(2) != 0 && i3 != 0))
                        leaf(level, pos.offset(x, y, z));
        }
        for (int y = 0; y < height; y++) {
            for (int x = -2; x <= 2; x++)
                for (int z = -2; z <= 2; z++)
                    if (!(Math.abs(x) == 2 && Math.abs(z) == 2)) log(level, pos.offset(x, y, z));
            if (y >= 5 && y % 5 == 0) {
                for (int ring = 0; ring < 4; ring++) {
                    int r = 5 - ring;
                    for (int x = -r; x <= r; x++)
                        for (int z = -r; z <= r; z++)
                            if (!insideTrunk(x, z)) leaf(level, pos.offset(x, y + ring, z));
                }
            }
        }
        // EN: branches and the hollow under the crown, as in the original (it ran them every layer; once is enough).
        // PT: galhos e o oco sob a copa, como no original (lá rodava a cada camada; uma vez basta).
        // ZH: 树枝和树冠下的空洞，与原版一致（原版每层都执行一次，这里只执行一次）。
        cross(level, pos, 3, height - 3);
        cross(level, pos, 2, height - 4);
        cross(level, pos, 2, height - 5);
        cross(level, pos, 1, height - 6);
        for (int y = height - 3; y <= height; y++) level.setBlock(pos.above(y), leafState(), Block.UPDATE_CLIENTS);
        level.setBlock(pos.above(height - 4), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(pos.above(height - 5), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        cross(level, pos, 1, height - 3);
        level.setBlock(pos.above(height - 2), wood.defaultBlockState(), Block.UPDATE_CLIENTS);
        return true;
    }

    private static boolean insideTrunk(int x, int z) {
        int ax = Math.abs(x), az = Math.abs(z);
        return ax <= 2 && az <= 2 && !(ax == 2 && az == 2);
    }

    private void cross(ServerLevel level, BlockPos pos, int d, int y) {
        for (BlockPos p : new BlockPos[] { pos.offset(-d, y, 0), pos.offset(d, y, 0), pos.offset(0, y, -d),
                pos.offset(0, y, d) })
            level.setBlock(p, wood.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private void log(ServerLevel level, BlockPos p) {
        if (replaceable(level.getBlockState(p))) level.setBlock(p, wood.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private void leaf(ServerLevel level, BlockPos p) {
        if (level.getBlockState(p).isAir()) level.setBlock(p, leafState(), Block.UPDATE_CLIENTS);
    }

    private BlockState leafState() {
        BlockState s = leaves.defaultBlockState();
        // EN: natural leaves start at distance 1 so they do not decay before their first update.
        // PT: folhas naturais começam na distância 1 para não secarem antes da primeira atualização.
        // ZH: 自然树叶初始距离设为 1，避免在首次更新前就凋落。
        return s.hasProperty(LeavesBlock.DISTANCE) ? s.setValue(LeavesBlock.DISTANCE, 1) : s;
    }

    private static boolean replaceable(BlockState s) {
        return s.isAir() || s.is(BlockTags.LEAVES) || s.is(BlockTags.SAPLINGS) || s.canBeReplaced();
    }
}
