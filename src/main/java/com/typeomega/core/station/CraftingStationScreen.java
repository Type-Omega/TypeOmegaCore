package com.typeomega.core.station;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import com.typeomega.core.mixin.client.SlotAccessor;

/**
 * The crafting table in the centre and the selected container beside it, laid out by {@link StationLayout} as in the
 * GTNH Tinkers' Construct station: a panel that grows with the container, runs over the table when it must, and
 * scrolls only as a last resort. One tab per container, to the right of the table.
 */
public class CraftingStationScreen extends AbstractContainerScreen<CraftingStationMenu> {

    private static final ResourceLocation CRAFTING = new ResourceLocation("textures/gui/container/crafting_table.png");
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int EMPTY_TEXT_WIDTH = 140;

    private StationLayout.Layout layout;
    private int scroll;
    private int laidOutTab = -1;

    public CraftingStationScreen(CraftingStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = StationLayout.CRAFT_WIDTH;
        this.imageHeight = StationLayout.CRAFT_HEIGHT;
        this.titleLabelX = 29;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        var sides = menu.sides();
        for (int i = 0; i < sides.size(); i++) {
            int index = i;
            var side = sides.get(i);
            addRenderableWidget(Button.builder(Component.empty(), b -> click(index))
                    .bounds(leftPos + imageWidth + 2, topPos + i * 24, 22, 22)
                    .tooltip(Tooltip.create(tabName(side)))
                    .build());
        }
        if (!sides.isEmpty()) {
            addRenderableWidget(Button.builder(Component.literal("⇓"), b -> click(CraftingStationMenu.BUTTON_DUMP))
                    .bounds(leftPos + 158, topPos + 4, 12, 12)
                    .tooltip(Tooltip.create(Component.translatable("typeomega.crafting_station.dump")))
                    .build());
        }
        laidOutTab = -1;
        relayout();
    }

    private static Component tabName(StationSides.Side side) {
        return Component.translatable("typeomega.crafting_station.tab", side.name(),
                Component.translatable("typeomega.crafting_station.side." + side.direction().getName()));
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null && menu.clickMenuButton(minecraft.player, id)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private int selected() {
        return Math.min(menu.selectedTab(), Math.max(0, menu.sides().size() - 1));
    }

    /** Lays out the selected container and places its slots; the others stay inactive on their own tabs. */
    private void relayout() {
        var sides = menu.sides();
        if (sides.isEmpty()) {
            layout = null;
            return;
        }
        int tab = selected();
        if (tab != laidOutTab) {
            scroll = 0;
            laidOutTab = tab;
        }
        layout = StationLayout.of(width, height, sides.get(tab).slots());
        scroll = Math.max(0, Math.min(scroll, layout.scrollRows()));
        for (Slot slot : menu.slots) {
            if (!(slot instanceof CraftingStationMenu.SideSlot side) || side.sideIndex() != tab) continue;
            int[] at = layout.position(slot.getSlotIndex(), scroll);
            side.setShown(at != null);
            var accessor = (SlotAccessor) slot;
            accessor.typeomega$setX(at == null ? -10_000 : at[0] + 1);
            accessor.typeomega$setY(at == null ? -10_000 : at[1] + 1);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (selected() != laidOutTab) relayout();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (layout != null && layout.scrollRows() > 0 && inside(layout.lower(), mouseX, mouseY)) {
            scroll = Math.max(0, Math.min(layout.scrollRows(), scroll - (int) Math.signum(delta)));
            relayout();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private boolean inside(StationLayout.Panel panel, double mouseX, double mouseY) {
        return panel != null && mouseX >= leftPos + panel.x() && mouseX < leftPos + panel.x() + panel.width() &&
                mouseY >= topPos + panel.y() && mouseY < topPos + panel.y() + panel.height();
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        if (layout != null && (inside(layout.lower(), mouseX, mouseY) || inside(layout.top(), mouseX, mouseY))) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        if (layout == null) {
            drawPanel(graphics, -EMPTY_TEXT_WIDTH - 16, 0, EMPTY_TEXT_WIDTH + 16, 80);
        } else {
            drawPanelWithSlots(graphics, layout.lower(), slotsIn(layout, false));
            if (layout.top() != null) drawPanelWithSlots(graphics, layout.top(), slotsIn(layout, true));
        }
        graphics.blit(CRAFTING, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    /** How many slot backgrounds the panel shows: the container may not fill its last row. */
    private int slotsIn(StationLayout.Layout l, boolean top) {
        int total = menu.sides().get(selected()).slots();
        int cap = l.topCapacity();
        if (top) return Math.min(total, cap);
        int lower = Math.max(0, total - cap - scroll * l.lower().columns());
        return Math.min(lower, l.lower().columns() * l.lower().rows());
    }

    private void drawPanelWithSlots(GuiGraphics graphics, StationLayout.Panel panel, int slots) {
        drawPanel(graphics, panel.x(), panel.y(), panel.width(), panel.height());
        for (int i = 0; i < slots; i++) {
            graphics.blit(CHEST, leftPos + panel.slotX(i % panel.columns()), topPos + panel.slotY(i / panel.columns()),
                    7, 17, StationLayout.SLOT, StationLayout.SLOT);
        }
        if (panel == layout.lower() && layout.scrollRows() > 0) {
            int trackX = leftPos + panel.x() + panel.width() - 5;
            int trackTop = topPos + panel.slotY(0);
            int trackHeight = panel.rows() * StationLayout.SLOT;
            graphics.fill(trackX, trackTop, trackX + 3, trackTop + trackHeight, 0xFF8B8B8B);
            int knob = Math.max(8, trackHeight * panel.rows() / (panel.rows() + layout.scrollRows()));
            int knobY = trackTop + (trackHeight - knob) * scroll / layout.scrollRows();
            graphics.fill(trackX, knobY, trackX + 3, knobY + knob, 0xFFFFFFFF);
        }
    }

    /** A vanilla-looking panel: light grey body, white top-left edge, dark bottom-right edge, black outline. */
    private void drawPanel(GuiGraphics graphics, int x, int y, int w, int h) {
        int x0 = leftPos + x, y0 = topPos + y, x1 = x0 + w, y1 = y0 + h;
        graphics.fill(x0 + 1, y0, x1 - 1, y1, 0xFF000000);
        graphics.fill(x0, y0 + 1, x1, y1 - 1, 0xFF000000);
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0xFFC6C6C6);
        graphics.fill(x0 + 1, y0 + 1, x1 - 2, y0 + 3, 0xFFFFFFFF);
        graphics.fill(x0 + 1, y0 + 1, x0 + 3, y1 - 2, 0xFFFFFFFF);
        graphics.fill(x0 + 2, y1 - 3, x1 - 1, y1 - 1, 0xFF555555);
        graphics.fill(x1 - 3, y0 + 2, x1 - 1, y1 - 1, 0xFF555555);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        var sides = menu.sides();
        if (layout == null) {
            graphics.drawWordWrap(font, Component.translatable("typeomega.crafting_station.empty"),
                    -EMPTY_TEXT_WIDTH - 8, 8, EMPTY_TEXT_WIDTH, 0x404040);
            return;
        }
        StationLayout.Panel header = layout.top() != null ? layout.top() : layout.lower();
        String label = font.plainSubstrByWidth(tabName(sides.get(selected())).getString(), header.width() - 16);
        graphics.drawString(font, label, header.x() + StationLayout.BORDER + 1, header.y() + 6, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        var sides = menu.sides();
        for (int i = 0; i < sides.size(); i++) {
            int tx = leftPos + imageWidth + 5;
            int ty = topPos + i * 24 + 3;
            graphics.renderItem(sides.get(i).icon(), tx, ty);
            if (i == selected()) graphics.fill(tx - 3, ty - 3, tx - 1, ty + 19, 0xFF55FF55);
        }
        renderTooltip(graphics, mouseX, mouseY);
    }
}
