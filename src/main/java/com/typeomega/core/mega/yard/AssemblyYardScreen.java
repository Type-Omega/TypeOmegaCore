package com.typeomega.core.mega.yard;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import com.typeomega.core.mega.common.MegaScreen;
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
        left.addWidget(com.typeomega.core.mega.common.ui.MegaTerminal.liveView(m, 4, ToolControls.PANE_TOP, 144, 126));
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
}
