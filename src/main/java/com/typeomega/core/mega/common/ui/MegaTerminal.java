package com.typeomega.core.mega.common.ui;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.lib.ui.terminal.OmegaTerminal;
import com.typeomega.lib.ui.terminal.TerminalEra;
import com.typeomega.lib.ui.terminal.TerminalIcon;
import com.typeomega.lib.ui.tool.ToolTheme;

/**
 * A megastructure screen in the Omega Terminal (D-478, D-479). The window is sized so a page keeps the
 * {@link MegaToolScreen} page area (374 x 198), so the existing panes fit unchanged; the theme comes from the era.
 */
public final class MegaTerminal {

    public static final int WIDTH = 422, HEIGHT = 246;

    /** Divisions of OmegaCorp named in the header. */
    public enum Division {

        INDUSTRIAL,
        PLANETARY,
        STELLAR,
        GALACTIC;

        Component component() {
            return Component.translatable("typeomega.mega.ui.division." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    private final OmegaTerminal terminal;
    private final MegaMachine machine;

    private MegaTerminal(OmegaTerminal terminal, MegaMachine machine) {
        this.terminal = terminal;
        this.machine = machine;
    }

    /** The terminal of {@code m}: header with its item, name, division, era, live status and engineering code. */
    public static MegaTerminal of(MegaMachine m, TerminalEra era, Division division, String code,
                                  java.util.function.BooleanSupplier active) {
        var t = new OmegaTerminal(WIDTH, HEIGHT, era);
        t.header(new ItemStack(m.getBlockState().getBlock()), m.getBlockState().getBlock().getName(),
                division.component(), () -> status(m, active.getAsBoolean()), code);
        return new MegaTerminal(t, m);
    }

    public ToolTheme theme() {
        return terminal.theme();
    }

    public int pageWidth() {
        return terminal.pageWidth();
    }

    public int pageHeight() {
        return terminal.pageHeight();
    }

    public OmegaTerminal terminal() {
        return terminal;
    }

    public MegaTerminal tab(TerminalIcon icon, Component name, WidgetGroup page) {
        terminal.tab(icon, name, page);
        return this;
    }

    public MegaTerminal manual(String prefix, int lines, int perPage) {
        return tab(TerminalIcon.MANUAL, Component.translatable("typeomega.mega.ui.tab.manual"),
                MegaToolScreen.manualPage(theme(), pageWidth(), pageHeight(), prefix, lines, perPage));
    }

    public ModularUI ui(Player player) {
        return new ModularUI(WIDTH, HEIGHT, machine, player).widget(terminal.build());
    }

    /** The status badge text, coloured with § codes: green running, yellow idle, red paused or unformed. */
    static String status(MegaMachine m, boolean active) {
        String text = MegaToolScreen.statusBadge(m, active);
        if (!m.isFormed() || !m.isWorkingEnabled()) return "§c" + text;
        return (active ? "§a" : "§e") + text;
    }
}
