package com.typeomega.core.mega.stripmine;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import com.raishxn.gtna.common.data.GTNAGtoMegaRecipeTypes;
import com.raishxn.gtna.common.data.GTNARecipeType;
import com.typeomega.core.mega.common.BatchMegaMachine;

import java.util.List;

/**
 * Automated Stripmine (D-500, D-534): opens Type I with Electric Void Mining (F1-F2),
 * unlocking Bedrock Drilling Rig and a 20% EU cut at phase 3, double speed at phase 4,
 * and up to 4 concurrent threads / 2,048 parallels at phase 5.
 */
public class AutomatedStripmineMachine extends BatchMegaMachine {

    public static final String SHAPE = "automated_stripmine";
    public static final int PARALLEL_BASE = 128;
    private static final int[] THREADS = { 1, 2, 2, 3, 4 };

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            AutomatedStripmineMachine.class,
            BatchMegaMachine.MANAGED_FIELD_HOLDER);

    public AutomatedStripmineMachine(IMachineBlockEntity holder, Object... args) {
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
        return List.of(GTNAGtoMegaRecipeTypes.BEDROCK_DRILLING_RIG_RECIPES,
                GTNARecipeType.ELECTRIC_VOID_MINING_RECIPES);
    }

    public static long parallelForPhase(int builtPhases) {
        return (long) PARALLEL_BASE << (Math.max(1, Math.min(5, builtPhases)) - 1);
    }

    public static int threadsForPhase(int builtPhases) {
        return THREADS[Math.max(1, Math.min(5, builtPhases)) - 1];
    }

    @Override
    protected List<GTRecipeType> types() {
        return runs();
    }

    @Override
    protected int parallelPerPhase() {
        return PARALLEL_BASE;
    }

    @Override
    protected long parallel(int builtPhases) {
        return parallelForPhase(builtPhases);
    }

    @Override
    protected int threads(int builtPhases) {
        return threadsForPhase(builtPhases);
    }

    @Override
    protected double euFactor(int builtPhases) {
        return builtPhases >= 3 ? 0.8 : 1.0;
    }

    @Override
    protected double speed(int builtPhases) {
        return builtPhases >= 4 ? 2.0 : 1.0;
    }

    @Override
    protected boolean recipeAllowed(GTRecipe recipe, int builtPhases) {
        // EN: Phase 1-2 run Electric Void Mining only; Phase 3 unlocks Bedrock Drilling Rig (D-534).
        // PT: Fases 1-2 rodam apenas Mineração do Vazio Elétrica; a Fase 3 libera Bedrock Drilling Rig (D-534).
        // ZH: 第 1-2 阶段仅运行电力虚空采矿；第 3 阶段解锁基岩钻井平台（D-534）。
        return builtPhases >= 3 || recipe.getType() != GTNAGtoMegaRecipeTypes.BEDROCK_DRILLING_RIG_RECIPES;
    }
}
