package com.typeomega.core.mega.gigaforge;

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
 * Neutronium Gigaforge screen (D-450 {@link ToolWindow}): cube hub, three processing rings, drill over the neutron
 * star, explicit rate +/- controls, extraction KPIs, telemetry tab and integrated manual.
 */
public final class GigaforgeScreen {

    static final String P = "typeomega.neutronium_gigaforge";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 6, PAGE_LINES = 4;

    private GigaforgeScreen() {}

    public static ModularUI create(GigaforgeMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-NGF",
                () -> MegaScreen.tr(P, v(m, 0) > 0 ? "star_ok" : "no_star"),
                () -> MegaToolScreen.statusBadge(m, v(m, 5) > 0),
                () -> !m.isFormed() || v(m, 0) <= 0);
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window, GigaforgeMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 178, 152,
                Component.translatable(P + ".ui.phases", m.phases(), GigaforgePhysics.PHASES),
                () -> m.phases() + "/" + GigaforgePhysics.PHASES, () -> THEME.accent());
        left.addWidget(
                MegaToolScreen.paint(4, ToolControls.PANE_TOP, 170, 126, () -> (g, x, y) -> rig(g, m, x, y + 12)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 183, 0, 191, 152, Component.translatable(P + ".ui.rate_tip"),
                () -> m.ratePct() + "%", () -> THEME.accentBright());
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 40, 18,
                Component.literal("-"), c -> MegaScreen.act(m, "down", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 50, ToolControls.PANE_TOP + 2, 91, 18,
                Component.literal("Rate"), () -> m.ratePct() + "%", () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 145, ToolControls.PANE_TOP + 2, 40, 18,
                Component.literal("+"), c -> MegaScreen.act(m, "up", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 52, 179, 22, Component.literal("Dust / s"),
                () -> String.format("%.0f /s", v(m, 2)), () -> 0xFF9BE8FF));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 78, 179, 22, Component.literal("EU / t"),
                () -> sci(v(m, 3)), () -> THEME.text()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 104, 179, 22, Component.literal("Total"),
                () -> String.valueOf(m.extracted()), () -> THEME.accent()));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.literal("Rate"),
                () -> MegaScreen.tr(P, "rate", m.ratePct()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.literal("Extracted"),
                () -> String.valueOf(m.extracted()), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> v(m, 5) <= 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 3)) + " EU/t"));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window, GigaforgeMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.rate_tip"),
                () -> m.phases() + "/" + GigaforgePhysics.PHASES, () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.literal("Phases"),
                () -> MegaScreen.tr(P, "phases", m.phases(), GigaforgePhysics.PHASES),
                () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.literal("Rate"),
                () -> MegaScreen.tr(P, "rate", m.ratePct()), () -> 0xFF9BE8FF));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.literal("Extracted"),
                () -> MegaScreen.tr(P, "extracted", m.extracted()), () -> THEME.text()));
        page.addWidget(pane);
        return page;
    }

    private static double v(GigaforgeMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(GigaforgeMachine m) {
        if (v(m, 5) > 0) return MegaScreen.tr(P, "extracting", String.format("%.0f", v(m, 2)), sci(v(m, 3)));
        return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_neutron_star" : m.blocked()));
    }

    @OnlyIn(Dist.CLIENT)
    private static void rig(GuiGraphics g, GigaforgeMachine m, int x, int y) {
        int cx = x + 85, cy = y + 36;
        boolean on = v(m, 5) > 0, hasStar = v(m, 0) > 0;
        int phases = m.phases();
        g.fill(cx - 12, cy - 12, cx + 12, cy + 12, 0xFF3E4E60);
        if (phases >= 2) {
            ellipse(g, cx, cy - 4, 22, 5, 0xFF80C8E8, 0);
            ellipse(g, cx, cy, 24, 6, 0xFF80C8E8, 0);
            ellipse(g, cx, cy + 4, 22, 5, 0xFF80C8E8, 0);
        }
        if (phases >= 3) {
            g.fill(cx - 4, cy + 12, cx + 4, cy + 28, 0xFF5A6B7D);
            if (on) MegaArt.beam(g, cx, cy + 28, cx, y + 84, 0xFF80F0FF);
        }
        if (hasStar) MegaArt.star(g, cx, y + 86, 5, 600000);
        text(g, MegaScreen.tr(P, hasStar ? "star_ok" : "no_star"), x + 4, y - 6, hasStar ? 0xFF80F0FF : RED, true);
    }
}
