package com.typeomega.core.mega.seeder;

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
 * Planetary Seeder Nexus screen (D-450 {@link ToolWindow}): orbital bio-seeder view, explicit +/- flux controls,
 * Greenhouse batch KPIs, telemetry tab and integrated manual.
 */
public final class SeederScreen {

    static final String P = "typeomega.planetary_seeder_nexus";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_I;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 6, PAGE_LINES = 3;

    private SeederScreen() {}

    public static ModularUI create(SeederMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.PLANETARY, "OC-I-PSN",
                () -> String.format("%.2fx · %s", v(m, 1), MegaScreen.tr(P, "flux", m.fluxPct())),
                () -> MegaToolScreen.statusBadge(m, v(m, 5) > 0),
                () -> !m.isFormed() || !m.inPlace());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window, SeederMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 168, 152,
                Component.literal(MegaScreen.tr(P, "phases", m.phases(), SeederPhysics.PHASES)),
                () -> String.format("%.2fx", v(m, 1)), () -> THEME.accent());
        left.addWidget(com.typeomega.core.mega.common.ui.MegaTerminal.liveView(m, 4, ToolControls.PANE_TOP, 160, 126));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 173, 0, 201, 152, Component.translatable(P + ".ui.flux_tip"),
                () -> m.fluxPct() + "%", () -> THEME.accentBright());
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 42, 18,
                Component.literal("-10%"), c -> MegaScreen.act(m, "less", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 52, ToolControls.PANE_TOP + 2, 97, 18,
                Component.literal("Flux"), () -> m.fluxPct() + "%", () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 153, ToolControls.PANE_TOP + 2, 42, 18,
                Component.literal("+10%"), c -> MegaScreen.act(m, "more", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 52, 189, 22, Component.translatable(P + ".ui.speed"),
                () -> String.format("%.2fx", v(m, 1)), () -> THEME.accent()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 78, 189, 22, Component.literal("Parallel"),
                () -> String.valueOf((int) v(m, 0)), () -> THEME.text()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 104, 189, 22, Component.literal("Phases"),
                () -> m.phases() + " / " + SeederPhysics.PHASES, () -> THEME.textDim()));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.speed"),
                () -> String.format("%.2fx", v(m, 1)), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("Seeded"),
                () -> String.valueOf((long) v(m, 3)), () -> THEME.text()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> v(m, 5) <= 0 ? THEME.textDim() : THEME.accentBright(),
                () -> MegaScreen.tr(P, "flux", m.fluxPct())));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window, SeederMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.speed"),
                () -> m.phases() + "/" + SeederPhysics.PHASES, () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.translatable(P + ".ui.speed"),
                () -> String.format("%.2fx", v(m, 1)), () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.literal("Seeded"),
                () -> String.valueOf((long) v(m, 3)), () -> THEME.text()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.literal("Flux"),
                () -> MegaScreen.tr(P, "flux", m.fluxPct()), () -> 0xFF4ADE80));
        page.addWidget(pane);
        return page;
    }

    private static double v(SeederMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String statusText(SeederMachine m) {
        if (v(m, 5) > 0) return MegaScreen.tr(P, "crafted", (long) v(m, 3), (int) v(m, 0));
        String idleKey = m.blocked().isEmpty() ? "idle.ready" : "idle." + m.blocked();
        return MegaScreen.tr(P, idleKey);
    }
}
