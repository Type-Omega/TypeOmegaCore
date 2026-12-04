package com.typeomega.core.mega.nidavellir;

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
 * Nidavellir Hyperforge screen (D-450 {@link ToolWindow}): ring forge around the neutron star, explicit compression
 * controls, neutronium hopper bar with batch threshold, production KPIs, breakdown tab and integrated manual.
 */
public final class NidavellirScreen {

    static final String P = "typeomega.nidavellir";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 12, PAGE_LINES = 4;

    private NidavellirScreen() {}

    public static ModularUI create(NidavellirMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-NDV",
                () -> MegaScreen.tr(P, v(m, 6) > 0 ? "magnetar" : "no_magnetar"),
                () -> MegaToolScreen.statusBadge(m, v(m, 8) > 0),
                () -> !m.isFormed() || m.isWorkingEnabled() && m.recipe().isEmpty());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            NidavellirMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 166, 152, Component.translatable(P + ".ui.rings"),
                () -> MegaScreen.tr(P, "speed", String.format("%.0f", v(m, 1))), () -> 0xFFBFE0FF);
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 158, 102, () -> (g, x, y) -> forge(g, m, x, y)));
        left.addWidget(MegaToolScreen.kpiCard(THEME, 6, 126, 154, 20, Component.translatable(P + ".ui.parallel"),
                () -> String.format("%.0f×", v(m, 0)), () -> THEME.accent()));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 171, 0, 203, 152, Component.translatable(P + ".ui.press_pane"),
                () -> MegaScreen.tr(P, "per_batch", String.format("%.0f", v(m, 2))), () -> THEME.textDim());
        right.addWidget(MegaToolScreen.paint(6, ToolControls.PANE_TOP + 2, 191, 14, () -> (g, x, y) -> {
            text(g, MegaScreen.tr(P, "compression"), x, y, THEME.textDim(), true);
            right(g, m.compression() + " / " + NidavellirPhysics.COMPRESSION_MAX, x + 191, y, THEME.accent());
        }));
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, 38, 42, 18, Component.literal("-"),
                c -> MegaScreen.act(m, "ease", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 52, 38, 99, 18, Component.literal("Lv."),
                () -> String.valueOf(m.compression()), () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 155, 38, 42, 18, Component.literal("+"),
                c -> MegaScreen.act(m, "press", c)));

        right.addWidget(MegaToolScreen.paint(6, 66, 191, 78, () -> (g, x, y) -> hopper(g, m, x, y)));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.forged_lbl"),
                () -> String.valueOf(m.crafted()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.translatable(P + ".ui.spent_lbl"),
                () -> String.valueOf(m.neutroniumUsed()), () -> THEME.textDim()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> m.recipe().isEmpty() ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 5)) + " EU/s"));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            NidavellirMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.details"),
                () -> m.phases() + "/5", () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.translatable(P + ".ui.phases"),
                () -> m.phases() + " / 5", () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.translatable(P + ".ui.parallel"),
                () -> String.format("%.0f", v(m, 0)), () -> THEME.accent()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.translatable(P + ".ui.batches_left"),
                () -> String.format("%.0f", Math.floor(v(m, 3) / Math.max(1, v(m, 2)))), () -> 0xFF4ADE80));
        page.addWidget(pane);
        return page;
    }

    private static double v(NidavellirMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String statusText(NidavellirMachine m) {
        if (m.recipe().isEmpty())
            return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_recipe" : m.blocked()));
        return m.recipe().substring(m.recipe().indexOf(':') + 1) + " · " +
                MegaScreen.tr(P, "crafts", String.format("%.0f", v(m, 4)), sci(v(m, 5)));
    }

    @OnlyIn(Dist.CLIENT)
    private static void forge(GuiGraphics g, NidavellirMachine m, int x, int y) {
        int cx = x + 79, cy = y + 48;
        double t = MegaArt.time();
        boolean on = v(m, 8) > 0, magnetar = v(m, 6) > 0;
        int[] radii = { 8, 15, 23, 31, 40 };
        double[] periods = { 24, -40, 70, -110, 0 };
        int phases = m.phases();
        for (int i = 0; i < radii.length; i++) {
            boolean built = i == 0 || i == 4 || i == 1 && phases >= 2 || i == 2 && phases >= 4 || i == 3 && phases >= 5;
            int r = radii[i];
            int colour = !built ? 0xFF2A2620 : i == 1 ? 0xFFC08A40 : 0xFF6A7088;
            ellipse(g, cx, cy, r, (int) Math.round(r * 0.55), colour, 0);
            if (!built) continue;
            double turn = periods[i] == 0 ? 0 : t * 2 * Math.PI / periods[i];
            for (int k = 0; k < 14; k++) {
                double a = turn + k * 2 * Math.PI / 14;
                px(g, cx + (int) Math.round(Math.cos(a) * r), cy + (int) Math.round(Math.sin(a) * r * 0.55),
                        0xFFFFE8B0);
            }
        }
        if (phases >= 3) {
            double ax = Math.cos(Math.toRadians(-35)), ay = Math.sin(Math.toRadians(-35)) * 0.55;
            line(g, cx + (int) Math.round(ax * 5), cy + (int) Math.round(ay * 5), cx + (int) Math.round(ax * 40),
                    cy + (int) Math.round(ay * 40), 0xFF9AB8C8);
            for (int k = 0; k < 4; k++) {
                double d = 12 + 8 * k, pulse = on ? Math.max(0, Math.sin(t * 4 - k * 0.9)) : 0;
                int px = cx + (int) Math.round(ax * d), py = cy + (int) Math.round(ay * d);
                g.fill(px - 1, py - 2, px + 2, py + 3, 0xFF6A8A98);
                if (pulse > 0.2) glow(g, px, py, 4, 0xFF80FFF0, pulse);
            }
        }
        if (magnetar) {
            double sweep = t * Math.PI;
            int bx = cx + (int) Math.round(Math.cos(sweep) * 44), by = cy + (int) Math.round(Math.sin(sweep) * 24);
            MegaArt.beam(g, cx, cy, bx, by, 0xFFBFE0FF);
            MegaArt.beam(g, cx, cy, 2 * cx - bx, 2 * cy - by, 0xFFBFE0FF);
        }
        MegaArt.star(g, cx, cy, 4, 600000);
        if (v(m, 7) > 0) right(g, MegaScreen.tr(P, "wind"), x + 154, y + 2, GREEN);
    }

    @OnlyIn(Dist.CLIENT)
    private static void hopper(GuiGraphics g, NidavellirMachine m, int x, int y) {
        double have = v(m, 3), per = Math.max(1, v(m, 2));
        double f = Math.min(1, have / (per * 64));
        text(g, MegaScreen.tr(P, "hopper"), x, y, THEME.textDim(), true);
        right(g, String.format("%.0f", have), x + 191, y, THEME.text());
        MegaToolScreen.bar(g, THEME, x, y + 13, 191, 12, f, 0xFFB8C0D0, 1 / 64.0, RED);
        text(g, MegaScreen.tr(P, "batches_left") + ": " + String.format("%.0f", Math.floor(have / per)),
                x, y + 32, have >= per ? 0xFF4ADE80 : RED, true);
    }
}
