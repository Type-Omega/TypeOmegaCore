package com.typeomega.core.mega.kugelblitz;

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

import java.util.Locale;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Kugelblitz screen (D-450 {@link ToolWindow}): black-hole silo display, mass and Hawking power columns, explicit
 * charge-rate and mass-target controls, energy/lifetime KPIs, telemetry tab and integrated manual.
 */
public final class KugelblitzScreen {

    static final String P = "typeomega.kugelblitz";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_III;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 15, PAGE_LINES = 5;

    private KugelblitzScreen() {}

    public static ModularUI create(KugelblitzMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-III-KGB",
                () -> m.hole() ? String.format(Locale.ROOT, "%.3g kg", m.mass()) : MegaScreen.tr(P, "no_hole"),
                () -> m.integrity() <= 0 ? MegaScreen.tr(P, "flash") :
                        MegaToolScreen.statusBadge(m, m.isWorkingEnabled() && m.hole()),
                () -> !m.isFormed() || m.integrity() <= 0);
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            KugelblitzMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 178, 152, Component.translatable(P + ".ui.mass"),
                () -> String.format(Locale.ROOT, "%.3g kg", m.mass()), () -> THEME.accent());
        left.addWidget(
                MegaToolScreen.paint(4, ToolControls.PANE_TOP, 170, 126, () -> (g, x, y) -> display(g, m, x, y)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 183, 0, 191, 152, Component.literal("Hawking"),
                () -> MegaScreen.tr(P, "caught", sci(v(m, 0))), () -> 0xFF4ADE80);
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 6, ToolControls.PANE_TOP + 2, 179, 18,
                Component.translatable(P + ".ui.rate", ""), c -> MegaScreen.act(m, "rate", c)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 48, 36, 18, Component.literal("-"),
                c -> MegaScreen.act(m, "target_down", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 46, 48, 99, 18, Component.literal("Target"),
                () -> sci(KugelblitzPhysics.TARGETS[m.targetIndex()]) + " kg", () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 149, 48, 36, 18, Component.literal("+"),
                c -> MegaScreen.act(m, "target_up", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 72, 179, 22, Component.literal("Charge"),
                () -> MegaScreen.tr(P, "rate", sci(KugelblitzPhysics.RATES[m.rateIndex()])), () -> THEME.text()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 98, 179, 22, Component.literal("Output"),
                () -> MegaScreen.tr(P, "caught", sci(v(m, 0))), () -> 0xFF4ADE80));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 124, 179, 22, Component.literal("Loss"),
                () -> MegaScreen.tr(P, "lost", sci(v(m, 1))),
                () -> v(m, 1) > 0 ? 0xFFFCA5A5 : THEME.textDim()));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.mass"),
                () -> String.format(Locale.ROOT, "%.3g kg", m.mass()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("EU"),
                () -> MegaScreen.tr(P, "held", sci(m.mass() * KugelblitzPhysics.EU_PER_KG)),
                () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> m.integrity() <= 0 || !m.hole() ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> "r_s " + sci(KugelblitzPhysics.schwarzschildMetres(m.mass())) + " m"));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            KugelblitzMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.mass"),
                () -> m.phases() + "/3", () -> THEME.accent());
        pane.addWidget(MegaToolScreen.paint(8, 24, 24, 90, () -> (g, x, y) -> massColumn(g, m, x, y)));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 40, 24, pw - 48, 22, Component.translatable(P + ".ui.mass"),
                () -> String.format(Locale.ROOT, "%.3g kg", m.mass()), () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 40, 50, pw - 48, 22, Component.literal("Hawking T"),
                () -> MegaScreen.tr(P, "temp", sci(KugelblitzPhysics.hawkingKelvin(m.mass()))), () -> THEME.text()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 40, 76, pw - 48, 22, Component.literal("Output"),
                () -> MegaScreen.tr(P, "caught", sci(v(m, 0))), () -> 0xFF4ADE80));
        page.addWidget(pane);
        return page;
    }

    private static double v(KugelblitzMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(KugelblitzMachine m) {
        if (m.integrity() <= 0) return MegaScreen.tr(P, "breached");
        if (!m.hole()) return MegaScreen.tr(P, "gathering", String.format(Locale.ROOT, "%.3g", m.mass()),
                String.format(Locale.ROOT, "%.3g", KugelblitzPhysics.FORM_MASS));
        double life = KugelblitzPhysics.lifetimeSeconds(m.mass());
        return MegaScreen.tr(P, "life", life > 86400 * 3 ? String.format("%.0f d", life / 86400) :
                life > 3600 ? String.format("%.1f h", life / 3600) : String.format("%.0f s", life)) + " · " +
                MegaScreen.tr(P, "temp", sci(KugelblitzPhysics.hawkingKelvin(m.mass())));
    }

    @OnlyIn(Dist.CLIENT)
    private static void display(GuiGraphics g, KugelblitzMachine m, int x, int y) {
        int cx = x + 85, cy = y + 58;
        if (m.breachSeconds() < 8) {
            glow(g, cx, cy, 40 - m.breachSeconds() * 4, 0xFFFFFFFF, 1.0);
            centre(g, MegaScreen.tr(P, "flash"), cx, y + 105, RED);
            return;
        }
        if (m.hole()) {
            double t = MegaArt.time();
            int r = (int) Math.round(7 + 2 * Math.log10(Math.max(1, m.mass() / 1000)));
            glow(g, cx, cy, r * 3, 0xFF8A9CFF, Math.min(1, Math.log10(1 + v(m, 0)) / 12));
            MegaArt.blackHole(g, cx, cy, r, 7000);
            if (v(m, 2) > 0) for (int k = 0; k < 8; k++) {
                double a = 2 * Math.PI * k / 8 + t * 0.3;
                MegaArt.beam(g, cx + (int) (Math.cos(a) * 38), cy + (int) (Math.sin(a) * 32), cx, cy, 0xFFE08CFF);
            }
        } else {
            double f = Math.min(1, m.mass() / KugelblitzPhysics.FORM_MASS);
            glow(g, cx, cy, (int) (6 + 22 * f), 0xFFE08CFF, 0.3 + 0.7 * f);
            centre(g, MegaScreen.tr(P, "no_hole"), cx, y + 105, THEME.textDim());
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void massColumn(GuiGraphics g, KugelblitzMachine m, int x, int y) {
        int h = 86, top = y + 2;
        int crit = top + h - (int) Math.round(Math.log10(m.critical()) / 9 * h);
        g.fill(x + 3, crit, x + 21, top + h, 0xFF3A1018);
        double f = m.mass() <= 1 ? 0 : Math.min(1, Math.log10(m.mass()) / 9);
        int level = top + h - (int) Math.round(f * h);
        g.fill(x + 5, level, x + 19, top + h, m.hole() ? 0xFF9A6AE0 : 0xFFE08CFF);
        int tgt = top + h - (int) Math.round(Math.log10(KugelblitzPhysics.TARGETS[m.targetIndex()]) / 9 * h);
        g.fill(x + 1, tgt, x + 23, tgt + 1, THEME.text());
        g.fill(x + 1, crit, x + 23, crit + 1, RED);
    }
}
