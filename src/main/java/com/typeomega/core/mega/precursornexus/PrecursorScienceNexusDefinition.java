package com.typeomega.core.mega.precursornexus;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import com.typeomega.core.mega.common.MegaDefinition;
import com.typeomega.core.mega.common.MegaDefinition.Hatch;

/** Registration of the Precursor Science Nexus; loaded only with GTNA (see TypeOmegaMegastructures). */
public final class PrecursorScienceNexusDefinition {

    private PrecursorScienceNexusDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(PrecursorScienceNexusMachine.SHAPE, PrecursorScienceNexusMachine::new,
                com.typeomega.core.TypeOmegaMod.id("block/casing/omega_matrioshka_computronium"),
                PrecursorScienceNexusMachine::runs,
                new Hatch(PartAbility.IMPORT_ITEMS, 2), new Hatch(PartAbility.IMPORT_FLUIDS, 1),
                new Hatch(PartAbility.EXPORT_ITEMS, 2));
    }
}
