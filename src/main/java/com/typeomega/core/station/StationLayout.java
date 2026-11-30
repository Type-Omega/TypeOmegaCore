package com.typeomega.core.station;

/**
 * Where the container slots of the Crafting Station go on screen, after the layout of the GTNH Tinkers' Construct
 * station (GTNewHorizons/TinkersConstruct, CraftingStationGui, LGPL-3.0; original code by SlimeKnights, MIT).
 * <p>
 * EN: The crafting table stays centred. A container of up to 60 slots gets the classic six-column panel on its left.
 * A bigger one widens the panel into the free space; if it still does not fit, the panel also runs over the top of
 * the crafting table (the "L" of GTNH), and only then does the lower part scroll.
 * <p>
 * PT: A mesa de crafting fica no centro. Um contêiner de até 60 slots ganha o painel clássico de seis colunas à
 * esquerda. Um maior alarga o painel no espaço livre; se ainda não couber, o painel passa também por cima da mesa (o
 * "L" do GTNH), e só então a parte de baixo rola.
 * <p>
 * ZH: 合成台保持居中。不超过 60 格的容器在左侧使用经典的六列面板。更大的容器会向空闲空间加宽面板；仍放不下时，
 * 面板还会延伸到合成台上方（GTNH 的“L”形），之后下半部分才会滚动。
 * <p>
 * All coordinates are relative to the crafting table's top-left corner. Plain arithmetic, so a GameTest can check it.
 */
public final class StationLayout {

    public static final int SLOT = 18;
    public static final int BORDER = 7;
    public static final int HEADER = 12;
    public static final int CRAFT_WIDTH = 176;
    public static final int CRAFT_HEIGHT = 166;
    static final int CLASSIC_COLUMNS = 6;
    static final int CLASSIC_SLOTS = CLASSIC_COLUMNS * 10;
    static final int MIN_COLUMNS = 5;
    static final int MAX_TOP_ROWS = 7;
    static final int SEPARATOR = 4;
    static final int MARGIN = 4;

    /** A drawn panel: its box and the slot grid inside it. */
    public record Panel(int x, int y, int width, int height, int columns, int rows, int header) {

        public int slotX(int column) {
            return x + BORDER + column * SLOT;
        }

        public int slotY(int row) {
            return y + BORDER + header + row * SLOT;
        }
    }

    /** {@code top} is null without the "L"; {@code scrollRows} is how many lower rows are hidden. */
    public record Layout(Panel lower, Panel top, int scrollRows) {

        public int topCapacity() {
            return top == null ? 0 : top.columns() * top.rows();
        }

        /**
         * Position of slot {@code index} with the lower part scrolled by {@code scroll} rows, as {x, y}, or null
         * when it is scrolled out of view.
         */
        public int[] position(int index, int scroll) {
            int cap = topCapacity();
            if (index < cap) {
                return new int[] { top.slotX(index % top.columns()), top.slotY(index / top.columns()) };
            }
            int i = index - cap;
            int row = i / lower.columns() - scroll;
            if (row < 0 || row >= lower.rows()) return null;
            return new int[] { lower.slotX(i % lower.columns()), lower.slotY(row) };
        }
    }

    private StationLayout() {}

    /**
     * @param screenWidth  screen width in GUI pixels
     * @param screenHeight screen height in GUI pixels
     * @param slots        slots of the selected container
     */
    public static Layout of(int screenWidth, int screenHeight, int slots) {
        int craftLeft = (screenWidth - CRAFT_WIDTH) / 2;
        int craftTop = (screenHeight - CRAFT_HEIGHT) / 2;
        int maxColumns = Math.max(MIN_COLUMNS, (craftLeft - MARGIN - BORDER * 2) / SLOT);
        int columns = slots <= CLASSIC_SLOTS ? Math.min(CLASSIC_COLUMNS, maxColumns) : maxColumns;
        int width = columns * SLOT + BORDER * 2;
        int rows = Math.max(1, ceilDiv(slots, columns));

        // The panel's own height, kept inside the screen and level with the crafting table when it can be.
        int maxLowerRows = Math.max(1, (screenHeight - MARGIN * 2 - BORDER * 2 - HEADER) / SLOT);
        if (rows <= maxLowerRows) {
            int height = rows * SLOT + BORDER * 2 + HEADER;
            int y = Math.max(MARGIN, Math.min(craftTop, screenHeight - MARGIN - height)) - craftTop;
            return new Layout(new Panel(-width, y, width, height, columns, rows, HEADER), null, 0);
        }

        // The "L": a band over the crafting table as wide as both, then the column below it.
        int topWidth = width + CRAFT_WIDTH;
        int topColumns = (topWidth - BORDER * 2) / SLOT;
        int topRows = Math.min(MAX_TOP_ROWS, Math.max(0, (craftTop - MARGIN - BORDER * 2 - HEADER) / SLOT));
        if (topRows == 0) return scrolling(screenHeight, craftTop, width, columns, rows, maxLowerRows);
        int topHeight = topRows * SLOT + BORDER * 2 + HEADER;
        Panel top = new Panel(-width, MARGIN - craftTop, topWidth, topHeight, topColumns, topRows, HEADER);
        int lowerY = top.y() + topHeight + SEPARATOR;
        int lowerRowsFit = Math.max(1, (screenHeight - MARGIN - craftTop - lowerY - BORDER * 2) / SLOT);
        int left = Math.max(0, slots - topColumns * topRows);
        int lowerRows = Math.max(1, ceilDiv(left, columns));
        int shown = Math.min(lowerRows, lowerRowsFit);
        Panel lower = new Panel(-width, lowerY, width, shown * SLOT + BORDER * 2, columns, shown, 0);
        return new Layout(lower, top, lowerRows - shown);
    }

    private static Layout scrolling(int screenHeight, int craftTop, int width, int columns, int rows, int maxRows) {
        int height = maxRows * SLOT + BORDER * 2 + HEADER;
        int y = Math.max(MARGIN, (screenHeight - height) / 2) - craftTop;
        return new Layout(new Panel(-width, y, width, height, columns, maxRows, HEADER), null, rows - maxRows);
    }

    static int ceilDiv(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }
}
