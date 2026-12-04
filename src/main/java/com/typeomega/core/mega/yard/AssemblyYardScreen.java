package com.typeomega.core.mega.yard;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.typeomega.core.mega.common.MegaScreen;
import com.typeomega.core.mega.common.client.MegaArt;
import com.typeomega.core.mega.common.ui.MegaToolScreen;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTheme;
import com.typeomega.lib.ui.tool.ToolWindow;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Assembly Yard screen (D-450 {@link ToolWindow}): ninety-slipway radar with 6 plasma pumps and 12 spokes, explicit
 * slipway +/- controls, rush-shift toggle, starlight telemetry and integrated manual.
 */
public final class AssemblyYardScreen {

    static final String P = "typeomega.assembly_yard";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;

    private AssemblyYardScreen() {}

    public static ModularUI create(AssemblyYardMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-ASY",
                () -> String.format("L %s L☉ · %s", sci(v(m, 6)),
                        MegaScreen.tr(P, "slipways", (int) v(m, 2), (int) v(m, 3))),
                () -> MegaToolScreen.statusBadge(m, v(m, 8) > 0),
                () -> !m.isFormed() || m.isWorkingEnabled() && m.recipe().isEmpty());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            AssemblyYardMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 152, 152, Component.translatable(P + ".ui.radar_pane"),
                () -> ((int) v(m, 2)) + "/" + ((int) v(m, 3)), () -> THEME.accent());
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 144, 126,
                () -> (g, x, y) -> radar(g, m, x + 72, y + 60)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 157, 0, 217, 152, Component.translatable(P + ".ui.slipway_pane"),
                () -> String.format("x%.1f", v(m, 1)), () -> THEME.accentBright());
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 42, 18,
                Component.literal("-"), c -> MegaScreen.act(m, "close", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 52, ToolControls.PANE_TOP + 2, 113, 18,
                Component.literal("Slipways"), () -> m.active() + " / " + ((int) v(m, 3)), () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 169, ToolControls.PANE_TOP + 2, 42, 18,
                Component.literal("+"), c -> MegaScreen.act(m, "open", c)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 48, 205, 18,
                Component.translatable(P + ".ui.rush"), c -> MegaScreen.act(m, "rush", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 72, 205, 20, Component.translatable(P + ".ui.starlight"),
                () -> MegaScreen.tr(P, m.rush() ? "rush_on" : "rush_off"),
                () -> m.rush() ? 0xFFFFB060 : THEME.textDim()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 96, 205, 20, Component.literal("L☉"),
                () -> sci(v(m, 6)) + " L☉", () -> 0xFFFFD080));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 120, 205, 20, Component.literal("T"),
                () -> String.format("%.0f K", v(m, 7)), () -> THEME.text()));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.parallel"),
                () -> String.format("%.0f", v(m, 0)), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.translatable(P + ".ui.crafted_lbl"),
                () -> String.valueOf(m.crafted()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> m.recipe().isEmpty() ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 5)) + " EU/s"));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            AssemblyYardMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.starlight"),
                () -> m.phases() + "/5", () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.translatable(P + ".ui.phases"),
                () -> m.phases() + " / 5", () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.translatable(P + ".ui.parallel"),
                () -> String.format("%.0f", v(m, 0)), () -> THEME.accent()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.literal("L☉"),
                () -> sci(v(m, 6)) + " L☉", () -> 0xFFFFD080));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 102, pw - 16, 22, Component.literal("T"),
                () -> String.format("%.0f K", v(m, 7)), () -> THEME.text()));
        page.addWidget(pane);
        return page;
    }

    private static double v(AssemblyYardMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(AssemblyYardMachine m) {
        if (m.recipe().isEmpty())
            return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_recipe" : m.blocked()));
        return m.recipe().substring(m.recipe().indexOf(':') + 1) + " · " +
                MegaScreen.tr(P, "crafts", String.format("%.0f", v(m, 4)), sci(v(m, 5)));
    }

    /** The ring from above: the star, 6 plasma pumps, the hub, twelve spokes, and the ninety slipways round the rim. */
    @OnlyIn(Dist.CLIENT)
    private static void radar(GuiGraphics g, AssemblyYardMachine m, int cx, int cy) {
        double t = MegaArt.time();
        boolean on = v(m, 8) > 0;
        ellipse(g, cx, cy, 52, 52, 0xFF2E4A66, 0);
        ellipse(g, cx, cy, 16, 16, 0xFF5A7A9A, 1);
        for (int k = 0; k < 12; k++) {
            double a = 2 * Math.PI * (k + 0.5) / 12;
            line(g, cx + (int) Math.round(Math.cos(a) * 17), cy + (int) Math.round(Math.sin(a) * 17),
                    cx + (int) Math.round(Math.cos(a) * 51), cy + (int) Math.round(Math.sin(a) * 51), 0xFF24384E);
        }
        int pumpColour = on ? 0xFF7FE0FF : 0xFF4A8FB0;
        for (int k = 0; k < 6; k++) {
            double a = 2 * Math.PI * k / 6;
            line(g, cx + (int) Math.round(Math.cos(a) * 8), cy + (int) Math.round(Math.sin(a) * 8),
                    cx + (int) Math.round(Math.cos(a) * 15), cy + (int) Math.round(Math.sin(a) * 15), pumpColour);
        }
        int open = (int) v(m, 2), built = (int) v(m, 3), total = YardPhysics.slipways(5);
        int sweep = on ? (int) (t * 30) % Math.max(1, open) : -1;
        for (int i = 0; i < total; i++) {
            double a = 2 * Math.PI * i / total - Math.PI / 2;
            int px = cx + (int) Math.round(Math.cos(a) * 45), py = cy + (int) Math.round(Math.sin(a) * 45);
            int colour = i >= built ? 0xFF1A2430 : i >= open ? 0xFF3A5068 : THEME.accent();
            if (on && i < open && Math.abs(i - sweep) < 3) colour = 0xFFFFFFFF;
            g.fill(px - 1, py - 1, px + 2, py + 2, colour);
        }
        MegaArt.star(g, cx, cy, 7, Math.max(3000, v(m, 7)));
    }
}
