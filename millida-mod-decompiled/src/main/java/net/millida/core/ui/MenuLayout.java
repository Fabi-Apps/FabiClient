/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.ui;

import java.util.List;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MenuLayout {
    public static final int BUTTON_HEIGHT = 20;
    public static final int BUTTON_WIDTH = 84;
    private static final int MIN_BUTTON_WIDTH = 60;
    private static final int GAP = 8;
    private static final int ROW_GAP = 4;
    private static final int WING_ROOM = 36;
    private static final float FIT_HEIGHT = 2.6f;
    private static final float FIT_WIDTH = 2.2f;
    private static final int COLUMN = 104;
    private static final int COLUMN_BUTTON = 96;
    private static final int[][] SIZES = new int[][]{{120, 150}, {100, 132}, {84, 104}, {72, 90}};

    private MenuLayout() {
    }

    public static Panel panel(int screenWidth, int screenHeight, List<int[]> widgets) {
        int[] column = MenuLayout.column(screenWidth, screenHeight, widgets);
        for (int[] size : SIZES) {
            int frame = size[0];
            int block = size[1] + 8 + 20;
            if (block + 16 > screenHeight) continue;
            int y = Math.max(8, Math.min(column[1] - block / 2, screenHeight - 8 - block));
            int x = column[0] + 8;
            for (int pass = 0; pass < 8; ++pass) {
                int pushed = x;
                for (int[] widget : widgets) {
                    boolean clashes = widget[0] + widget[2] > x && widget[0] < x + frame && widget[1] + widget[3] > y && widget[1] < y + block;
                    if (!clashes) continue;
                    pushed = Math.max(pushed, widget[0] + widget[2] + 8);
                }
                if (pushed == x) break;
                x = pushed;
            }
            if (x + frame + 8 > screenWidth) continue;
            int[] spread = MenuLayout.spread(x, y, frame, block, screenWidth, widgets);
            return new Panel(spread[0], y, size[0], size[1], spread[1]);
        }
        return null;
    }

    public static int[] spread(int x, int y, int frame, int block, int screenWidth, List<int[]> widgets) {
        int limit = screenWidth - 8;
        for (int[] widget : widgets) {
            if (widget[0] < x + frame || widget[1] + widget[3] <= y || widget[1] >= y + block) continue;
            limit = Math.min(limit, widget[0] - 8);
        }
        int room = Math.max(0, limit - x - frame);
        int shift = Math.min(28, room / 2);
        return new int[]{x + shift, Math.min(8 + shift, room - shift)};
    }

    public static float keepScale(int width, int height, int wings) {
        return Math.min((float)height / 2.6f, (float)width / 2.2f) / Math.min((float)height / 2.6f, (float)(width + wings * 2) / 2.2f);
    }

    public static int[] button(int screenWidth, int screenHeight, List<int[]> widgets) {
        int rowY = Integer.MIN_VALUE;
        for (int[] widget2 : widgets) {
            if (widget2[3] < 20) continue;
            rowY = Math.max(rowY, widget2[1]);
        }
        if (rowY == Integer.MIN_VALUE) {
            rowY = screenHeight - 20 - 24;
        }
        int leftmost = Integer.MAX_VALUE;
        java.util.Iterator<int[]> widgetIt = widgets.iterator();
        while (widgetIt.hasNext()) {
            int[] widget3 = widgetIt.next();
            if (widget3[3] < 20 || widget3[1] + widget3[3] <= rowY) continue;
            leftmost = Math.min(leftmost, widget3[0]);
        }
        int edge = leftmost == Integer.MAX_VALUE ? screenWidth : leftmost;
        int room = edge - 8;
        if (room >= 60) {
            int width = Math.min(84, room);
            return new int[]{edge - 4 - width, rowY, width};
        }
        return new int[]{4, rowY - 20 - 4, 84};
    }

    private static int[] column(int screenWidth, int screenHeight, List<int[]> widgets) {
        int right = screenWidth / 2 + 52;
        int top = Integer.MAX_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (int[] widget : widgets) {
            if (widget[2] < 96 || widget[3] < 20) continue;
            right = Math.max(right, widget[0] + widget[2]);
            top = Math.min(top, widget[1]);
            bottom = Math.max(bottom, widget[1] + widget[3]);
        }
        if (top > bottom) {
            top = screenHeight / 2 - 52;
            bottom = screenHeight / 2 + 52;
        }
        return new int[]{right, (top + bottom) / 2};
    }

    public static final class Panel {
        public final int x;
        public final int y;
        public final int width;
        public final int height;
        public final int buttonY;
        public final int wings;

        Panel(int x, int y, int width, int height, int wings) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.buttonY = y + height + 8;
            this.wings = wings;
        }
    }
}

