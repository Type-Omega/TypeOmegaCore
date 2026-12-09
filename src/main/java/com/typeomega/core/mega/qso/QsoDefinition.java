package com.typeomega.core.mega.qso;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import com.typeomega.core.data.TypeOmegaRecipeTypes;
import com.typeomega.core.mega.common.MegaDefinition;

/** Registration of the Quasi-Stellar Obliterator; loaded only with GTNA (see TypeOmegaMegastructures). */
public final class QsoDefinition {

    private QsoDefinition() {}

    /** No hatches: it draws from the Nexus network and its harvest is negentropy. */
    public static MultiblockMachineDefinition register() {
        var def = MegaDefinition.register(QsoMachine.SHAPE, QsoMachine::new,
                GTCEu.id("block/casings/fusion/fusion_casing_mk3"));
        MegaDefinition.WORKSTATIONS.put(def, () -> java.util.List.of(TypeOmegaRecipeTypes.NEGENTROPY_HARVEST));
        return def;
    }
}
