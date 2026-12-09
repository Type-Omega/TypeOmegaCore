package com.typeomega.core.mega.tearer;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Dimensional Tearer (D-528, D-534): synthesizes Plasma Forge catalysts across up to 8 threads / 4,096
 * parallels, with 50% EU cut at phase 3 and 2x speed at phase 4.
 */
public class DimensionalTearerMachine extends BatchMegaMachine {

    public static final String SHAPE = "dimensional_tearer";
    public static final int PARALLEL_BASE = 256;
    private static final int[] THREADS = { 1, 2, 2, 4, 8 };

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            DimensionalTearerMachine.class,
            BatchMegaMachine.MANAGED_FIELD_HOLDER);

    public DimensionalTearerMachine(IMachineBlockEntity holder, Object... args) {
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
        return List.of(com.raishxn.gtna.common.data.GTNAGtoMegaRecipeTypes.DIMENSIONALLY_TRANSCENDENT_SHOCK_RECIPES);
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
        return builtPhases >= 3 ? 0.5 : 1.0;
    }

    @Override
    protected double speed(int builtPhases) {
        return builtPhases >= 4 ? 2.0 : 1.0;
    }
}
