package com.typeomega.core.mega.common;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import java.util.List;

/**
 * A megastructure that runs one family of GTCEu recipes through {@link MegaRecipeEngine}, with a parallel that grows
 * with the built phases (D-500: Automated Stripmine, Captive Star, Precursor Science Nexus).
 */
public abstract class BatchMegaMachine extends MegaMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(BatchMegaMachine.class,
            MegaMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    private double progressTicks;
    @Persisted
    @DescSynced
    private long crafted;
    @DescSynced
    private String recipe = "";
    @DescSynced
    private String blocked = "";
    @DescSynced
    private int parallel;
    private final MegaRecipeEngine.Progress progress = new MegaRecipeEngine.Progress();

    protected BatchMegaMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** The recipe types it runs. */
    protected abstract List<GTRecipeType> types();

    /** Parallel per built phase. */
    protected abstract int parallelPerPhase();

    public long crafted() {
        return crafted;
    }

    public String blocked() {
        return blocked;
    }

    public int parallel() {
        return parallel;
    }

    /** The recipe it last ran, empty while it waits. */
    public String recipe() {
        return recipe;
    }

    @Override
    public com.lowdragmc.lowdraglib.gui.modular.ModularUI createUI(net.minecraft.world.entity.player.Player player) {
        return com.typeomega.core.mega.common.ui.MegaWorkScreen.batch(this, player);
    }

    @Override
    protected boolean megaSecond(ServerLevel level) {
        parallel = parallelPerPhase() * Math.max(1, phases);
        MegaRecipeEngine.Result result = new MegaRecipeEngine.Result(0, 0, "", "");
        if (isWorkingEnabled()) {
            progress.ticks = progressTicks;
            result = MegaRecipeEngine.second(this, level, types(),
                    new MegaRecipeEngine.Limits(parallel, 1, 1, r -> true), progress);
            progressTicks = progress.ticks;
            crafted += result.crafts();
        }
        recipe = result.recipe();
        blocked = result.blocked();
        return result.busy() || isWorkingEnabled();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.translatable("typeomega.batch_mega.state", parallel, crafted)
                .withStyle(ChatFormatting.AQUA));
        if (!blocked.isEmpty())
            text.add(Component.translatable("typeomega.batch_mega.blocked." + blocked)
                    .withStyle(ChatFormatting.RED));
    }
}
