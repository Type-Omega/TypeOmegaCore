package com.typeomega.core.mega.stripmine;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Automated Stripmine (D-500, from Gigastructural Engineering): a planet-cracking drill rig that mines Bedrockium (GTNA
 * Bedrock Drilling Rig, after GTO) and ore (GTNA Electric Void Mining) in parallel.
 */
public class AutomatedStripmineMachine extends BatchMegaMachine {

    public static final String SHAPE = "automated_stripmine";
    /** Parallel per built phase; five phases give five times this. */
    public static final int PARALLEL_PER_PHASE = 64;

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            AutomatedStripmineMachine.class,
            BatchMegaMachine.MANAGED_FIELD_HOLDER);

    public AutomatedStripmineMachine(IMachineBlockEntity holder, Object... args) {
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
        return List.of(com.raishxn.gtna.common.data.GTNAGtoMegaRecipeTypes.BEDROCK_DRILLING_RIG_RECIPES,
                com.raishxn.gtna.common.data.GTNARecipeType.ELECTRIC_VOID_MINING_RECIPES);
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
