package com.typeomega.core.station;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mixin.client.SlotAccessor;

/**
 * The Crafting Station screen as in the GTNH Tinkers' Construct station: the crafting table centred and the
 * containers touching the station as one panel on its left, laid out by {@link StationLayout} (six columns, a wider
 * panel or an L over the table for big ones, scrolling last) and drawn with the Tinkers' panel art
 * ({@code station_generic.png}, SlimeKnights, MIT).
 */
public class CraftingStationScreen extends AbstractContainerScreen<CraftingStationMenu> {

    private static final ResourceLocation CRAFTING = new ResourceLocation("textures/gui/container/crafting_table.png");
    private static final ResourceLocation ART = TypeOmegaMod.id("textures/gui/station_generic.png");
    private static final int T = 64;
    private static final int B = StationLayout.BORDER;
    private static final int EMPTY_TEXT_WIDTH = 140;

    private StationLayout.Layout layout;
    private int scroll;
    private boolean draggingSlider;
    private int[] firstIndex = new int[0];

    public CraftingStationScreen(CraftingStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = StationLayout.CRAFT_WIDTH;
        this.imageHeight = StationLayout.CRAFT_HEIGHT;
        this.titleLabelX = 29;
        this.titleLabelY = 4;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        if (!menu.sides().isEmpty()) {
            // Where GTNH puts its dump button: the top right corner of the crafting table.
            addRenderableWidget(Button.builder(Component.literal("⇓"), b -> click(CraftingStationMenu.BUTTON_DUMP))
                    .bounds(leftPos + 161, topPos + 5, 11, 11)
                    .tooltip(Tooltip.create(Component.translatable("typeomega.crafting_station.dump")))
                    .build());
        }
        relayout();
    }

    /** The name a player knows a container by: its item's name (a block name can carry unfilled arguments). */
    static Component sideName(StationSides.Side side) {
        Component name = side.icon().isEmpty() ? side.name() : side.icon().getHoverName();
        return Component.translatable("typeomega.crafting_station.tab", name,
                Component.translatable("typeomega.crafting_station.side." + side.direction().getName()));
    }

    private Component header() {
        MutableComponent all = Component.empty();
        var sides = menu.sides();
        for (int i = 0; i < sides.size(); i++) {
            if (i > 0) all.append(" + ");
            all.append(sideName(sides.get(i)));
        }
        return all;
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null && menu.clickMenuButton(minecraft.player, id)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    /** The containers are one sequence of slots, in side order; places them and hides the scrolled ones. */
    private void relayout() {
        var sides = menu.sides();
        if (sides.isEmpty()) {
            layout = null;
            return;
        }
        firstIndex = new int[sides.size()];
        int total = 0;
        for (int s = 0; s < sides.size(); s++) {
            firstIndex[s] = total;
            total += sides.get(s).slots();
        }
        layout = StationLayout.of(width, height, total);
        scroll = Math.max(0, Math.min(scroll, layout.scrollMax()));
        for (Slot slot : menu.slots) {
            if (!(slot instanceof CraftingStationMenu.SideSlot side)) continue;
            int[] at = layout.position(firstIndex[side.sideIndex()] + slot.getSlotIndex(), scroll);
            side.setShown(at != null);
            var accessor = (SlotAccessor) slot;
            accessor.typeomega$setX(at == null ? -10_000 : at[0] + 1);
            accessor.typeomega$setY(at == null ? -10_000 : at[1] + 1);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (layout != null && layout.scrollMax() > 0 && insidePanel(mouseX, mouseY)) {
            scroll = Math.max(0, Math.min(layout.scrollMax(), scroll - (int) Math.signum(delta)));
            relayout();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    /** Slider track on screen: x, y, height; null when the panel does not scroll. */
    private int @org.jetbrains.annotations.Nullable [] sliderRect() {
        var l = layout;
        if (l == null || !l.scrolling()) return null;
        int sy = topPos + l.top() + B + StationLayout.HEADER;
        if (l.lShaped()) sy += l.overhangRows() * StationLayout.SLOT + l.separator();
        return new int[] { leftPos + l.left() + B + l.columns() * StationLayout.SLOT, sy,
                l.visibleRows() * StationLayout.SLOT };
    }

    private void dragSlider(double mouseY) {
        int[] r = sliderRect();
        if (r == null) return;
        double t = (mouseY - r[1] - 8) / Math.max(1, r[2] - 17);
        scroll = (int) Math.round(Math.max(0, Math.min(1, t)) * layout.scrollMax());
        relayout();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int[] r = sliderRect();
        if (button == 0 && r != null && mouseX >= r[0] && mouseX < r[0] + StationLayout.SLIDER && mouseY >= r[1] &&
                mouseY < r[1] + r[2]) {
            draggingSlider = true;
            dragSlider(mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingSlider) {
            dragSlider(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider && button == 0) {
            draggingSlider = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean insidePanel(double mouseX, double mouseY) {
        if (layout == null) return false;
        double x = mouseX - leftPos, y = mouseY - topPos;
        boolean top = x >= layout.left() && x < layout.left() + layout.panelWidth() && y >= layout.top() &&
                y < (layout.lShaped() ? layout.lowerTop() : layout.top() + layout.panelHeight());
        boolean lower = x >= layout.left() && x < layout.left() + layout.lowerWidth() && y >= layout.top() &&
                y < layout.top() + layout.panelHeight();
        return top || lower;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return !insidePanel(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        if (layout == null) {
            border(g, leftPos - EMPTY_TEXT_WIDTH - 16, topPos, EMPTY_TEXT_WIDTH + 16, 80);
        } else {
            drawPanel(g);
        }
        g.blit(CRAFTING, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    private void drawPanel(GuiGraphics g) {
        var l = layout;
        int x = leftPos + l.left(), y = topPos + l.top();
        if (!l.lShaped()) {
            border(g, x, y, l.panelWidth(), l.panelHeight());
        } else {
            int elbow = topPos + l.lowerTop();
            // Top band, then the lower column joined to it: the GTNH L with its concave corner.
            border(g, x, y, l.panelWidth(), elbow - y + B);
            border(g, x, elbow - B, l.lowerWidth(), y + l.panelHeight() - elbow + B);
            g.fill(x + B, elbow - B, x + l.lowerWidth() - B, elbow + B, 0xFFC6C6C6);
            g.fill(x + 2, elbow - B, x + B, elbow + B, 0xFFC6C6C6);
            g.fill(x + l.lowerWidth() - B, elbow - B, x + l.lowerWidth() - 3, elbow - 3, 0xFFC6C6C6);
        }
        int titleWidth = (l.lShaped() ? l.topColumns() : l.columns()) * StationLayout.SLOT;
        g.blit(ART, x + B, y + B, titleWidth, StationLayout.HEADER, 25, 7, 18, 10, T, T);
        int sx = x + B, sy = y + B + StationLayout.HEADER;
        if (l.lShaped()) {
            slotRows(g, sx, sy, l.topColumns(), Math.min(l.slots(), l.topCapacity()));
            sy += l.overhangRows() * StationLayout.SLOT + l.separator();
            if (l.separator() > 0) g.fill(sx, sy - 3, sx + l.columns() * StationLayout.SLOT, sy - 2, 0xFF8B8B8B);
        }
        int first = (l.lShaped() ? l.topCapacity() : 0) + scroll * l.columns();
        int count = Math.max(0, Math.min(l.slots() - first, l.visibleRows() * l.columns()));
        slotRows(g, sx, sy, l.columns(), count);
        int[] r = sliderRect();
        if (r != null) slider(g, r[0], r[1], r[2]);
    }

    /** Slot backgrounds row by row; the rest of the last row is drawn as empty panel, as GTNH does. */
    private void slotRows(GuiGraphics g, int x, int y, int columns, int count) {
        for (int i = 0; i < count; i++) {
            g.blit(ART, x + (i % columns) * StationLayout.SLOT, y + (i / columns) * StationLayout.SLOT, 7, 7,
                    StationLayout.SLOT, StationLayout.SLOT, T, T);
        }
    }

    private void slider(GuiGraphics g, int x, int y, int height) {
        g.blit(ART, x, y, 43, 7, StationLayout.SLIDER, 1, T, T);
        g.blit(ART, x, y + 1, StationLayout.SLIDER, height - 2, 43, 8, 12, 30, T, T);
        g.blit(ART, x, y + height - 1, 43, 38, StationLayout.SLIDER, 1, T, T);
        int knobY = y + 1 + (height - 17) * scroll / Math.max(1, layout.scrollMax());
        g.blit(ART, x + 1, knobY, 7, 25, 10, 15, T, T);
    }

    /** A nine-part border from the Tinkers' panel art, stretched to the size. */
    private void border(GuiGraphics g, int x, int y, int w, int h) {
        int mw = w - B * 2, mh = h - B * 2;
        g.blit(ART, x, y, 0, 0, B, B, T, T);
        g.blit(ART, x + B, y, mw, B, B, 0, T - B * 2, B, T, T);
        g.blit(ART, x + w - B, y, T - B, 0, B, B, T, T);
        g.blit(ART, x, y + B, B, mh, 0, B, B, T - B * 2, T, T);
        g.blit(ART, x + B, y + B, mw, mh, B, B, 1, 1, T, T);
        g.fill(x + B, y + B, x + w - B, y + h - B, 0xFFC6C6C6);
        g.blit(ART, x + w - B, y + B, B, mh, T - B, B, B, T - B * 2, T, T);
        g.blit(ART, x, y + h - B, 0, T - B, B, B, T, T);
        g.blit(ART, x + B, y + h - B, mw, B, B, T - B, T - B * 2, B, T, T);
        g.blit(ART, x + w - B, y + h - B, T - B, T - B, B, B, T, T);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        if (layout == null) {
            graphics.drawWordWrap(font, Component.translatable("typeomega.crafting_station.empty"),
                    -EMPTY_TEXT_WIDTH - 8, 8, EMPTY_TEXT_WIDTH, 0x404040);
            return;
        }
        int width = (layout.lShaped() ? layout.topColumns() : layout.columns()) * StationLayout.SLOT;
        String label = font.plainSubstrByWidth(header().getString(), width - 4);
        graphics.drawString(font, label, layout.left() + B + 2, layout.top() + B + 1, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
