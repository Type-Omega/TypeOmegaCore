package com.typeomega.core.mega.common;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;

import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

import com.raishxn.gtna.common.machine.multiblock.originals.OriginalMachine;
import org.jetbrains.annotations.VisibleForTesting;

/**
 * Base of the megastructures (D-311, D-316): a pattern in five phases from {@link MegaShape}, where phases 2 to
 * 5 may be missing (their places accept air) and a phase counts once all its blocks and those before it are in
 * place; moving pieces leave the world while it runs ({@link MegaCapture}); built on GTNA's originals (incremental
 * structure checks, Nexus network power).
 */
public abstract class MegaMachine extends OriginalMachine implements IMachineLife, MegaFxSource {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(MegaMachine.class,
            OriginalMachine.MANAGED_FIELD_HOLDER);

    /** Seconds between phase counts while it runs (a count reads every position of the structure). */
    static final int RECOUNT_SECONDS = 30;

    /** GameTests run in the overworld: lets them stand in for the Nexus System. */
    @VisibleForTesting
    public static boolean anyDimensionForTests;

    @Persisted
    @DescSynced
    protected int phases;
    @Persisted
    @DescSynced
    private boolean captured;
    /** Phases whose moving pieces are in the controller. */
    @Persisted
    @DescSynced
    private int capturedPhases;
    /** Running this second: what the renderer animates. */
    @DescSynced
    protected boolean running;
    /** onStructureFormed ran in this session (the tick is subscribed). */
    private boolean started;
    private boolean recount = true;
    private int sinceCount;
    private int alertCooldown;

    protected MegaMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** Name of the data folder under {@code typeomega_mega/}. */
    public abstract String shapeName();

    public MegaShape shape() {
        return MegaShape.get(shapeName());
    }

    public int phases() {
        return phases;
    }

    public boolean isRunning() {
        return running && isFormed();
    }

    /** Why it is not running, as the key suffix its screen uses ({@code <id>.ui.idle.<reason>}); empty if none. */
    public String blocked() {
        return "";
    }

    /** Moving pieces are in the controller and drawn by the renderer. */
    public boolean isCaptured() {
        return captured && isFormed();
    }

    public int capturedPhases() {
        return isCaptured() ? capturedPhases : 0;
    }

    /** Where it works: anywhere at the base (D-471 removed the star-system dimensions). */
    public boolean inPlace() {
        return anyDimension() || getLevel() != null;
    }

    // EN: A Creative Environment Hatch (dev only) lets the megastructure work outside the star systems,
    // EN: around a simulated star, with free power. Synced so the client draws it as in place.
    // PT: Um Creative Environment Hatch (só dev) deixa a mega trabalhar fora dos sistemas estelares,
    // PT: em volta de uma estrela simulada, com energia grátis. Sincronizado para o cliente desenhá-la no lugar.
    // ZH: 创造环境仓（仅开发）让巨构在星系之外、围绕模拟恒星以免费能量运行；同步给客户端以便正确渲染。
    @com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced
    private boolean simulated;

    /** True in GameTests or with a Creative Environment Hatch in the structure. */
    public boolean anyDimension() {
        if (anyDimensionForTests || simulated) return true;
        return getLevel() != null && !getLevel().isClientSide && environment() != null;
    }

    @org.jetbrains.annotations.Nullable
    private MegaEnvironment environment() {
        if (!isFormed()) return null;
        for (var part : getParts()) if (part instanceof MegaEnvironment env) return env;
        return null;
    }

    /**
     * The star of the system this machine stands in (GameTests: the Nexus System's), or null outside the star
     * systems. Server side only.
     */
    @org.jetbrains.annotations.Nullable
    public com.typeomega.core.mega.system.StarSystems.Star star() {
        if (!(getLevel() instanceof ServerLevel level)) return null;
        var env = environment();
        if (env != null) return MegaEnvironment.star(level, env);
        usesStar = true;
        // EN: D-471: no star-system dimensions; every megastructure works on the home star until the Stellar Chamber
        // lets it pick another star of its team.
        // PT: D-471: sem dimensões de sistema estelar; toda megaestrutura trabalha na estrela de casa até a Câmara
        // Estelar deixar escolher outra estrela do time.
        // ZH: D-471：不再有星系维度；在恒星舱允许选择团队的其他恒星之前，所有巨构都作用于母星。
        return com.typeomega.core.mega.system.StarSystems.get(level.getServer())
                .star(com.typeomega.core.mega.system.StarSystems.homeKey(starTeam()));
    }

    /** The team whose stars this megastructure works on (its owner's FTB team), or null without an owner. */
    @org.jetbrains.annotations.Nullable
    public java.util.UUID starTeam() {
        java.util.UUID owner = getOwnerUUID();
        if (owner == null) owner = testOwner;
        return owner == null ? null : com.typeomega.core.kardashev.KardashevLedger.teamOf(owner);
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void onStructureFormed() {
        boolean firstForm = !started;
        super.onStructureFormed();
        com.typeomega.core.mega.common.collision.ExoskeletonCollisionRegistry.update(this);
        started = true;
        recount = true;
        if (firstForm && getLevel() instanceof ServerLevel sl && sl.getGameTime() > 40) {
            playMegaSound(sl, TypeOmegaMegaSounds.FORM.get(), 3.0f);
        }
    }

    /**
     * A megastructure saved as formed comes back formed but without its tick: GTNA's StructureWatch skips formed
     * machines. The first poll after loading forms it again once.
     */
    @Override
    public void asyncCheckPattern(long periodID) {
        if (isFormed() && !started && getLevel() instanceof ServerLevel level) {
            started = true;
            level.getServer().execute(() -> {
                if (isInValid()) return;
                if (checkPatternWithLock()) onStructureFormed();
                else onStructureInvalid();
            });
            return;
        }
        super.asyncCheckPattern(periodID);
    }

    @Override
    public void onStructureInvalid() {
        boolean wasRunning = running;
        started = false;
        release();
        running = false;
        stopped();
        if (wasRunning && getLevel() instanceof ServerLevel sl) {
            playMegaSound(sl, TypeOmegaMegaSounds.STOP.get(), 4.0f);
        }
        super.onStructureInvalid();
        com.typeomega.core.mega.common.collision.ExoskeletonCollisionRegistry.remove(this);
    }

    @Override
    public void onMachineRemoved() {
        release();
        com.typeomega.core.mega.common.collision.ExoskeletonCollisionRegistry.remove(this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        MegaInstallations.loaded(this);
        if (isFormed()) {
            com.typeomega.core.mega.common.collision.ExoskeletonCollisionRegistry.update(this);
        }
    }

    @Override
    public void onUnload() {
        super.onUnload();
        com.typeomega.core.mega.common.collision.ExoskeletonCollisionRegistry.remove(this);
        MegaInstallations.unloaded(this);
        MegaHidden.set(this, 0);
    }

    @Override
    public void setWorkingEnabled(boolean enabled) {
        super.setWorkingEnabled(enabled);
        if (!enabled) {
            boolean wasRunning = running;
            release();
            running = false;
            stopped();
            if (wasRunning && getLevel() instanceof ServerLevel sl) {
                playMegaSound(sl, TypeOmegaMegaSounds.STOP.get(), 4.0f);
            }
        }
    }

    @Override
    protected void idleSecond() {
        running = false;
        stopped();
    }

    @Override
    protected final void secondTick(ServerLevel level) {
        loadedCheck();
        if (recount || ++sinceCount >= RECOUNT_SECONDS) countPhases(level);
        if (alertCooldown > 0) alertCooldown--;
        simulated = environment() != null;
        boolean wasRunning = running;
        if (!inPlace() || phases < 1 || shape() == null) {
            release();
            running = false;
            stopped();
            if (wasRunning) playMegaSound(level, TypeOmegaMegaSounds.STOP.get(), 4.0f);
            else if (isWorkingEnabled() && alertCooldown == 0) {
                playMegaSound(level, TypeOmegaMegaSounds.ALERT.get(), 2.0f);
                alertCooldown = 10;
            }
            return;
        }
        // EN: Megastructures on a star share its Stellar Chamber budget (D-472): a yield below 1 skips seconds of work.
        // PT: Megas numa estrela dividem o orçamento da Câmara Estelar (D-472): rendimento abaixo de 1 pula segundos.
        // ZH: 同一恒星上的巨构共享恒星舱预算（D-472）：产率低于 1 时跳过部分秒的工作。
        double yield = starYield(level);
        if (yield < 1) {
            yieldCredit += yield;
            if (yieldCredit < 1) {
                onDeferredWorkSecond(level);
                return;
            }
            yieldCredit -= 1;
        }
        running = megaSecond(level);
        if (running) capture();
        else release();
        if (!wasRunning && running) playMegaSound(level, TypeOmegaMegaSounds.START.get(), 4.0f);
        else if (wasRunning && !running) playMegaSound(level, TypeOmegaMegaSounds.STOP.get(), 4.0f);
        if (!running && isWorkingEnabled() && !blocked().isEmpty() && alertCooldown == 0) {
            playMegaSound(level, TypeOmegaMegaSounds.ALERT.get(), 2.0f);
            alertCooldown = 10;
        }
    }

    private void playMegaSound(ServerLevel level, SoundEvent sound, float volume) {
        level.playSound(null, getPos(), sound, SoundSource.BLOCKS, volume,
                TypeOmegaMegaSounds.pitchFor(shapeName()));
    }

    /** Set once {@link #star()} is asked for: only megastructures that work on a star share a chamber's budget. */
    private transient boolean usesStar;
    private transient double yieldCredit;

    /** Fraction of full speed this second from the star's manipulation budget (D-472). */
    protected double starYield(ServerLevel level) {
        if (!usesStar || anyDimension()) return 1;
        return com.typeomega.core.mega.chamber.StarBudget.claim(
                com.typeomega.core.mega.system.StarSystems.homeKey(starTeam()),
                net.minecraft.core.GlobalPos.of(level.dimension(), getPos()), manipulationDemand(),
                level.getGameTime());
    }

    /** Manipulation units per second this megastructure asks of its star. */
    public double manipulationDemand() {
        return com.typeomega.core.mega.chamber.StarBudget.DEFAULT_DEMAND;
    }

    /** One second of work with the structure formed and in place; returns whether it runs (moving pieces turn). */
    protected abstract boolean megaSecond(ServerLevel level);

    protected void onDeferredWorkSecond(ServerLevel level) {}

    /** Clears what the screen shows when it stops. */
    protected void stopped() {}

    // ------------------------------------------------------------------ power and hatches

    /** Takes {@code eu} from the owner's Nexus network; false (and nothing taken) if it cannot. */
    public boolean pay(ServerLevel level, double eu) {
        if (environment() != null) return true;
        return consume(level, eu);
    }

    /** Gives {@code eu} to the owner's Nexus network. */
    public void payOut(ServerLevel level, double eu) {
        if (environment() != null) return;
        deliver(level, eu);
    }

    /** Puts a fluid into the output hatches; returns what did not fit. */
    protected long fillFluid(net.minecraftforge.fluids.FluidStack stack) {
        return fill(stack, com.gregtechceu.gtceu.api.capability.recipe.IO.OUT);
    }

    /** Dev aid ({@code /typeomega_dev_fill}): puts a fluid into the input hatches; returns what did not fit. */
    @VisibleForTesting
    public long fillInputForTests(net.minecraftforge.fluids.FluidStack stack) {
        return fill(stack, com.gregtechceu.gtceu.api.capability.recipe.IO.IN);
    }

    private long fill(net.minecraftforge.fluids.FluidStack stack, com.gregtechceu.gtceu.api.capability.recipe.IO io) {
        if (stack == null || stack.isEmpty()) return 0;
        long left = stack.getAmount();
        for (var part : getParts()) {
            for (var handlers : part.getRecipeHandlers()) {
                if (!handlers.isValid(io)) continue;
                for (var handler : handlers.getCapability(
                        com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP)) {
                    if (!(handler instanceof com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank tank) ||
                            tank.getHandlerIO() != io || left <= 0)
                        continue;
                    var put = stack.copy();
                    put.setAmount((int) Math.min(Integer.MAX_VALUE, left));
                    left -= tank.fillInternal(put,
                            net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                }
            }
        }
        return left;
    }

    /** Takes up to {@code max} mB of fluids matching {@code filter} from the input hatches. */
    protected long drainFluid(java.util.function.Predicate<net.minecraft.world.level.material.Fluid> filter,
                              long max) {
        return drain(filter, max);
    }

    // ------------------------------------------------------------------ effects (read by the client renderer)

    /** Strength of a render effect of this machine's {@code fx.json}; 0 hides it. */
    public float fxLevel(String effect) {
        return 1;
    }

    /** Temperature (K) of a star effect, or 0 for the one in {@code fx.json}. */
    public float fxTemperature(String effect) {
        return 0;
    }

    /** Size factor of an effect. */
    public float fxScale(String effect) {
        return 1;
    }

    /** Dev aid: makes {@code owner} the owner whose Nexus network and eras this machine uses. */
    @VisibleForTesting
    public void setOwnerForTests(java.util.UUID owner) {
        networkOwner = owner;
    }

    /** Dev aid: the stars of {@code owner}'s team instead of the shared ones (the owner stays unset). */
    public void setStarOwnerForTests(java.util.UUID owner) {
        testOwner = owner;
    }

    /** Owner set by {@link #setStarOwnerForTests}, for the team of the stars; never set in play. */
    @org.jetbrains.annotations.Nullable
    private transient java.util.UUID testOwner;

    /** One second of work for GameTests, as the owner {@code owner}. */
    @VisibleForTesting
    public void testSecond(java.util.UUID owner) {
        networkOwner = owner;
        secondTick((ServerLevel) getLevel());
    }

    // ------------------------------------------------------------------ phases and moving pieces

    /** Counts the phases whose blocks are all in place, in order. */
    @VisibleForTesting
    public void countPhases(Level level) {
        recount = false;
        sinceCount = 0;
        var shape = shape();
        if (shape == null) return;
        var layout = structureWatch().layout();
        int[] missing = new int[MegaShape.PHASES + 1];
        for (int i = 0; i < layout.size(); i++) {
            var part = shape.part(layout.matcher(i).letter());
            // Phase 1 is checked by the pattern itself, except its moving pieces, which accept air.
            if (part == null || part.phase() < 2 && !part.moving()) continue;
            // Captured pieces are in the controller, so their air counts as built.
            if (captured && part.moving() && part.phase() <= capturedPhases) continue;
            if (level.getBlockState(BlockPos.of(layout.position(i))).isAir()) missing[part.phase()]++;
        }
        if (missing[1] > 0) {
            phases = 0;
            return;
        }
        int built = 1;
        while (built < maxBuiltPhase() && missing[built + 1] == 0) built++;
        phases = built;
    }

    protected int maxBuiltPhase() {
        return MegaShape.PHASES;
    }

    /** Pieces of a save from before D-481 may still be out of the world: put back once. */
    private boolean legacyChecked;

    private void capture() {
        if (captured && capturedPhases == phases || getLevel() == null || getLevel().isClientSide) return;
        capturedPhases = phases;
        captured = true;
        MegaHidden.set(this, capturedPhases);
    }

    protected void release() {
        if (!captured || getLevel() == null || getLevel().isClientSide) return;
        captured = false;
        capturedPhases = 0;
        MegaHidden.set(this, 0);
    }

    /** Server side, on the first second after loading: hides what was captured, or restores a pre-D-481 save. */
    private void loadedCheck() {
        if (legacyChecked) return;
        legacyChecked = true;
        if (captured) {
            MegaCapture.restoreLegacy(this, capturedPhases);
            MegaHidden.set(this, capturedPhases);
        }
    }
}
