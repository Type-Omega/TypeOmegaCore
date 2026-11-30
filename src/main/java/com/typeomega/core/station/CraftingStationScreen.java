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
 * The crafting table in the centre and, on its left, one panel with every container touching the station, each in
 * its own section, laid out by {@link StationLayout} as in the GTNH Tinkers' Construct station. The panel keeps its
 * width and scrolls when the containers do not fit.
 */
public class CraftingStationScreen extends AbstractContainerScreen<CraftingStationMenu> {

    private static final ResourceLocation CRAFTING = new ResourceLocation("textures/gui/container/crafting_table.png");
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int EMPTY_TEXT_WIDTH = 140;

    private StationLayout.Layout layout;
    private int scroll;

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
        if (!menu.sides().isEmpty()) {
            // The dump button sits left of the grid, where the GTNH station keeps its grid buttons.
            addRenderableWidget(Button.builder(Component.literal("⇓"), b -> click(CraftingStationMenu.BUTTON_DUMP))
                    .bounds(leftPos + 8, topPos + 53, 16, 16)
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

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null && menu.clickMenuButton(minecraft.player, id)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    /** Lays out every container and places its slots; the ones scrolled away are hidden. */
    private void relayout() {
        var sides = menu.sides();
        if (sides.isEmpty()) {
            layout = null;
            return;
        }
        int[] counts = new int[sides.size()];
        for (int s = 0; s < counts.length; s++) counts[s] = sides.get(s).slots();
        layout = StationLayout.of(width, height, counts);
        scroll = Math.max(0, Math.min(scroll, layout.scrollMax()));
        for (Slot slot : menu.slots) {
            if (!(slot instanceof CraftingStationMenu.SideSlot side)) continue;
            int[] at = layout.position(side.sideIndex(), slot.getSlotIndex(), scroll);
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

    private boolean insidePanel(double mouseX, double mouseY) {
        return layout != null && mouseX >= leftPos + layout.x() &&
                mouseX < leftPos + layout.x() + StationLayout.PANEL_WIDTH && mouseY >= topPos + layout.y() &&
                mouseY < topPos + layout.y() + layout.height();
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return !insidePanel(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        if (layout == null) {
            drawPanel(graphics, -EMPTY_TEXT_WIDTH - 16 - StationLayout.GAP, 0, EMPTY_TEXT_WIDTH + 16, 80);
        } else {
            drawPanel(graphics, layout.x(), layout.y(), StationLayout.PANEL_WIDTH, layout.height());
            drawSections(graphics);
        }
        graphics.blit(CRAFTING, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    private void drawSections(GuiGraphics graphics) {
        var sides = menu.sides();
        for (int i = 0; i < layout.lines().size(); i++) {
            Integer y = layout.lineY(i, scroll);
            if (y == null) continue;
            var line = layout.lines().get(i);
            int x = leftPos + layout.x() + StationLayout.BORDER;
            if (line.header()) {
                if (i > scroll) graphics.fill(x, topPos + y, x + StationLayout.COLUMNS * StationLayout.SLOT,
                        topPos + y + 1, 0xFF8B8B8B);
                continue;
            }
            int count = Math.min(StationLayout.COLUMNS, sides.get(line.side()).slots() - line.firstSlot());
            for (int c = 0; c < count; c++) {
                graphics.blit(CHEST, x + c * StationLayout.SLOT, topPos + y, 7, 17, StationLayout.SLOT,
                        StationLayout.SLOT);
            }
        }
        if (layout.scrollMax() > 0) {
            int trackX = leftPos + layout.x() + StationLayout.PANEL_WIDTH - 5;
            int trackTop = topPos + layout.y() + StationLayout.BORDER;
            int trackHeight = layout.height() - StationLayout.BORDER * 2;
            graphics.fill(trackX, trackTop, trackX + 3, trackTop + trackHeight, 0xFF8B8B8B);
            int knob = Math.max(8, trackHeight * layout.visible() / layout.lines().size());
            int knobY = trackTop + (trackHeight - knob) * scroll / layout.scrollMax();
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
        if (layout == null) {
            graphics.drawWordWrap(font, Component.translatable("typeomega.crafting_station.empty"),
                    -EMPTY_TEXT_WIDTH - 8 - StationLayout.GAP, 8, EMPTY_TEXT_WIDTH, 0x404040);
            return;
        }
        var sides = menu.sides();
        int width = StationLayout.COLUMNS * StationLayout.SLOT;
        for (int i = 0; i < layout.lines().size(); i++) {
            var line = layout.lines().get(i);
            Integer y = layout.lineY(i, scroll);
            if (!line.header() || y == null) continue;
            String label = font.plainSubstrByWidth(sideName(sides.get(line.side())).getString(), width - 4);
            graphics.drawString(font, label, layout.x() + StationLayout.BORDER + 1, y + 2, 0x404040, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
