package com.typeomega.core.mega.common.ui;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen;
import com.raishxn.gtna.common.machine.multiblock.originals.ui.OriginalScreen.Painter;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.lib.ui.tool.PixelFrame;
import com.typeomega.lib.ui.tool.ToolControls;
import com.typeomega.lib.ui.tool.ToolStyle;
import com.typeomega.lib.ui.tool.ToolTextures;
import com.typeomega.lib.ui.tool.ToolTheme;
import com.typeomega.lib.ui.tool.ToolTheme.ButtonColours;
import com.typeomega.lib.ui.tool.ToolWindow;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Shared {@link ToolWindow} builder for megastructure screens (D-450): per-megastructure flat theme, {@code ToolHeader}
 * with live status badge, integrated paged Manual tab, KPI cards, and full-width non-scrolling status strip.
 */
public final class MegaToolScreen {

    public static final int WIDTH = 384, HEIGHT = 228;
    public static final int OK = 0xFF22C55E, WARN = 0xFFF59E0B, ERR = 0xFFEF4444;

    private MegaToolScreen() {}

    /** Builds a flat {@link ToolTheme} from the megastructure's core palette (D-450). */
    public static ToolTheme theme(String id, int accent, int glow, int base, int line) {
        int window = mix(base, 0xFF000000, 0.25);
        int panel = mix(base, line, 0.22);
        int card = mix(base, line, 0.35);
        int slot = mix(base, 0xFF000000, 0.45);
        int border = mix(line, accent, 0.45);
        int text = glow;
        int dim = mix(glow, base, 0.35);
        int muted = mix(glow, base, 0.58);

        // EN: Derive button and tab states from the theme palette so every megastructure shares the same contrast
        // curve.
        // PT: Deriva estados de botão e aba da paleta do tema para todas as megas terem a mesma curva de contraste.
        // ZH: 从主题色板派生按钮与标签状态，使所有巨构界面保持一致的对比度曲线。
        ButtonColours normal = new ButtonColours(card, mix(card, border, 0.35), panel, border, accent, text);
        ButtonColours primary = new ButtonColours(mix(base, accent, 0.35), mix(base, accent, 0.55),
                mix(base, accent, 0.2), accent, glow, 0xFFFFFFFF);
        ButtonColours danger = new ButtonColours(0xFF450A0A, 0xFF7F1D1D, 0xFF2D0606, 0xFFDC2626, 0xFFF87171,
                0xFFFECACA);
        ButtonColours success = new ButtonColours(0xFF14532D, 0xFF166534, 0xFF0D3B20, 0xFF22C55E, 0xFF86EFAC,
                0xFFF0FDF4);
        ButtonColours disabled = new ButtonColours(slot, slot, slot, line, line, muted);
        ButtonColours tab = new ButtonColours(panel, card, card, line, border, dim);
        ButtonColours tabActive = new ButtonColours(window, window, window, border, border, accent);

        return new ToolTheme("mega_" + id, true, true, 5, 108,
                text, dim, muted, text, accent,
                window, panel, card, slot,
                0xFF060509, line, border, accent, glow,
                OK, WARN, ERR, 0xFFF472B6, 0xFF38BDF8,
                normal, primary, danger, success, disabled, tab, tabActive);
    }

    /** Creates the standard megastructure {@link ToolWindow} with its {@code ToolHeader}. */
    public static ToolWindow window(ToolTheme theme, MegaMachine m, Supplier<String> subtitle,
                                    Supplier<String> badge, BooleanSupplier alert) {
        var w = new ToolWindow(WIDTH, HEIGHT, theme);
        w.header(new ItemStack(m.getBlockState().getBlock()), m.getBlockState().getBlock().getName(),
                subtitle, badge, alert);
        return w;
    }

    public static ModularUI ui(ToolWindow window, MegaMachine m, Player player) {
        return new ModularUI(WIDTH, window.totalHeight(), m, player).widget(window.build());
    }

    /** Adds a titled pane with an optional dynamic tag on the right side of the header row. */
    public static WidgetGroup pane(ToolTheme theme, int x, int y, int w, int h, Component title,
                                   Supplier<String> rightTag, IntSupplier rightColor) {
        var g = ToolControls.pane(theme, x, y, w, h, title);
        if (rightTag != null) {
            g.addWidget(paint(w - 72, 4, 68, 10, () -> (gfx, px, py) -> OriginalScreen.right(gfx, rightTag.get(),
                    px + 67, py, rightColor != null ? rightColor.getAsInt() : theme.accentBright())));
        }
        return g;
    }

    /** A compact KPI card with label and dynamic right-aligned value. */
    public static WidgetGroup kpiCard(ToolTheme theme, int x, int y, int w, int h, Component label,
                                      Supplier<String> value, IntSupplier valueColor) {
        var g = new WidgetGroup(x, y, w, h);
        g.addWidget(new ImageWidget(0, 0, w, h, ToolTextures.card(theme, false)));
        g.addWidget(paint(0, 0, w, h, () -> (gfx, px, py) -> {
            int ty = py + (h - 8) / 2;
            String val = value.get();
            int valueW = Minecraft.getInstance().font.width(val);
            OriginalScreen.text(gfx, clip(label.getString(), w - valueW - 16), px + 5, ty, theme.textDim(), true);
            OriginalScreen.right(gfx, val, px + w - 5, ty,
                    valueColor != null ? valueColor.getAsInt() : theme.text());
        }));
        return g;
    }

    /** A full-width status strip at the bottom of the Operation tab (no scrolling cut-off). */
    public static WidgetGroup statusStrip(ToolTheme theme, int x, int y, int w, Supplier<String> left,
                                          IntSupplier leftColor, Supplier<String> right) {
        int h = 16;
        var g = new WidgetGroup(x, y, w, h);
        g.addWidget(new ImageWidget(0, 0, w, h, ToolTextures.display(theme)));
        g.addWidget(paint(0, 0, w, h, () -> (gfx, px, py) -> {
            String r = right == null ? "" : right.get();
            int rightW = r.isEmpty() ? 0 : Minecraft.getInstance().font.width(r) + 10;
            String clipped = clip(left.get(), w - 10 - rightW);
            OriginalScreen.text(gfx, clipped, px + 5, py + 4,
                    leftColor != null ? leftColor.getAsInt() : theme.text(), true);
            if (!r.isEmpty()) OriginalScreen.right(gfx, r, px + w - 5, py + 4, theme.textDim());
        }));
        return g;
    }

    /** Power toggle button styled with {@code SUCCESS} when enabled and {@code DANGER} when disabled. */
    public static Widget powerButton(ToolTheme theme, int x, int y, int w, int h, MegaMachine m) {
        IGuiTexture onIdle = ToolTextures.button(theme, ToolStyle.SUCCESS, ToolTextures.State.IDLE);
        IGuiTexture onHover = ToolTextures.button(theme, ToolStyle.SUCCESS, ToolTextures.State.HOVER);
        IGuiTexture offIdle = ToolTextures.button(theme, ToolStyle.DANGER, ToolTextures.State.IDLE);
        IGuiTexture offHover = ToolTextures.button(theme, ToolStyle.DANGER, ToolTextures.State.HOVER);
        var b = new ButtonWidget(x, y, w, h, IGuiTexture.EMPTY, c -> {
            if (!c.isRemote) m.setWorkingEnabled(!m.isWorkingEnabled());
        }) {

            @Override
            @OnlyIn(Dist.CLIENT)
            public void drawInBackground(GuiGraphics gfx, int mx, int my, float pt) {
                var p = getPosition();
                boolean on = m.isWorkingEnabled();
                boolean over = isMouseOverElement(mx, my);
                (on ? (over ? onHover : onIdle) : (over ? offHover : offIdle))
                        .draw(gfx, mx, my, p.x, p.y, w, h);
                String text = Component.translatable(on ? "typeomega.mega.ui.power_on" : "typeomega.mega.ui.power_off")
                        .getString();
                OriginalScreen.centre(gfx, text, p.x + w / 2, p.y + (h - 8) / 2,
                        on ? theme.success().text() : theme.danger().text());
            }
        };
        return b;
    }

    /** A horizontal progress bar with a dark track, coloured fill, and optional vertical marker. */
    public static void bar(GuiGraphics gfx, ToolTheme theme, int x, int y, int w, int h, double frac, int fill,
                           double markerFrac, int markerColor) {
        gfx.fill(x, y, x + w, y + h, theme.slot());
        gfx.fill(x, y, x + w, y + 1, theme.line());
        gfx.fill(x, y + h - 1, x + w, y + h, theme.line());
        gfx.fill(x, y, x + 1, y + h, theme.line());
        gfx.fill(x + w - 1, y, x + w, y + h, theme.line());
        int innerW = Math.max(0, w - 2);
        int fillW = (int) Math.round(Math.max(0, Math.min(1, frac)) * innerW);
        if (fillW > 0) gfx.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, fill);
        if (markerFrac >= 0 && markerFrac <= 1) {
            int mx = x + 1 + (int) Math.round(markerFrac * Math.max(0, innerW - 1));
            gfx.fill(mx, y - 1, mx + 1, y + h + 1, markerColor);
        }
    }

    /** Adds the integrated Field Manual tab (no fullscreen modal overlay). */
    public static void manualTab(ToolWindow window, String prefix, int lines, int perPage) {
        window.tab(Component.translatable("typeomega.mega.ui.tab.manual"),
                manualPage(window.theme(), window.pageWidth(), window.pageHeight(), prefix, lines, perPage));
    }

    /** The Field Manual as a page of {@code pw} x {@code ph}, paged by {@code perPage} lines. */
    public static WidgetGroup manualPage(ToolTheme theme, int pw, int ph, String prefix, int lines, int perPage) {
        int pages = Math.max(1, (lines + perPage - 1) / perPage);
        int[] page = { 0 };

        var root = new WidgetGroup(0, 0, pw, ph);
        var pane = pane(theme, 0, 0, pw, ph, Component.translatable(prefix + ".ui.manual_title"),
                () -> (page[0] + 1) + " / " + pages, () -> theme.textDim());
        pane.addWidget(paint(ToolControls.PANE_PAD, ToolControls.PANE_TOP, pw - 2 * ToolControls.PANE_PAD,
                ph - ToolControls.PANE_TOP - 24, () -> (gfx, px, py) -> {
                    var font = Minecraft.getInstance().font;
                    int ly = py + 2;
                    int maxW = pw - 2 * ToolControls.PANE_PAD - 8;
                    int start = page[0] * perPage, end = Math.min(lines, start + perPage);
                    for (int i = start; i < end; i++) {
                        String s = Component.translatable(prefix + ".ui.manual." + i).getString();
                        boolean formula = s.startsWith("="), heading = s.startsWith("#");
                        if (formula || heading) s = s.substring(1).trim();
                        var split = font.split(Component.literal(s), maxW);
                        if (formula) gfx.fill(px + 2, ly - 1, px + maxW + 6, ly + split.size() * 10 + 1,
                                theme.slot());
                        for (var line : split) {
                            if (ly > py + ph - ToolControls.PANE_TOP - 32) break;
                            gfx.drawString(font, line, px + 4, ly,
                                    formula ? 0xFF9FE8FF : heading ? theme.accentBright() : theme.text(), heading);
                            ly += 10;
                        }
                        ly += 4;
                    }
                }));
        pane.addWidget(ToolControls.button(theme, ToolStyle.NORMAL, pw / 2 - 48, ph - 20, 36, 15,
                Component.literal("<"), c -> page[0] = Math.max(0, page[0] - 1)));
        pane.addWidget(ToolControls.button(theme, ToolStyle.NORMAL, pw / 2 + 12, ph - 20, 36, 15,
                Component.literal(">"), c -> page[0] = Math.min(pages - 1, page[0] + 1)));
        root.addWidget(pane);
        return root;
    }

    /** A painted widget; the painter is made on first draw (see {@link LazyPainter}). */
    public static Widget paint(int x, int y, int w, int h, java.util.function.Supplier<Painter> painter) {
        return new OriginalScreen.Paint(x, y, w, h, new LazyPainter(painter));
    }

    /** Formats status badge: red when blocked or unformed, green when active. */
    public static String statusBadge(MegaMachine m, boolean active) {
        if (!m.isFormed()) return Component.translatable("typeomega.mega.ui.badge.unformed").getString();
        if (!m.isWorkingEnabled()) return Component.translatable("typeomega.mega.ui.badge.paused").getString();
        return Component.translatable(active ? "typeomega.mega.ui.badge.running" : "typeomega.mega.ui.badge.idle")
                .getString();
    }

    /** Clips a string with ellipsis so it never overflows its container. */
    public static String clip(String s, int maxWidth) {
        if (s == null || s.isEmpty() || maxWidth <= 8) return "";
        var font = Minecraft.getInstance().font;
        if (font.width(s) <= maxWidth) return s;
        String ell = "...";
        int ellW = font.width(ell);
        int len = s.length();
        while (len > 0 && font.width(s.substring(0, len)) + ellW > maxWidth) len--;
        return s.substring(0, len) + ell;
    }

    /** Linear ARGB blend between {@code a} (t=0) and {@code b} (t=1). */
    public static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = (int) Math.round(ar + (br - ar) * t);
        int g = (int) Math.round(ag + (bg - ag) * t);
        int bl = (int) Math.round(ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Reusable {@link PixelFrame} outline helper for custom sub-boxes. */
    public static IGuiTexture box(ToolTheme theme) {
        return PixelFrame.of(theme.slot(), theme.line());
    }
}
