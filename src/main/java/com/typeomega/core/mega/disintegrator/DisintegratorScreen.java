package com.typeomega.core.mega.disintegrator;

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
 * Disintegrator screen (D-450 {@link ToolWindow}): system cutaway with crust/mantle/core/star layers, target picker,
 * stop-at selector, dismantling KPIs, telemetry tab and integrated manual.
 */
public final class DisintegratorScreen {

    static final String P = "typeomega.disintegrator";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_III;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;
    private static final int[] LAYER = { 0xFF8A6A4A, 0xFFD2782E, 0xFFFFD27A, 0xFFFFF4D0 };

    private DisintegratorScreen() {}

    public static ModularUI create(DisintegratorMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-III-DSN",
                () -> v(m, 0) < 0 ? MegaScreen.tr(P, "pick") :
                        MegaScreen.tr(P, "slot", (int) v(m, 0) + 1) + " · " +
                                String.format("%.1f%%", v(m, 1) * 100),
                () -> MegaToolScreen.statusBadge(m, v(m, 7) > 0),
                () -> !m.isFormed() || v(m, 0) < 0);
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            DisintegratorMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 152, 152, Component.translatable(P + ".ui.cutaway_pane"),
                () -> v(m, 0) < 0 ? "—" : String.format("%.1f%%", v(m, 1) * 100), () -> THEME.accent());
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 144, 126,
                () -> (g, x, y) -> cutaway(g, m, x + 72, y + 60)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 157, 0, 217, 152, Component.translatable(P + ".ui.target"),
                () -> v(m, 0) < 0 ? "—" : String.format("%.1f M☉", v(m, 3)), () -> THEME.textDim());
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 40, 18,
                Component.literal("<"), c -> MegaScreen.act(m, "prev", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 50, ToolControls.PANE_TOP + 2, 117, 18,
                Component.translatable(P + ".ui.target"),
                () -> v(m, 0) < 0 ? "—" : MegaScreen.tr(P, "slot", (int) v(m, 0) + 1), () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 171, ToolControls.PANE_TOP + 2, 40, 18,
                Component.literal(">"), c -> MegaScreen.act(m, "next", c)));

        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 48, 205, 18,
                Component.translatable(P + ".ui.stop"), c -> MegaScreen.act(m, "stop", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 72, 205, 20, Component.translatable(P + ".ui.until"),
                () -> MegaScreen.tr(P, "layer." + m.stopAt()) +
                        (m.stopAt() == 3 ? " (" + MegaScreen.tr(P, "erases") + ")" : ""),
                () -> LAYER[m.stopAt()]));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 96, 205, 20, Component.literal("Dust owed"),
                () -> sci(v(m, 8)), () -> THEME.text()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 120, 205, 20, Component.literal("Gas owed"),
                () -> sci(v(m, 10)) + " mB", () -> 0xFF80F0FF));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.erased_lbl"),
                () -> String.valueOf(m.erased()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("EU / t"),
                () -> sci(v(m, 5)), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> v(m, 0) < 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 5)) + " EU/t"));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            DisintegratorMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.cutaway_pane"),
                () -> m.phases() + "/5", () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.translatable(P + ".ui.target"),
                () -> v(m, 0) < 0 ? "—" : MegaScreen.tr(P, "slot", (int) v(m, 0) + 1) +
                        String.format(" (%.1f M☉)", v(m, 3)),
                () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.translatable(P + ".ui.until"),
                () -> MegaScreen.tr(P, "layer." + m.stopAt()), () -> LAYER[m.stopAt()]));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.translatable(P + ".ui.erased_lbl"),
                () -> String.valueOf(m.erased()), () -> THEME.text()));
        page.addWidget(pane);
        return page;
    }

    private static double v(DisintegratorMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(DisintegratorMachine m) {
        if (v(m, 0) < 0) return MegaScreen.tr(P, m.erased() > 0 ? "erased" : "no_target", m.erased());
        return MegaScreen.tr(P, "pouring", sci(v(m, 5)), sci(v(m, 8)), sci(v(m, 10)));
    }

    @OnlyIn(Dist.CLIENT)
    private static void cutaway(GuiGraphics g, DisintegratorMachine m, int cx, int cy) {
        if (v(m, 0) < 0) {
            centre(g, MegaScreen.tr(P, "pick"), cx, cy - 4, THEME.textDim());
            return;
        }
        double f = v(m, 1);
        double[] edges = { 1, 1 - DisintegratorPhysics.CRUST, 1 - DisintegratorPhysics.MANTLE,
                1 - DisintegratorPhysics.CORE };
        int rMax = 44;
        int left = (int) Math.round(rMax * Math.cbrt(Math.max(0, 1 - f)));
        for (int l = 0; l < 4; l++) {
            int r = (int) Math.round(rMax * Math.cbrt(edges[l]));
            int colour = r > left ? 0xFF241828 : LAYER[l];
            disc(g, cx, cy, r, colour);
        }
        if (left > 0) ellipse(g, cx, cy, left, left, THEME.text(), 0);
        double t = MegaArt.time();
        for (int k = 0; k < 24 && v(m, 7) > 0; k++) {
            double a = k * 0.2618 + t * 1.3, rr = left + 2 + (t * 9 + k * 3) % 10;
            px(g, cx + (int) Math.round(Math.cos(a) * rr), cy + (int) Math.round(Math.sin(a) * rr), THEME.accent());
        }
    }
}
