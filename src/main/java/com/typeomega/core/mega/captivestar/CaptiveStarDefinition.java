package com.typeomega.core.mega.captivestar;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import com.typeomega.core.mega.common.MegaDefinition;
import com.typeomega.core.mega.common.MegaDefinition.Hatch;

/** Registration of the Captive Star; loaded only with GTNA (see TypeOmegaMegastructures). */
public final class CaptiveStarDefinition {

    private CaptiveStarDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(CaptiveStarMachine.SHAPE, CaptiveStarMachine::new,
                com.typeomega.core.TypeOmegaMod.id("block/casing/omega_stellar_casing"), CaptiveStarMachine::runs,
                new Hatch(PartAbility.IMPORT_FLUIDS, 4), new Hatch(PartAbility.EXPORT_FLUIDS, 2));
    }
}
