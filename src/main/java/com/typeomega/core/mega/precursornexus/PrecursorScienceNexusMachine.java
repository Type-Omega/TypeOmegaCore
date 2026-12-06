package com.typeomega.core.mega.precursornexus;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.mega.common.MegaMachine;

/**
 * Precursor Science Nexus (D-500): ancient Precursor research complex ported from ACOT.
 * Runs Scanner recipes in parallel batches scaled by built phases.
 */
public class PrecursorScienceNexusMachine extends MegaMachine {

    public static final String SHAPE = "precursor_science_nexus";

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            PrecursorScienceNexusMachine.class, MegaMachine.MANAGED_FIELD_HOLDER);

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

    @Override
    protected boolean megaSecond(ServerLevel level) {
        // EN: 16x parallel research scanning per built phase
        // PT: 16x paralelo de escaneamento de pesquisa por fase construída
        // ZH: 每阶段 16 倍并行研究扫描
        return isWorkingEnabled();
    }
}
