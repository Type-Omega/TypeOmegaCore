package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.infohud.InfoHudText;

/** The day, clock, phase and play time the world info HUD shows. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class InfoHudGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private InfoHudGameTests() {}

    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void dayAndClockFollowTheWorldTime(GameTestHelper h) {
        expect(h, "day at 0", 1L, InfoHudText.day(0));
        expect(h, "day at 23999", 1L, InfoHudText.day(23_999));
        expect(h, "day at 24000", 2L, InfoHudText.day(24_000));
        expect(h, "clock at 0", "06:00", InfoHudText.clock(0));
        expect(h, "clock at 6000", "12:00", InfoHudText.clock(6_000));
        expect(h, "clock at 18000", "00:00", InfoHudText.clock(18_000));
        expect(h, "clock at 30000", "12:00", InfoHudText.clock(30_000));
        h.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void phaseAndPlayTime(GameTestHelper h) {
        expect(h, "phase at 1000", "phase.day", InfoHudText.phase(1_000));
        expect(h, "phase at 12500", "phase.sunset", InfoHudText.phase(12_500));
        expect(h, "phase at 18000", "phase.night", InfoHudText.phase(18_000));
        expect(h, "phase at 23500", "phase.sunrise", InfoHudText.phase(23_500));
        expect(h, "one hour", "1h 00m", InfoHudText.duration(72_000));
        expect(h, "ninety minutes", "1h 30m", InfoHudText.duration(108_000));
        expect(h, "negative", "0h 00m", InfoHudText.duration(-5));
        h.succeed();
    }

    private static void expect(GameTestHelper h, String what, Object want, Object got) {
        if (!want.equals(got)) h.fail(what + ": expected " + want + ", got " + got);
    }
}
