package com.typeomega.core.mega.nanite;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.MegaDefinition;
import com.typeomega.core.mega.common.MegaDefinition.Hatch;

/** Registration of the Nanite Disassembler; loaded only with GTNA (see TypeOmegaMegastructures). */
public final class NaniteDisassemblerDefinition {

    private NaniteDisassemblerDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(NaniteDisassemblerMachine.SHAPE, NaniteDisassemblerMachine::new,
                TypeOmegaMod.id("block/casing/omega_hyper_alloy_casing"), NaniteDisassemblerMachine::runs,
                new Hatch(PartAbility.IMPORT_ITEMS, 4), new Hatch(PartAbility.EXPORT_ITEMS, 4),
                new Hatch(PartAbility.EXPORT_FLUIDS, 2));
    }
}
