package com.typeomega.core.trees;

import net.minecraft.world.level.block.Blocks;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.typeomega.core.TypeOmegaMod;

/** Giant saplings from GT Not Leisure (D-557): a giant oak for wood and the Brickuoia, a tree of bricks and clay. */
public final class TypeOmegaTrees {

    // EN: heights from GTNL: Brickuoia 50..124; the giant oak is shorter (no GT++ Rainforest Oak here), 25..39.
    // PT: alturas do GTNL: Brickuoia 50..124; o carvalho gigante é mais baixo (não há Rainforest Oak do GT++), 25..39.
    // ZH: 高度取自 GTNL：砖杉 50..124；巨型橡树较矮（本包没有 GT++ 雨林橡树），25..39。
    public static final GiantTreeShape GIANT_OAK_SHAPE = new GiantTreeShape(Blocks.OAK_LOG, Blocks.OAK_LEAVES, 25, 15);
    public static final GiantTreeShape BRICKUOIA_SHAPE = new GiantTreeShape(Blocks.BRICKS, Blocks.CLAY, 50, 75);

    public static final BlockEntry<GiantSaplingBlock> GIANT_OAK_SAPLING = sapling("giant_oak_sapling",
            "Giant Oak Sapling", GIANT_OAK_SHAPE);
    public static final BlockEntry<GiantSaplingBlock> BRICKUOIA_SAPLING = sapling("giant_brickuoia_sapling",
            "Giant Brickuoia Sapling", BRICKUOIA_SHAPE);

    private TypeOmegaTrees() {}

    private static BlockEntry<GiantSaplingBlock> sapling(String id, String name, GiantTreeShape shape) {
        return TypeOmegaMod.REGISTRATE.block(id, p -> new GiantSaplingBlock(() -> shape, p))
                .initialProperties(() -> Blocks.OAK_SAPLING)
                .lang(name)
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                        prov.models().cross(id, prov.modLoc("block/" + id)).renderType("cutout")))
                .loot((tables, block) -> tables.dropSelf(block))
                .item()
                .model((ctx, prov) -> prov.generated(ctx, prov.modLoc("block/" + id)))
                .build()
                .register();
    }

    public static void init() {}
}
