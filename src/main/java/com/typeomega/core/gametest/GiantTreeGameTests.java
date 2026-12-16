package com.typeomega.core.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.trees.TypeOmegaTrees;

/** The Brickuoia grows a brick trunk with clay leaves, and does not grow without room. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class GiantTreeGameTests {

    private static final String TEMPLATE = "qa_empty_24";
    private static final BlockPos BASE = new BlockPos(12, 2, 12);
    private static final int HEIGHT = 12;

    private GiantTreeGameTests() {}

    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void brickuoiaGrowsBrickTrunkAndClayLeaves(GameTestHelper h) {
        h.setBlock(BASE.below(), Blocks.DIRT);
        boolean grown = TypeOmegaTrees.BRICKUOIA_SHAPE.grow(h.getLevel(), h.absolutePos(BASE), HEIGHT,
                RandomSource.create(7));
        h.assertTrue(grown, "the Brickuoia did not grow on dirt with room");
        h.assertBlockPresent(Blocks.BRICKS, BASE.offset(2, 0, 0));
        h.assertBlockPresent(Blocks.BRICKS, BASE.above(6));
        h.assertBlockPresent(Blocks.CLAY, BASE.offset(5, 5, 0));
        h.assertBlockPresent(Blocks.AIR, BASE.offset(2, 0, 2));
        h.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void brickuoiaDoesNotGrowWithoutRoom(GameTestHelper h) {
        h.setBlock(BASE.below(), Blocks.DIRT);
        h.setBlock(BASE.above(5), Blocks.STONE);
        boolean grown = TypeOmegaTrees.BRICKUOIA_SHAPE.grow(h.getLevel(), h.absolutePos(BASE), HEIGHT,
                RandomSource.create(7));
        h.assertFalse(grown, "the Brickuoia grew through a stone block");
        h.assertBlockPresent(Blocks.AIR, BASE);
        h.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void giantSaplingFirstBonemealOnlyAdvancesStage(GameTestHelper h) {
        h.setBlock(BASE.below(), Blocks.DIRT);
        h.setBlock(BASE, TypeOmegaTrees.GIANT_OAK_SAPLING.get());
        TypeOmegaTrees.GIANT_OAK_SAPLING.get().advanceTree(h.getLevel(), h.absolutePos(BASE),
                h.getBlockState(BASE), RandomSource.create(7));
        h.assertTrue(h.getBlockState(BASE).getValue(SaplingBlock.STAGE) == 1, "sapling stage did not advance");
        h.succeed();
    }
}
