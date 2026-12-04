package com.typeomega.core.mega.creator;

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
import com.typeomega.core.mega.creator.CreatorPhysics.Stage;
import com.typeomega.core.mega.system.StarPhysics;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.StarSystems;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTheme;

import java.util.Locale;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Interstellar System Creator screen on MegaToolScreen (D-450): forge core, Hertzsprung-Russell selector,
 * metallicity and cost readout, seven-system orrery with travel, and integrated manual.
 */
public final class SystemCreatorScreen {

    static final String P = "typeomega.system_creator";
    private static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_III;
    private static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 20, PAGE_LINES = 5;

    private SystemCreatorScreen() {}

    public static ModularUI create(SystemCreatorMachine m, Player player) {
        var w = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-III-SYS",
                () -> kindName(m.kind()) + " · " +
                        MegaScreen.tr(P, "metal", CreatorPhysics.METALLICITY[m.zIndex()]),
                () -> MegaToolScreen.statusBadge(m, m.stage() != Stage.IDLE),
                () -> !m.isFormed());

        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(w, m));
        w.tab(com.typeomega.lib.ui.terminal.TerminalIcon.CHART, Component.translatable(P + ".ui.travel"),
                orreryTab(w, m, player));
        w.structure();
        w.manual(P, MANUAL_LINES, PAGE_LINES);
        return w.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal w, SystemCreatorMachine m) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var op = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 148, 152,
                Component.translatable("typeomega.mega.ui.tab.operation"),
                () -> kindName(m.kind()), () -> THEME.accent());
        left.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 132, 124,
                () -> (g, x, y) -> core(g, m, x + 66, y + 62)));
        op.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 154, 0, 220, 152,
                Component.translatable(P + ".era"),
                () -> MegaScreen.tr(P, "made", (int) m.systems()[21]), () -> THEME.text());
        right.addWidget(MegaToolScreen.paint(8, ToolControls.PANE_TOP, 204, 68, () -> (g, x, y) -> {
            hrChart(g, m, x, y);
            cost(g, m, x + 70, y + 4);
            era(g, m, x + 142, y + 4);
        }));
        right.addWidget(hit(8, ToolControls.PANE_TOP, 62, 58, c -> MegaScreen.act(m, "kind", c))
                .setHoverTooltips(P + ".ui.kind.tip"));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 10, 92, 96, 20,
                Component.translatable(P + ".ui.metal.tip"), c -> MegaScreen.act(m, "metal", c)));
        right.addWidget(MegaToolScreen.paint(114, 96, 96, 14, () -> (g, x, y) -> text(g,
                MegaScreen.tr(P, "metal", CreatorPhysics.METALLICITY[m.zIndex()]), x, y, THEME.text(), false)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 10, 118, 96, 20,
                Component.translatable(P + ".ui.forge"), c -> MegaScreen.act(m, "forge", c)));
        right.addWidget(ToolControls.button(THEME, ToolStyle.DANGER, 114, 118, 96, 20,
                Component.translatable(P + ".ui.cancel"), c -> MegaScreen.act(m, "cancel", c)));
        op.addWidget(right);

        op.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20,
                Component.translatable(P + ".era"), () -> {
                    int lvl = CreatorPhysics.era((int) m.systems()[21]);
                    return lvl == 0 ? "-" : "I".repeat(lvl);
                }, () -> THEME.accent()));
        op.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20,
                Component.literal("Z"),
                () -> String.valueOf(CreatorPhysics.METALLICITY[m.zIndex()]), () -> THEME.text()));
        op.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));
        op.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> stageLabel(m),
                () -> m.isFormed() ? THEME.text() : RED,
                () -> m.message().isEmpty() ? "" : MegaScreen.tr(P, "msg." + m.message())));
        return op;
    }

    private static WidgetGroup orreryTab(com.typeomega.core.mega.common.ui.MegaTerminal w, SystemCreatorMachine m,
                                         Player player) {
        int pw = w.pageWidth(), ph = w.pageHeight();
        var tab = new WidgetGroup(0, 0, pw, ph);

        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, 146,
                Component.translatable(P + ".ui.travel"),
                () -> MegaScreen.tr(P, "made", (int) m.systems()[21]), () -> THEME.accent());
        pane.addWidget(MegaToolScreen.paint(45, ToolControls.PANE_TOP + 16, 284, 72,
                () -> (g, x, y) -> orrery(g, m, x, y)));
        for (int i = -1; i < StarSystems.SLOTS; i++) {
            final int slot = i;
            pane.addWidget(hit(50 + (i + 1) * 40, ToolControls.PANE_TOP + 17, 30, 30,
                    c -> MegaScreen.act(m, "select_" + slot, c)));
        }
        tab.addWidget(pane);

        tab.addWidget(MegaToolScreen.powerButton(THEME, 264, 152, 110, 22, m));
        tab.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> stageLabel(m),
                () -> m.isFormed() ? THEME.text() : RED,
                () -> m.message().isEmpty() ? "" : MegaScreen.tr(P, "msg." + m.message())));
        return tab;
    }

    private static String stageLabel(SystemCreatorMachine m) {
        Stage s = m.stage();
        if (s == Stage.IDLE) return MegaScreen.tr(P, "idle");
        return MegaScreen.tr(P, "stage." + s.name().toLowerCase(Locale.ROOT)) +
                String.format(" %.0f%%", m.progress() * 100);
    }

    static String kindName(Kind k) {
        return MegaScreen.tr(P, "kind." + k.name().toLowerCase(Locale.ROOT));
    }

    @OnlyIn(Dist.CLIENT)
    private static void core(GuiGraphics g, SystemCreatorMachine m, int cx, int cy) {
        Stage s = m.stage();
        double t = MegaArt.time();
        Kind k = m.kind();
        double p = m.progress();
        double[] edges = { 0, 0.4, 0.7, 0.85, 1 };
        int[] colours = { 0xFF7FA8FF, 0xFFFF7AD0, 0xFFFFD27A, 0xFFB48CFF };
        for (int a = 0; a < 4; a++) {
            int n = (int) (2 * Math.PI * 54 * (edges[a + 1] - edges[a]) * 1.6);
            for (int i = 0; i < n; i++) {
                double f = edges[a] + (edges[a + 1] - edges[a]) * i / n;
                double ang = 2 * Math.PI * f;
                int c = f <= p ? colours[a] : dim(colours[a], 0.25);
                for (int w = 0; w < 3; w++) px(g, cx + (int) Math.round(Math.sin(ang) * (54 - w)),
                        cy - (int) Math.round(Math.cos(ang) * (54 - w)), c);
            }
        }
        if (!m.isFormed()) {
            centre(g, Component.translatable("gtceu.multiblock.invalid_structure").getString(), cx, cy - 4, RED);
            return;
        }
        switch (s) {
            case IDLE -> {
                for (int i = 0; i < 40; i++) {
                    double a = i * 2.39996 + t * 0.1, r = 8 + (i * 37 % 38);
                    px(g, cx + (int) (Math.cos(a) * r), cy + (int) (Math.sin(a) * r), dim(THEME.textDim(), 0.5));
                }
                centre(g, MegaScreen.tr(P, "idle"), cx, cy - 4, THEME.textDim());
            }
            case GATHER -> {
                double fill = m.gathered() / (double) CreatorPhysics.hydrogen(k);
                for (int i = 0; i < 260; i++) {
                    double a = i * 2.39996 + t * (0.6 + (i % 7) * 0.05), r = 46 * (1 - ((i * 0.618 + t * 0.15) % 1));
                    int c = i % 3 == 0 ? 0xFFFF7AD0 : 0xFF7FA8FF;
                    if (i < 60 + 200 * fill) px(g, cx + (int) (Math.cos(a) * r), cy + (int) (Math.sin(a) * r * 0.8),
                            dim(c, 0.35 + 0.65 * (1 - r / 46)));
                }
            }
            case COLLAPSE -> {
                int r = (int) Math.round(28 - 16 * (p - 0.4) / 0.3);
                for (int i = 0; i < 300; i++) {
                    double rr = r + 4 + (i % 28), a = i * 0.21 + t * 2.0 * Math.pow(r / rr, 1.5);
                    px(g, cx + (int) (Math.cos(a) * rr), cy + (int) (Math.sin(a) * rr * 0.25), 0xFFFFB070);
                }
                MegaArt.star(g, cx, cy, Math.max(4, r / 2), 1800 + 1700 * (p - 0.4) / 0.3);
                MegaArt.jetVertical(g, cx, cy - 6, -1, 40, 1, 4, new float[] { 0.8f, 0.9f, 1 },
                        new float[] { 0.5f, 0.3f, 1 });
                MegaArt.jetVertical(g, cx, cy + 6, 1, 40, 1, 4, new float[] { 0.8f, 0.9f, 1 },
                        new float[] { 0.5f, 0.3f, 1 });
            }
            case IGNITE, STABILIZE -> {
                if (k == Kind.BLACK_HOLE && s == Stage.STABILIZE) MegaArt.blackHole(g, cx, cy, 10, 9000);
                else {
                    int r = k == Kind.NEUTRON_STAR ? 5 : (int) Math.round(18 * StarPhysics.drawnScale(k, k.mass));
                    MegaArt.star(g, cx, cy, Math.max(4, r), StarPhysics.temperature(k, k.mass));
                }
                if (s == Stage.IGNITE) MegaArt.beam(g, cx, cy + 50, cx, cy + 20, 0xFFFFF0B0);
            }
        }
        if (s != Stage.IDLE) centre(g, MegaScreen.tr(P, "stage." + s.name().toLowerCase(Locale.ROOT)) +
                String.format(" %.0f%%", p * 100), cx, cy + 36, THEME.text());
        String msg = m.message();
        if (!msg.isEmpty()) centre(g, MegaScreen.tr(P, "msg." + msg), cx, cy + 24, msg.equals("made") ? GREEN :
                YELLOW);
    }

    @OnlyIn(Dist.CLIENT)
    private static void hrChart(GuiGraphics g, SystemCreatorMachine m, int x, int y) {
        g.fill(x + 6, y + 50, x + 60, y + 51, THEME.line());
        g.fill(x + 6, y + 4, x + 7, y + 51, THEME.line());
        for (Kind k : CreatorPhysics.KINDS) {
            double temp = Math.max(2000, Math.min(40000, StarPhysics.temperature(k, k.mass)));
            double lum = Math.max(1e-3, StarPhysics.luminosity(k, k.mass));
            int px = x + 58 - (int) Math.round((Math.log10(temp) - 3.3) / 1.3 * 50);
            int py = y + 48 - (int) Math.round((Math.log10(lum) + 3) / 8 * 42);
            if (k == Kind.BLACK_HOLE) {
                px = x + 12;
                py = y + 46;
            }
            boolean on = k == m.kind();
            int c = k == Kind.BLACK_HOLE ? 0xFF000000 : MegaArt.rgb(MegaFx.blackbody(temp), 1);
            disc(g, px, py, on ? 3 : 2, c);
            if (k == Kind.BLACK_HOLE) ellipse(g, px, py, 3, 3, 0xFFFFC080, 0);
            if (on) ellipse(g, px, py, 5, 5, THEME.text(), 0);
            boolean locked = CreatorPhysics.phase(k) > Math.max(1, m.phases());
            if (locked) px(g, px + 3, py - 3, RED);
        }
        text(g, kindName(m.kind()), x + 2, y + 52, THEME.text(), false);
    }

    @OnlyIn(Dist.CLIENT)
    private static void cost(GuiGraphics g, SystemCreatorMachine m, int x, int y) {
        Kind k = m.kind();
        text(g, String.format("H %.1fM mB", CreatorPhysics.hydrogen(k) / 1e6), x + 3, y + 2, 0xFF7FA8FF, false);
        text(g, "Ψ " + sci(CreatorPhysics.psi(k, m.metallicity())), x + 3, y + 14, THEME.text(), false);
        text(g, "Fe " + CreatorPhysics.dust(k, m.metallicity()), x + 3, y + 26, 0xFFC0A090, false);
    }

    @OnlyIn(Dist.CLIENT)
    private static void era(GuiGraphics g, SystemCreatorMachine m, int x, int y) {
        int made = (int) m.systems()[21];
        int lvl = CreatorPhysics.era(made);
        centre(g, MegaScreen.tr(P, "era"), x + 31, y + 2, THEME.textDim());
        centre(g, lvl == 0 ? "-" : "I".repeat(lvl), x + 31, y + 14, lvl > 0 ? THEME.accent() : THEME.textDim());
        centre(g, MegaScreen.tr(P, "made", made), x + 31, y + 26, THEME.textDim());
    }

    @OnlyIn(Dist.CLIENT)
    private static void orrery(GuiGraphics g, SystemCreatorMachine m, int x, int y) {
        double[] v = m.systems();
        for (int i = -1; i < StarSystems.SLOTS; i++) {
            int e = (i + 1) * 3;
            int cx = x + 20 + (i + 1) * 40, cy = y + 15;
            boolean sel = i == m.selected();
            int kind = (int) v[e];
            if (kind < 0) {
                ellipse(g, cx, cy, 6, 6, THEME.line(), 3);
            } else {
                Kind k = Kind.values()[kind];
                if (k == Kind.BLACK_HOLE) MegaArt.blackHole(g, cx, cy, 4, 8000);
                else MegaArt.star(g, cx, cy, k == Kind.NEUTRON_STAR ? 2 : Math.max(3,
                        (int) Math.round(7 * StarPhysics.drawnScale(k, v[e + 1]))),
                        StarPhysics.temperature(k, v[e + 1]));
            }
            if (sel) ellipse(g, cx, cy, 13, 13, THEME.text(), 0);
            if (i == m.targetSlot() && m.stage() != Stage.IDLE) ellipse(g, cx, cy, 11, 11, 0xFFFFD27A, 2);
            centre(g, i < 0 ? "N" : String.valueOf(i + 1), cx, cy + 15, sel ? THEME.text() : THEME.textDim());
        }
        int s = m.selected(), e = (s + 1) * 3;
        String info = v[e] < 0 ? MegaScreen.tr(P, "empty") : kindName(Kind.values()[(int) v[e]]) +
                String.format(" · %.2f M☉ · Z %.1f", v[e + 1], v[e + 2]);
        right(g, info, x + 280, y + 40, THEME.textDim());
    }
}
