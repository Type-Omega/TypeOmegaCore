package com.typeomega.core.mega.suprashell;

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

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Suprashell screen on MegaToolScreen (D-450): Flamm's paraboloid gravity well, radius controls, hosted modules,
 * room capacity, and integrated manual.
 */
public final class SuprashellScreen {

    static final String P = "typeomega.suprashell";
    private static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_III;
    private static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;

    private SuprashellScreen() {}

    public static ModularUI create(SuprashellMachine m, Player player) {
        var w = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-III-SPS",
                () -> MegaScreen.tr(P, "radius", String.format("%.1f", m.radius())) + " · " +
                        MegaScreen.tr(P, "tau", String.format("%.3f", ShellPhysics.tau(m.radius()))),
                () -> MegaToolScreen.statusBadge(m, m.isFormed() && m.isWorkingEnabled() && !m.recipe().isEmpty()),
                () -> !m.isFormed() || v(m, 0) > Math.max(1, v(m, 1)));

        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(w, m));
        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(w, m));
        w.structure();
        w.manual(P, MANUAL_LINES, PAGE_LINES);
        return w.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal w, SuprashellMachine m) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var op = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 184, 152,
                Component.translatable("typeomega.mega.ui.tab.operation"),
                () -> MegaScreen.tr(P, "radius", String.format("%.1f", m.radius())), () -> THEME.accent());
        left.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 94,
                () -> (g, x, y) -> well(g, m, x + 22, y)));
        left.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 8, 120, 80, 20,
                Component.translatable(P + ".ui.closer"), c -> MegaScreen.act(m, "closer", c)));
        left.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 96, 120, 80, 20,
                Component.translatable(P + ".ui.farther"), c -> MegaScreen.act(m, "farther", c)));
        op.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 190, 0, 184, 152,
                Component.translatable(P + ".hosted"),
                () -> MegaScreen.tr(P, "room", (int) v(m, 0), (int) Math.max(1, v(m, 1))),
                () -> v(m, 0) > Math.max(1, v(m, 1)) ? RED : THEME.text());
        right.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 122, () -> (g, x, y) -> {
            modules(g, m, x, y);
            room(g, m, x, y + 100);
        }));
        op.addWidget(right);

        op.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20,
                Component.literal("τ"),
                () -> String.format("%.3f", ShellPhysics.tau(m.radius())), () -> THEME.text()));
        op.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20,
                Component.literal("Lowering"),
                () -> String.format("%.0f%%", ShellPhysics.loweringShare(m.radius()) * 100), () -> THEME.accent()));
        op.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));
        op.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw,
                () -> ticker(m), () -> m.recipe().isEmpty() ? RED : 0xFFD8C8FF,
                () -> MegaScreen.tr(P, "room", (int) v(m, 0), (int) Math.max(1, v(m, 1)))));
        return op;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal w, SuprashellMachine m) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var tel = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 184, 174,
                Component.translatable("typeomega.mega.ui.tab.telemetry"),
                () -> MegaScreen.tr(P, "radius", String.format("%.1f", m.radius())), () -> THEME.accent());
        left.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 144, () -> (g, x, y) -> {
            double r = m.radius();
            text(g, MegaScreen.tr(P, "radius", String.format("%.1f", r)), x + 2, y + 6, THEME.accent(), false);
            text(g, MegaScreen.tr(P, "tau", String.format("%.3f", ShellPhysics.tau(r))), x + 2, y + 22, THEME.text(),
                    false);
            text(g, MegaScreen.tr(P, "lowering", String.format("%.0f%%", ShellPhysics.loweringShare(r) * 100)),
                    x + 2, y + 38, THEME.textDim(), false);
            room(g, m, x + 2, y + 60);
        }));
        tel.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 190, 0, 184, 174,
                Component.translatable(P + ".hosted"),
                () -> MegaScreen.tr(P, "room", (int) v(m, 0), (int) Math.max(1, v(m, 1))),
                () -> v(m, 0) > Math.max(1, v(m, 1)) ? RED : THEME.text());
        right.addWidget(
                MegaToolScreen.paint(8, ToolControls.PANE_TOP, 168, 144, () -> (g, x, y) -> modules(g, m, x, y)));
        tel.addWidget(right);

        tel.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw,
                () -> ticker(m), () -> m.recipe().isEmpty() ? RED : 0xFFD8C8FF,
                () -> MegaScreen.tr(P, "tau", String.format("%.3f", ShellPhysics.tau(m.radius())))));
        return tel;
    }

    private static double v(SuprashellMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(SuprashellMachine m) {
        if (m.recipe().isEmpty())
            return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_recipe" : m.blocked()));
        return m.recipe().substring(m.recipe().indexOf(':') + 1) + "  ·  " +
                MegaScreen.tr(P, "crafts", String.format("%.0f", v(m, 5)), sci(v(m, 6)));
    }

    @OnlyIn(Dist.CLIENT)
    private static void well(GuiGraphics g, SuprashellMachine m, int x, int y) {
        int x0 = x + 10, y0 = y + 12, w = 108, h = 66;
        double rMax = ShellPhysics.R_MAX;
        int prev = -1;
        for (int i = 0; i <= w; i++) {
            double r = 1 + (rMax - 1) * i / w;
            double z = 2 * Math.sqrt(r - 1) / (2 * Math.sqrt(rMax - 1));
            int py = y0 + h - (int) Math.round(h * z);
            if (prev >= 0) line(g, x0 + i - 1, prev, x0 + i, py, THEME.line());
            prev = py;
        }
        MegaArt.blackHole(g, x0, y0 + h, 5, 8000);
        double r = m.radius();
        int sx = x0 + (int) Math.round(w * (r - 1) / (rMax - 1));
        int sy = y0 + h - (int) Math.round(h * Math.sqrt(r - 1) / Math.sqrt(rMax - 1));
        g.fill(sx - 1, sy - 6, sx + 2, sy + 2, THEME.accent());
        glow(g, sx, sy - 2, 5, THEME.text(), 0.6);
        text(g, MegaScreen.tr(P, "radius", String.format("%.1f", r)), x + 3, y + 2, THEME.accent(), false);
        right(g, MegaScreen.tr(P, "tau", String.format("%.3f", ShellPhysics.tau(r))), x + 121, y + 2, THEME.textDim());
        right(g, MegaScreen.tr(P, "lowering", String.format("%.0f%%", ShellPhysics.loweringShare(r) * 100)),
                x + 121, y + 82, THEME.textDim());
    }

    @OnlyIn(Dist.CLIENT)
    private static void modules(GuiGraphics g, SuprashellMachine m, int x, int y) {
        text(g, MegaScreen.tr(P, "hosted"), x + 3, y + 2, THEME.accent(), false);
        String[] lines = m.modules().isEmpty() ? new String[0] : m.modules().split("\n");
        if (lines.length == 0) {
            text(g, MegaScreen.tr(P, "none"), x + 3, y + 16, THEME.textDim(), false);
            text(g, MegaScreen.tr(P, "none2"), x + 3, y + 26, THEME.textDim(), false);
        }
        for (int i = 0; i < Math.min(7, lines.length); i++) {
            String[] kv = lines[i].split("=");
            String name = Component.translatable(kv[0]).getString();
            if (name.length() > 22) name = name.substring(0, 21) + "…";
            text(g, name, x + 3, y + 14 + i * 10, THEME.text(), false);
            right(g, "x" + (kv.length > 1 ? kv[1] : "?"), x + 162, y + 14 + i * 10, THEME.textDim());
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void room(GuiGraphics g, SuprashellMachine m, int x, int y) {
        double used = v(m, 0), cap = Math.max(1, v(m, 1));
        MegaToolScreen.bar(g, THEME, x + 2, y + 2, 160, 10, Math.min(1, used / cap),
                used > cap ? 0xFFFF6060 : THEME.accent(), -1, 0);
        centre(g, MegaScreen.tr(P, "room", (int) used, (int) cap), x + 82, y + 14, THEME.text());
    }
}
