package com.typeomega.core.mega.precursornexus;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.typeomega.core.data.TypeOmegaRecipeTypes;
import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Precursor Science Nexus (D-500, D-536, D-535): runs Scanner research in bulk (F1-F2), unlocks
 * {@link TypeOmegaRecipeTypes#QUANTUM_COMPUTATION} at phase 3, 4x speed at phase 4, and up to 8 threads at phase 5.
 */
public class PrecursorScienceNexusMachine extends BatchMegaMachine {

    public static final String SHAPE = "precursor_science_nexus";
    public static final int PARALLEL_BASE = 64;
    private static final int[] THREADS = { 1, 2, 2, 4, 8 };

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            PrecursorScienceNexusMachine.class,
            BatchMegaMachine.MANAGED_FIELD_HOLDER);

    public PrecursorScienceNexusMachine(IMachineBlockEntity holder, Object... args) {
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
        return List.of(GTRecipeTypes.SCANNER_RECIPES, TypeOmegaRecipeTypes.QUANTUM_COMPUTATION);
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
    protected double speed(int builtPhases) {
        return builtPhases >= 4 ? 4.0 : 1.0;
    }

    @Override
    protected boolean recipeAllowed(GTRecipe recipe, int builtPhases) {
        // EN: Quantum Computation unlocks once phase 3 is built (D-536/D-535).
        // PT: Computação Quântica desbloqueia a partir da fase 3 construída (D-536/D-535).
        // ZH: 量子计算在第 3 阶段建成后解锁（D-536/D-535）。
        return builtPhases >= 3 || recipe.getType() != TypeOmegaRecipeTypes.QUANTUM_COMPUTATION;
    }
}
