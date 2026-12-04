package com.typeomega.core.mega.birch;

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
 * Birch World screen (D-450 {@link ToolWindow}): causal debt gauge, backwards time-loop clock with explicit +/-
 * repayment controls, concentric habitat layers, population/districts KPIs, telemetry tab and integrated manual.
 */
public final class BirchWorldScreen {

    static final String P = "typeomega.birch_world";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.OMEGA;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;

    private BirchWorldScreen() {}

    public static ModularUI create(BirchWorldMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-Ω-BRW",
                () -> MegaScreen.tr(P, "era." + (int) v(m, 10)) + " · " +
                        MegaScreen.tr(P, "layers", (int) v(m, 11)),
                () -> v(m, 9) > 0 ? MegaScreen.tr(P, "idle.paradox") : MegaToolScreen.statusBadge(m, v(m, 8) > 0),
                () -> !m.isFormed() || v(m, 9) > 0 || m.isWorkingEnabled() && m.recipe().isEmpty());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            BirchWorldMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 166, 152, Component.translatable(P + ".ui.debt"),
                () -> MegaScreen.tr(P, "paradoxes", m.paradoxes()),
                () -> m.paradoxes() > 0 ? 0xFFFF9A9A : THEME.textDim());
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 158, 126,
                () -> (g, x, y) -> debtGauge(g, m, x + 79, y + 60)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 171, 0, 203, 152, Component.translatable(P + ".ui.loop_pane"),
                () -> sci(BirchPhysics.repayment(m.repay())) + " EU/s", () -> THEME.accentBright());
        right.addWidget(MegaToolScreen.paint(6, ToolControls.PANE_TOP, 191, 96,
                () -> (g, x, y) -> loopClock(g, m, x + 95, y + 48)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 122, 42, 18, Component.literal("-"),
                c -> MegaScreen.act(m, "less", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 52, 122, 99, 18, Component.translatable(P + ".ui.repay"),
                () -> m.repay() + " / " + BirchPhysics.REPAY_MAX, () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 155, 122, 42, 18, Component.literal("+"),
                c -> MegaScreen.act(m, "more", c)));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.habitat_pane"),
                () -> MegaScreen.tr(P, "layers", (int) v(m, 11)), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.translatable(P + ".ui.districts_lbl"),
                () -> MegaScreen.tr(P, "hosted", (int) v(m, 0), (int) v(m, 1)), () -> THEME.text()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> v(m, 9) > 0 || m.recipe().isEmpty() ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> MegaScreen.tr(P, "population", sci(v(m, 12)))));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            BirchWorldMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.habitat_pane"),
                () -> MegaScreen.tr(P, "era." + (int) v(m, 10)), () -> THEME.accent());
        pane.addWidget(MegaToolScreen.paint(8, 24, pw - 16, 20, () -> (g, x, y) -> habitatBar(g, m, x, y, pw - 16)));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 48, pw - 16, 22, Component.translatable(P + ".ui.debt"),
                () -> sci(v(m, 3)) + " / " + sci(v(m, 4)), () -> THEME.accentBright()));
        pane.addWidget(
                MegaToolScreen.kpiCard(THEME, 8, 74, pw - 16, 22, Component.translatable(P + ".ui.districts_lbl"),
                        () -> MegaScreen.tr(P, "hosted", (int) v(m, 0), (int) v(m, 1)), () -> THEME.text()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 100, pw - 16, 22, Component.translatable(P + ".ui.repay"),
                () -> sci(BirchPhysics.repayment(m.repay())) + " EU/s", () -> 0xFF4ADE80));
        page.addWidget(pane);
        return page;
    }

    private static double v(BirchWorldMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(BirchWorldMachine m) {
        if (v(m, 9) > 0) return MegaScreen.tr(P, "frozen", (int) v(m, 9));
        if (m.recipe().isEmpty())
            return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_recipe" : m.blocked()));
        return m.recipe().substring(m.recipe().indexOf(':') + 1) + " · " +
                MegaScreen.tr(P, "crafts", String.format("%.0f", v(m, 6)), sci(v(m, 7)));
    }

    /** Debt against credit as an arc that reddens toward the paradox. */
    @OnlyIn(Dist.CLIENT)
    private static void debtGauge(GuiGraphics g, BirchWorldMachine m, int cx, int cy) {
        double share = Math.min(1, v(m, 3) / Math.max(1, v(m, 4)));
        int steps = 160;
        for (int k = 0; k < steps; k++) {
            double a = -Math.PI * 1.25 + 1.5 * Math.PI * k / steps;
            boolean lit = (double) k / steps < share;
            double f = (double) k / steps;
            int colour = !lit ? 0xFF1A2236 : f > 0.85 ? 0xFFFF4A4A : f > 0.6 ? 0xFFFFB050 : THEME.accent();
            int x = cx + (int) Math.round(Math.cos(a) * 44), y = cy + (int) Math.round(Math.sin(a) * 44);
            g.fill(x - 1, y - 1, x + 2, y + 2, colour);
        }
        centre(g, MegaScreen.tr(P, "debt"), cx, cy - 22, THEME.textDim());
        centre(g, sci(v(m, 3)), cx, cy - 11, share > 0.85 ? 0xFFFF6A6A : THEME.text());
        centre(g, MegaScreen.tr(P, "credit", sci(v(m, 4))), cx, cy + 4, THEME.textDim());
        centre(g, MegaScreen.tr(P, "era." + (int) v(m, 10)), cx, cy + 20, THEME.accent());
    }

    /** The loop's clock: twelve marks, the hand running backwards while work goes round the loop. */
    @OnlyIn(Dist.CLIENT)
    private static void loopClock(GuiGraphics g, BirchWorldMachine m, int cx, int cy) {
        for (int k = 0; k < 12; k++) {
            double a = 2 * Math.PI * k / 12;
            int x = cx + (int) Math.round(Math.cos(a) * 38), y = cy + (int) Math.round(Math.sin(a) * 38);
            g.fill(x - 1, y - 1, x + 2, y + 2, THEME.textDim());
        }
        double t = MegaArt.time() * (v(m, 8) > 0 ? -1.6 : -0.1);
        int hx = cx + (int) Math.round(Math.cos(t - Math.PI / 2) * 32),
                hy = cy + (int) Math.round(Math.sin(t - Math.PI / 2) * 32);
        line(g, cx, cy, hx, hy, THEME.text());
        glow(g, hx, hy, 4, THEME.accent(), 0.7);
    }

    /** Concentric habitat shell layers and total population housed across them. */
    @OnlyIn(Dist.CLIENT)
    private static void habitatBar(GuiGraphics g, BirchWorldMachine m, int x, int y, int w) {
        int layers = (int) v(m, 11);
        int builtPhases = Math.max(0, Math.min(5, layers / BirchPhysics.LAYERS_PER_PHASE));
        text(g, MegaScreen.tr(P, "layers", layers), x, y + 2, THEME.accent(), true);
        int barX = x + 80;
        for (int p = 0; p < 5; p++) {
            int sx = barX + p * 22;
            g.fill(sx, y + 4, sx + 19, y + 9, p < builtPhases ? THEME.accent() : 0xFF1A2236);
        }
        right(g, MegaScreen.tr(P, "population", sci(v(m, 12))), x + w, y + 2, THEME.text());
    }
}
