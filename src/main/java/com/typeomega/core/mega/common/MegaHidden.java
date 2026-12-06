package com.typeomega.core.mega.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * EN: Moving pieces of running megastructures stay in the world (GregTech still checks them); here they are only
 * marked as stood in for by the renderer, so their model and collision switch off and nothing is set or put back
 * (D-481, the way the GT Shanhai Star Lifter does it). One set per level, on each side.
 * PT: As peças móveis de megas rodando ficam no mundo (o GregTech segue conferindo); aqui só são marcadas como
 * substituídas pelo render, então modelo e colisão desligam e nada é tirado nem devolvido (D-481, como a Star
 * Lifter do GT Shanhai faz). Um conjunto por mundo, em cada lado.
 * ZH: 运行中巨构的运动部件留在世界中（GregTech 仍会校验）；此处仅将其标记为由渲染器代替，于是模型和碰撞关闭，
 * 不再移除或放回任何方块（D-481，参照 GT Shanhai 摘星者的做法）。每个维度、每一端各一份集合。
 */
public final class MegaHidden {

    private static final class PerLevel {

        final Map<Long, long[]> byMachine = new HashMap<>();
        final LongOpenHashSet all = new LongOpenHashSet();

        void rebuild() {
            all.clear();
            for (long[] list : byMachine.values()) for (long p : list) all.add(p);
        }
    }

    private static final Map<Level, PerLevel> LEVELS = new WeakHashMap<>();
    private static volatile boolean any;
    private static volatile Set<Block> blocks;

    private MegaHidden() {}

    /** Marks the moving pieces of {@code m} up to {@code phases} (0: none) and returns the positions that changed. */
    public static synchronized long[] set(MegaMachine m, int phases) {
        var level = m.getLevel();
        if (level == null) return new long[0];
        var per = LEVELS.computeIfAbsent(level, l -> new PerLevel());
        long key = m.getPos().asLong();
        long[] old = per.byMachine.getOrDefault(key, new long[0]);
        var now = new it.unimi.dsi.fastutil.longs.LongArrayList();
        if (phases > 0) MegaCapture.positions(m.shapeName(), m.getPos(), m.getFrontFacing()).forEach((part, list) -> {
            if (part.phase() <= phases) now.addElements(now.size(), list);
        });
        if (now.isEmpty()) per.byMachine.remove(key);
        else per.byMachine.put(key, now.toLongArray());
        per.rebuild();
        any = LEVELS.values().stream().anyMatch(p -> !p.all.isEmpty());
        var changed = new LongOpenHashSet(old);
        changed.addAll(now);
        return changed.toLongArray();
    }

    /** True when {@code pos} in {@code level} is a moving piece drawn by the renderer. */
    public static boolean hidden(Level level, BlockPos pos) {
        if (!any || level == null) return false;
        PerLevel per;
        synchronized (MegaHidden.class) {
            per = LEVELS.get(level);
            return per != null && per.all.contains(pos.asLong());
        }
    }

    /** Quick filter for hot paths: may this block ever be a moving piece? */
    public static boolean candidate(Block block) {
        if (!any) return false;
        var set = blocks;
        if (set == null) blocks = set = movingBlocks();
        return set.contains(block);
    }

    /** Every block used by a moving piece of any megastructure. */
    public static Set<Block> movingBlocks() {
        var out = new java.util.HashSet<Block>();
        for (String name : MegaShape.names()) {
            var shape = MegaShape.get(name);
            if (shape == null) continue;
            for (var part : shape.parts.values()) if (part.moving()) out.add(MegaCapture.block(part));
        }
        return out;
    }
}
