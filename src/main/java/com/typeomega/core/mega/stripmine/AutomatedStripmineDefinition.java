package com.typeomega.core.mega.stripmine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.typeomega.core.mega.common.MegaDefinition;

/** Registration of the Automated Stripmine (Gigastructural Engineering port). */
public final class AutomatedStripmineDefinition {

    private AutomatedStripmineDefinition() {}

    public static MultiblockMachineDefinition register() {
        return MegaDefinition.register(
                AutomatedStripmineMachine.SHAPE,
                AutomatedStripmineMachine::new,
                GTCEu.id("block/casings/solid/machine_casing_robust_tungstensteel"),
                GTRecipeTypes.MACERATOR_RECIPES);
    }
}
