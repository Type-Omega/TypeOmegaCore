package com.typeomega.core.mega.nanite;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Nanite Disassembler (D-528, D-536): reverse-assembles complex components across up to 8 threads / 8,192
 * parallels, with 50% EU cut at phase 4 and 4x speed at phase 5.
 */
public class NaniteDisassemblerMachine extends BatchMegaMachine {

    public static final String SHAPE = "nanite_disassembler";
    public static final int PARALLEL_BASE = 512;
    private static final int[] THREADS = { 1, 2, 2, 4, 8 };

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            NaniteDisassemblerMachine.class,
            BatchMegaMachine.MANAGED_FIELD_HOLDER);

    public NaniteDisassemblerMachine(IMachineBlockEntity holder, Object... args) {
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
        return List.of(com.raishxn.gtna.common.data.GTNAGtoMegaRecipeTypes.DISASSEMBLY_RECIPES);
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
        return builtPhases >= 4 ? 0.5 : 1.0;
    }

    @Override
    protected double speed(int builtPhases) {
        return builtPhases >= 5 ? 4.0 : 1.0;
    }
}
