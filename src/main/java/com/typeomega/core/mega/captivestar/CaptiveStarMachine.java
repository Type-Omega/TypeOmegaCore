package com.typeomega.core.mega.captivestar;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Captive Star (D-500, from Sparble's Stellar Hyperconstructs): a containment cage round a captive star that burns
 * plasma fuels in parallel and delivers the EU to the owner's Nexus network.
 */
public class CaptiveStarMachine extends BatchMegaMachine {

    public static final String SHAPE = "captive_star";
    /** Parallel per built phase; five phases give five times this. */
    public static final int PARALLEL_PER_PHASE = 32;

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(CaptiveStarMachine.class,
            BatchMegaMachine.MANAGED_FIELD_HOLDER);

    public CaptiveStarMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public String shapeName() {
        return SHAPE;
    }

    public static List<GTRecipeType> runs() {
        return List.of(GTRecipeTypes.PLASMA_GENERATOR_FUELS);
    }

    @Override
    protected List<GTRecipeType> types() {
        return runs();
    }

    @Override
    protected int parallelPerPhase() {
        return PARALLEL_PER_PHASE;
    }

    // EN: Plasma fuel recipes carry output EU, which the engine passes here as the batch's cost: the cage delivers it.
    // PT: Receitas de combustível de plasma têm EU de saída, que o motor passa aqui como custo do lote: a gaiola
    // entrega.
    // ZH: 等离子燃料配方带有输出 EU，引擎将其作为批次成本传入此处：约束笼将其输送出去。
    @Override
    public boolean pay(ServerLevel level, double eu) {
        payOut(level, eu);
        return true;
    }
}
