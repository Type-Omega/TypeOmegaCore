package com.typeomega.core.trees;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.function.Supplier;

/** Sapling that grows a {@link GiantTreeShape} directly, with no worldgen feature registry entry. */
public class GiantSaplingBlock extends SaplingBlock {

    private static final AbstractTreeGrower NO_FEATURE = new AbstractTreeGrower() {

        @Override
        protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
            return null;
        }
    };

    private final Supplier<GiantTreeShape> shape;

    public GiantSaplingBlock(Supplier<GiantTreeShape> shape, Properties properties) {
        super(NO_FEATURE, properties);
        this.shape = shape;
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), Block.UPDATE_NONE);
            return;
        }
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_NONE);
        if (!shape.get().grow(level, pos, random)) level.setBlock(pos, state, Block.UPDATE_NONE);
    }
}
