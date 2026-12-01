package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.station.StationLayout;

/** The container panel of the Crafting Station, laid out as in the GTNH Tinkers' station (playtest 01). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class StationLayoutGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    /** A 1920x1080 window at GUI scale 3. */
    private static final int W = 640, H = 360;

    private StationLayoutGameTests() {}

    @GameTest(template = TEMPLATE, batch = "station", timeoutTicks = 20)
    public static void chestKeepsTheClassicSixColumns(GameTestHelper h) {
        var layout = StationLayout.of(W, H, 54);
        h.assertTrue(!layout.lShaped() && !layout.scrolling(), "a double chest is a plain panel");
        h.assertTrue(layout.columns() == 6 && layout.visibleRows() == 9, "54 slots: 6 x 9, got " + layout);
        h.assertTrue(layout.left() + layout.panelWidth() <= 0, "the panel stays left of the table");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "station", timeoutTicks = 20)
    public static void bigStorageUsesTheGtnhBandAndSixColumns(GameTestHelper h) {
        for (int slots : new int[] { 81, 270, 540 }) {
            var layout = StationLayout.of(W, H, slots);
            h.assertTrue(layout.lShaped() && layout.columns() == 6 && layout.topColumns() == 15 &&
                    layout.overhangRows() == 3, slots + " slots: 6 columns on the left, 15 x 3 on top, got " + layout);
        }
        h.assertTrue(StationLayout.of(W, H, 540).scrolling(), "540 slots scroll in the six columns");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "station", timeoutTicks = 20)
    public static void bigStorageStaysOnScreenAndOffTheTable(GameTestHelper h) {
        for (int slots : new int[] { 81, 108, 270, 540 }) {
            var layout = StationLayout.of(W, H, slots);
            int craftTop = (H - StationLayout.CRAFT_HEIGHT) / 2, craftLeft = (W - StationLayout.CRAFT_WIDTH) / 2;
            for (int i = 0; i < slots; i++) {
                int[] at = layout.position(i, 0);
                if (at == null) continue;
                int sx = craftLeft + at[0], sy = craftTop + at[1];
                h.assertTrue(sx >= 0 && sy >= 0 && sx + 18 <= W && sy + 18 <= H,
                        slots + " slots: slot " + i + " leaves the screen");
                boolean onTable = at[0] + 18 > 0 && at[0] < StationLayout.CRAFT_WIDTH && at[1] + 18 > 0 &&
                        at[1] < StationLayout.CRAFT_HEIGHT;
                h.assertTrue(!onTable, slots + " slots: slot " + i + " covers the crafting table");
            }
            h.assertTrue(layout.position(slots - 1, layout.scrollMax()) != null,
                    slots + " slots: the last slot can be reached");
        }
        h.succeed();
    }
}
