package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.station.StationLayout;

/** The container panel of the Crafting Station: sections, fixed width, scrolling (playtest 01). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class StationLayoutGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    /** A 1920x1080 window at GUI scale 3. */
    private static final int W = 640, H = 360;

    private StationLayoutGameTests() {}

    @GameTest(template = TEMPLATE, batch = "station", timeoutTicks = 20)
    public static void twoChestsAreTwoSections(GameTestHelper h) {
        var layout = StationLayout.of(W, H, new int[] { 27, 54 });
        h.assertTrue(layout.scrollMax() == 0, "a chest and a double chest fit without scrolling");
        h.assertTrue(layout.lines().stream().filter(StationLayout.Line::header).count() == 2, "one title each");
        int[] first = layout.position(0, 0, 0), second = layout.position(1, 0, 0);
        h.assertTrue(first != null && second != null && second[1] > first[1], "the second chest is below the first");
        h.assertTrue(layout.x() + StationLayout.PANEL_WIDTH <= 0, "the panel stays left of the table");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "station", timeoutTicks = 20)
    public static void bigStorageScrollsInsteadOfWidening(GameTestHelper h) {
        var layout = StationLayout.of(W, H, new int[] { 270 });
        h.assertTrue(layout.scrollMax() > 0, "a 270-slot storage scrolls");
        int craftTop = (H - StationLayout.CRAFT_HEIGHT) / 2, craftLeft = (W - StationLayout.CRAFT_WIDTH) / 2;
        for (int i = 0; i < 270; i++) {
            int[] at = layout.position(0, i, 0);
            if (at == null) continue;
            h.assertTrue(at[0] >= layout.x() && at[0] + 18 <= layout.x() + StationLayout.PANEL_WIDTH,
                    "slot " + i + " stays inside the nine columns");
            int sy = craftTop + at[1], sx = craftLeft + at[0];
            h.assertTrue(sx >= 0 && sy >= 0 && sy + 18 <= H, "slot " + i + " leaves the screen");
        }
        h.assertTrue(layout.position(0, 269, 0) == null && layout.position(0, 269, layout.scrollMax()) != null,
                "the last slot appears once scrolled to the end");
        h.succeed();
    }
}
