package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.client.MegaFx;
import com.typeomega.core.mega.common.client.MegaMotion;
import com.typeomega.core.mega.common.model.MegaExoskeletonData;
import com.typeomega.core.mega.nidavellir.NidavellirRegia;
import com.typeomega.core.mega.nidavellir.NidavellirVisualCycle;

@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class NidavellirVisualCycleGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    private static final String BATCH = "nidavellir_visual_cycle";

    private NidavellirVisualCycleGameTests() {}

    @GameTest(template = TEMPLATE, batch = "nidavellir_visual_cycle", timeoutTicks = 100)
    public static void regiaPayloadAndOperationWindows(GameTestHelper h) {
        if (NidavellirRegia.present()) {
            var fx = MegaFx.get("nidavellir");
            var motion = MegaMotion.get("nidavellir");
            var model = MegaExoskeletonData.get("nidavellir");
            h.assertTrue(fx != null && motion != null && model != null, "R03 data load through the runtime readers");
            h.assertTrue(fx.effects.size() == 36 &&
                    fx.effects.stream().allMatch(e -> e.type() == MegaFx.Type.STREAM && e.active()),
                    "the 36 R03 streams replace, rather than add, the old star and beams");
            h.assertTrue(motion.tracks.size() == 8 && motion.tracks.values().stream()
                    .allMatch(t -> t.samples().length == 144 && t.period() == 6.0),
                    "all moving jaws and cars sample the same six-second cycle");
            h.assertTrue(model.nodes.size() == 966 && model.meshes.size() == 966 &&
                    model.nodes.get(NidavellirRegia.PULSAR_NODE).mesh() == NidavellirRegia.PULSAR_NODE,
                    "the specialized pulsar replaces exactly one authored node");
            h.assertTrue(!NidavellirRegia.streamVisible("alimentacao0", 26) &&
                    NidavellirRegia.streamVisible("alimentacao0", 27) &&
                    NidavellirRegia.streamVisible("alimentacao0", 62) &&
                    !NidavellirRegia.streamVisible("alimentacao0", 63) &&
                    NidavellirRegia.streamVisible("comprimir12", 78) &&
                    !NidavellirRegia.streamVisible("comprimir12", 81) &&
                    NidavellirRegia.streamVisible("saida1", 111) &&
                    !NidavellirRegia.streamVisible("pressao24", 112), "R03 feed, closure and pour windows");
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void shortPulseFinishesAndCoalesces(GameTestHelper helper) {
        long start = 1731;
        long epoch = NidavellirVisualCycle.updateEpoch(NidavellirVisualCycle.IDLE, start, false, true);
        epoch = NidavellirVisualCycle.updateEpoch(epoch, start + 1, true, false);
        epoch = NidavellirVisualCycle.updateEpoch(epoch, start + 3, false, true);
        epoch = NidavellirVisualCycle.updateEpoch(epoch, start + 4, true, false);
        helper.assertTrue(epoch == start, "two short pulses in one stroke must not double-trigger the jaws");
        var offscreen = NidavellirVisualCycle.sample(epoch, start + 65, 0, false, true);
        helper.assertTrue(offscreen.active() && offscreen.frame() == 79, "a late viewer still sees the closing stroke");
        helper.assertTrue(NidavellirVisualCycle.sample(epoch, start + 119, 0.5f, false, true).frame() == 144,
                "a stopped recipe plays through the last frame");
        var done = NidavellirVisualCycle.sample(epoch, start + 119, 1, false, true);
        helper.assertTrue(!done.active() && done.frame() == 1 && done.seconds() == 0, "stroke ends at six seconds");
        long next = NidavellirVisualCycle.updateEpoch(epoch, start + 153, false, true);
        helper.assertTrue(next == start + 153, "a fresh pulse after rest starts on its own tick");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void continuousWorkWrapsWithoutDrift(GameTestHelper helper) {
        long start = (1L << 54) + 7;
        long epoch = start;
        for (int i = 0; i < 260; i++) {
            long tick = start + i;
            if (i % 20 == 0) epoch = NidavellirVisualCycle.updateEpoch(epoch, tick, true, true);
            var fromStart = NidavellirVisualCycle.sample(start, tick, 0.25f, true, true);
            var fromUpdate = NidavellirVisualCycle.sample(epoch, tick, 0.25f, true, true);
            helper.assertTrue(fromStart.equals(fromUpdate) && fromUpdate.active() &&
                    Math.abs(fromUpdate.framePosition() - (i % 120 + 0.25) * 1.2) < 1e-9,
                    "server resync and a late viewer must agree without drift at tick " + i);
        }
        helper.assertTrue(NidavellirVisualCycle.updateEpoch(start, start + 360, true, false) ==
                NidavellirVisualCycle.IDLE, "a falling edge on a boundary must not start a phantom cycle");
        long tail = NidavellirVisualCycle.updateEpoch(start, start + 365, true, false);
        helper.assertTrue(tail == start + 360 && NidavellirVisualCycle.sample(tail, start + 366, 0, false, true)
                .frame() == 8, "a falling edge after a boundary completes the new cycle without jumping");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void disabledAndInvalidEpochStayAtRest(GameTestHelper helper) {
        long now = 110;
        var rest = NidavellirVisualCycle.sample(NidavellirVisualCycle.IDLE, now, 0, false, true);
        helper.assertTrue(!rest.active() && rest.frame() == 1 && rest.framePosition() == 0, "rest pose");
        helper.assertTrue(rest.equals(NidavellirVisualCycle.sample(100, now, 0.5f, true, false)),
                "disabled effects must not move or emit, even during real work");
        helper.assertTrue(rest.equals(NidavellirVisualCycle.sample(NidavellirVisualCycle.IDLE, now, 0, true, true)),
                "clearing the epoch on disassembly must defeat a stale working flag");
        helper.assertTrue(rest.equals(NidavellirVisualCycle.sample(now + 1, now, 0.5f, true, true)),
                "do not draw an epoch from the future");
        helper.assertTrue(NidavellirVisualCycle.updateEpoch(now + 1, now, false, false) == NidavellirVisualCycle.IDLE,
                "an idle observation after a game-time reset clears the old clock");
        helper.assertTrue(NidavellirVisualCycle.updateEpoch(now + 1, now, false, true) == now,
                "a real start after a game-time reset gets a fresh epoch");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void samplesShareAuthoredWindows(GameTestHelper helper) {
        long epoch = 400;
        // Inspect the middle of each exposure, including both sides of ingot, closure and pour window edges.
        for (int frame = 1; frame <= 144; frame++) {
            double offset = (frame - 0.5) * 20 / 24;
            int tick = (int) offset;
            var sample = NidavellirVisualCycle.sample(epoch, epoch + tick, (float) (offset - tick), false, true);
            helper.assertTrue(sample.active() && sample.frame() == frame &&
                    Math.abs(sample.seconds() * 24 - (frame - 0.5)) < 1e-6,
                    "discrete event visibility and fractional track sampling disagree on authored frame " + frame);
        }
        helper.succeed();
    }
}
