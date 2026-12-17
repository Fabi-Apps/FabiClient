/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.HudCanvas;

public final class HeartShape {
    public static final int WIDTH = 9;
    public static final int HEIGHT = 8;
    public static final int STRIDE = 8;
    private static final String[] ROWS = new String[]{".###.###.", "#########", "#########", "#########", ".#######.", "..#####..", "...###...", "....#...."};

    private HeartShape() {
    }

    public static void fill(HudCanvas canvas, int x, int y, int fromColumn, int toColumn, int argb) {
        for (int row = 0; row < 8; ++row) {
            String line = ROWS[row];
            int start = -1;
            for (int col = fromColumn; col <= toColumn + 1; ++col) {
                boolean lit;
                boolean bl = lit = col <= toColumn && col < 9 && line.charAt(col) == '#';
                if (lit && start < 0) {
                    start = col;
                    continue;
                }
                if (lit || start < 0) continue;
                canvas.fill(x + start, y + row, x + col, y + row + 1, argb);
                start = -1;
            }
        }
    }

    public static void whole(HudCanvas canvas, int x, int y, int argb) {
        HeartShape.fill(canvas, x, y, 0, 8, argb);
    }

    public static void halves(HudCanvas canvas, int x, int y, int halves, int argb) {
        if (halves >= 2) {
            HeartShape.whole(canvas, x, y, argb);
        } else if (halves == 1) {
            HeartShape.fill(canvas, x, y, 0, 4, argb);
        }
    }
}

