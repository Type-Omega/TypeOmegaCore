package com.typeomega.core.mega.suppressor;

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
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTheme;
import com.typeomega.lib.ui.tool.ToolWindow;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Fusion Suppressor screen (D-450 {@link ToolWindow}): neutrino oscilloscope, star well, pressure deficit dial,
 * explicit suppression +/- controls, supernova/collapse triggers, telemetry tab and integrated manual.
 */
public final class FusionSuppressorScreen {

    static final String P = "typeomega.fusion_suppressor";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 15, PAGE_LINES = 5;

    private FusionSuppressorScreen() {}

    public static ModularUI create(FusionSuppressorMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-FSP",
                () -> Component.translatable(FusionSuppressorMachine.kindKey(m.starKind())).getString() +
                        " · " + m.suppressionPct() + "%",
                () -> MegaToolScreen.statusBadge(m, m.isWorkingEnabled() && m.inPlace() && m.suppressionPct() > 0),
                () -> !m.isFormed() || !m.inPlace());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            FusionSuppressorMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 214, 102, Component.translatable(P + ".ui.flux"),
                () -> String.format("%.0f%%", m.starKind().mainSequence() ? 100 - 85 * m.suppressionPct() / 100.0 : 0),
                () -> THEME.accentBright());
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 206, 78, () -> (g, x, y) -> scope(g, m, x, y)));
        page.addWidget(left);

        var starPane = MegaToolScreen.pane(THEME, 219, 0, 155, 102,
                Component.literal("★"), () -> String.format("%.1f M☉", v(m, 2)), () -> 0xFFFFD27A);
        starPane.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 147, 78,
                () -> (g, x, y) -> star(g, m, x + 73, y + 39)));
        page.addWidget(starPane);

        var botLeft = MegaToolScreen.pane(THEME, 0, 106, 130, 46, Component.translatable(P + ".ui.deficit"),
                () -> String.format("%.0f%%", 100.0 * m.deficit() / SuppressorPhysics.DEFICIT_FULL),
                () -> m.ready() ? 0xFFFCA5A5 : THEME.accent());
        botLeft.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 122, 24,
                () -> (g, x, y) -> MegaToolScreen.bar(g, THEME, x + 4, y + 6, 114, 10,
                        m.deficit() / (double) SuppressorPhysics.DEFICIT_FULL,
                        m.ready() ? 0xFFEF4444 : THEME.accent(), -1, 0)));
        page.addWidget(botLeft);

        var ctrl = MegaToolScreen.pane(THEME, 135, 106, 239, 46,
                Component.translatable(P + ".ui.knob.tip"), () -> m.suppressionPct() + "%", () -> THEME.accentBright());
        ctrl.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 34, 18,
                Component.literal("-10%"), c -> MegaScreen.act(m, "less", c)));
        ctrl.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 44, ToolControls.PANE_TOP + 2, 34, 18,
                Component.literal("+10%"), c -> MegaScreen.act(m, "more", c)));
        ctrl.addWidget(ToolControls.button(THEME, ToolStyle.DANGER, 84, ToolControls.PANE_TOP + 2, 72, 18,
                Component.translatable(P + ".ui.supernova"), c -> MegaScreen.act(m, "supernova", c)));
        ctrl.addWidget(ToolControls.button(THEME, ToolStyle.DANGER, 160, ToolControls.PANE_TOP + 2, 72, 18,
                Component.translatable(P + ".ui.collapse"), c -> MegaScreen.act(m, "collapse", c)));
        page.addWidget(ctrl);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.research"),
                () -> String.valueOf(m.research()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("EU / t"),
                () -> sci(v(m, 5)), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> !m.inPlace() ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> v(m, 6) > 0 ? MegaScreen.tr(P, "owed", sci(v(m, 6))) : ""));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            FusionSuppressorMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.deficit"),
                () -> m.phases() + "/5", () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22,
                Component.translatable(FusionSuppressorMachine.kindKey(m.starKind())),
                () -> String.format("%.2f M☉ · %.0f K", v(m, 2), v(m, 3)), () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.translatable(P + ".ui.research"),
                () -> String.valueOf(m.research()), () -> THEME.text()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.literal("Mass threshold"),
                () -> MegaScreen.tr(P, v(m, 2) >= SuppressorPhysics.COLLAPSE_MASS ? "heavy" : "light"),
                () -> v(m, 2) >= SuppressorPhysics.COLLAPSE_MASS ? 0xFF4ADE80 : THEME.textDim()));
        page.addWidget(pane);
        return page;
    }

    private static double v(FusionSuppressorMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String statusText(FusionSuppressorMachine m) {
        if (!m.inPlace()) return MegaScreen.tr(P, "no_star");
        if (m.event() > 0 && m.eventSeconds() < 20) return MegaScreen.tr(P, "event." + m.event());
        return MegaScreen.tr(P, v(m, 2) >= SuppressorPhysics.COLLAPSE_MASS ? "heavy" : "light");
    }

    @OnlyIn(Dist.CLIENT)
    private static void scope(GuiGraphics g, FusionSuppressorMachine m, int x, int y) {
        double t = MegaArt.time();
        for (int k = 0; k <= 4; k++) g.fill(x + 1, y + 6 + k * 16, x + 205, y + 7 + k * 16, 0xFF13303A);
        for (int k = 0; k <= 8; k++) g.fill(x + 1 + k * 25, y + 4, x + 2 + k * 25, y + 74, 0xFF13303A);
        boolean main = m.starKind().mainSequence();
        double amp = main ? 24 * (1 - 0.85 * m.suppressionPct() / 100.0) : m.starKind() == Kind.NEUTRON_STAR ? 6 : 1;
        int prev = -1;
        for (int i = 0; i < 204; i++) {
            double ph = (i + t * 60) * 0.11;
            double noise = Math.sin(ph * 3.7) * 0.3 + Math.sin(ph * 7.3 + 1.1) * 0.15;
            double burst = m.event() == 1 && m.eventSeconds() < 10 ? 2.5 * Math.exp(-m.eventSeconds() / 3.0) : 1;
            int yy = y + 38 + (int) Math.round((Math.sin(ph) + noise) * amp * burst / 1.45);
            if (prev >= 0) line(g, x + i, prev, x + i + 1, yy, THEME.accent());
            prev = yy;
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void star(GuiGraphics g, FusionSuppressorMachine m, int cx, int cy) {
        Kind k = m.starKind();
        if (k == Kind.BLACK_HOLE) MegaArt.blackHole(g, cx, cy, 9, 9000);
        else if (k == Kind.NEUTRON_STAR) MegaArt.star(g, cx, cy, 4, 600000);
        else if (k != Kind.NONE)
            MegaArt.star(g, cx, cy, (int) Math.round(Math.max(8, Math.min(26, 14 * v(m, 7)))), v(m, 3));
        if (m.event() == 1 && m.eventSeconds() < 30) MegaArt.field(g, cx, cy, 10 + m.eventSeconds(), 0xFFFFB070);
    }
}
