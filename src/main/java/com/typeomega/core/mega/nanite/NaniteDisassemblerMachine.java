package com.typeomega.core.mega.nanite;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Nanite Disassembler (D-528, from Sparble's Stellar Hyperconstructs): a nanite swarm that takes assembled things
 * apart, running GTNA's Disassembly recipes (after GTO's idea) in parallel.
 */
public class NaniteDisassemblerMachine extends BatchMegaMachine {

    public static final String SHAPE = "nanite_disassembler";
    /** Parallel per built phase; five phases give five times this. */
    public static final int PARALLEL_PER_PHASE = 32;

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

    @Override
    protected List<GTRecipeType> types() {
        return runs();
    }

    @Override
    protected int parallelPerPhase() {
        return PARALLEL_PER_PHASE;
    }
}
