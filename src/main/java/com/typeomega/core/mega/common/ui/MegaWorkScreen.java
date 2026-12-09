package com.typeomega.core.mega.common.ui;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import com.typeomega.core.mega.common.BatchMegaMachine;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;
import com.typeomega.lib.ui.terminal.TerminalEra;
import com.typeomega.lib.ui.terminal.TerminalIcon;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolTheme;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * The terminal of the megastructures ported in D-528 (the batch megas and the Precursor Dyson Sphere): the same
 * header, live structure view, KPI cards, power button, structure tab and manual as the other mega screens.
 */
public final class MegaWorkScreen {

    /** Header and manual of one megastructure. */
    public record Spec(String prefix, TerminalEra era, MegaTerminal.Division division, String code, int manualLines) {}

    /** One KPI card: label key under {@code typeomega.mega.ui.kpi.}, live value and colour. */
    public record Kpi(String label, Supplier<String> value, java.util.function.IntSupplier color) {}

    private static final int PAGE_LINES = 4;

    private MegaWorkScreen() {}

    public static Spec spec(String shape) {
        return switch (shape) {
            case "automated_stripmine" -> new Spec("typeomega.automated_stripmine", TerminalEra.TYPE_II,
                    MegaTerminal.Division.PLANETARY, "OC-II-ASM", 4);
            case "captive_star" -> new Spec("typeomega.captive_star", TerminalEra.TYPE_II,
                    MegaTerminal.Division.STELLAR, "OC-II-CPS", 4);
            case "precursor_science_nexus" -> new Spec("typeomega.precursor_science_nexus", TerminalEra.TYPE_III,
                    MegaTerminal.Division.GALACTIC, "OC-III-PSN", 4);
            case "nanite_disassembler" -> new Spec("typeomega.nanite_disassembler", TerminalEra.TYPE_II,
                    MegaTerminal.Division.INDUSTRIAL, "OC-II-NDS", 4);
            case "dimensional_tearer" -> new Spec("typeomega.dimensional_tearer", TerminalEra.TYPE_III,
                    MegaTerminal.Division.GALACTIC, "OC-III-DTR", 4);
            case "precursor_dyson_sphere" -> new Spec("typeomega.precursor_dyson_sphere", TerminalEra.TYPE_III,
                    MegaTerminal.Division.STELLAR, "OC-III-PDS", 4);
            default -> throw new IllegalArgumentException("No work screen for " + shape);
        };
    }

    /** The screen of a batch megastructure: recipe, parallel, threads, phases and crafted batches. */
    public static ModularUI batch(BatchMegaMachine m, Player player) {
        var spec = spec(m.shapeName());
        ToolTheme theme = spec.era().theme();
        List<Kpi> kpis = List.of(
                new Kpi("phases", () -> m.phases() + " / " + MegaShape.PHASES, theme::accent),
                new Kpi("parallel", () -> String.valueOf(m.parallel()), theme::accentBright),
                new Kpi("threads", () -> m.activeThreads() + " / " + m.maxThreads(), theme::accent),
                new Kpi("crafted", () -> String.valueOf(m.crafted()), () -> 0xFF9BE8FF),
                new Kpi("recipe", () -> m.recipe().isEmpty() ? "-" : m.recipe(), theme::text));
        return create(m, player, spec, () -> m.isFormed() && !m.recipe().isEmpty(),
                () -> ticker(m, !m.recipe().isEmpty(), m.blocked()), kpis);
    }

    public static ModularUI create(MegaMachine m, Player player, Spec spec, BooleanSupplier active,
                                   Supplier<String> ticker, List<Kpi> kpis) {
        ToolTheme theme = spec.era().theme();
        var window = MegaTerminal.of(m, spec.era(), spec.division(), spec.code(), active);
        window.tab(TerminalIcon.OPERATION, Component.translatable("typeomega.mega.ui.tab.operation"),
                operation(window, theme, m, active, ticker, kpis));
        window.tab(TerminalIcon.TELEMETRY, Component.translatable("typeomega.mega.ui.tab.telemetry"),
                telemetry(window, theme, kpis));
        window.structure();
        window.manual(spec.prefix(), spec.manualLines(), PAGE_LINES);
        return window.ui(player);
    }

    private static WidgetGroup operation(MegaTerminal window, ToolTheme theme, MegaMachine m, BooleanSupplier active,
                                         Supplier<String> ticker, List<Kpi> kpis) {
        int pw = window.pageWidth();
        var page = new WidgetGroup(0, 0, pw, window.pageHeight());
        var left = MegaToolScreen.pane(theme, 0, 0, 178, 152, Component.translatable("typeomega.mega.ui.kpi.phases"),
                () -> m.phases() + "/" + MegaShape.PHASES, theme::accent);
        left.addWidget(MegaTerminal.liveView(m, 4, ToolControls.PANE_TOP, 170, 126));
        page.addWidget(left);
        var right = MegaToolScreen.pane(theme, 183, 0, 191, 152,
                Component.translatable("typeomega.mega.ui.tab.operation"),
                () -> MegaToolScreen.statusBadge(m, active.getAsBoolean()), theme::accentBright);
        int y = ToolControls.PANE_TOP + 2;
        int step = kpis.size() > 4 ? 24 : 26;
        int h = kpis.size() > 4 ? 20 : 22;
        for (var kpi : kpis) {
            right.addWidget(MegaToolScreen.kpiCard(theme, 6, y, 179, h,
                    Component.translatable("typeomega.mega.ui.kpi." + kpi.label()),
                    () -> MegaToolScreen.clip(kpi.value().get(), 110), kpi.color()));
            y += step;
        }
        page.addWidget(right);
        page.addWidget(MegaToolScreen.powerButton(theme, 264, 156, 110, 20, m));
        page.addWidget(MegaToolScreen.statusStrip(theme, 0, 180, pw, ticker,
                () -> active.getAsBoolean() ? theme.accentBright() : 0xFFFCA5A5, () -> ""));
        return page;
    }

    private static WidgetGroup telemetry(MegaTerminal window, ToolTheme theme, List<Kpi> kpis) {
        int pw = window.pageWidth(), ph = window.pageHeight();
        var page = new WidgetGroup(0, 0, pw, ph);
        var pane = MegaToolScreen.pane(theme, 0, 0, pw, ph, Component.translatable("typeomega.mega.ui.tab.telemetry"),
                () -> "", theme::accent);
        int y = 24;
        for (var kpi : kpis) {
            pane.addWidget(MegaToolScreen.kpiCard(theme, 8, y, pw - 16, 22,
                    Component.translatable("typeomega.mega.ui.kpi." + kpi.label()), kpi.value(), kpi.color()));
            y += 26;
        }
        page.addWidget(pane);
        return page;
    }

    /** The status line: running, or why it waits (the batch_mega.blocked keys). */
    public static String ticker(MegaMachine m, boolean running, String blocked) {
        if (!m.isFormed()) return Component.translatable("typeomega.mega.ui.badge.unformed").getString();
        if (!m.isWorkingEnabled()) return Component.translatable("typeomega.mega.ui.badge.paused").getString();
        if (running) return Component.translatable("typeomega.mega.ui.badge.running").getString();
        if (!blocked.isEmpty()) return Component.translatable("typeomega.batch_mega.blocked." + blocked).getString();
        return Component.translatable("typeomega.mega.ui.badge.idle").getString();
    }
}
