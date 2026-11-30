package com.typeomega.core.station;

/**
 * Where the container slots of the Crafting Station go on screen: a port of the chest layout of the GTNH Tinkers'
 * Construct station (GTNewHorizons/TinkersConstruct, CraftingStationGui: selectChestLayout, createRectangularLayout,
 * createLShapedLayout and their scoring; LGPL-3.0, original code by SlimeKnights under MIT).
 * <p>
 * EN: Up to 60 slots keep the classic six columns. A bigger container tries every width from five columns up, as a
 * rectangle or as an "L" whose top rows run over the crafting table, and keeps the complete layout that uses the
 * least of the screen; only when none fits does the lower part scroll. The containers touching the station are one
 * sequence of slots, the way GTNH joins the two halves of a double chest.
 * <p>
 * PT: Até 60 slots ficam nas seis colunas clássicas. Um contêiner maior testa todas as larguras a partir de cinco
 * colunas, em retângulo ou em "L" com as linhas de cima passando por cima da mesa, e fica com o layout completo que
 * ocupa menos tela; só quando nenhum cabe a parte de baixo rola. Os contêineres encostados na estação são uma
 * sequência só de slots, como o GTNH junta as duas metades de um baú duplo.
 * <p>
 * ZH: 不超过 60 格时保持经典的六列。更大的容器会从五列开始尝试每种宽度，矩形或上方几行越过合成台的“L”形，
 * 选择占用屏幕最少的完整布局；只有都放不下时，下半部分才滚动。贴着合成站的多个容器合为一个槽位序列，
 * 就像 GTNH 合并大箱子的两半。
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
    static final int MIN_COLUMNS = 5;
    static final int MAX_OVERHANG_ROWS = 7;
    static final int VERTICAL_MARGIN = 22;
    /** Room kept on the left for the viewer's favorites (NEI bookmarks in GTNH, EMI favorites here). */
    static final int FAVORITES_WIDTH = 2 + 7 + 2 * SLOT;
    static final int SEPARATOR = 4;
    static final double UNUSED_SLOT_PENALTY = 0.01;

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
        int craftLeft = (screenWidth - CRAFT_WIDTH) / 2;
        int craftTop = (screenHeight - CRAFT_HEIGHT) / 2;
        int availableChestWidth = Math.max(1, craftLeft - FAVORITES_WIDTH);
        int availableHeight = Math.max(1, screenHeight - VERTICAL_MARGIN * 2);
        int availableWidth = availableChestWidth + CRAFT_WIDTH;
        int maxColumns = Math.max(MIN_COLUMNS, (availableChestWidth - BORDER * 2) / SLOT);
        var g = new Geometry(screenHeight, craftTop, slots);

        if (slots <= DEFAULT_COLUMNS * CLASSIC_MAX_ROWS) {
            return g.rectangle(DEFAULT_COLUMNS, ceilDiv(slots, DEFAULT_COLUMNS), false, Integer.MAX_VALUE,
                    Integer.MAX_VALUE);
        }
        Layout best = null;
        for (int columns = MIN_COLUMNS; columns <= maxColumns; columns++) {
            best = betterComplete(best, g.rectangle(columns, ceilDiv(slots, columns), false, availableWidth,
                    availableHeight));
            for (int over = 1; over <= MAX_OVERHANG_ROWS; over++) {
                best = betterComplete(best, g.lShape(columns, over, Integer.MAX_VALUE, false, availableWidth,
                        availableHeight));
            }
        }
        if (best != null) return best;

        Layout fallback = null;
        int maxVisibleRows = Math.max(1, (availableHeight - HEADER - BORDER * 2) / SLOT);
        int maxLowerRows = Math.max(1, (screenHeight - VERTICAL_MARGIN - craftTop) / SLOT);
        for (int columns = MIN_COLUMNS; columns <= maxColumns; columns++) {
            fallback = betterScrolling(fallback, g.rectangle(columns, maxVisibleRows, true, availableWidth,
                    availableHeight));
            for (int over = 1; over <= MAX_OVERHANG_ROWS; over++) {
                fallback = betterScrolling(fallback, g.lShape(columns, over, maxLowerRows, true, availableWidth,
                        availableHeight));
            }
        }
        if (fallback != null) return fallback;
        return g.rectangle(MIN_COLUMNS, maxVisibleRows, true, Integer.MAX_VALUE, Integer.MAX_VALUE);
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

        Layout lShape(int columns, int overhangRows, int visibleLowerRows, boolean scrolling, int availableWidth,
                      int availableHeight) {
            int topColumns = columns + ceilDiv(CRAFT_WIDTH, SLOT);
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

    private static Layout betterComplete(Layout current, Layout candidate) {
        if (candidate == null || !candidate.fits()) return current;
        if (current == null) return candidate;
        double cur = current.score() + current.unused() * UNUSED_SLOT_PENALTY;
        double cand = candidate.score() + candidate.unused() * UNUSED_SLOT_PENALTY;
        if (cand < cur) return candidate;
        if (cand > cur) return current;
        if (candidate.unused() < current.unused()) return candidate;
        if (candidate.unused() > current.unused()) return current;
        if (!candidate.lShaped() && current.lShaped()) return candidate;
        return current;
    }

    private static Layout betterScrolling(Layout current, Layout candidate) {
        if (candidate == null || !candidate.fits()) return current;
        if (current == null || candidate.visibleCapacity() > current.visibleCapacity()) return candidate;
        if (candidate.visibleCapacity() < current.visibleCapacity()) return current;
        if (candidate.score() < current.score()) return candidate;
        return current;
    }

    private static double score(int width, int height, int availableWidth, int availableHeight) {
        return Math.max((double) width / availableWidth, (double) height / availableHeight);
    }

    static int ceilDiv(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }
}
