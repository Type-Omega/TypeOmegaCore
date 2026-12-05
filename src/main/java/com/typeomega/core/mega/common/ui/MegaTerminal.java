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
    private java.util.function.BooleanSupplier active = () -> false;
    private java.util.function.Supplier<String> detail, badge;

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
        var mt = new MegaTerminal(t, m);
        mt.active = active;
        return mt;
    }

    /**
     * The terminal of a screen that had its own subtitle, badge and alert ({@link MegaToolScreen#window}): the badge
     * text stays (red while {@code alert}), the subtitle becomes the first card of the full-screen view.
     */
    public static MegaTerminal of(MegaMachine m, TerminalEra era, Division division, String code,
                                  java.util.function.Supplier<String> detail, java.util.function.Supplier<String> badge,
                                  java.util.function.BooleanSupplier alert) {
        var t = new OmegaTerminal(WIDTH, HEIGHT, era);
        t.header(new ItemStack(m.getBlockState().getBlock()), m.getBlockState().getBlock().getName(),
                division.component(), () -> (alert.getAsBoolean() ? "§c" : "§a") + badge.get(), code);
        var mt = new MegaTerminal(t, m);
        mt.active = () -> !alert.getAsBoolean();
        mt.detail = detail;
        mt.badge = () -> (alert.getAsBoolean() ? "§c" : "§a") + badge.get();
        return mt;
    }

    /** The structure tab and full-screen view with the screen's own live line as a card. */
    public MegaTerminal structure() {
        return structure(null, () -> java.util.List.of());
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

    /** The structure in 3D as a tab, and the full-screen view with {@code cards} of live data. */
    public MegaTerminal structure(com.lowdragmc.lowdraglib.gui.texture.IGuiTexture centre,
                                  java.util.function.Supplier<java.util.List<com.typeomega.lib.ui.terminal.FullscreenOverlay.Card>> cards) {
        var id = machine.getDefinition().getId();
        terminal.fullscreen(id, () -> {
            var all = new java.util.ArrayList<com.typeomega.lib.ui.terminal.FullscreenOverlay.Card>();
            all.add(new com.typeomega.lib.ui.terminal.FullscreenOverlay.Card(
                    Component.translatable("typeomega.mega.ui.card.status").getString(),
                    detail == null ?
                            java.util.List.of(status(machine, active.getAsBoolean()), Component.translatable(
                                    "typeomega.mega.ui.card.phases", machine.phases()).getString()) :
                            java.util.List.of(badge.get(), "§f" + detail.get(), Component.translatable(
                                    "typeomega.mega.ui.card.phases", machine.phases()).getString())));
            all.addAll(cards.get());
            return all;
        });
        return tab(TerminalIcon.STRUCTURE, Component.translatable("typeomega.mega.ui.tab.structure"),
                terminal.structurePage(id, centre, scene(machine)));
    }

    /**
     * The machine in 3D with its real effects (star, black hole, jets), for a pane of a tab: the live view that
     * replaces the drawn pictures of the screens.
     */
    public static com.typeomega.lib.ui.terminal.StructureView liveView(MegaMachine m, int x, int y, int w, int h) {
        return new com.typeomega.lib.ui.terminal.StructureView(x, y, w, h, m.getDefinition().getId())
                .scene(scene(m));
    }

    /**
     * The whole megastructure drawn by its own meshes and effects in one view space (D-481): blocks and effects no
     * longer come from two renderers with two depths.
     */
    static com.typeomega.lib.ui.terminal.SceneOverlay scene(MegaMachine m) {
        return new com.typeomega.lib.ui.terminal.SceneOverlay() {

            @Override
            public void render(org.joml.Matrix4f mv, org.joml.Matrix4f proj,
                               com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c) {
                com.typeomega.core.mega.common.client.MegaPreview.render(m, mv, proj, c);
            }

            @Override
            public boolean drawsStructure() {
                return com.typeomega.core.mega.common.client.MegaPreview.drawsStructure(m);
            }
        };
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
