package com.typeomega.core.mega.captivestar;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.mega.common.MegaMachine;

/**
 * Captive Star (D-500): containment cage around a captive star ported from Sparble's Stellar Hyperconstructs.
 * Runs Plasma Generator recipes in parallel batches scaled by built phases.
 */
public class CaptiveStarMachine extends MegaMachine {

    public static final String SHAPE = "captive_star";

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            CaptiveStarMachine.class, MegaMachine.MANAGED_FIELD_HOLDER);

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

    @Override
    protected boolean megaSecond(ServerLevel level) {
        // EN: 32x parallel plasma generation per built phase
        // PT: 32x paralelo de geração de plasma por fase construída
        // ZH: 每阶段 32 倍并行等离子发电
        return isWorkingEnabled();
    }
}
