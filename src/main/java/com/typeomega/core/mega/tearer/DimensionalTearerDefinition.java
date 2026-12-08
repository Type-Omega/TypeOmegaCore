package com.typeomega.core.mega.tearer;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.MegaDefinition;
import com.typeomega.core.mega.common.MegaDefinition.Hatch;

/** Registration of the Dimensional Tearer; loaded only with GTNA (see TypeOmegaMegastructures). */
public final class DimensionalTearerDefinition {

    private DimensionalTearerDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(DimensionalTearerMachine.SHAPE, DimensionalTearerMachine::new,
                TypeOmegaMod.id("block/casing/omega_dark_matter_casing"), DimensionalTearerMachine::runs,
                new Hatch(PartAbility.IMPORT_ITEMS, 2), new Hatch(PartAbility.IMPORT_FLUIDS, 4),
                new Hatch(PartAbility.EXPORT_FLUIDS, 2));
    }
}
