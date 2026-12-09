package com.typeomega.core.mega.qso;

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
 * Quasi-Stellar Obliterator screen (D-450 {@link ToolWindow}): quasar sight with capacitor ring, charge bar,
 * explicit draw and shot-size +/- controls, negentropy stock KPIs, telemetry tab and integrated manual.
 */
public final class QsoScreen {

    static final String P = "typeomega.qso";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_III;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;

    private QsoScreen() {}

    public static ModularUI create(QsoMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-III-QSO",
                () -> MegaScreen.tr(P, "hole", String.format("%.1f", v(m, 7))) + " · " +
                        MegaScreen.tr(P, "draw", m.draw()) + " · " + MegaScreen.tr(P, "size", m.size()),
                () -> m.ended() ? MegaScreen.tr(P, "ended") : MegaToolScreen.statusBadge(m, m.isRunning()),
                () -> !m.isFormed() || v(m, 5) <= 0);
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window, QsoMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 152, 152,
                Component.literal(MegaScreen.tr(P, "hole", String.format("%.1f", v(m, 7)))),
                () -> String.format("%.0f%%", 100 * Math.min(1, v(m, 0) / Math.max(1, v(m, 1)))),
                () -> THEME.accent());
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 144, 126,
                () -> (g, x, y) -> sight(g, m, x + 72, y + 60)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 157, 0, 217, 152, Component.translatable(P + ".ui.negentropy"),
                () -> sci(v(m, 4)), () -> THEME.accentBright());
        right.addWidget(MegaToolScreen.paint(6, ToolControls.PANE_TOP + 2, 205, 16,
                () -> (g, x, y) -> chargeBar(g, m, x, y, 205)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 46, 40, 18, Component.literal("-"),
                c -> MegaScreen.act(m, "draw_down", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 50, 46, 117, 18, Component.literal("Draw"),
                () -> MegaScreen.tr(P, "draw", m.draw()), () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 171, 46, 40, 18, Component.literal("+"),
                c -> MegaScreen.act(m, "draw_up", c)));

        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 70, 40, 18, Component.literal("-"),
                c -> MegaScreen.act(m, "size_down", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 50, 70, 117, 18, Component.literal("Size"),
                () -> MegaScreen.tr(P, "size", m.size()), () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 171, 70, 40, 18, Component.literal("+"),
                c -> MegaScreen.act(m, "size_up", c)));

        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 96, 205, 22, Component.translatable(P + ".ui.stock"),
                () -> String.format("%.0f / %.0f", v(m, 5), v(m, 6)),
                () -> v(m, 5) <= 0 ? 0xFFFCA5A5 : THEME.text()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 122, 205, 22, Component.translatable(P + ".ui.negentropy"),
                () -> sci(v(m, 4)), () -> THEME.accent()));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 86, 20, Component.literal("Shots"),
                () -> String.valueOf(m.shots()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 90, 156, 98, 20, Component.literal("EU / t"),
                () -> sci(v(m, 3)), () -> THEME.accent()));
        page.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 192, 156, 92, 20,
                armLabel(m), c -> MegaScreen.act(m, "arm_final", c)));
        page.addWidget(MegaToolScreen.powerButton(THEME, 288, 156, 86, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> v(m, 5) <= 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 4))));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window, QsoMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.negentropy"),
                () -> m.phases() + "/5", () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.translatable(P + ".ui.negentropy"),
                () -> sci(v(m, 4)), () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.translatable(P + ".ui.stock"),
                () -> String.format("%.0f / %.0f", v(m, 5), v(m, 6)), () -> THEME.text()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.literal("Charge"),
                () -> sci(v(m, 0)) + " / " + sci(v(m, 1)), () -> 0xFF4ADE80));
        page.addWidget(pane);
        return page;
    }

    private static Component armLabel(QsoMachine m) {
        if (m.ended()) return Component.translatable(P + ".ui.ended");
        return Component.translatable(m.finalArmed() ? P + ".ui.armed" : P + ".ui.arm_final");
    }

    private static double v(QsoMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(QsoMachine m) {
        if (m.ended()) return MegaScreen.tr(P, "ended");
        if (v(m, 5) <= 0) return MegaScreen.tr(P, "spent");
        return MegaScreen.tr(P, "status", m.shots(), sci(v(m, 3)));
    }

    @OnlyIn(Dist.CLIENT)
    private static void sight(GuiGraphics g, QsoMachine m, int cx, int cy) {
        MegaArt.blackHole(g, cx, cy, 13, 9000);
        double f = Math.min(1, v(m, 0) / Math.max(1, v(m, 1)));
        int steps = 180;
        for (int k = 0; k < steps; k++) {
            double a = -Math.PI / 2 + 2 * Math.PI * k / steps;
            int x = cx + (int) Math.round(Math.cos(a) * 52), y = cy + (int) Math.round(Math.sin(a) * 52);
            g.fill(x - 1, y - 1, x + 2, y + 2, (double) k / steps < f ? THEME.accent() : 0xFF16222E);
        }
        for (int s : new int[] { -1, 1 }) {
            g.fill(cx + s * 22, cy, cx + s * 46, cy + 1, THEME.textDim());
            g.fill(cx, cy + s * 22, cx + 1, cy + s * 46, THEME.textDim());
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void chargeBar(GuiGraphics g, QsoMachine m, int x, int y, int w) {
        double shot = Math.max(1, v(m, 1));
        double f = Math.min(1, v(m, 0) / shot), ceil = Math.min(1.2, v(m, 2) / shot);
        g.fill(x, y + 2, x + w, y + 12, 0xFF16222E);
        g.fill(x, y + 2, x + (int) Math.round(w * f), y + 12, ceil < 1 ? 0xFFFF7A5A : THEME.accent());
        int cxl = x + (int) Math.round(w * Math.min(1, ceil));
        for (int yy = y + 1; yy < y + 13; yy += 3) g.fill(cxl, yy, cxl + 1, yy + 2, 0xFFFFFFFF);
    }
}
