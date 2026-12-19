package com.typeomega.core.mega.nidavellir;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GCYMRecipeTypes;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.raishxn.gtna.common.data.GTNARecipeType;
import com.typeomega.core.mega.StellarEraStore;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaRecipeEngine;
import com.typeomega.core.mega.engine.EnginePhysics.Region;
import com.typeomega.core.mega.system.StarPhysics.Kind;

import java.util.List;

/**
 * Controller of the Nidavellir Hyperforge (D-323): runs Alloy Blast Smelter and Ultimate Material Forge recipes
 * in huge parallel batches, each pressed under neutronium dust from the input buses; four times as fast around a
 * neutron star.
 */
public class NidavellirMachine extends MegaMachine implements NidavellirVisualCycle.Source {

    public static final String SHAPE = "nidavellir";

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(NidavellirMachine.class,
            MegaMachine.MANAGED_FIELD_HOLDER);

    private static final int[] THREADS = { 2, 3, 4, 6, 8 };

    @Persisted
    @DescSynced
    private int compression = 1;
    @Persisted
    private double progressTicks;
    @Persisted
    private net.minecraft.nbt.CompoundTag threadData = new net.minecraft.nbt.CompoundTag();
    @Persisted
    @DescSynced
    private long crafted;
    @Persisted
    @DescSynced
    private long neutroniumUsed;
    @DescSynced
    private String recipe = "";
    @DescSynced
    private String blocked = "";
    /**
     * What the screen shows: [0] parallel, [1] speed, [2] neutronium per batch, [3] neutronium in the buses,
     * [4] crafts this second, [5] EU this second, [6] magnetar (1/0), [7] pulsar wind (1/0), [8] working (1/0).
     */
    @DescSynced
    private double[] view = new double[9];
    @DescSynced
    private long visualEpoch = NidavellirVisualCycle.IDLE;
    @DescSynced
    private boolean visualWorking;
    /** Dev aid: seconds of shown work round a neutron star, for screenshots. */
    private int devShow;
    private final MegaRecipeEngine.MultiProgress progress = new MegaRecipeEngine.MultiProgress();
    private boolean loadedThreads;

    public NidavellirMachine(IMachineBlockEntity holder, Object... args) {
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

    // EN: Nidavellir requires a neutron star, pulsar or magnetar (D-446 A2).
    // PT: A Nidavellir exige estrela de nêutrons, pulsar ou magnetar (D-446 A2).
    // ZH: 尼达维勒要求系统恒星为中子星、脉冲星或磁星（D-446 A2）。
    @Override
    public boolean inPlace() {
        if (getLevel() == null) return false;
        if (!anyDimension() && !(getLevel() != null)) return false;
        if (getLevel().isClientSide) return view[6] > 0;
        var star = star();
        return star != null && star.kind == Kind.NEUTRON_STAR;
    }

    public int compression() {
        return Math.min(compression, maximumCompression());
    }

    public int maximumCompression() {
        return NidavellirPhysics.maxCompression(maxBuiltPhase());
    }

    public long crafted() {
        return crafted;
    }

    public long neutroniumUsed() {
        return neutroniumUsed;
    }

    public String recipe() {
        return recipe;
    }

    public String blocked() {
        return blocked;
    }

    public double[] view() {
        return view;
    }

    static List<GTRecipeType> types() {
        return List.of(GCYMRecipeTypes.ALLOY_BLAST_RECIPES, GTNARecipeType.ULTIMATE_MATERIAL_FORGE_RECIPES);
    }

    private static ItemStack neutroniumDust() {
        return ChemicalHelper.get(TagPrefix.dust, GTMaterials.Neutronium, 1);
    }

    @Override
    protected int maxBuiltPhase() {
        return NidavellirRegia.present() ? NidavellirRegia.LAST_PHASE : super.maxBuiltPhase();
    }

    @Override
    @org.jetbrains.annotations.Nullable
    public NidavellirVisualCycle.Sample regiaCycle(float partialTick) {
        if (!NidavellirRegia.present()) return null;
        var level = getLevel();
        return NidavellirVisualCycle.sample(visualEpoch, level == null ? 0 : level.getGameTime(), partialTick,
                visualWorking, isFormed() && isWorkingEnabled() && level != null);
    }

    @Override
    protected void stopped() {
        visualEpoch = NidavellirVisualCycle.IDLE;
        visualWorking = false;
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        stopped();
    }

    @Override
    public void onUnload() {
        stopped();
        super.onUnload();
    }

    @Override
    protected void onDeferredWorkSecond(ServerLevel level) {
        if (NidavellirRegia.present()) observeVisualWork(level, false);
    }

    private void observeVisualWork(ServerLevel level, boolean working) {
        // EN: Work credit, not a merely enabled controller, starts the six-second artistic cycle.
        // PT: O trabalho real, não o controlador meramente habilitado, inicia o ciclo visual de seis segundos.
        // ZH: 真实作业而非仅开启控制器触发六秒视觉循环。
        visualEpoch = NidavellirVisualCycle.updateEpoch(visualEpoch, level.getGameTime(), visualWorking, working);
        visualWorking = working;
    }

    // ------------------------------------------------------------------ effects

    @Override
    public float fxLevel(String effect) {
        boolean on = view[8] > 0;
        if (effect.equals("lens_beam") || effect.equals("lens4_glow")) return on ? 0.6f + compression * 0.15f : 0;
        if (effect.equals("neutron_star")) return view[6] > 0 ? 1 : 0.35f;
        return 1;
    }

    // ------------------------------------------------------------------ work

    @Override
    protected boolean megaSecond(ServerLevel level) {
        var star = star();
        boolean magnetar = star != null && star.kind == Kind.NEUTRON_STAR;
        if (!magnetar) {
            recipe = "";
            blocked = "no_neutron_star";
            view = new double[9];
            stopped();
            return false;
        }
        boolean wind = Region.PULSAR_VICINITY.reached(StellarEraStore.farthest(level.getServer(), networkOwner));
        int c = Math.min(compression(), NidavellirPhysics.maxCompression(phases));
        int perBatch = NidavellirPhysics.neutronium(c, wind);
        var dust = neutroniumDust();
        long have = count(s -> s.is(dust.getItem()));
        int parallel = NidavellirPhysics.parallel(c);
        double speed = NidavellirPhysics.SPEED_NEUTRON_STAR;
        if (!loadedThreads) {
            progress.load(threadData);
            if (progress.slots().isEmpty() && progressTicks > 0) progress.slot(0).ticks = progressTicks;
            loadedThreads = true;
        }
        int threads = THREADS[Math.max(1, Math.min(5, phases)) - 1];
        MegaRecipeEngine.Result result = new MegaRecipeEngine.Result(0, 0, "", "neutronium");
        if (isWorkingEnabled() && have >= perBatch) {
            result = MegaRecipeEngine.second(this, level, types(), new MegaRecipeEngine.Limits(parallel, speed,
                    NidavellirPhysics.EU_FACTOR, r -> true, (int) (have / perBatch), r -> 1, threads), progress);
            threadData = progress.save();
            progressTicks = progress.slot(0).ticks;
            long used = (long) result.batches() * perBatch;
            take(s -> s.is(dust.getItem()), used);
            neutroniumUsed += used;
            crafted += result.crafts();
        }
        recipe = result.recipe();
        blocked = result.blocked();
        boolean working = result.busy();
        if (devShow > 0) {
            devShow--;
            magnetar = working = true;
            speed = NidavellirPhysics.SPEED_NEUTRON_STAR;
            result = new MegaRecipeEngine.Result(parallel * 4L, 3.2e12, "gtceu:alloy_blast_smelter/naquadah_alloy", "");
            recipe = result.recipe();
            blocked = "";
            have = Math.max(have, 512);
        }
        if (NidavellirRegia.present()) observeVisualWork(level, working);
        view = new double[] { parallel, speed, perBatch, have, result.crafts(), result.eu(), magnetar ? 1 : 0,
                wind ? 1 : 0, working ? 1 : 0 };
        return working || isWorkingEnabled();
    }

    public void setCompression(int c) {
        compression = Math.max(0, Math.min(maximumCompression(), c));
    }

    // ------------------------------------------------------------------ screen

    @Override
    public ModularUI createUI(Player player) {
        return NidavellirScreen.create(this, player);
    }

    @Override
    public void handleDisplayClick(String data, ClickData click) {
        if (click.isRemote) return;
        switch (data) {
            case "press" -> setCompression(compression() + 1);
            case "ease" -> setCompression(compression() - 1);
            default -> {
                if (data.equals("dev_show") && !net.minecraftforge.fml.loading.FMLEnvironment.production) devShow = 600;
                else super.handleDisplayClick(data, click);
            }
        }
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.translatable("typeomega.nidavellir.state", (int) view[0], String.format("%.0f", view[1]))
                .withStyle(ChatFormatting.GOLD));
    }
}
