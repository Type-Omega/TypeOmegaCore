package com.typeomega.core.mega.chamber;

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
 * Stellar Chamber screen (D-472): the held star as a hologram inside the three turning rings, the budget, the demand
 * and the share every linked megastructure gets, the six conduits lit by that share, the star selector and the manual.
 */
public final class StellarChamberScreen {

    static final String P = "typeomega.stellar_chamber";
    static final com.typeomega.lib.ui.terminal.TerminalEra ERA = com.typeomega.lib.ui.terminal.TerminalEra.TYPE_II;
    static final ToolTheme THEME = ERA.theme();
    private static final int MANUAL_LINES = 6, PAGE_LINES = 4;

    private StellarChamberScreen() {}

    public static ModularUI create(StellarChamberMachine m, Player player) {
        var t = com.typeomega.core.mega.common.ui.MegaTerminal.of(m, ERA,
                com.typeomega.core.mega.common.ui.MegaTerminal.Division.STELLAR, "OC-II-CHM", () -> v(m, 6) > 0);
        t.tab(com.typeomega.lib.ui.terminal.TerminalIcon.OPERATION,
                Component.translatable("typeomega.mega.ui.tab.operation"), operationTab(t, m));
        t.structure(new com.typeomega.core.mega.common.ui.StarTexture(() -> v(m, 6) > 0 ? v(m, 7) : 0),
                () -> java.util.List.of(new com.typeomega.lib.ui.terminal.FullscreenOverlay.Card(
                        Component.translatable(P + ".ui.budget").getString(), java.util.List.of(
                                Component.translatable(P + ".ui.budget").getString() + ": §e" + fmt(v(m, 0)) + " /s",
                                Component.translatable(P + ".ui.demand").getString() + ": §f" + fmt(v(m, 1)) + " /s",
                                Component.translatable(P + ".ui.share").getString() + ": " +
                                        (v(m, 2) < 1 ? "§6" : "§a") +
                                        pct(v(m, 2)),
                                Component.translatable(P + ".ui.linked").getString() + ": §b" + (int) v(m, 3))),
                        new com.typeomega.lib.ui.terminal.FullscreenOverlay.Card(
                                Component.translatable(P + ".ui.hologram").getString(),
                                java.util.List.of(starName(m)))));
        t.manual(P, MANUAL_LINES, PAGE_LINES);
        return t.ui(player);
    }

    private static WidgetGroup operationTab(com.typeomega.core.mega.common.ui.MegaTerminal window,
                                            StellarChamberMachine m) {
        int pw = window.pageWidth();
        var page = new WidgetGroup(0, 0, pw, window.pageHeight());

        var left = MegaToolScreen.pane(THEME, 0, 0, 178, 152, Component.translatable(P + ".ui.hologram"),
                () -> starName(m), () -> THEME.accent());
        left.addWidget(
                MegaToolScreen.paint(4, ToolControls.PANE_TOP, 170, 126, () -> (g, x, y) -> hologram(g, m, x, y)));
        page.addWidget(left);

        var right = MegaToolScreen.pane(THEME, 183, 0, 191, 152, Component.translatable(P + ".ui.budget"),
                () -> pct(v(m, 2)), () -> THEME.accentBright());
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, ToolControls.PANE_TOP + 2, 179, 20,
                Component.translatable(P + ".ui.budget"), () -> fmt(v(m, 0)) + " /s", () -> THEME.accentBright()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, ToolControls.PANE_TOP + 25, 179, 20,
                Component.translatable(P + ".ui.demand"), () -> fmt(v(m, 1)) + " /s",
                () -> v(m, 1) > v(m, 0) ? MegaToolScreen.WARN : THEME.text()));
        right.addWidget(MegaToolScreen.kpiCard(THEME, 6, ToolControls.PANE_TOP + 48, 179, 20,
                Component.translatable(P + ".ui.share"), () -> pct(v(m, 2)),
                () -> v(m, 2) < 1 ? MegaToolScreen.WARN : MegaToolScreen.OK));
        right.addWidget(
                MegaToolScreen.paint(6, ToolControls.PANE_TOP + 72, 179, 40, () -> (g, x, y) -> conduits(g, m, x, y)));
        page.addWidget(right);

        page.addWidget(ToolControls.button(THEME, ToolStyle.PRIMARY, 0, 156, 128, 20,
                Component.translatable(P + ".next_star"), c -> MegaScreen.act(m, "next_star", c)));
        page.addWidget(MegaToolScreen.kpiCard(THEME, 132, 156, 128, 20, Component.translatable(P + ".ui.linked"),
                () -> String.valueOf((int) v(m, 3)), () -> THEME.accent()));
        page.addWidget(MegaToolScreen.powerButton(THEME, 264, 156, 110, 20, m));
        page.addWidget(MegaToolScreen.statusStrip(THEME, 0, 180, pw, () -> ticker(m),
                () -> v(m, 6) <= 0 ? 0xFFFCA5A5 : THEME.accentBright(), () -> pct(v(m, 2))));
        return page;
    }

    private static double v(StellarChamberMachine m, int i) {
        double[] v = m.view();
        return i < v.length ? v[i] : 0;
    }

    private static String fmt(double x) {
        return String.format(java.util.Locale.ROOT, "%.2f", x);
    }

    private static String pct(double share) {
        return String.format(java.util.Locale.ROOT, "%.0f%%", share * 100);
    }

    private static String starName(StellarChamberMachine m) {
        return m.selected() == 0 ? Component.translatable(P + ".home").getString() :
                Component.translatable(P + ".slot", m.selected()).getString();
    }

    private static String ticker(StellarChamberMachine m) {
        if (v(m, 6) > 0) return Component.translatable(P + ".budget", fmt(v(m, 0)), fmt(v(m, 1)), (int) v(m, 3))
                .getString();
        return Component.translatable(P + ".idle." + why(m)).getString();
    }

    private static String why(StellarChamberMachine m) {
        if (!m.isFormed()) return "unformed";
        return m.blocked().isEmpty() ? "no_star" : m.blocked();
    }

    @OnlyIn(Dist.CLIENT)
    private static void hologram(GuiGraphics g, StellarChamberMachine m, int x, int y) {
        int cx = x + 85, cy = y + 58;
        boolean on = v(m, 6) > 0;
        double t = (System.currentTimeMillis() % 60000) / 1000.0;
        // EN: The three gimbal rings of shape A, each turning about its own axis (as tracks.json does in the world).
        // PT: Os três anéis de cardã da forma A, cada um girando no próprio eixo (como o tracks.json faz no mundo).
        // ZH: 形态 A 的三个万向环，各自绕自身轴旋转（与世界中 tracks.json 的动画一致）。
        int ring = on ? 0xFFFFC857 : 0xFF6A5A40;
        ellipse(g, cx, cy, 30, 30 * Math.abs(Math.cos(t * 0.7)), ring, 0);
        ellipse(g, cx, cy, 38 * Math.abs(Math.cos(t * 0.5)), 38, ring, 0);
        ellipse(g, cx, cy, 46, 14, ring, on ? 0 : 3);
        if (on) MegaArt.star(g, cx, cy, 10, v(m, 7));
        else text(g, Component.translatable(P + ".idle." + why(m)).getString(), x + 4, y + 112, RED, true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void conduits(GuiGraphics g, StellarChamberMachine m, int x, int y) {
        int linked = (int) v(m, 3);
        double share = v(m, 2);
        int w = 26;
        for (int i = 0; i < StellarChamberMachine.CONDUITS; i++) {
            int bx = x + i * (w + 4);
            boolean lit = i < linked && v(m, 6) > 0;
            MegaToolScreen.bar(g, THEME, bx, y + 4, w, 10, lit ? share : 0,
                    share < 1 ? MegaToolScreen.WARN : THEME.accentBright(), -1, 0);
            text(g, String.valueOf(i + 1), bx + w / 2 - 2, y + 18, lit ? THEME.text() : 0xFF666666, false);
        }
    }
}
