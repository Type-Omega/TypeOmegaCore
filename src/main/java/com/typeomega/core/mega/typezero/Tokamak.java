package com.typeomega.core.mega.typezero;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;
import com.typeomega.core.data.TypeOmegaTooltips;

/** R03: three successive material stages in the same 41 x 28 x 47 envelope; fusion mechanics remain HV. */
public final class Tokamak {

    public static final String ID = "tokamak_hv";
    // EN: One HV Dynamo Hatch carries 1 A, so the structure needs one per amp of the strongest fuel (D-He3, 4 A).
    // PT: Um Dynamo Hatch HV leva 1 A, então a estrutura pede um por ampere do combustível mais forte (D-He3, 4 A).
    // ZH: 一个 HV 动力仓承载 1 A，因此结构按最强燃料（D-He3，4 A）的安培数各需一个。
    public static final int DYNAMOS = (int) TypeZeroRecipes.DHE3_AMPS;

    /** The layout, legend in {@code data/typeomega/multiblock/typezero/tokamak_hv.txt}. */
    public static final String[][] AISLES = TypeZeroPattern.read(ID);

    public static final MultiblockMachineDefinition DEFINITION = TypeOmegaMod.REGISTRATE
            .multiblock(ID, TokamakMachine::new)
            .langValue("HV Tokamak")
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .allowFlip(false)
            .recipeType(TypeOmegaRecipeTypes.TOKAMAK_FUSION)
            .generator(true)
            // EN: Fixed output: the GTCEu overclock reads the dynamos as the voltage limit and would cancel fusion.
            // PT: Saída fixa: o overclock do GTCEu lê os dínamos como limite de tensão e cancelaria a fusão.
            // ZH: 输出固定：GTCEu 超频会把动力仓当作电压上限并取消聚变。
            .noRecipeModifier()
            .appearanceBlock(TypeZeroBlocks.NEUTRON_SHIELD_CASING)
            .pattern(TokamakStructure::pattern)
            .shapeInfos(TokamakStructure::previews)
            .modelProperty(com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS,
                    com.gregtechceu.gtceu.api.machine.trait.RecipeLogic.Status.IDLE)
            .model(com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel(
                    TypeOmegaMod.id("block/casings/neutron_shield_casing"),
                    com.gregtechceu.gtceu.GTCEu.id("block/multiblock/fusion_reactor"))
                    .andThen(builder -> builder.addDynamicRenderer(TokamakRenderer::new)))
            .tooltipBuilder(TypeOmegaTooltips.lazy(ID))
            .register();

    private Tokamak() {}

    public static void init() {}
}
