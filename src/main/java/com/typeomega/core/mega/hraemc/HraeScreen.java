package com.typeomega.core.mega.hraemc;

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
 * HRAE-MC screen (D-450 {@link ToolWindow}): Kerr black hole with ISCO and ergosphere, accretion/Penrose/jets power
 * streams against the Eddington limit, explicit Penrose share controls, telemetry tab and integrated manual.
 */
public final class HraeScreen {

    static final String P = "typeomega.hraemc";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_III;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 15, PAGE_LINES = 5;

    private HraeScreen() {}

    public static ModularUI create(HraeMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-III-HRA",
                () -> m.inPlace() ? String.format("a = %.3f · η %.1f%%", v(m, 1), v(m, 2) * 100) :
                        MegaScreen.tr(P, "no_hole"),
                () -> totalEut(m) > 0 ? sci(totalEut(m)) + " EU/t" : MegaToolScreen.statusBadge(m, false),
                () -> !m.isFormed() || !m.inPlace());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window, HraeMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 146, 152, Component.translatable(P + ".ui.horizon"),
                () -> String.format("a=%.3f", v(m, 1)), () -> 0xFFC78CFF);
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 138, 126,
                () -> (g, x, y) -> kerr(g, m, x + 69, y + 54)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 151, 0, 223, 152, Component.translatable(P + ".ui.streams"),
                () -> String.format("Edd. %.0f%%", 100 * totalEut(m) / Math.max(1, v(m, 7))),
                () -> THEME.accent());
        right.addWidget(
                MegaToolScreen.paint(6, ToolControls.PANE_TOP + 2, 211, 90, () -> (g, x, y) -> streams(g, m, x, y)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 122, 46, 18, Component.literal("-10%"),
                c -> MegaScreen.act(m, "less", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 56, 122, 111, 18,
                Component.translatable(P + ".ui.penrose_share"), () -> m.penrosePct() + "%", () -> 0xFFC78CFF));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 171, 122, 46, 18, Component.literal("+10%"),
                c -> MegaScreen.act(m, "more", c)));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.spin"),
                () -> String.format("%.3f", v(m, 1)), () -> 0xFFC78CFF));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.translatable(P + ".ui.research"),
                () -> String.valueOf(m.research()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> !m.inPlace() ? 0xFFFCA5A5 : v(m, 8) > 0 ? 0xFF4ADE80 : THEME.textDim(),
                () -> MegaScreen.tr(P, "eddington") + ": " + sci(v(m, 7))));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window, HraeMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.kerr_details"),
                () -> String.format("η %.1f%%", v(m, 2) * 100), () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.translatable(P + ".ui.mass"),
                () -> String.format("%.2f M☉", v(m, 0)), () -> THEME.text()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.translatable(P + ".ui.eddington"),
                () -> sci(v(m, 7)) + " EU/t", () -> 0xFFFCA5A5));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.translatable(P + ".ui.total_out"),
                () -> sci(totalEut(m)) + " EU/t", () -> 0xFF4ADE80));
        page.addWidget(pane);
        return page;
    }

    private static double v(HraeMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static double totalEut(HraeMachine m) {
        return v(m, 4) + v(m, 5) + v(m, 6);
    }

    private static String statusText(HraeMachine m) {
        if (!m.inPlace()) return MegaScreen.tr(P, "no_hole");
        if (v(m, 8) > 0) return MegaScreen.tr(P, "feeding", String.format("%.1f", v(m, 8)));
        return MegaScreen.tr(P, "idle_feed");
    }

    @OnlyIn(Dist.CLIENT)
    private static void kerr(GuiGraphics g, HraeMachine m, int cx, int cy) {
        if (!m.inPlace()) {
            centre(g, MegaScreen.tr(P, "no_hole"), cx, cy - 4, RED);
            return;
        }
        double t = MegaArt.time(), a = v(m, 1);
        double scale = 4;
        double rPlus = 1 + Math.sqrt(1 - a * a), isco = Math.max(1, v(m, 3));
        int hole = (int) Math.round(rPlus * scale);
        int inner = (int) Math.round(isco * scale);
        boolean fed = v(m, 4) > 0;
        for (int k = 0; k < 1200; k++) {
            double rr = inner + (k % 36) * 1.0;
            double ang = k * 0.61803 * 2 * Math.PI + t * (1.5 + 2 * a) * Math.pow(inner / rr, 1.5);
            double heat = Math.pow(inner / rr, 0.75);
            int c = MegaArt.rgb(new float[] { 1f, (float) (0.35 + 0.55 * heat), (float) (0.1 + 0.5 * heat) },
                    (fed ? 0.4 + 0.8 * heat : 0.15 + 0.3 * heat));
            px(g, cx + (int) Math.round(Math.cos(ang) * rr), cy + (int) Math.round(Math.sin(ang) * rr), c);
        }
        ellipse(g, cx, cy, 2 * scale, 2 * scale, 0xFF8A6AE0, 2);
        ellipse(g, cx, cy, inner, inner, 0xFFFFE0A0, 3);
        disc(g, cx, cy, hole, 0xFF000000);
        ellipse(g, cx, cy, hole + 1, hole + 1, 0xFFFFD0A0, 0);
        centre(g, MegaScreen.tr(P, "isco", String.format("%.2f", isco)), cx, cy + 56, THEME.textDim());
    }

    @OnlyIn(Dist.CLIENT)
    private static void streams(GuiGraphics g, HraeMachine m, int x, int y) {
        double edd = Math.max(1, v(m, 7));
        String[] names = { MegaScreen.tr(P, "accretion"), MegaScreen.tr(P, "penrose"), MegaScreen.tr(P, "jets") };
        int[] colours = { 0xFFFFB070, 0xFFC78CFF, 0xFF8AD0FF };
        for (int i = 0; i < 3; i++) {
            int ly = y + i * 30;
            text(g, names[i], x, ly, colours[i], true);
            right(g, sci(v(m, 4 + i)) + " EU/t", x + 211, ly, THEME.text());
            double f = Math.min(1, v(m, 4 + i) / edd);
            MegaToolScreen.bar(g, THEME, x, ly + 11, 211, 9, f, colours[i], -1, 0);
        }
    }
}
