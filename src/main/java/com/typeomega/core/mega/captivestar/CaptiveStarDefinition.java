package com.typeomega.core.mega.captivestar;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.typeomega.core.mega.common.MegaDefinition;

/** Registration of the Captive Star (Sparble's Stellar Hyperconstructs port). */
public final class CaptiveStarDefinition {

    private CaptiveStarDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(
                CaptiveStarMachine.SHAPE,
                CaptiveStarMachine::new,
                GTCEu.id("block/casings/fusion/fusion_casing_mk2"),
                GTRecipeTypes.PLASMA_GENERATOR_FUELS);
    }
}
