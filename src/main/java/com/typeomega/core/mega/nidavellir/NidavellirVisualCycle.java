package com.typeomega.core.mega.nidavellir;

/** Six seconds of forge motion, independent of recipe progress, frame rate and the presence of a viewer. */
public final class NidavellirVisualCycle {

    public static final long IDLE = -1L;
    private static final int FRAMES = 144;
    private static final int FPS = 24;
    private static final int PERIOD_TICKS = FRAMES * 20 / FPS;
    private static final Sample REST = new Sample(false, 0);

    /** Loaded independently of the optional GTNA-backed machine class, including in standalone menu previews. */
    public interface Source {

        @org.jetbrains.annotations.Nullable
        Sample regiaCycle(float partialTick);
    }

    private NidavellirVisualCycle() {}

    /**
     * Update the synced cycle origin on the server when actual recipe work is observed. Pulses inside a cycle do
     * not restart it; a falling edge keeps the final cycle alive, but never starts a new one on the exact boundary.
     * The caller clears the origin to IDLE on invalidation or shutdown.
     */
    public static long updateEpoch(long epoch, long nowTick, boolean wasWorking, boolean working) {
        if (epoch < 0 || nowTick < epoch) return working ? nowTick : IDLE;
        long elapsed = nowTick - epoch;
        if (elapsed < PERIOD_TICKS) return epoch;
        if (!wasWorking) return working ? nowTick : IDLE;
        long remainder = elapsed % PERIOD_TICKS;
        return working || remainder != 0 ? nowTick - remainder : IDLE;
    }

    /** Sample the server origin on either side. No wall clock, render counter or absolute tick converted to float. */
    public static Sample sample(long epoch, long gameTick, float partialTick, boolean working, boolean enabled) {
        if (!enabled || epoch < 0 || gameTick < epoch) return REST;
        long elapsed = gameTick - epoch;
        double fraction = Math.max(0, Math.min(1, partialTick));
        if (!working && (elapsed >= PERIOD_TICKS || elapsed + fraction >= PERIOD_TICKS)) return REST;
        double localTicks = (elapsed % PERIOD_TICKS + fraction) % PERIOD_TICKS;
        return new Sample(true, localTicks * FRAMES / PERIOD_TICKS);
    }

    /** One sample drives both the interpolated tracks and the discrete visibility of the streams. */
    public record Sample(boolean active, double framePosition) {

        /** Authoring frame, 1 through 144. Frame position, by contrast, is the zero-based fractional sample index. */
        public int frame() {
            return (int) framePosition + 1;
        }

        public double seconds() {
            return framePosition / FPS;
        }
    }
}
