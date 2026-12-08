package com.typeomega.core.mega.dyson;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.MegaDefinition;
import com.typeomega.core.mega.common.MegaDefinition.Hatch;

/** Registration of the Precursor Dyson Sphere; loaded only with GTNA (see TypeOmegaMegastructures). */
public final class PrecursorDysonDefinition {

    private PrecursorDysonDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(PrecursorDysonMachine.SHAPE, PrecursorDysonMachine::new,
                TypeOmegaMod.id("block/casing/omega_hyper_alloy_casing"),
                new Hatch(PartAbility.IMPORT_ITEMS, 4));
    }
}
