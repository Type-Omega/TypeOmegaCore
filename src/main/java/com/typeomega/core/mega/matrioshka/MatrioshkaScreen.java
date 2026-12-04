package com.typeomega.core.mega.matrioshka;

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
 * Matrioshka Brain screen (D-450 {@link ToolWindow}): five tilted concentric shells coloured by temperature, CWU/t,
 * coolant and hottest-shell bars, explicit clock +/- controls, shell breakdown tab and integrated manual.
 */
public final class MatrioshkaScreen {

    static final String P = "typeomega.matrioshka";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final double[] TILT = { 15, 0, 90, 30, 4 };
    private static final int MANUAL_LINES = 20, PAGE_LINES = 5;

    private MatrioshkaScreen() {}

    public static ModularUI create(MatrioshkaBrainMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-MBR",
                () -> tr("phases", m.phases(), MatrioshkaShells.PHASES) + " · " + tr("clock", m.clockPct()),
                () -> MegaToolScreen.statusBadge(m, m.isRunning()),
                () -> !m.isFormed() || !m.inNexusSystem() || v(m, 5) != 0 || v(m, 6) != 0);
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            MatrioshkaBrainMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 148, 152,
                Component.literal(tr("phases", m.phases(), MatrioshkaShells.PHASES)),
                () -> tr("clock", m.clockPct()), () -> m.clockPct() > 100 ? 0xFFFACC15 : THEME.textDim());
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 140, 126,
                () -> (g, x, y) -> shellsArt(g, m, x + 70, y + 60)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 153, 0, 221, 152, Component.literal(tr("cwu")),
                () -> sci(m.usedCwut()) + " / " + sci(m.maxCwut()), () -> THEME.accent());
        right.addWidget(MegaToolScreen.paint(6, ToolControls.PANE_TOP + 2, 209, 92,
                () -> (g, x, y) -> bars(g, m, x, y, 209)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 122, 42, 18, Component.literal("-"),
                c -> MegaScreen.act(m, "clock_down", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 52, 122, 117, 18, Component.literal("Clock"),
                () -> m.clockPct() + "%", () -> m.clockPct() > 100 ? 0xFFFACC15 : THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 173, 122, 42, 18, Component.literal("+"),
                c -> MegaScreen.act(m, "clock_up", c)));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.literal("Ψ"),
                () -> sci(m.psi()), () -> 0xFFC78CFF));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("dΨ/dt"),
                () -> tr("psi_rate", sci(v(m, 7))), () -> THEME.text()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> !m.inNexusSystem() || v(m, 5) != 0 || v(m, 6) != 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> String.format("%.0f mB/s", v(m, 8))));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            MatrioshkaBrainMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.literal(tr("mb_shells_title")),
                () -> m.phases() + "/" + MatrioshkaShells.PHASES, () -> THEME.accent());
        pane.addWidget(MegaToolScreen.paint(6, ToolControls.PANE_TOP + 2, pw - 12, ph - 26, () -> (g, x, y) -> {
            int[] col = { 4, 54, 112, 176, 238, 294 };
            String[] head = { "col_shell", "col_radius", "col_temp", "col_cwu", "col_integrity", "col_state" };
            for (int c = 0; c < col.length; c++) text(g, tr(head[c]), x + col[c], y, THEME.accent(), true);
            g.fill(x, y + 11, x + pw - 12, y + 12, THEME.border());
            var shape = m.shape();
            double lim = limit(m);
            for (int p = 1; p <= MatrioshkaShells.PHASES; p++) {
                int ry = y + 6 + p * 18;
                boolean built = p <= m.phases();
                double r = shape == null ? 0 : shape.radius[p - 1];
                double t = built ? temp(m, p) : MatrioshkaShells.target(r, m.clockPct(), m.coolantTier(), m.coolant());
                boolean off = built && (hot(m, p) || fractured(m, p));
                long cwu = off ? 0 : MatrioshkaShells.shellCwut(p, t, m.clockPct());
                int c = built ? THEME.text() : THEME.textDim();
                text(g, String.valueOf(p), x + col[0] + 4, ry, c, true);
                text(g, String.format("%.0f", r), x + col[1], ry, c, true);
                text(g, String.format("%.0f K", t), x + col[2], ry, heat(t * MatrioshkaShells.T_LIMIT / lim), true);
                text(g, built ? sci(cwu) : "-", x + col[3], ry, c, true);
                double integ = v(m, 8 + p) / 10;
                text(g, built ? String.format("%.0f%%", integ) : "-", x + col[4], ry,
                        !built ? THEME.textDim() : integ < 25 ? RED : integ < 75 ? YELLOW : GREEN, true);
                String state = !built ? tr("not_built") : fractured(m, p) ? tr("fractured") :
                        hot(m, p) ? tr("overheat") : tr("ok");
                text(g, state, x + col[5], ry, !built ? THEME.textDim() : off ? RED : GREEN, true);
            }
            text(g, tr("shells_hint"), x + 4, y + 124, THEME.textDim(), true);
            text(g, tr("limit_hint", String.format("%.0f", lim)), x + 4, y + 136, THEME.textDim(), true);
        }));
        page.addWidget(pane);
        return page;
    }

    static String tr(String key, Object... args) {
        return Component.translatable(P + ".ui." + key, args).getString();
    }

    private static double temp(MatrioshkaBrainMachine m, int phase) {
        double[] v = m.view();
        return phase - 1 < v.length ? v[phase - 1] : 0;
    }

    private static double v(MatrioshkaBrainMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static boolean hot(MatrioshkaBrainMachine m, int phase) {
        return (((int) v(m, 5)) & (1 << (phase - 1))) != 0;
    }

    private static boolean fractured(MatrioshkaBrainMachine m, int phase) {
        return (((int) v(m, 6)) & (1 << (phase - 1))) != 0;
    }

    private static double limit(MatrioshkaBrainMachine m) {
        double l = v(m, 14);
        return l > 0 ? l : MatrioshkaShells.T_LIMIT;
    }

    static int heat(double t) {
        double f = Math.max(0, Math.min(1, (t - 200) / (MatrioshkaShells.T_LIMIT - 200)));
        int r = (int) (80 + 175 * f), gr = (int) (170 + 40 * Math.sin(Math.PI * f) - 120 * f),
                b = (int) (255 * (1 - f));
        return 0xFF000000 | r << 16 | Math.max(0, gr) << 8 | Math.max(0, b);
    }

    private static String statusText(MatrioshkaBrainMachine m) {
        if (!m.inNexusSystem()) return tr("no_star");
        int broken = (int) v(m, 6), overheated = (int) v(m, 5);
        if (broken != 0) return tr("fracture_warning", Integer.bitCount(broken));
        if (overheated != 0) return tr("overheat_warning", Integer.bitCount(overheated));
        return tr("psi", sci(m.psi())) + " · " + tr("psi_rate", sci(v(m, 7)));
    }

    @OnlyIn(Dist.CLIENT)
    private static void shellsArt(GuiGraphics g, MatrioshkaBrainMachine m, int cx, int cy) {
        double time = MegaArt.time();
        if (m.inNexusSystem()) MegaArt.star(g, cx, cy, 7, 5800);
        else disc(g, cx, cy, 6, 0xFF4A4050);
        for (int p = 1; p <= MatrioshkaShells.PHASES; p++) {
            boolean built = p <= m.phases();
            int r = 12 + p * 8;
            int colour = !built ? 0xFF2A3044 : fractured(m, p) ? 0xFF5A1A1A :
                    hot(m, p) && (int) (time * 3) % 2 == 0 ? RED : heat(temp(m, p));
            double spin = m.isRunning() ? time * (0.25 + 0.12 * p) * (p % 2 == 0 ? -1 : 1) : 0;
            ring(g, cx, cy, r, TILT[p - 1], spin, colour, built ? 0 : 3);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void bars(GuiGraphics g, MatrioshkaBrainMachine m, int x, int y, int w) {
        if (!m.inNexusSystem()) {
            text(g, tr("no_star"), x, y + 8, RED, true);
            return;
        }
        double max = m.maxCwut();
        text(g, tr("cwu"), x, y, THEME.textDim(), true);
        right(g, sci(m.usedCwut()) + " / " + sci(max), x + w, y, THEME.accent());
        MegaToolScreen.bar(g, THEME, x, y + 10, w, 9, max > 0 ? m.usedCwut() / max : 0, THEME.accent(), -1, 0);

        var tier = m.coolantTier();
        String coolantLabel = tier == MatrioshkaShells.Coolant.NONE ? tr("coolant") :
                tr("coolant_name." + tier.name().toLowerCase(java.util.Locale.ROOT));
        text(g, coolantLabel, x, y + 28, THEME.textDim(), true);
        right(g, String.format("%.0f%% · %.0f mB/s", m.coolant() * 100, v(m, 8)), x + w, y + 28, 0xFF7ED8FF);
        MegaToolScreen.bar(g, THEME, x, y + 38, w, 9, m.coolant(), 0xFF7ED8FF, -1, 0);

        double hottest = 0;
        for (int p = 1; p <= m.phases(); p++) hottest = Math.max(hottest, temp(m, p));
        double lim = limit(m);
        text(g, tr("hottest"), x, y + 56, THEME.textDim(), true);
        right(g, String.format("%.0f / %.0f K", hottest, lim), x + w, y + 56,
                heat(hottest * MatrioshkaShells.T_LIMIT / lim));
        MegaToolScreen.bar(g, THEME, x, y + 66, w, 9, hottest / lim,
                heat(hottest * MatrioshkaShells.T_LIMIT / lim), -1, 0);
    }

    @OnlyIn(Dist.CLIENT)
    private static void ring(GuiGraphics g, int cx, int cy, int r, double tilt, double spin, int colour, int dotted) {
        double t = Math.toRadians(tilt);
        double ry = r * 0.32;
        int n = (int) (2 * Math.PI * r * 1.4);
        for (int k = 0; k < n; k++) {
            if (dotted > 0 && (k / dotted) % 2 == 1) continue;
            double a = 2 * Math.PI * k / n;
            double ex = r * Math.cos(a), ey = ry * Math.sin(a);
            px(g, (int) Math.round(cx + ex * Math.cos(t) - ey * Math.sin(t)),
                    (int) Math.round(cy + ex * Math.sin(t) + ey * Math.cos(t)), colour);
        }
        if (dotted > 0) return;
        double ex = r * Math.cos(spin), ey = ry * Math.sin(spin);
        int mx = (int) Math.round(cx + ex * Math.cos(t) - ey * Math.sin(t));
        int my = (int) Math.round(cy + ex * Math.sin(t) + ey * Math.cos(t));
        g.fill(mx - 1, my - 1, mx + 2, my + 2, lighter(colour));
    }
}
