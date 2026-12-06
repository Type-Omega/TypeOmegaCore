package com.typeomega.core.mega.precursornexus;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.typeomega.core.mega.common.MegaDefinition;

/** Registration of the Precursor Science Nexus (ACOT port). */
public final class PrecursorScienceNexusDefinition {

    private PrecursorScienceNexusDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(
                PrecursorScienceNexusMachine.SHAPE,
                PrecursorScienceNexusMachine::new,
                GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
                GTRecipeTypes.SCANNER_RECIPES);
    }
}
