package com.typeomega.core.station;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the container slots of the Crafting Station go on screen, after the GTNH Tinkers' Construct station
 * (GTNewHorizons/TinkersConstruct, CraftingStationGui, LGPL-3.0; original code by SlimeKnights, MIT).
 * <p>
 * EN: One panel of fixed width, nine columns like a chest, left of the crafting table. Every container touching the
 * station is a section of it with its name on top, one under the other. A big container (a Sophisticated Storage
 * chest) does not widen the panel: the panel grows down to the screen's edge and then scrolls.
 * <p>
 * PT: Um painel de largura fixa, nove colunas como um baú, à esquerda da mesa. Cada contêiner encostado na estação é
 * uma seção dele, com o nome em cima, uma embaixo da outra. Um contêiner grande (um baú do Sophisticated Storage) não
 * alarga o painel: o painel cresce até a borda da tela e então rola.
 * <p>
 * ZH: 合成台左侧是一个固定宽度、九列（与箱子相同）的面板。每个贴着合成站的容器都是其中一个分区，名称在上，依次
 * 排列。大型容器（如精致存储的箱子）不会让面板变宽：面板向下延伸到屏幕边缘，之后滚动。
 * <p>
 * All coordinates are relative to the crafting table's top-left corner. Plain arithmetic, so a GameTest can check it.
 */
public final class StationLayout {

    public static final int SLOT = 18;
    public static final int BORDER = 7;
    public static final int HEADER = 12;
    public static final int COLUMNS = 9;
    public static final int CRAFT_WIDTH = 176;
    public static final int CRAFT_HEIGHT = 166;
    public static final int PANEL_WIDTH = COLUMNS * SLOT + BORDER * 2;
    static final int MARGIN = 4;
    static final int GAP = 2;

    /** One line of the panel: a section title, or a row of slots of a section. */
    public record Line(int side, boolean header, int firstSlot, int height) {}

    /**
     * @param x       panel left, relative to the crafting table
     * @param y       panel top
     * @param height  panel height
     * @param lines   every line of every section, top to bottom
     * @param visible how many lines fit at once
     */
    public record Layout(int x, int y, int height, List<Line> lines, int visible) {

        public int scrollMax() {
            return Math.max(0, lines.size() - visible);
        }

        /** Y of line {@code i} with the panel scrolled by {@code scroll} lines, or null when it is out of view. */
        public Integer lineY(int i, int scroll) {
            if (i < scroll || i >= scroll + visible) return null;
            int y = this.y + BORDER;
            for (int k = scroll; k < i; k++) y += lines.get(k).height();
            return y;
        }

        /** {x, y} of slot {@code index} of container {@code side}, or null when scrolled out of view. */
        public int[] position(int side, int index, int scroll) {
            for (int i = 0; i < lines.size(); i++) {
                Line line = lines.get(i);
                if (line.header() || line.side() != side) continue;
                if (index < line.firstSlot() || index >= line.firstSlot() + COLUMNS) continue;
                Integer y = lineY(i, scroll);
                if (y == null) return null;
                return new int[] { x + BORDER + (index - line.firstSlot()) * SLOT, y };
            }
            return null;
        }
    }

    private StationLayout() {}

    /** Lays out the containers, {@code slots[s]} being the slot count of container {@code s}. */
    public static Layout of(int screenWidth, int screenHeight, int[] slots) {
        List<Line> lines = new ArrayList<>();
        for (int s = 0; s < slots.length; s++) {
            lines.add(new Line(s, true, 0, HEADER));
            for (int first = 0; first < slots[s]; first += COLUMNS) lines.add(new Line(s, false, first, SLOT));
        }
        int craftTop = (screenHeight - CRAFT_HEIGHT) / 2;
        int maxHeight = screenHeight - MARGIN * 2 - BORDER * 2;
        int content = 0;
        int visible = 0;
        for (Line line : lines) {
            if (content + line.height() > maxHeight) break;
            content += line.height();
            visible++;
        }
        // EN: With scrolling, the panel keeps the height of the tallest view so it does not jump while scrolling.
        // PT: Com rolagem, o painel mantém a altura da maior vista, para não pular enquanto rola.
        // ZH: 需要滚动时，面板保持最大视图的高度，滚动时不会跳动。
        // A title line is shorter than a row, so any window of `visible` lines fits in `visible` rows.
        if (visible < lines.size()) {
            visible = maxHeight / SLOT;
            content = visible * SLOT;
        }
        int height = content + BORDER * 2;
        int y = Math.max(MARGIN, Math.min(craftTop, screenHeight - MARGIN - height)) - craftTop;
        return new Layout(-PANEL_WIDTH - GAP, y, height, lines, visible);
    }
}
