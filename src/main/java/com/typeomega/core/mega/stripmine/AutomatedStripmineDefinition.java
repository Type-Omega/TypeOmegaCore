package com.typeomega.core.mega.stripmine;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import com.typeomega.core.mega.common.MegaDefinition;
import com.typeomega.core.mega.common.MegaDefinition.Hatch;

/** Registration of the Automated Stripmine; loaded only with GTNA (see TypeOmegaMegastructures). */
public final class AutomatedStripmineDefinition {

    private AutomatedStripmineDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(AutomatedStripmineMachine.SHAPE, AutomatedStripmineMachine::new,
                com.typeomega.core.TypeOmegaMod.id("block/casing/omega_hyper_alloy_casing"),
                AutomatedStripmineMachine::runs,
                new Hatch(PartAbility.IMPORT_ITEMS, 4), new Hatch(PartAbility.EXPORT_ITEMS, 4));
    }
}
