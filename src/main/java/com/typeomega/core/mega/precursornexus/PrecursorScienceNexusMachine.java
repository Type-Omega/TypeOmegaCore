package com.typeomega.core.mega.precursornexus;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Precursor Science Nexus (D-500, from ACOT): a Precursor research complex that runs Scanner recipes (research data) in
 * parallel.
 */
public class PrecursorScienceNexusMachine extends BatchMegaMachine {

    public static final String SHAPE = "precursor_science_nexus";
    /** Parallel per built phase; five phases give five times this. */
    public static final int PARALLEL_PER_PHASE = 16;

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
        return List.of(GTRecipeTypes.SCANNER_RECIPES);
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
