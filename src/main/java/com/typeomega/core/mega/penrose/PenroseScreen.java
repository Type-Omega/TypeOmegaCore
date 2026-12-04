package com.typeomega.core.mega.penrose;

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
 * Penrose Sphere screen (D-450 {@link ToolWindow}): faceted mirror sphere around the black hole, explicit +/- Penrose
 * draw controls, spin & EU/t KPIs, telemetry tab and integrated manual.
 */
public final class PenroseScreen {

    static final String P = "typeomega.penrose_sphere";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_III;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 6, PAGE_LINES = 3;

    private PenroseScreen() {}

    public static ModularUI create(PenroseMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-III-PEN",
                () -> m.inPlace() ? String.format("a = %.3f · %s", v(m, 1),
                        MegaScreen.tr(P, "draw", m.penrosePct())) : MegaScreen.tr(P, "no_hole"),
                () -> v(m, 4) > 0 ? sci(v(m, 2)) + " EU/t" : MegaToolScreen.statusBadge(m, false),
                () -> !m.isFormed() || !m.inPlace());
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window, PenroseMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 168, 152,
                Component.literal(MegaScreen.tr(P, "phases", m.phases(), PenrosePhysics.PHASES)),
                () -> String.format("a=%.3f", v(m, 1)), () -> 0xFFC78CFF);
        left.addWidget(MegaToolScreen.paint(4, ToolControls.PANE_TOP, 160, 126,
                () -> (g, x, y) -> sphereView(g, m, x + 80, y + 60)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 173, 0, 201, 152, Component.translatable(P + ".ui.draw_tip"),
                () -> m.penrosePct() + "%", () -> THEME.accentBright());
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 42, 18,
                Component.literal("-10%"), c -> MegaScreen.act(m, "less", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 52, ToolControls.PANE_TOP + 2, 97, 18,
                Component.literal("Draw"), () -> m.penrosePct() + "%", () -> 0xFFC78CFF));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 153, ToolControls.PANE_TOP + 2, 42, 18,
                Component.literal("+10%"), c -> MegaScreen.act(m, "more", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 52, 189, 22, Component.translatable(P + ".ui.spin"),
                () -> String.format("%.3f", v(m, 1)), () -> 0xFFC78CFF));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 78, 189, 22, Component.literal("Output"),
                () -> sci(v(m, 2)) + " EU/t", () -> 0xFF4ADE80));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 104, 189, 22, Component.literal("Phases"),
                () -> m.phases() + " / " + PenrosePhysics.PHASES, () -> THEME.text()));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.spin"),
                () -> String.format("%.3f", v(m, 1)), () -> 0xFFC78CFF));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("EU / t"),
                () -> sci(v(m, 2)), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> statusText(m),
                () -> v(m, 4) <= 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> MegaScreen.tr(P, "draw", m.penrosePct())));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window, PenroseMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.spin"),
                () -> m.phases() + "/" + PenrosePhysics.PHASES, () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.translatable(P + ".ui.spin"),
                () -> String.format("%.4f", v(m, 1)), () -> 0xFFC78CFF));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.literal("Output"),
                () -> MegaScreen.tr(P, "output", sci(v(m, 2))), () -> 0xFF4ADE80));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.literal("Draw"),
                () -> MegaScreen.tr(P, "draw", m.penrosePct()), () -> THEME.text()));
        page.addWidget(pane);
        return page;
    }

    private static double v(PenroseMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String statusText(PenroseMachine m) {
        if (v(m, 4) > 0) return MegaScreen.tr(P, "output", sci(v(m, 2)));
        String idleKey = m.blocked().isEmpty() ? "idle.rings_incomplete" : "idle." + m.blocked();
        return MegaScreen.tr(P, idleKey);
    }

    @OnlyIn(Dist.CLIENT)
    private static void sphereView(GuiGraphics g, PenroseMachine m, int cx, int cy) {
        if (!m.inPlace()) {
            centre(g, MegaScreen.tr(P, "no_hole"), cx, cy - 4, RED);
            return;
        }
        double t = MegaArt.time(), a = v(m, 1);
        boolean active = v(m, 4) > 0;
        disc(g, cx, cy, 12, 0xFF000000);
        ellipse(g, cx, cy, 14, 14, active ? 0xFF8A6AE0 : 0xFF4A3A70, 0);
        ellipse(g, cx, cy, 32, 32, THEME.accent(), 2);
        double rot = t * (0.6 + a);
        int rx = (int) Math.round(42 * Math.abs(Math.cos(rot * 0.3)) + 16);
        ellipse(g, cx, cy, rx, 42, active ? 0xFF7CE8FF : 0xFF3E6880, 0);
        ellipse(g, cx, cy, 42, rx, active ? 0xFFC78CFF : 0xFF563E80, 0);
    }
}
