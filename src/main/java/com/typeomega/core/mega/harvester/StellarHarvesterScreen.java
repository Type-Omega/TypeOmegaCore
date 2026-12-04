package com.typeomega.core.mega.harvester;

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
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTheme;

import java.util.Locale;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.RED;
import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.centre;
import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.sci;
import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.text;

/**
 * Stellar Harvester screen on MegaToolScreen (D-450): star fuel ring, boost bar, heating controls, and remnant
 * telemetry.
 */
public final class StellarHarvesterScreen {

    static final String P = "typeomega.stellar_harvester";
    private static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    private static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;

    private StellarHarvesterScreen() {}

    public static ModularUI create(StellarHarvesterMachine m, Player player) {
        var w = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-SHV",
                () -> m.isFormed() ?
                        (kind(m).mainSequence() ? MegaScreen.tr(P, "fuel", String.format("%.2f%%", fuel(m) * 100)) :
                                MegaScreen.tr(P, "spent." + m.event())) :
                        Component.translatable("gtceu.multiblock.invalid_structure").getString(),
                () -> MegaToolScreen.statusBadge(m, m.isFormed() && m.isWorkingEnabled() && kind(m).mainSequence()),
                () -> !m.isFormed() || !kind(m).mainSequence());

        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(w, m));
        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(w, m));
        w.structure();
        w.manual(P, MANUAL_LINES, PAGE_LINES);
        return w.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal w,
                                            StellarHarvesterMachine m) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var op = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 184, 152,
                Component.translatable("typeomega.mega.ui.tab.operation"),
                () -> String.format("%.2f M☉", v(m, 1)), () -> THEME.text());
        left.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 122, () -> (g, x, y) -> {
            boost(g, m, x, y + 26);
            core(g, m, x + 94, y + 58);
        }));
        op.addWidget(left);

        var heatPane = MegaToolScreen.pane(THEME, 190, 0, 184, 152,
                Component.translatable(P + ".left"),
                () -> time(v(m, 7)), () -> THEME.accent());
        heatPane.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 86,
                () -> (g, x, y) -> controlInfo(g, m, x, y)));
        heatPane.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 10, 118, 78, 20,
                Component.literal("-"), c -> MegaScreen.act(m, "cooler", c)));
        heatPane.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 96, 118, 78, 20,
                Component.literal("+"), c -> MegaScreen.act(m, "hotter", c)));
        op.addWidget(heatPane);

        op.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20,
                Component.translatable(P + ".left"),
                () -> time(v(m, 7)), () -> THEME.text()));
        op.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20,
                Component.translatable(P + ".ui.heat.tip"),
                () -> String.format(Locale.ROOT, "%.2f / 1.50", m.heat()), () -> THEME.accent()));
        op.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));
        op.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw,
                () -> ticker(m), () -> kind(m).mainSequence() ? 0xFFFFD8A0 : RED,
                () -> String.format("%.2f M☉", v(m, 1))));
        return op;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal w,
                                            StellarHarvesterMachine m) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var tel = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 184, 174,
                Component.translatable("typeomega.mega.ui.tab.telemetry"),
                () -> String.format("%.2f M☉", v(m, 1)), () -> THEME.text());
        left.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 144,
                () -> (g, x, y) -> telemetryLeft(g, m, x, y)));
        tel.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 190, 0, 184, 174,
                Component.translatable(P + ".left"),
                () -> time(v(m, 7)), () -> THEME.accent());
        right.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 144,
                () -> (g, x, y) -> telemetryRight(g, m, x, y)));
        tel.addWidget(right);

        tel.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw,
                () -> ticker(m), () -> kind(m).mainSequence() ? 0xFFFFD8A0 : RED,
                () -> String.format("%.2f M☉", v(m, 1))));
        return tel;
    }

    private static double v(StellarHarvesterMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static Kind kind(StellarHarvesterMachine m) {
        return Kind.values()[Math.max(0, Math.min(Kind.values().length - 1, (int) v(m, 0)))];
    }

    private static double fuel(StellarHarvesterMachine m) {
        return Math.max(0, Math.min(1, v(m, 2)));
    }

    private static String ticker(StellarHarvesterMachine m) {
        if (!kind(m).mainSequence()) return MegaScreen.tr(P, "spent." + m.event());
        return MegaScreen.tr(P, "output", sci(v(m, 5)), String.format("%.2f", v(m, 3)), (int) v(m, 6));
    }

    @OnlyIn(Dist.CLIENT)
    private static void core(GuiGraphics g, StellarHarvesterMachine m, int cx, int cy) {
        double fuel = fuel(m);
        int steps = 180;
        for (int k = 0; k < steps; k++) {
            double a = -Math.PI / 2 + 2 * Math.PI * k / steps;
            boolean left = (double) k / steps < fuel;
            int x = cx + (int) Math.round(Math.cos(a) * 46), y = cy + (int) Math.round(Math.sin(a) * 46);
            g.fill(x - 1, y - 1, x + 2, y + 2, left ? THEME.accent() : 0xFF3A2414);
        }
        double t = v(m, 9) > 0 ? v(m, 9) : 5800;
        int r = (int) Math.round(16 + 10 * Math.min(1, Math.log10(Math.max(1, v(m, 4))) / 6));
        if (kind(m).mainSequence()) MegaArt.star(g, cx, cy, r, t);
        else MegaArt.blackHole(g, cx, cy, 10, 8000);
        centre(g, MegaScreen.tr(P, "fuel", String.format("%.2f%%", fuel * 100)), cx, cy + 50, THEME.textDim());
    }

    @OnlyIn(Dist.CLIENT)
    private static void boost(GuiGraphics g, StellarHarvesterMachine m, int x, int y) {
        double decades = Math.log10(Math.max(1, v(m, 4)));
        int h = 64, fill = (int) Math.round(h * Math.min(1, decades / 6));
        g.fill(x + 4, y + 3, x + 12, y + 3 + h, 0xFF2A1A10);
        g.fill(x + 4, y + 3 + h - fill, x + 12, y + 3 + h, decades > 4 ? 0xFFFF6040 : THEME.accent());
        for (int k = 0; k <= 6; k++)
            g.fill(x + 1, y + 3 + h - h * k / 6, x + 4, y + 4 + h - h * k / 6, THEME.textDim());
    }

    @OnlyIn(Dist.CLIENT)
    private static void controlInfo(GuiGraphics g, StellarHarvesterMachine m, int x, int y) {
        text(g, MegaScreen.tr(P, "becomes", MegaScreen.tr(P, "remnant." +
                HarvesterPhysics.remnant(v(m, 1)).name().toLowerCase(Locale.ROOT))), x + 2, y + 6, THEME.accent(),
                false);
        text(g, MegaScreen.tr(P, "fuel", String.format("%.2f%%", fuel(m) * 100)), x + 2, y + 22, THEME.text(), false);
        text(g, MegaScreen.tr(P, "heat.tip"), x + 2, y + 44, THEME.textDim(), false);
        MegaToolScreen.bar(g, THEME, x + 2, y + 58, 162, 10, m.heat() / 1.5, THEME.accent(), -1, 0);
    }

    @OnlyIn(Dist.CLIENT)
    private static void telemetryLeft(GuiGraphics g, StellarHarvesterMachine m, int x, int y) {
        text(g, MegaScreen.tr(P, "fuel", String.format("%.2f%%", fuel(m) * 100)), x + 2, y + 6, THEME.text(), false);
        MegaToolScreen.bar(g, THEME, x + 2, y + 18, 162, 10, fuel(m), THEME.accent(), -1, 0);
        double decades = Math.log10(Math.max(1, v(m, 4)));
        text(g, "Boost: " + sci(v(m, 4)) + "x", x + 2, y + 42, THEME.accent(), false);
        MegaToolScreen.bar(g, THEME, x + 2, y + 54, 162, 10, Math.min(1, decades / 6.0),
                decades > 4 ? 0xFFFF6040 : THEME.accent(), -1, 0);
        text(g, MegaScreen.tr(P, "becomes", MegaScreen.tr(P, "remnant." +
                HarvesterPhysics.remnant(v(m, 1)).name().toLowerCase(Locale.ROOT))), x + 2, y + 80, THEME.textDim(),
                false);
    }

    @OnlyIn(Dist.CLIENT)
    private static void telemetryRight(GuiGraphics g, StellarHarvesterMachine m, int x, int y) {
        text(g, MegaScreen.tr(P, "left"), x + 2, y + 6, THEME.textDim(), false);
        text(g, time(v(m, 7)), x + 2, y + 18, THEME.text(), false);
        text(g, String.format("%.2f M☉", v(m, 1)), x + 2, y + 36, THEME.accent(), false);
        text(g, ticker(m), x + 2, y + 56, THEME.textDim(), false);
    }

    private static String time(double s) {
        if (!Double.isFinite(s)) return "∞";
        if (s < 60) return String.format("%.0f s", s);
        if (s < 3600) return String.format("%.0f min", s / 60);
        if (s < 86400) return String.format("%.1f h", s / 3600);
        return String.format("%.0f d", s / 86400);
    }
}
