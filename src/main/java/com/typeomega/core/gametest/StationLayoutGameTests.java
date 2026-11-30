package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.station.StationLayout;

/** The container panel of the Crafting Station, laid out as in the GTNH station (playtest 01). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class StationLayoutGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    /** A 1920x1080 window at GUI scale 3. */
    private static final int W = 640, H = 360;

    private StationLayoutGameTests() {}

    @GameTest(template = TEMPLATE, batch = "station", timeoutTicks = 20)
    public static void smallChestKeepsTheClassicSixColumns(GameTestHelper h) {
        var layout = StationLayout.of(W, H, 27);
        h.assertTrue(layout.top() == null && layout.scrollRows() == 0, "a chest needs neither the L nor a scroll");
        h.assertTrue(layout.lower().columns() == 6 && layout.lower().rows() == 5,
                "27 slots: 6 columns x 5 rows, got " + layout.lower());
        h.assertTrue(layout.lower().x() + layout.lower().width() <= 0, "the panel stays left of the table");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "station", timeoutTicks = 20)
    public static void hugeContainerUsesTheLAndThenScrolls(GameTestHelper h) {
        var layout = StationLayout.of(W, H, 540);
        h.assertTrue(layout.top() != null, "540 slots run over the table");
        h.assertTrue(layout.lower().columns() > 6, "a big container widens the panel, got " + layout.lower());
        h.assertTrue(layout.top().y() + layout.top().height() <= 0, "the L band ends above the table");
        h.assertTrue(layout.scrollRows() > 0, "what still does not fit scrolls");
        int craftTop = (H - StationLayout.CRAFT_HEIGHT) / 2;
        int craftLeft = (W - StationLayout.CRAFT_WIDTH) / 2;
        for (int i = 0; i < 540; i++) {
            int[] at = layout.position(i, 0);
            if (at == null) continue;
            int sx = craftLeft + at[0], sy = craftTop + at[1];
            h.assertTrue(sx >= 0 && sy >= 0 && sx + 18 <= W && sy + 18 <= H, "slot " + i + " leaves the screen");
            boolean onTable = at[0] + 18 > 0 && at[0] < StationLayout.CRAFT_WIDTH && at[1] + 18 > 0 &&
                    at[1] < StationLayout.CRAFT_HEIGHT;
            h.assertTrue(!onTable, "slot " + i + " covers the crafting table");
        }
        h.assertTrue(layout.position(539, 0) == null && layout.position(539, layout.scrollRows()) != null,
                "the last slot appears once scrolled to the end");
        h.succeed();
    }
}
