package com.typeomega.core.mega.captivestar;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Captive Star (D-500, D-534): burns up to 4 plasma fuels concurrently with phase bonuses (+15% EU at F2,
 * +30% EU at F4, 2x throughput at F5).
 */
public class CaptiveStarMachine extends BatchMegaMachine {

    public static final String SHAPE = "captive_star";
    public static final int PARALLEL_BASE = 128;
    private static final int[] THREADS = { 1, 2, 2, 4, 4 };

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(CaptiveStarMachine.class,
            BatchMegaMachine.MANAGED_FIELD_HOLDER);

    public CaptiveStarMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public String shapeName() {
        return SHAPE;
    }

    public static List<GTRecipeType> runs() {
        return List.of(GTRecipeTypes.PLASMA_GENERATOR_FUELS);
    }

    public static long parallelForPhase(int builtPhases) {
        return (long) PARALLEL_BASE << (Math.max(1, Math.min(5, builtPhases)) - 1);
    }

    public static int threadsForPhase(int builtPhases) {
        return THREADS[Math.max(1, Math.min(5, builtPhases)) - 1];
    }

    @Override
    protected List<GTRecipeType> types() {
        return runs();
    }

    @Override
    protected int parallelPerPhase() {
        return PARALLEL_BASE;
    }

    @Override
    protected long parallel(int builtPhases) {
        return parallelForPhase(builtPhases);
    }

    @Override
    protected int threads(int builtPhases) {
        return threadsForPhase(builtPhases);
    }

    @Override
    protected double euFactor(int builtPhases) {
        if (builtPhases >= 4) return 1.30;
        if (builtPhases >= 2) return 1.15;
        return 1.0;
    }

    @Override
    protected double speed(int builtPhases) {
        return builtPhases >= 5 ? 2.0 : 1.0;
    }

    // EN: Plasma fuel recipes carry output EU, which the engine passes here as the batch's cost: the cage delivers it.
    // PT: Receitas de combustível de plasma têm EU de saída, que o motor passa aqui como custo do lote: a gaiola
    // entrega.
    // ZH: 等离子燃料配方带有输出 EU，引擎将其作为批次成本传入此处：约束笼将其输送出去。
    @Override
    public boolean pay(ServerLevel level, double eu) {
        payOut(level, eu);
        return true;
    }
}
