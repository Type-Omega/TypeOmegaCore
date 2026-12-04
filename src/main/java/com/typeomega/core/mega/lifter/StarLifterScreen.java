package com.typeomega.core.mega.lifter;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.typeomega.core.mega.common.MegaScreen;
import com.typeomega.core.mega.common.client.MegaArt;
import com.typeomega.core.mega.common.client.MegaFx;
import com.typeomega.core.mega.common.ui.MegaToolScreen;
import com.typeomega.core.mega.lifter.LifterPhysics.Element;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTheme;
import com.typeomega.lib.ui.tool.ToolWindow;

import java.util.Locale;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Star Lifter screen (D-450 {@link ToolWindow}): star & chalice outflow view, explicit rate +/- and mode controls,
 * mass/instability/girdle bars, lifted element spectrometer, star sheet tab and integrated manual.
 */
public final class StarLifterScreen {

    static final String P = "typeomega.star_lifter";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 20, PAGE_LINES = 5;
    private static final String[] SYMBOLS = { "H", "He", "O", "C", "Fe", "Ne", "N", "Si", "Mg", "Ni" };
    private static final int[] BAR = { 0xFFFF7A5A, 0xFFFFD27A, 0xFF7FD8FF, 0xFF9A9AA8, 0xFFC08060, 0xFFFF6AD0,
            0xFF7FA8FF, 0xFFB8B8C8, 0xFFE0E0F0, 0xFF9FE8A0 };

    private StarLifterScreen() {}

    public static ModularUI create(StarLifterMachine m, Player player) {
        var t = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-SLF", () -> v(m, 8) > 0);
        t.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(t, m));
        t.tab(com.typeomega.lib.ui.terminal.TerminalIcon.STAR, Component.translatable("gtna.ui.o.sl_star"),
                telemetryTab(t, m));
        t.structure(null,
                () -> java.util.List.of(new com.typeomega.lib.ui.terminal.FullscreenOverlay.Card(
                        Component.translatable("gtna.ui.o.sl_star").getString(), java.util.List.of(
                                MegaScreen.tr(P, "mode." + m.mode().name().toLowerCase(Locale.ROOT)),
                                String.format(Locale.ROOT, "§e%.3f M☉", v(m, 3)),
                                Component.translatable("gtna.ui.o.sl_rate").getString() + ": §b" + m.ratePct() +
                                        "%"))));
        t.manual(P, MANUAL_LINES, PAGE_LINES);
        return t.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            StarLifterMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 168, 152,
                Component.literal(MegaScreen.tr(P, "mode." + m.mode().name().toLowerCase(Locale.ROOT))),
                () -> String.format("%.2e kg/s", v(m, 0)), () -> THEME.accent());
        left.addWidget(
                com.typeomega.core.mega.common.ui.MegaTerminal.liveView(m, 4, ToolControls.PANE_TOP, 160, 126));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 173, 0, 201, 152, Component.translatable("gtna.ui.o.sl_rate"),
                () -> m.ratePct() + "%", () -> THEME.accentBright());
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 36, 18,
                Component.literal("-"), c -> MegaScreen.act(m, "rate_down", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 46, ToolControls.PANE_TOP + 2, 109, 18,
                Component.literal("Rate"), () -> m.ratePct() + "%", () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 159, ToolControls.PANE_TOP + 2, 36, 18,
                Component.literal("+"), c -> MegaScreen.act(m, "rate_up", c)));

        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 46, 189, 18,
                Component.translatable(P + ".ui.mode." + m.mode().name().toLowerCase(Locale.ROOT)),
                c -> MegaScreen.act(m, "mode", c)));
        right.addWidget(MegaToolScreen.paint(6, 70, 189, 76, () -> (g, x, y) -> barsAndSpectrum(g, m, x, y, 189)));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.literal("Mass"),
                () -> String.format("%.3f M☉", v(m, 3)), () -> 0xFFFFD27A));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("EU / t"),
                () -> MegaScreen.tr(P, "power", sci(v(m, 2))), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> !m.inPlace() || m.integrity() <= 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> MegaScreen.tr(P, "plasma", String.format("%.0f", v(m, 9)), String.format("%.0f", v(m, 10)))));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            StarLifterMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.s.title"),
                () -> m.phases() + "/4", () -> THEME.accent());
        pane.addWidget(com.typeomega.core.mega.common.ui.MegaTerminal.liveView(m, 6, 22, 80, ph - 28));
        pane.addWidget(MegaToolScreen.paint(8, 24, pw - 16, ph - 32, () -> (g, x, y) -> {
            double kelvin = v(m, 5) > 0 ? v(m, 5) : 5800;
            int lx = x + 84, ly = y + 6;
            String[][] rows = { { MegaScreen.tr(P, "s.mass"), String.format("%.4f M☉", v(m, 3)) },
                    { MegaScreen.tr(P, "s.light"), String.format("%.3f L☉", v(m, 4)) },
                    { MegaScreen.tr(P, "s.temp"), String.format("%.0f K", kelvin) },
                    { MegaScreen.tr(P, "s.fuel"), String.format("%.1f%%", v(m, 7) * 100) },
                    { MegaScreen.tr(P, "s.life"), sci(v(m, 6)) + " " + MegaScreen.tr(P, "years") },
                    { MegaScreen.tr(P, "s.brain"), String.format("×%.3f", Math.pow(Math.max(0, v(m, 4)), 0.75)) } };
            for (var row : rows) {
                text(g, row[0], lx, ly, THEME.textDim(), true);
                right(g, row[1], x + pw - 20, ly, THEME.text());
                ly += 18;
            }
            g.fill(lx, ly + 4, x + pw - 20, ly + 8, MegaArt.rgb(MegaFx.blackbody(kelvin), 1));
        }));
        page.addWidget(pane);
        return page;
    }

    private static double v(StarLifterMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String statusText(StarLifterMachine m) {
        if (!m.inPlace()) return MegaScreen.tr(P, "no_star");
        if (m.integrity() <= 0) return MegaScreen.tr(P, "girdle_broken");
        if (m.phases() < 4) return MegaScreen.tr(P, "no_spires");
        return MegaScreen.tr(P, "plasma", String.format("%.0f", v(m, 9)), String.format("%.0f", v(m, 10)));
    }

    @OnlyIn(Dist.CLIENT)
    private static void barsAndSpectrum(GuiGraphics g, StarLifterMachine m, int x, int y, int w) {
        text(g, MegaScreen.tr(P, "g.instability"), x, y, THEME.textDim(), true);
        right(g, String.format("%.0f%%", m.instability() / 10.0), x + w, y,
                m.instability() > 600 ? RED : YELLOW);
        MegaToolScreen.bar(g, THEME, x, y + 10, w, 7, m.instability() / 1000.0,
                m.instability() > 600 ? RED : YELLOW, -1, 0);

        text(g, MegaScreen.tr(P, "g.girdle"), x, y + 22, THEME.textDim(), true);
        right(g, String.format("%.0f%%", m.integrity() / 10.0), x + w, y + 22,
                m.integrity() > 300 ? GREEN : RED);
        MegaToolScreen.bar(g, THEME, x, y + 32, w, 7, m.integrity() / 1000.0,
                m.integrity() > 300 ? GREEN : RED, -1, 0);

        double[] out = new double[Element.values().length];
        double max = 1e-9;
        for (int i = 0; i < out.length; i++) {
            out[i] = v(m, 9 + i);
            if (out[i] > max) max = out[i];
        }
        int bw = Math.max(4, w / out.length - 2);
        for (int i = 0; i < out.length; i++) {
            int bx = x + i * (bw + 2);
            int bh = (int) Math.round(18 * (out[i] / max));
            g.fill(bx, y + 64 - bh, bx + bw, y + 64, BAR[i]);
            centre(g, SYMBOLS[i], bx + bw / 2, y + 66, THEME.textDim());
        }
    }
}
