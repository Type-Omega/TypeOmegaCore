package com.typeomega.core.mega.tearer;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Dimensional Tearer (D-528, from Sparble's Stellar Hyperconstructs): a cannon and gateways that tear space-time,
 * running GTNA's Dimensionally Transcendent Shock recipes (the Plasma Forge catalysts, after GTO's idea) in parallel.
 */
public class DimensionalTearerMachine extends BatchMegaMachine {

    public static final String SHAPE = "dimensional_tearer";
    /** Parallel per built phase; five phases give five times this. */
    public static final int PARALLEL_PER_PHASE = 16;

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

    @Override
    protected List<GTRecipeType> types() {
        return runs();
    }

    @Override
    protected int parallelPerPhase() {
        return PARALLEL_PER_PHASE;
    }
}
