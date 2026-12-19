package com.typeomega.core.machine.fission;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;

import net.minecraft.world.item.DyeColor;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ExoMetallurgyMaterials;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

/**
 * EN: 15x22x15 Cryo-Fissile Reactor (Cryo-Cherenkov Containment Spire, EV-IV, Stellaris/GTL-Enhancedcore aesthetic).
 * PT: Reator Criofíssil 15x22x15 (Espira de Contenção Crio-Cherenkov, EV-IV, estética Stellaris/GTL-Enhancedcore).
 * ZH: 15x22x15 低温裂变反应堆（低温切伦科夫约束尖塔，EV-IV）。
 */
public final class CryoFissileReactor {

    /** 22 layers (y=0..21), 15 rows (z=0..14), 15 cols (x=0..14). */
    public static final String[][] LAYERS = {
            // y=0
            {
                    "....RRRRRRR....",
                    "...RRRRRRRRR...",
                    "..RRRRRRRRRRR..",
                    ".RRRRRRRRRRRRR.",
                    "RRRRRRRRRRRRRRR",
                    "RRRRRRRRRRRRRRR",
                    "RRRRRRRRRRRRRRR",
                    "RRRRRRRRRRRRRRR",
                    "RRRRRRRRRRRRRRR",
                    "RRRRRRRRRRRRRRR",
                    "RRRRRRRRRRRRRRR",
                    ".RRRRRRRRRRRRR.",
                    "..RRRRRRRRRRR..",
                    "...RRRRRRRRR...",
                    "....RRRRRRR....",
            },
            // y=1
            {
                    "...............",
                    "....RVVRVVR....",
                    "...RRRRRRRRR...",
                    "..RRRRRRRRRRR..",
                    ".RRRRRRRRRRRRR.",
                    ".VRRRSSSSSRRRV.",
                    ".VRRRSSSSSRRRV.",
                    ".RRRRSSSSSRRRR.",
                    ".VRRRSSSSSRRRV.",
                    ".VRRRSSSSSRRRV.",
                    ".RRRRRRRRRRRRR.",
                    "..RRRRRRRRRRR..",
                    "...RRRRRRRRR...",
                    "....RHV@VHR....",
                    "...............",
            },
            // y=2
            {
                    "...............",
                    ".RR.........RR.",
                    ".R...HRRRH...R.",
                    "....HRRRRRH....",
                    "...HRRRRRRRH...",
                    "..HRRPPPPPRRH..",
                    "..RRRPLLLPRRR..",
                    "..RRRPLLLPRRR..",
                    "..RRRPLLLPRRR..",
                    "..HRRPPPPPRRH..",
                    "...HRRRRRRRH...",
                    "....HRRRRRH....",
                    ".R...HVHVH...R.",
                    ".RR.........RR.",
                    "...............",
            },
            // y=3
            {
                    "...............",
                    ".RF.........FR.",
                    ".F...........F.",
                    "....R.....R....",
                    "...RHGGGGGHR...",
                    "....CS...SC....",
                    "....C.....C....",
                    "....C..L..C....",
                    "....C.....C....",
                    "....CS...SC....",
                    "...RHGGGGGHR...",
                    "....R.....R....",
                    ".F...........F.",
                    ".RF.........FR.",
                    "...............",
            },
            // y=4
            {
                    "...............",
                    "...............",
                    "..RR.......RR..",
                    "..R.R.....R.R..",
                    "...RRGGGGGRR...",
                    "...C.S...S.C...",
                    "...C..CPC..C...",
                    "...C..PWP..C...",
                    "...C..CPC..C...",
                    "...C.S...S.C...",
                    "...RRGGGGGRR...",
                    "..R.R.....R.R..",
                    "..RR.......RR..",
                    "...............",
                    "...............",
            },
            // y=5
            {
                    "...............",
                    "...............",
                    "..RF.......FR..",
                    "..F.R.....R.F..",
                    "...RRGGGGGRR...",
                    "....CS...SC....",
                    "....C.....C....",
                    "....C..L..C....",
                    "....C.....C....",
                    "....CS...SC....",
                    "...RRGGGGGRR...",
                    "..F.R.....R.F..",
                    "..RF.......FR..",
                    "...............",
                    "...............",
            },
            // y=6
            {
                    "...............",
                    "...............",
                    "..RR.......RR..",
                    "..R.R.....R.R..",
                    "...RRGGGGGRR...",
                    "...C.S...S.C...",
                    "...C.......C...",
                    "...C...W...C...",
                    "...C.......C...",
                    "...C.S...S.C...",
                    "...RRGGGGGRR...",
                    "..R.R.....R.R..",
                    "..RR.......RR..",
                    "...............",
                    "...............",
            },
            // y=7
            {
                    "...............",
                    "...............",
                    "...............",
                    "...RR.....RR...",
                    "...RRGGGGGRR...",
                    "....CS...SC....",
                    "....C.....C....",
                    "....C..L..C....",
                    "....C.....C....",
                    "....CS...SC....",
                    "...RRGGGGGRR...",
                    "...RR.....RR...",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=8
            {
                    "...............",
                    "...............",
                    "...............",
                    "...RR.....RR...",
                    "...RHRRRRRHR...",
                    "...C.S...S.C...",
                    "...C..CPC..C...",
                    "...C..PWP..C...",
                    "...C..CPC..C...",
                    "...C.S...S.C...",
                    "...RHRRRRRHR...",
                    "...RR.....RR...",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=9
            {
                    "...............",
                    "...............",
                    "...............",
                    "...RR.....RR...",
                    "...RRGGGGGRR...",
                    "....CS...SC....",
                    "....C.....C....",
                    "....C..L..C....",
                    "....C.....C....",
                    "....CS...SC....",
                    "...RRGGGGGRR...",
                    "...RR.....RR...",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=10
            {
                    "...............",
                    "...............",
                    "...............",
                    "...RR.....RR...",
                    "...RRGGGGGRR...",
                    "...C.S...S.C...",
                    "...C.......C...",
                    "...C...W...C...",
                    "...C.......C...",
                    "...C.S...S.C...",
                    "...RRGGGGGRR...",
                    "...RR.....RR...",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=11
            {
                    "...............",
                    "...............",
                    "...............",
                    "....R.....R....",
                    "...RRGGGGGRR...",
                    "....CS...SC....",
                    "....C.....C....",
                    "....C..L..C....",
                    "....C.....C....",
                    "....CS...SC....",
                    "...RRGGGGGRR...",
                    "....R.....R....",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=12
            {
                    "...............",
                    "...............",
                    "...............",
                    "....R.....R....",
                    "...RRGGGGGRR...",
                    "...C.S...S.C...",
                    "...C..CPC..C...",
                    "...C..PWP..C...",
                    "...C..CPC..C...",
                    "...C.S...S.C...",
                    "...RRGGGGGRR...",
                    "....R.....R....",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=13
            {
                    "...............",
                    "...............",
                    "...............",
                    "....R.....R....",
                    "...RHGGGGGHR...",
                    "....CS...SC....",
                    "....C.....C....",
                    "....C..L..C....",
                    "....C.....C....",
                    "....CS...SC....",
                    "...RHGGGGGHR...",
                    "....R.....R....",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=14
            {
                    "...............",
                    "...............",
                    "...............",
                    "....R.....R....",
                    "...RVGGGGGVR...",
                    "...C.S...S.C...",
                    "...C.......C...",
                    "...C...W...C...",
                    "...C.......C...",
                    "...C.S...S.C...",
                    "...RVGGGGGVR...",
                    "....R.....R....",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=15
            {
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "....VRRRRRV....",
                    "....RHRRRHR....",
                    "....RRGGGRR....",
                    "....RRGLGRR....",
                    "....RRGGGRR....",
                    "....RHRRRHR....",
                    "....VRRRRRV....",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=16
            {
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "......RLR......",
                    "......LWL......",
                    "......RLR......",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=17
            {
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "......FPF......",
                    "......PLP......",
                    "......FPF......",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=18
            {
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "......LLL......",
                    "......LWL......",
                    "......LLL......",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
                    "...............",
            },
            // y=19
            {
                    "...............",
                    ".....RRLRR.....",
                    "....RRLLLRR....",
                    "...LLLLLLLLL...",
                    "..RLL.....LLR..",
                    ".RRL.......LRR.",
                    ".RLL.......LLR.",
                    ".LLL.......LLL.",
                    ".RLL.......LLR.",
                    ".RRL.......LRR.",
                    "..RLL.....LLR..",
                    "...LLLLLLLLL...",
                    "....RRLLLRR....",
                    ".....RRLRR.....",
                    "...............",
            },
            // y=20
            {
                    "...............",
                    ".....RVRVR.....",
                    "....RRRRRRR....",
                    "...VRRRRRRRV...",
                    "..RRR.....RRR..",
                    ".RRR.......RRR.",
                    ".VRR.......RRV.",
                    ".RRR.......RRR.",
                    ".VRR.......RRV.",
                    ".RRR.......RRR.",
                    "..RRR.....RRR..",
                    "...VRRRRRRRV...",
                    "....RRRRRRR....",
                    ".....RVRVR.....",
                    "...............",
            },
            // y=21
            {
                    "...............",
                    "...............",
                    ".....HRHRH.....",
                    "....HRHRHRH....",
                    "...HR.....RH...",
                    "..HR.......RH..",
                    "..RH.......HR..",
                    "..HR.......RH..",
                    "..RH.......HR..",
                    "..HR.......RH..",
                    "...HR.....RH...",
                    "....HRHRHRH....",
                    ".....HRHRH.....",
                    "...............",
                    "...............",
            },
    };

    public static final MultiblockMachineDefinition CRYO_FISSILE_REACTOR = TypeOmegaMod.REGISTRATE
            .multiblock("cryo_fissile_reactor", CryoFissileReactorMachine::new)
            .langValue("Cryo-Fissile Reactor")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(TypeOmegaRecipeTypes.FISSION_CRYO)
            .recipeModifiers(GTRecipeModifiers.OC_NON_PERFECT)
            .appearanceBlock(GTBlocks.CASING_TITANIUM_STABLE)
            .pattern(def -> {
                var b = FactoryBlockPattern.start();
                for (int z = 0; z < 15; z++) {
                    String[] aisle = new String[LAYERS.length];
                    for (int y = 0; y < LAYERS.length; y++) {
                        aisle[y] = LAYERS[y][z];
                    }
                    b.aisle(aisle);
                }
                return b.where('@', Predicates.controller(blocks(def.getBlock())))
                        .where('R', blocks(GTBlocks.CASING_TITANIUM_STABLE.get()).setMinGlobalLimited(180)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.autoAbilities(true, false, false)))
                        .where('V', blocks(GTBlocks.CASING_ENGINE_INTAKE.get()))
                        .where('H', blocks(GTBlocks.CASING_GRATE.get()))
                        .where('C', blocks(GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get()))
                        .where('S', blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                        .where('G', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                        .where('F', Predicates.frames(ExoMetallurgyMaterials.ZIRCALOY))
                        .where('P', blocks(GTBlocks.CASING_TITANIUM_PIPE.get()))
                        .where('L', blocks(GTBlocks.LAMPS.get(DyeColor.CYAN).get()))
                        .where('W', blocks(GTBlocks.LAMPS.get(DyeColor.WHITE).get()))
                        .where('.', Predicates.any())
                        .build();
            })
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(GTMachineModels.createWorkableCasingMachineModel(
                    GTCEu.id("block/casings/solid/machine_casing_stable_titanium"),
                    GTCEu.id("block/multiblock/fusion_reactor"))
                    .andThen(builder -> builder.addDynamicRenderer(CryoCherenkovRenderer::new)))
            .register();

    private CryoFissileReactor() {}

    public static void init() {}
}
