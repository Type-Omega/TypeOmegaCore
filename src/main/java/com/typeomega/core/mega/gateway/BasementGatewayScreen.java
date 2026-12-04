package com.typeomega.core.mega.gateway;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import com.typeomega.core.mega.common.MegaScreen;
import com.typeomega.core.mega.common.ui.MegaToolScreen;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTheme;
import com.typeomega.lib.ui.tool.ToolWindow;

import static com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.*;

/**
 * Basement Gateway screen (D-450 {@link ToolWindow}): containment frame, coils, shell, polar gamma lens, spinning
 * entangler, wormhole rig, explicit aperture +/- controls, condensation KPIs, telemetry tab and integrated manual.
 */
public final class BasementGatewayScreen {

    static final String P = "typeomega.basement_gateway";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.OMEGA;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 6, PAGE_LINES = 4;

    private BasementGatewayScreen() {}

    public static ModularUI create(BasementGatewayMachine m, Player player) {
        var window = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.GALACTIC, "OC-Ω-BUG",
                () -> MegaScreen.tr(P, v(m, 0) > 0 ? "star_ok" : "no_star") + " · " +
                        MegaScreen.tr(P, "aperture", m.aperturePct()),
                () -> MegaToolScreen.statusBadge(m, v(m, 6) > 0),
                () -> !m.isFormed() || v(m, 0) <= 0 || m.isWorkingEnabled() && v(m, 6) <= 0);
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(window, m));
        window.tab(com.typeomega.lib.ui.terminal.TerminalIcon.TELEMETRY,
                Component.translatable("typeomega.mega.ui.tab.telemetry"), telemetryTab(window, m));
        window.structure();
        window.manual(P, MANUAL_LINES, PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            BasementGatewayMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);

        var left = MegaToolScreen.pane(THEME, 0, 0, 178, 152, Component.translatable(P + ".ui.rig_pane"),
                () -> m.phases() + "/" + BasementGatewayPhysics.PHASES, () -> THEME.accent());
        left.addWidget(
                com.typeomega.core.mega.common.ui.MegaTerminal.liveView(m, 4, ToolControls.PANE_TOP, 170, 126));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 183, 0, 191, 152, Component.translatable(P + ".ui.aperture_pane"),
                () -> m.aperturePct() + "%", () -> THEME.accentBright());
        right.addWidget(ToolControls.button(THEME, ToolStyle.NORMAL, 6, ToolControls.PANE_TOP + 2, 40, 18,
                Component.literal("-"), c -> MegaScreen.act(m, "down", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 50, ToolControls.PANE_TOP + 2, 91, 18,
                Component.literal("Aperture"), () -> m.aperturePct() + "%", () -> THEME.accentBright()));
        right.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 145, ToolControls.PANE_TOP + 2, 40, 18,
                Component.literal("+"), c -> MegaScreen.act(m, "up", c)));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 52, 179, 22, Component.literal("Dust / s"),
                () -> String.format("%.0f /s", v(m, 4)), () -> 0xFFD4B2FF));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 78, 179, 22, Component.literal("Gas / s"),
                () -> String.format("%.0f mB/s", v(m, 5)), () -> 0xFF80F0FF));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, 104, 179, 22, Component.literal("EU / t"),
                () -> sci(v(m, 3)), () -> THEME.text()));
        page.addWidget(right);

        page.addWidget(MegaToolScreen.kpiCard(THEME, 0, 156, 128, 20, Component.translatable(P + ".ui.dust_lbl"),
                () -> String.valueOf(m.totalDust()), () -> THEME.text()));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.translatable(P + ".ui.gas_lbl"),
                () -> sci(m.totalGasMb()) + " mB", () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));

        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> v(m, 6) <= 0 ? 0xFFFCA5A5 : THEME.accentBright(),
                () -> sci(v(m, 3)) + " EU/t"));
        return page;
    }

    private static WidgetGroup telemetryTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            BasementGatewayMachine m) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(THEME, 0, 0, pw, ph, Component.translatable(P + ".ui.aperture_pane"),
                () -> m.phases() + "/" + BasementGatewayPhysics.PHASES, () -> THEME.accent());
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 24, pw - 16, 22, Component.literal("Phases"),
                () -> MegaScreen.tr(P, "phases", m.phases(), BasementGatewayPhysics.PHASES),
                () -> THEME.accentBright()));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 50, pw - 16, 22, Component.translatable(P + ".ui.dust_lbl"),
                () -> String.valueOf(m.totalDust()), () -> 0xFFD4B2FF));
        pane.addWidget(MegaToolScreen.kpiCard(THEME, 8, 76, pw - 16, 22, Component.translatable(P + ".ui.gas_lbl"),
                () -> m.totalGasMb() + " mB", () -> 0xFF80F0FF));
        page.addWidget(pane);
        return page;
    }

    private static double v(BasementGatewayMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String ticker(BasementGatewayMachine m) {
        if (v(m, 6) > 0) {
            return MegaScreen.tr(P, "running", String.format("%.0f", v(m, 4)), String.format("%.0f", v(m, 5)),
                    sci(v(m, 3)));
        }
        return MegaScreen.tr(P, "idle." + (m.blocked().isEmpty() ? "no_disintegrator" : m.blocked()));
    }
}
