package com.typeomega.core.mega.stripmine;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.mega.common.MegaMachine;

/**
 * Automated Stripmine (D-500): planetary-scale orbital drill ported from Gigastructural Engineering.
 * Runs Macerator recipes in massive parallel batches scaled by built phases.
 */
public class AutomatedStripmineMachine extends MegaMachine {

    public static final String SHAPE = "automated_stripmine";

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            AutomatedStripmineMachine.class, MegaMachine.MANAGED_FIELD_HOLDER);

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

    @Override
    protected boolean megaSecond(ServerLevel level) {
        // EN: 64x parallel mining per built phase handled by MegaMachine recipe logic
        // PT: 64x paralelo de mineração por fase construída gerenciado pelo MegaMachine
        // ZH: 每阶段 64 倍并行采矿由 MegaMachine 配方逻辑处理
        return isWorkingEnabled();
    }
}
