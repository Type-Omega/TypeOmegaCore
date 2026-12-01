package com.typeomega.core.station;

/**
 * Where the container slots of the Crafting Station go on screen: a port of the chest layout of the GTNH Tinkers'
 * Construct station (GTNewHorizons/TinkersConstruct, CraftingStationGui: selectChestLayout, createRectangularLayout,
 * createLShapedLayout and their scoring; LGPL-3.0, original code by SlimeKnights under MIT).
 * <p>
 * EN: Up to 60 slots keep the classic six columns. A bigger container gets the GTNH shape: a 15 x 3 band over the
 * crafting table and the rest in six columns on the left, scrolling when it does not fit. The containers touching
 * the station are one sequence of slots, the way GTNH joins the two halves of a double chest.
 * <p>
 * PT: Até 60 slots ficam nas seis colunas clássicas. Um contêiner maior ganha a forma do GTNH: uma faixa de 15 x 3
 * por cima da mesa e o resto em seis colunas à esquerda, rolando quando não cabe. Os contêineres encostados na
 * estação são uma sequência só de slots, como o GTNH junta as duas metades de um baú duplo.
 * <p>
 * ZH: 不超过 60 格时保持经典的六列。更大的容器采用 GTNH 的形状：合成台上方 15 x 3 的横条，其余在左侧六列中，
 * 放不下时滚动。贴着合成站的多个容器合为一个槽位序列，就像 GTNH 合并大箱子的两半。
 * <p>
 * Coordinates are relative to the crafting table's top-left corner, which stays centred on the screen.
 */
public final class StationLayout {

    public static final int SLOT = 18;
    public static final int BORDER = 7;
    public static final int HEADER = 10;
    public static final int SLIDER = 12;
    public static final int CRAFT_WIDTH = 176;
    public static final int CRAFT_HEIGHT = 166;
    static final int DEFAULT_COLUMNS = 6;
    static final int CLASSIC_MAX_ROWS = 10;
    static final int TOP_COLUMNS = 15;
    static final int TOP_ROWS = 3;
    static final int VERTICAL_MARGIN = 12;
    static final int SEPARATOR = 4;

    /**
     * @param left       panel left; {@code top} its top
     * @param panelWidth width of the panel (the top band's width for an L), {@code lowerWidth} of its lower part
     */
    public record Layout(boolean lShaped, boolean scrolling, int columns, int topColumns, int topCapacity,
                         int overhangRows, int separator, int visibleRows, int totalRows, int panelWidth,
                         int lowerWidth, int panelHeight, int left, int top, int slots, double score, boolean fits,
                         int unused, int visibleCapacity) {

        public int scrollMax() {
            return scrolling ? Math.max(0, totalRows - visibleRows) : 0;
        }

        /** {x, y} of slot {@code index} (slot backgrounds start one pixel earlier), or null when scrolled away. */
        public int[] position(int index, int scroll) {
            int x = left + BORDER, y = top + BORDER + HEADER;
            int first = scrolling ? (lShaped ? topCapacity : 0) + scroll * columns : 0;
            int last = scrolling ? Math.min(slots, first + visibleRows * columns) : slots;
            if (!lShaped) {
                if (index < first || index >= last) return null;
                int o = index - first;
                return new int[] { x + (o % columns) * SLOT, y + (o / columns) * SLOT };
            }
            if (index < topCapacity) {
                return new int[] { x + (index % topColumns) * SLOT, y + (index / topColumns) * SLOT };
            }
            if (scrolling && (index < first || index >= last)) return null;
            int o = index - (scrolling ? first : topCapacity);
            return new int[] { x + (o % columns) * SLOT, y + (overhangRows + o / columns) * SLOT + separator };
        }

        /** Y where the lower part starts (the elbow of the L), relative to the table. */
        public int lowerTop() {
            return top + BORDER + HEADER + overhangRows * SLOT + separator;
        }
    }

    private StationLayout() {}

    public static Layout of(int screenWidth, int screenHeight, int slots) {
        int craftTop = (screenHeight - CRAFT_HEIGHT) / 2;
        int availableHeight = Math.max(1, screenHeight - VERTICAL_MARGIN * 2);
        var g = new Geometry(screenHeight, craftTop, slots);
        int maxVisibleRows = Math.max(1, (availableHeight - HEADER - BORDER * 2) / SLOT);
        // EN: As in GTNH: the left panel never grows past six columns; a big container gets a top band of 15 x 3
        // over the table and the rest scrolls in the six columns.
        // PT: Como no GTNH: o painel da esquerda nunca passa de seis colunas; um contêiner grande ganha uma faixa de
        // 15 x 3 por cima da mesa e o resto rola nas seis colunas.
        // ZH: 与 GTNH 相同：左侧面板最多六列；大容器在合成台上方有 15 x 3 的横条，其余在六列中滚动。
        if (slots <= DEFAULT_COLUMNS * CLASSIC_MAX_ROWS) {
            Layout plain = g.rectangle(DEFAULT_COLUMNS, ceilDiv(slots, DEFAULT_COLUMNS), false, Integer.MAX_VALUE,
                    Integer.MAX_VALUE);
            if (plain.fits()) return plain;
            return g.rectangle(DEFAULT_COLUMNS, maxVisibleRows, true, Integer.MAX_VALUE, Integer.MAX_VALUE);
        }
        int lowerRoom = (screenHeight - VERTICAL_MARGIN - craftTop - BORDER) / SLOT;
        int remaining = slots - TOP_COLUMNS * TOP_ROWS;
        int lowerRows = Math.max(1, Math.min(ceilDiv(remaining, DEFAULT_COLUMNS), lowerRoom));
        boolean scrolling = lowerRows < ceilDiv(remaining, DEFAULT_COLUMNS);
        Layout band = g.lShape(DEFAULT_COLUMNS, TOP_COLUMNS, TOP_ROWS, lowerRows, scrolling, Integer.MAX_VALUE,
                Integer.MAX_VALUE);
        if (band != null && band.fits()) return band;
        return g.rectangle(DEFAULT_COLUMNS, maxVisibleRows, true, Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    /** The shapes of GTNH's createRectangularLayout and createLShapedLayout, placed for one screen. */
    private record Geometry(int screenHeight, int craftTop, int slots) {

        Layout rectangle(int columns, int visibleRows, boolean scrolling, int availableWidth, int availableHeight) {
            int panelWidth = columns * SLOT + BORDER * 2 + (scrolling ? SLIDER : 0);
            int panelHeight = visibleRows * SLOT + HEADER + BORDER * 2;
            int combinedWidth = panelWidth + CRAFT_WIDTH;
            int combinedHeight = Math.max(panelHeight, CRAFT_HEIGHT);
            int chestTopOffset = (combinedHeight - panelHeight) / 2;
            int craftingTopOffset = (combinedHeight - CRAFT_HEIGHT) / 2;
            int visibleCapacity = columns * visibleRows;
            return new Layout(false, scrolling, columns, columns, 0, 0, 0, visibleRows, ceilDiv(slots, columns),
                    panelWidth, panelWidth, panelHeight, -panelWidth, chestTopOffset - craftingTopOffset, slots,
                    score(combinedWidth, combinedHeight, availableWidth, availableHeight),
                    combinedWidth <= availableWidth && fits(combinedHeight, craftingTopOffset),
                    Math.max(0, visibleCapacity - slots), visibleCapacity);
        }

        Layout lShape(int columns, int topColumns, int overhangRows, int visibleLowerRows, boolean scrolling,
                      int availableWidth, int availableHeight) {
            int topCapacity = topColumns * overhangRows;
            int remaining = slots - topCapacity;
            if (remaining <= 0) return null;
            int totalLowerRows = ceilDiv(remaining, columns);
            if (!scrolling) visibleLowerRows = totalLowerRows;
            int separator = scrolling ? SEPARATOR : 0;
            int panelWidth = topColumns * SLOT + BORDER * 2;
            int lowerWidth = columns * SLOT + BORDER * 2 + (scrolling ? SLIDER : 0);
            int panelHeight = (overhangRows + visibleLowerRows) * SLOT + separator + HEADER + BORDER * 2;
            int craftingTopOffset = BORDER + HEADER + overhangRows * SLOT + separator + BORDER;
            int combinedWidth = Math.max(panelWidth, lowerWidth + CRAFT_WIDTH);
            int combinedHeight = Math.max(panelHeight, craftingTopOffset + CRAFT_HEIGHT);
            int visibleCapacity = topCapacity + visibleLowerRows * columns;
            return new Layout(true, scrolling, columns, topColumns, topCapacity, overhangRows, separator,
                    visibleLowerRows, totalLowerRows, panelWidth, lowerWidth, panelHeight, -lowerWidth,
                    -craftingTopOffset, slots, score(combinedWidth, combinedHeight, availableWidth, availableHeight),
                    combinedWidth <= availableWidth && fits(combinedHeight, craftingTopOffset),
                    scrolling ? 0 : visibleCapacity - slots, visibleCapacity);
        }

        private boolean fits(int combinedHeight, int craftingTopOffset) {
            int combinedTop = craftTop - craftingTopOffset;
            return combinedTop >= VERTICAL_MARGIN && combinedTop + combinedHeight <= screenHeight - VERTICAL_MARGIN;
        }
    }

    private static double score(int width, int height, int availableWidth, int availableHeight) {
        return Math.max((double) width / availableWidth, (double) height / availableHeight);
    }

    static int ceilDiv(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }
}
