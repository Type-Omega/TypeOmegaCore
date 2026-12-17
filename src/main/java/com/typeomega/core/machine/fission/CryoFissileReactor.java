package com.typeomega.core.machine.fission;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;

import net.minecraft.world.item.DyeColor;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ExoMetallurgyMaterials;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

/**
 * EN: 9x11x9 Cryo-Fissile Reactor (Option C: Monumental Cherenkov Tower, EV-IV).
 * PT: Reator Criofíssil 9x11x9 (Opção C: Torre Cherenkov Monumental, EV-IV).
 * ZH: 9x11x9 低温裂变反应堆（方案 C：纪念碑级切伦科夫塔，EV-IV）。
 */
public final class CryoFissileReactor {

    /** 11 layers (y=0..10), 9 rows (z=0..8), 9 cols (x=0..8). */
    public static final String[][] LAYERS = {
            { "..TTTTT..", ".TTTTTTT.", "TTTTTTTTT", "TTTTTTTTT", "TTTTTTTTT", "TTTTTTTTT", "TTTTTTTTT", ".TTTTTTT.",
                    "..TTTTT.." },
            { "..YYYYY..", ".Y..F..Y.", "Y..GGG..Y", "Y.G...G.Y", "YFG.P.GFY", "Y.G...G.Y", "Y..GGG..Y", ".Y..F..Y.",
                    "..YY@YY.." },
            { ".........", "..F...F..", "..CGGGC..", "..G...G..", "..G.L.G..", "..G...G..", "..CGGGC..", "..F...F..",
                    "........." },
            { ".........", "..F...F..", "..CGGGC..", "..G.P.G..", "..GPLPG..", "..G.P.G..", "..CGGGC..", "..F...F..",
                    "........." },
            { ".........", "..F...F..", "..CCCCC..", "..C...C..", "..C.L.C..", "..C...C..", "..CCCCC..", "..F...F..",
                    "........." },
            { ".........", "..F...F..", "..CGGGC..", "..G...G..", "..G.L.G..", "..G...G..", "..CGGGC..", "..F...F..",
                    "........." },
            { ".........", "..F...F..", "..CGGGC..", "..G.P.G..", "..GPLPG..", "..G.P.G..", "..CGGGC..", "..F...F..",
                    "........." },
            { ".........", "..FFFFF..", ".FCCCCCF.", ".FC...CF.", ".FC.L.CF.", ".FC...CF.", ".FCCCCCF.", "..FFFFF..",
                    "........." },
            { ".........", ".........", "..TTTTT..", ".TTTTTTT.", ".TTTPTTT.", ".TTTTTTT.", "..TTTTT..", ".........",
                    "........." },
            { ".........", ".........", "...FFF...", "..F.P.F..", "..FPPPF..", "..F.P.F..", "...FFF...", ".........",
                    "........." },
            { ".........", ".........", ".........", "...CCC...", "..CTTTC..", "...CCC...", ".........", ".........",
                    "........." },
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
                for (int z = 0; z < 9; z++) {
                    String[] aisle = new String[LAYERS.length];
                    for (int y = 0; y < LAYERS.length; y++) {
                        aisle[y] = LAYERS[y][z];
                    }
                    b.aisle(aisle);
                }
                return b.where('@', Predicates.controller(blocks(def.getBlock())))
                        .where('T', blocks(GTBlocks.CASING_TITANIUM_STABLE.get()).setMinGlobalLimited(60)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.autoAbilities(true, false, false)))
                        .where('C', blocks(GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get()))
                        .where('G', blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
                        .where('F', Predicates.frames(ExoMetallurgyMaterials.ZIRCALOY))
                        .where('P', blocks(GTBlocks.CASING_TITANIUM_PIPE.get()))
                        .where('L', blocks(GTBlocks.LAMPS.get(DyeColor.CYAN).get()))
                        .where('Y', blocks(GTBlocks.YELLOW_STRIPES_BLOCK_A.get()))
                        .where('.', Predicates.any())
                        .build();
            })
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_stable_titanium"),
                    GTCEu.id("block/multiblock/fusion_reactor"))
            .register();

    private CryoFissileReactor() {}

    public static void init() {}
}
