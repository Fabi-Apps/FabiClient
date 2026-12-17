/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.tooltip;

import net.millida.core.hud.HudCanvas;

public final class ContainerGrid {
    public static final int COLUMNS = 9;
    static final int CELL = 18;
    static final int PAD = 4;
    static final int GAP = 2;
    static final int MARGIN = 2;
    static final int TIP_OFFSET = 12;
    static final int TIP_FRAME = 4;
    static final int TIP_LINE = 10;
    static final int TIP_SINGLE = 8;
    static final int TIP_EDGE = 4;
    static final int TIP_BOTTOM = 3;
    static final int PLATE = -267386864;
    static final int BORDER = -13952422;
    static final int SLOT = 0x30FFFFFF;

    private ContainerGrid() {
    }

    static int rows(int lastUsed, int slots, boolean compact) {
        int all = Math.max(1, (slots + 9 - 1) / 9);
        if (!compact) {
            return all;
        }
        return Math.max(1, Math.min(all, lastUsed / 9 + 1));
    }

    static int tooltipHeight(int lines) {
        return lines <= 1 ? 8 : lines * 10;
    }

    static Layout place(int rows, int mouseX, int mouseY, int tipWidth, int tipLines, int screenWidth, int screenHeight) {
        int tipHeight = ContainerGrid.tooltipHeight(tipLines);
        int tipX = mouseX + 12;
        int tipY = mouseY - 12;
        if (tipX + tipWidth > screenWidth) {
            tipX = Math.max(tipX - 24 - tipWidth, 4);
        }
        if (tipY + tipHeight + 3 > screenHeight) {
            tipY = screenHeight - tipHeight - 3;
        }
        int left = tipX - 4;
        int top = tipY - 4;
        int right = tipX + tipWidth + 4;
        int bottom = tipY + tipHeight + 4;
        Layout size = new Layout(0, 0, rows);
        int x = ContainerGrid.clamp(left, 2, screenWidth - size.width - 2);
        int below = bottom + 2;
        if (below + size.height <= screenHeight - 2) {
            return new Layout(x, below, rows);
        }
        int above = top - 2 - size.height;
        if (above >= 2) {
            return new Layout(x, above, rows);
        }
        int beside = left - 2 - size.width >= 2 ? left - 2 - size.width : right + 2;
        return new Layout(ContainerGrid.clamp(beside, 2, screenWidth - size.width - 2), ContainerGrid.clamp(top, 2, screenHeight - size.height - 2), rows);
    }

    public static void frame(HudCanvas canvas, Layout layout) {
        int right = layout.x + layout.width;
        int bottom = layout.y + layout.height;
        canvas.fill(layout.x, layout.y, right, bottom, -267386864);
        canvas.fill(layout.x, layout.y, right, layout.y + 1, -13952422);
        canvas.fill(layout.x, bottom - 1, right, bottom, -13952422);
        canvas.fill(layout.x, layout.y + 1, layout.x + 1, bottom - 1, -13952422);
        canvas.fill(right - 1, layout.y + 1, right, bottom - 1, -13952422);
        for (int slot = 0; slot < layout.slots(); ++slot) {
            int x = layout.slotX(slot);
            int y = layout.slotY(slot);
            canvas.fill(x, y, x + 18 - 2, y + 18 - 2, 0x30FFFFFF);
        }
    }

    private static int clamp(int value, int low, int high) {
        return Math.max(low, Math.min(Math.max(low, high), value));
    }

    public static final class Layout {
        public final int x;
        public final int y;
        public final int width;
        public final int height;
        public final int rows;

        Layout(int x, int y, int rows) {
            this.x = x;
            this.y = y;
            this.rows = rows;
            this.width = 170;
            this.height = rows * 18 + 8;
        }

        public int slots() {
            return this.rows * 9;
        }

        public int slotX(int slot) {
            return this.x + 4 + slot % 9 * 18 + 1;
        }

        public int slotY(int slot) {
            return this.y + 4 + slot / 9 * 18 + 1;
        }
    }
}

