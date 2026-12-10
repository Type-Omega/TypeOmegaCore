package com.typeomega.core.mega.common;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import java.util.List;

/**
 * // EN: Base for D-500/D-528/D-536 batch megastructures: runs {@link MegaRecipeEngine} v2 with
 * // EN: era-scaled parallels, per-phase threads, and qualitative phase unlocks (speed, EU, recipes).
 * // PT: Base das megaestruturas em lote (D-500/D-528/D-536): roda {@link MegaRecipeEngine} v2 com
 * // PT: paralelos escalados por era, threads por fase e desbloqueios qualitativos por fase.
 * // ZH: 批量巨构基类（D-500/D-528/D-536）：运行支持时代并行、分阶段多线程与阶段质变解锁的 MegaRecipeEngine v2。
 */
public abstract class BatchMegaMachine extends MegaMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(BatchMegaMachine.class,
            MegaMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    private CompoundTag threadData = new CompoundTag();
    @Persisted
    @DescSynced
    private long crafted;
    @DescSynced
    private String recipe = "";
    @DescSynced
    private String blocked = "";
    @DescSynced
    private long parallel;
    @DescSynced
    private int maxThreads = 1;
    @DescSynced
    private int activeThreads;
    private final MegaRecipeEngine.MultiProgress progress = new MegaRecipeEngine.MultiProgress();
    private boolean loadedThreads;

    protected BatchMegaMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    protected abstract List<GTRecipeType> types();

    protected abstract int parallelPerPhase();

    protected long parallel(int builtPhases) {
        return (long) parallelPerPhase() * Math.max(1, builtPhases);
    }

    protected int threads(int builtPhases) {
        return 1;
    }

    protected double speed(int builtPhases) {
        return 1.0;
    }

    protected double euFactor(int builtPhases) {
        return 1.0;
    }

    protected boolean recipeAllowed(GTRecipe recipe, int builtPhases) {
        return true;
    }

    public long crafted() {
        return crafted;
    }

    public String blocked() {
        return blocked;
    }

    public long parallel() {
        return parallel;
    }

    public int maxThreads() {
        return maxThreads;
    }

    public int activeThreads() {
        return activeThreads;
    }

    /** The active recipe summary, empty while it waits. */
    public String recipe() {
        return recipe;
    }

    @Override
    public com.lowdragmc.lowdraglib.gui.modular.ModularUI createUI(net.minecraft.world.entity.player.Player player) {
        return com.typeomega.core.mega.common.ui.MegaWorkScreen.batch(this, player);
    }

    @Override
    protected boolean megaSecond(ServerLevel level) {
        int built = Math.max(1, phases);
        parallel = parallel(built);
        maxThreads = threads(built);
        if (!loadedThreads) {
            progress.load(threadData);
            loadedThreads = true;
        }
        MegaRecipeEngine.Result result = new MegaRecipeEngine.Result(0, 0, "", "");
        if (isWorkingEnabled()) {
            result = MegaRecipeEngine.second(this, level, types(),
                    new MegaRecipeEngine.Limits(parallel, speed(built), euFactor(built),
                            r -> recipeAllowed(r, built), MegaRecipeEngine.MAX_BATCHES, r -> 1, maxThreads),
                    progress);
            threadData = progress.save();
            crafted += result.crafts();
        }
        recipe = result.recipe();
        blocked = result.blocked();
        activeThreads = result.activeThreads();
        return result.busy() || isWorkingEnabled();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.translatable("typeomega.batch_mega.state", parallel, crafted)
                .withStyle(ChatFormatting.AQUA));
        text.add(Component.translatable("typeomega.batch_mega.threads", activeThreads, maxThreads)
                .withStyle(ChatFormatting.GRAY));
        if (!blocked.isEmpty())
            text.add(Component.translatable("typeomega.batch_mega.blocked." + blocked)
                    .withStyle(ChatFormatting.RED));
    }
}
