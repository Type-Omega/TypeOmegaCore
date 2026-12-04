package com.typeomega.core.mega.yggdrasil;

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
 * Yggdrasil screen (D-450 {@link ToolWindow}): gas giant with floating gardens, growth-over-depth chart with
 * percentage scale and grid, depth controls, harvest/biomass KPIs, atmospheric telemetry and integrated manual.
 */
public final class YggdrasilScreen {

    static final String P = "typeomega.yggdrasil";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_I;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;

    private YggdrasilScreen() {}

    public static ModularUI create(YggdrasilMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.PLANETARY, "OC-I-YGG",
                () -> String.format("L %.2f L☉ · %.0f %s", v(m, 3), v(m, 0), MegaScreen.tr(P, "gardens")),
                () -> MegaToolScreen.statusBadge(m, v(m, 7) > 0),
                () -> !m.isFormed() || m.isWorkingEnabled() && m.recipe().isEmpty());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window, YggdrasilMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 148, 152, Component.translatable(P + ".ui.layer"),
                () -> String.format("%.1f H", m.depth()), () -> 0xFFFFD27A);
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 140, 84,
                () -> (g, x, y) -> planet(g, m, x + 70, y + 40)));
        left.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 108, 65, 16,
                Component.translatable(P + ".ui.higher"), c -> MegaScreen.act(m, "higher", c)));
        left.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 77, 108, 65, 16,
                Component.translatable(P + ".ui.deeper"), c -> MegaScreen.act(m, "deeper", c)));
        left.addWidget(MegaToolScreen.paint(6, 130, 136, 14, () -> (g, x, y) -> centre(g,
                MegaScreen.tr(P, "best", String.format("%.1f", v(m, 4))), x + 68, y + 2, THEME.text())));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 153, 0, 221, 152, Component.translatable(P + ".ui.growth"),
                () -> String.format("%.0f%%", v(m, 2) * 100), () -> THEME.accent());
        right.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 213, 128, () -> (g, x, y) -> chart(g, m, x, y)));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.harvest_lbl"),
                () -> String.valueOf(m.crafted()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.translatable(P + ".ui.biomass_lbl"),
                () -> sci(m.biomass()) + " mB", () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> m.recipe().isEmpty() ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 6)) + " EU/s"));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window, YggdrasilMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.balance"),
                () -> String.format("%.1f H", m.depth()), () -> 0xFFFFD27A);
        pane.addWidget(MegaToolScreen.paint(ToolControls.PANE_PAD, ToolControls.PANE_TOP + 2, pw - 10, ph - 26,
                () -> (g, x, y) -> {
                    double light = YggdrasilPhysics.light(v(m, 3), m.depth());
                    double lightSat = light / (light + YggdrasilPhysics.K_I);
                    double carbon = YggdrasilPhysics.carbon(m.depth());
                    double carbonSat = carbon / (carbon + YggdrasilPhysics.K_C);
                    double net = v(m, 2);

                    drawMeter(g, x, y + 6, pw - 20, MegaScreen.tr(P, "light"), lightSat, 0xFFFDE047);
                    drawMeter(g, x, y + 40, pw - 20, MegaScreen.tr(P, "co2"), carbonSat, 0xFF38BDF8);
                    drawMeter(g, x, y + 74, pw - 20, MegaScreen.tr(P, "efficiency"), net, THEME.accent());
                }));
        page.addWidget(pane);
        return page;
    }

    @OnlyIn(Dist.CLIENT)
    private static void drawMeter(GuiGraphics g, int x, int y, int w, String label, double frac, int color) {
        text(g, label, x, y, THEME.textDim(), true);
        right(g, String.format("%.0f%%", frac * 100), x + w, y, color);
        MegaToolScreen.bar(g, THEME, x, y + 12, w, 10, frac, color, -1, 0);
    }

    private static double v(YggdrasilMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String statusText(YggdrasilMachine m) {
        if (m.recipe().isEmpty())
            return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_recipe" : m.blocked()));
        return m.recipe().substring(m.recipe().indexOf(':') + 1) + " · " +
                MegaScreen.tr(P, "crafts", String.format("%.0f", v(m, 5)), sci(v(m, 6)));
    }

    @OnlyIn(Dist.CLIENT)
    private static void planet(GuiGraphics g, YggdrasilMachine m, int cx, int cy) {
        MegaArt.planet(g, cx, cy, 26, 0xFF5AB080, 0xFF1E4A70);
        double t = MegaArt.time();
        int r = 38 - (int) Math.round(m.depth() * 1.1);
        boolean on = v(m, 7) > 0;
        for (int k = 0; k < 40; k++) {
            double a = 2 * Math.PI * k / 40 + t * 0.15;
            int px = cx + (int) Math.round(Math.cos(a) * r), py = cy + (int) Math.round(Math.sin(a) * r * 0.32);
            if (Math.sin(a) < 0 && Math.abs(px - cx) < 25) continue;
            g.fill(px, py, px + 2, py + 2, on && (k + (int) (t * 4)) % 6 == 0 ? 0xFFFFFFFF : THEME.accent());
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void chart(GuiGraphics g, YggdrasilMachine m, int x, int y) {
        int x0 = x + 30, y0 = y + 92, w = 174, h = 80;
        g.fill(x0, y0 - h, x0 + w, y0, THEME.slot());
        for (int s = 1; s <= 2; s++) {
            int gy = y0 - h * s / 2;
            for (int xx = x0; xx < x0 + w; xx += 4) g.fill(xx, gy, xx + 2, gy + 1, THEME.line());
        }
        g.fill(x0, y0, x0 + w, y0 + 1, THEME.border());
        g.fill(x0, y0 - h, x0 + 1, y0, THEME.border());
        right(g, "100%", x0 - 3, y0 - h, THEME.textDim());
        right(g, "50%", x0 - 3, y0 - h / 2 - 4, THEME.textDim());
        right(g, "0%", x0 - 3, y0 - 7, THEME.textDim());

        double light = v(m, 3), peak = 1e-6;
        for (int i = 0; i <= w; i++)
            peak = Math.max(peak, YggdrasilPhysics.growth(light, YggdrasilPhysics.DEPTH_MAX * i / w));
        if (light > 0) {
            int prev = -1;
            for (int i = 0; i <= w; i++) {
                double gr = YggdrasilPhysics.growth(light, YggdrasilPhysics.DEPTH_MAX * i / w);
                int py = y0 - 1 - (int) Math.round((h - 4) * gr / peak);
                if (prev >= 0) line(g, x0 + i - 1, prev, x0 + i, py, THEME.accent());
                prev = py;
            }
        }
        int best = x0 + (int) Math.round(w * v(m, 4) / YggdrasilPhysics.DEPTH_MAX);
        for (int yy = y0 - h; yy < y0; yy += 4) g.fill(best, yy, best + 1, yy + 2, 0xFFFFFFFF);
        int at = x0 + (int) Math.round(w * m.depth() / YggdrasilPhysics.DEPTH_MAX);
        g.fill(at - 1, y0 - h, at + 1, y0, 0xFFFFD27A);

        text(g, "0", x0, y0 + 4, THEME.textDim(), true);
        centre(g, MegaScreen.tr(P, "best", String.format("%.1f", v(m, 4))), x0 + w / 2, y0 + 4, 0xFFFFFFFF);
        right(g, MegaScreen.tr(P, "deep"), x0 + w, y0 + 4, THEME.textDim());
        text(g, MegaScreen.tr(P, "speed", String.format("%.2f", v(m, 1)), String.format("%.0f%%", v(m, 2) * 100)),
                x + 4, y + 114, THEME.text(), true);
    }
}
