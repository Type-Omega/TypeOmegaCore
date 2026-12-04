package com.typeomega.core.mega.hoop;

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

import java.util.Locale;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Stellar Hoop screen on MegaToolScreen (D-450): star limb & hoop orbit, corona dive controls, dive chart, coolant
 * tank, shield ring, and integrated manual.
 */
public final class StellarHoopScreen {

    static final String P = "typeomega.stellar_hoop";
    private static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    private static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 15, PAGE_LINES = 5;
    private static final int[] COOLANT = { 0xFF3A3A44, 0xFF8FD8FF, 0xFFC8F4FF, 0xFFE0B0FF };

    private StellarHoopScreen() {}

    public static ModularUI create(StellarHoopMachine m, Player player) {
        var w = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-HOP",
                () -> MegaScreen.tr(P, "height", m.heightPct()) + " · " +
                        String.format(Locale.ROOT, "%.2f MK", v(m, 1) / 1e6),
                () -> MegaToolScreen.statusBadge(m, v(m, 7) > 0),
                () -> !m.isFormed() || !m.inPlace() || m.integrity() <= 300);

        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(w, m));
        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(w, m));
        w.structure();
        w.manual(P, MANUAL_LINES, PAGE_LINES);
        return w.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal w, StellarHoopMachine m) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var op = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 212, 152,
                Component.translatable("typeomega.mega.ui.tab.operation"),
                () -> MegaScreen.tr(P, "height", m.heightPct()), () -> THEME.text());
        left.addWidget(
                MegaToolScreen.paint(8, ToolControls.PANE_TOP, 196, 112, () -> (g, x, y) -> display(g, m, x, y)));
        op.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 216, 0, 158, 152,
                Component.translatable("gtna.ui.o.sh_lever"),
                () -> String.format(Locale.ROOT, "%.2f MK", v(m, 1) / 1e6), () -> 0xFFFFC0A0);
        right.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 142, 92,
                () -> (g, x, y) -> diveControls(g, m, x, y)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 8, 118, 68, 20,
                Component.literal("▼ Dive"), c -> MegaScreen.act(m, "dive", c)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 82, 118, 68, 20,
                Component.literal("▲ Rise"), c -> MegaScreen.act(m, "rise", c)));
        op.addWidget(right);

        op.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20,
                Component.translatable(P + ".ui.parallel"),
                () -> String.format("%d", (int) v(m, 0)), () -> THEME.accent()));
        op.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20,
                Component.translatable(P + ".shields"),
                () -> String.format("%.0f%%", m.integrity() / 10.0), () -> m.integrity() > 300 ? GREEN : RED));
        op.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));
        op.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw,
                () -> ticker(m), () -> m.recipe().isEmpty() ? RED : 0xFFFFC0CC,
                () -> MegaScreen.tr(P, "load.short") + " " + String.format("%.0f", v(m, 2))));
        return op;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal w, StellarHoopMachine m) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var tel = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 224, 174,
                Component.translatable("typeomega.mega.ui.tab.telemetry"),
                () -> MegaScreen.tr(P, "height", m.heightPct()), () -> THEME.accent());
        left.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 208, 144, () -> (g, x, y) -> {
            chart(g, m, x + 6, y + 8);
            int tier = (int) v(m, 4);
            text(g, MegaScreen.tr(P, "coolant." + tier), x + 6, y + 72, THEME.text(), false);
            text(g, MegaScreen.tr(P, "parallel") + ": " + (int) v(m, 0), x + 6, y + 88, THEME.accent(), false);
            text(g, MegaScreen.tr(P, "load.short") + ": " + String.format("%.0f", v(m, 2)), x + 6, y + 102, 0xFF7FD8FF,
                    false);
        }));
        tel.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 230, 0, 144, 174,
                Component.translatable(P + ".shields"),
                () -> String.format("%.0f%%", m.integrity() / 10.0), () -> m.integrity() > 300 ? GREEN : RED);
        right.addWidget(MegaToolScreen.paint(10, ToolControls.PANE_TOP, 124, 144, () -> (g, x, y) -> side(g, m, x, y)));
        tel.addWidget(right);

        tel.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw,
                () -> ticker(m), () -> m.recipe().isEmpty() ? RED : 0xFFFFC0CC,
                () -> String.format(Locale.ROOT, "%.2f MK", v(m, 1) / 1e6)));
        return tel;
    }

    private static double v(StellarHoopMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(StellarHoopMachine m) {
        if (m.recipe().isEmpty())
            return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_recipe" : m.blocked()));
        return m.recipe().substring(m.recipe().indexOf(':') + 1) + "  ·  " +
                MegaScreen.tr(P, "crafts", String.format("%.0f", v(m, 5)), sci(v(m, 6))) + "  ·  " +
                MegaScreen.tr(P, "total", m.crafted());
    }

    @OnlyIn(Dist.CLIENT)
    private static void diveControls(GuiGraphics g, StellarHoopMachine m, int x, int y) {
        for (int k = 0; k < 84; k++) {
            int h = HoopPhysics.HEIGHT_MAX - (int) Math.round(k / 83.0 * (HoopPhysics.HEIGHT_MAX -
                    HoopPhysics.HEIGHT_MIN));
            double heat = (HoopPhysics.coronaKelvin(h) - 1e4) / 2e6;
            double dens = Math.exp(-(h - HoopPhysics.HEIGHT_MIN) / 10.0);
            int c = MegaArt.rgb(new float[] { 1f, (float) (0.3 + 0.5 * heat), (float) (0.2 + 0.6 * heat) },
                    0.25 + 0.75 * dens);
            g.fill(x + 2, y + 4 + k, x + 10, y + 5 + k, c);
        }
        int my = y + 4 + (int) Math.round((HoopPhysics.HEIGHT_MAX - m.heightPct()) /
                (double) (HoopPhysics.HEIGHT_MAX - HoopPhysics.HEIGHT_MIN) * 83);
        g.fill(x, my, x + 12, my + 1, 0xFFFFFFFF);
        int tier = (int) v(m, 4);
        text(g, MegaScreen.tr(P, "coolant." + tier), x + 20, y + 8, THEME.text(), false);
        text(g, MegaScreen.tr(P, "parallel") + ": " + (int) v(m, 0), x + 20, y + 26, THEME.accent(), false);
        text(g, MegaScreen.tr(P, "load.short") + ": " + String.format("%.0f", v(m, 2)), x + 20, y + 42, 0xFF7FD8FF,
                false);
        MegaToolScreen.bar(g, THEME, x + 20, y + 62, 118, 10, m.integrity() / 1000.0,
                m.integrity() > 300 ? GREEN : RED, -1, 0);
    }

    @OnlyIn(Dist.CLIENT)
    private static void display(GuiGraphics g, StellarHoopMachine m, int x, int y) {
        if (!m.isFormed()) {
            centre(g, Component.translatable("gtceu.multiblock.invalid_structure").getString(), x + 98, y + 52, RED);
            return;
        }
        double kelvin = v(m, 8) > 0 ? v(m, 8) : 5800;
        boolean on = v(m, 7) > 0;
        double t = MegaArt.time();
        int sx = x + 30, sy = y + 120, r = 70;
        g.enableScissor(x, y, x + 196, y + 112);
        MegaArt.star(g, sx, sy, r, kelvin);
        g.disableScissor();
        int hx = x + 128, hy = y + 50, rx = 64, ry = 22;
        double tilt = -0.35;
        for (int k = 0; k < 420; k++) {
            double a = 2 * Math.PI * k / 420;
            double ex = Math.cos(a) * rx, ey = Math.sin(a) * ry;
            int px = hx + (int) Math.round(ex * Math.cos(tilt) - ey * Math.sin(tilt));
            int py = hy + (int) Math.round(ex * Math.sin(tilt) + ey * Math.cos(tilt));
            double near = Math.max(0, -Math.cos(a));
            int c = on ? dim(0xFFFF8A60, 0.3 + 0.7 * Math.pow(near, 5)) : 0xFF5A4650;
            px(g, px, py, c);
            px(g, px, py + 1, dim(c, 0.6));
            if (m.phases() >= 2 && (k + (int) (t * 30)) % 35 == 0) g.fill(px - 2, py - 3, px + 2, py, 0xFFC79A54);
        }
        if (on) {
            int dx = hx - (int) Math.round(rx * Math.cos(tilt)), dy = hy - (int) Math.round(rx * Math.sin(tilt));
            glow(g, dx, dy, 10, 0xFFFFB070, 0.9);
            for (int k = 0; k < 3; k++) MegaArt.beam(g, dx - 18 + k * 4, dy + 22, dx, dy, 0xFFFFB070);
        }
        if (!m.inPlace()) centre(g, MegaScreen.tr(P, "no_star"), x + 98, y + 30, RED);
    }

    @OnlyIn(Dist.CLIENT)
    private static void chart(GuiGraphics g, StellarHoopMachine m, int x, int y) {
        int gx = x + 6, gy = y + 42, gw = 184, gh = 36;
        int phases = Math.max(1, m.phases());
        double maxP = HoopPhysics.parallel(phases, HoopPhysics.HEIGHT_MIN), maxQ = HoopPhysics.load(phases,
                HoopPhysics.HEIGHT_MIN);
        int[] pp = null, pq = null;
        for (int h = HoopPhysics.HEIGHT_MIN; h <= HoopPhysics.HEIGHT_MAX; h++) {
            int px = gx + (int) Math.round((h - HoopPhysics.HEIGHT_MIN) / 28.0 * gw);
            int[] p = { px, gy - (int) Math.round(HoopPhysics.parallel(phases, h) / maxP * gh) };
            int[] q = { px, gy - (int) Math.round(HoopPhysics.load(phases, h) / maxQ * gh) };
            if (pp != null) {
                line(g, pp[0], pp[1], p[0], p[1], THEME.accent());
                line(g, pq[0], pq[1], q[0], q[1], 0xFF7FD8FF);
            }
            pp = p;
            pq = q;
        }
        int cx = gx + (int) Math.round((m.heightPct() - HoopPhysics.HEIGHT_MIN) / 28.0 * gw);
        for (int yy = gy - gh; yy < gy; yy += 3) px(g, cx, yy, 0xFFFFFFFF);
        text(g, MegaScreen.tr(P, "chart.parallel"), gx + 100, y + 3, THEME.accent(), false);
        text(g, MegaScreen.tr(P, "chart.load"), gx + 100, y + 13, 0xFF7FD8FF, false);
    }

    @OnlyIn(Dist.CLIENT)
    private static void side(GuiGraphics g, StellarHoopMachine m, int x, int y) {
        int tier = (int) v(m, 4);
        MegaToolScreen.bar(g, THEME, x + 4, y + 8, 112, 12, v(m, 3), COOLANT[Math.max(0, Math.min(3, tier))], -1, 0);
        text(g, MegaScreen.tr(P, "coolant." + tier), x + 4, y + 26, THEME.textDim(), false);
        text(g, MegaScreen.tr(P, "shields") + ": " + String.format("%.0f%%", m.integrity() / 10.0), x + 4, y + 48,
                m.integrity() > 300 ? GREEN : RED, false);
        MegaToolScreen.bar(g, THEME, x + 4, y + 60, 112, 10, m.integrity() / 1000.0,
                m.integrity() > 300 ? GREEN : RED, -1, 0);
        text(g, MegaScreen.tr(P, "parallel") + ": " + (int) v(m, 0), x + 4, y + 82, THEME.accent(), false);
        text(g, MegaScreen.tr(P, "load.short") + ": " + String.format("%.0f", v(m, 2)), x + 4, y + 98, 0xFF7FD8FF,
                false);
    }
}
