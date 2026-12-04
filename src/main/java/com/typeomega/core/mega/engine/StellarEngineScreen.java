package com.typeomega.core.mega.engine;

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
import com.typeomega.core.mega.engine.EnginePhysics.Region;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTheme;
import com.typeomega.lib.ui.tool.ToolWindow;

import java.util.Locale;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Stellar Engine screen (D-450 {@link ToolWindow}): side view with Shkadov mirror and Caplan jet, thrust/Δv/tension
 * bars, explicit beta +/- and Caplan toggle controls, galaxy map tab and integrated manual.
 */
public final class StellarEngineScreen {

    static final String P = "typeomega.stellar_engine";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final int PLASMA = 0xFFBFE6FF, MANUAL_LINES = 16, PAGE_LINES = 4;

    private StellarEngineScreen() {}

    public static ModularUI create(StellarEngineMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-SEN",
                () -> region(curRegion(m)) + " · " + tr("beta", m.betaPct()),
                () -> MegaToolScreen.statusBadge(m, v(m, 6) > 0),
                () -> !m.isFormed() || !m.inPlace() || m.integrity() <= 0);
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.CHART, Component.translatable("gtna.ui.o.eng_map_title"),
                mapTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            StellarEngineMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 148, 152, Component.literal(tr("caplan")),
                () -> v(m, 6) > 0 ? "ON" : m.caplanOn() ? "WAIT" : "OFF",
                () -> v(m, 6) > 0 ? GREEN : m.caplanOn() ? YELLOW : THEME.textDim());
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 140, 126,
                () -> (g, x, y) -> engineView(g, m, x, y)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 153, 0, 221, 152, Component.literal(region(curRegion(m))),
                () -> tr("beta", m.betaPct()), () -> m.betaPct() > EnginePhysics.BETA_SAFE ? YELLOW : THEME.textDim());
        right.addWidget(MegaToolScreen.paint(6, ToolControls.PANE_TOP + 2, 209, 92,
                () -> (g, x, y) -> bars(g, m, x, y, 209)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 122, 36, 18, Component.literal("-"),
                c -> MegaScreen.act(m, "beta_down", c)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 46, 122, 36, 18, Component.literal("+"),
                c -> MegaScreen.act(m, "beta_up", c)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 88, 122, 127, 18,
                Component.literal(tr("caplan")), c -> MegaScreen.act(m, "caplan", c)));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.literal("Δv"),
                () -> String.format("%.1f km/s", v(m, 4)), () -> 0xFF9FE8A0));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("dΔv/dt"),
                () -> tr("dv_rate", String.format("%.4f", v(m, 3))), () -> THEME.text()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> !m.inPlace() || m.integrity() <= 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 0)) + " N"));
        return page;
    }

    private static WidgetGroup mapTab(com.typeomega.core.mega.common.ui.MegaTerminal window, StellarEngineMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable("gtna.ui.o.eng_map_title"),
                () -> region(curRegion(m)), () -> THEME.accent());
        pane.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, pw - 8, ph - 22,
                () -> (g, x, y) -> drawGalaxy(g, m, x, y, pw - 8)));
        page.addWidget(pane);
        return page;
    }

    static String tr(String key, Object... args) {
        return Component.translatable(P + ".ui." + key, args).getString();
    }

    static String region(Region r) {
        return tr("region." + r.name().toLowerCase(Locale.ROOT));
    }

    private static Region curRegion(StellarEngineMachine m) {
        return Region.values()[(int) Math.max(0, Math.min(Region.values().length - 1, v(m, 5)))];
    }

    private static double v(StellarEngineMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String statusText(StellarEngineMachine m) {
        if (!m.inPlace()) return tr("no_star");
        if (m.integrity() <= 0) return tr("cage_broken");
        if (v(m, 6) > 0) return tr("plasma", String.format("%.0f", v(m, 9)), String.format("%.0f", v(m, 10)));
        if (m.caplanOn() && m.phases() >= 4) return tr("no_power");
        return region(curRegion(m));
    }

    @OnlyIn(Dist.CLIENT)
    private static void engineView(GuiGraphics g, StellarEngineMachine m, int x, int y) {
        double time = MegaArt.time();
        int phases = m.phases();
        int sx = x + 36, sy = y + 60;
        int cage = 0xFF5A7184;
        for (int k = 0; k < 4; k++) {
            int dy = 10 + k * 7;
            for (int t = 0; t <= 60; t++) {
                double u = t / 60.0;
                int px = (int) Math.round(sx - 16 + u * 64);
                int py = (int) Math.round(dy * Math.sin(Math.PI * Math.pow(u, 0.8)) * 1.6);
                px(g, px, sy - py, cage);
                px(g, px, sy + py, cage);
            }
        }
        if (m.inPlace()) MegaArt.star(g, sx, sy, 9, 5800);
        else disc(g, sx, sy, 8, 0xFF4A4050);
        if (phases >= 2) for (int t = -22; t <= 22; t++) {
            int px = sx - 22 + (int) Math.round(t * t / 60.0);
            px(g, px, sy + t, 0xFFCFEFFF);
            px(g, px + 1, sy + t, 0xFF6E9AB4);
        }
        if (phases >= 3) {
            double a = time * 0.8;
            ellipse(g, sx, sy, 4, 24, 0xFF4A86A6, 0);
            int my = sy + (int) Math.round(24 * Math.sin(a));
            g.fill(sx - 1, my - 1, sx + 2, my + 2, 0xFF9FD8FF);
        }
        int ex = sx + 50;
        if (phases >= 4) {
            g.fill(ex, sy - 7, ex + 24, sy + 8, 0xFF6A4A8A);
            for (int k = 0; k < 4; k++) g.fill(ex + 3 + k * 6, sy - 7, ex + 4 + k * 6, sy + 8, 0xFFC08A3A);
        }
        if (phases >= 5)
            for (int t = 0; t < 8; t++) g.fill(ex + 24 + t, sy - 4 - t, ex + 25 + t, sy + 5 + t, 0xFF8A93A8);
        if (v(m, 6) > 0) {
            for (int k = 0; k < 32; k++) {
                double f = (k + (time * 12) % 1) / 32.0;
                int jx = ex + 32 + (int) (f * 14);
                int r = 2 + (int) (f * 4);
                g.fill(jx, sy - r, jx + 1, sy + r + 1, dim(PLASMA, 1 - f * 0.8));
            }
            for (int t = 0; t < 30; t += 3) px(g, ex - 2 - t - (int) (time * 20) % 3, sy, 0xFFFF9A6A);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void bars(GuiGraphics g, StellarEngineMachine m, int x, int y, int w) {
        if (!m.inPlace()) {
            text(g, tr("no_star"), x, y + 8, RED, true);
            return;
        }
        double max = EnginePhysics.shkadovThrust(true) + EnginePhysics.caplanThrust(
                EnginePhysics.MDOT_MAX * 1.25, EnginePhysics.BETA_MAX);
        text(g, tr("thrust"), x, y, THEME.textDim(), true);
        right(g, sci(v(m, 0)) + " N", x + w, y, THEME.accent());
        MegaToolScreen.bar(g, THEME, x, y + 10, w, 9, v(m, 0) / max, THEME.accent(), -1, 0);

        Region here = curRegion(m);
        Region next = here.next();
        double dv = v(m, 4);
        double frac = next == here ? 1 : (dv - here.dv) / (next.dv - here.dv);
        text(g, tr("to_next", region(next)), x, y + 28, THEME.textDim(), true);
        right(g, String.format("%.1f / %.0f km/s", dv, next.dv), x + w, y + 28, 0xFF9FE8A0);
        MegaToolScreen.bar(g, THEME, x, y + 38, w, 9, frac, 0xFF9FE8A0, -1, 0);

        text(g, tr("tension"), x, y + 56, THEME.textDim(), true);
        right(g, String.format("%.0f%% · %s %.0f%%", v(m, 7) * 100, tr("cage"), m.integrity() / 10.0),
                x + w, y + 56, v(m, 7) > 0 ? RED : GREEN);
        MegaToolScreen.bar(g, THEME, x, y + 66, w, 9, v(m, 7), v(m, 7) > 0 ? RED : GREEN, -1, 0);
    }

    @OnlyIn(Dist.CLIENT)
    private static void drawGalaxy(GuiGraphics g, StellarEngineMachine m, int x, int y, int w) {
        int cx = x + 104, cy = y + 82;
        double time = MegaArt.time();
        for (int arm = 0; arm < 2; arm++)
            for (int k = 0; k < 200; k++) {
                double t = k / 200.0 * 3.2 * Math.PI;
                double r = 6 * Math.exp(0.22 * t);
                double a = t + arm * Math.PI + time * 0.02;
                int px = cx + (int) Math.round(r * Math.cos(a) * 1.15);
                int py = cy + (int) Math.round(r * Math.sin(a) * 0.72);
                int scatter = (k * 7919) % 5 - 2;
                px(g, px + scatter, py, k % 3 == 0 ? 0xFF9FB8D0 : 0xFF4A5E74);
            }
        glow(g, cx, cy, 16, 0xFFFFE2A0, 0.8);
        Region far = curRegion(m);
        double dv = v(m, 4);
        int[][] pos = new int[Region.values().length][];
        for (Region r : Region.values()) {
            double f = r.ordinal() / (double) (Region.values().length - 1);
            double t = (1 - f) * 3.0 * Math.PI;
            double rad = 6 * Math.exp(0.22 * t) * (r == Region.GALACTIC_CORE ? 0 : 1);
            pos[r.ordinal()] = new int[] { cx + (int) Math.round(rad * Math.cos(t) * 1.15),
                    cy + (int) Math.round(rad * Math.sin(t) * 0.72) };
        }
        for (int i = 0; i + 1 < pos.length; i++)
            line(g, pos[i][0], pos[i][1], pos[i + 1][0], pos[i + 1][1],
                    i < far.ordinal() ? GREEN : 0xFF3A5A6E);
        for (Region r : Region.values()) {
            int[] p = pos[r.ordinal()];
            disc(g, p[0], p[1], 2, r.reached(far) ? GREEN : THEME.textDim());
        }
        Region next = far.next();
        double f = next == far ? 0 : Math.max(0, Math.min(1, (dv - far.dv) / (next.dv - far.dv)));
        int[] a = pos[far.ordinal()], b = pos[next.ordinal()];
        int px = (int) Math.round(a[0] + (b[0] - a[0]) * f), py = (int) Math.round(a[1] + (b[1] - a[1]) * f);
        if ((int) (time * 2) % 2 == 0) g.fill(px - 2, py - 2, px + 3, py + 3, 0xFFFFFFFF);
        int lx = x + 216, ly = y + 8;
        for (Region r : Region.values()) {
            text(g, region(r), lx, ly, r.reached(far) ? GREEN : THEME.text(), true);
            right(g, String.format("%.0f km/s", r.dv), x + w - 4, ly, THEME.textDim());
            ly += 20;
        }
    }
}
