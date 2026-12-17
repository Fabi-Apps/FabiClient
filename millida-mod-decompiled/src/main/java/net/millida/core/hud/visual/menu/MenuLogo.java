/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.menu.MenuWordmark;

public final class MenuLogo {
    static final String[][] GLYPHS = new String[][]{{"X...X", "XX.XX", "X.X.X", "X...X", "X...X", "X...X", "X...X"}, {"XXX", ".X.", ".X.", ".X.", ".X.", ".X.", "XXX"}, {"X...", "X...", "X...", "X...", "X...", "X...", "XXXX"}, {"XXXX.", "X...X", "X...X", "X...X", "X...X", "X...X", "XXXX."}, {".XXX.", "X...X", "X...X", "XXXXX", "X...X", "X...X", "X...X"}};
    static final int[] WORD = new int[]{0, 1, 2, 2, 1, 3, 4};
    public static final int ROWS = 7;
    public static final int GAP = 1;
    static final int OUTLINE = -16248821;
    static final int[] FACE = new int[]{-11550882, -10826138, -12145067, -10233490};
    static final int HATCH = -9116033;
    static final int LIGHT = -6491995;
    static final int SHADE = -13731270;
    static final int[] SIDE = new int[]{-14456016, -14985434, -15383264};

    private MenuLogo() {
    }

    public static int columns() {
        int total = 0;
        for (int i = 0; i < WORD.length; ++i) {
            total += GLYPHS[WORD[i]][0].length() + (i == 0 ? 0 : 1);
        }
        return total;
    }

    public static int depth(int cell) {
        return cell >= 6 ? 3 : (cell >= 3 ? 2 : 1);
    }

    public static int cell(int guiWidth, int availableHeight, int maxCell) {
        int byWidth = (int)((float)guiWidth * 0.62f) / MenuLogo.columns();
        int byHeight = availableHeight / 8;
        return Math.max(1, Math.min(maxCell, Math.min(byWidth, byHeight)));
    }

    public static int width(int cell) {
        return MenuLogo.columns() * cell;
    }

    public static int height(int cell) {
        return 7 * cell;
    }

    static boolean filled(int column, int row) {
        if (row < 0 || row >= 7 || column < 0) {
            return false;
        }
        int at = 0;
        for (int i = 0; i < WORD.length; ++i) {
            String[] glyph = GLYPHS[WORD[i]];
            int width = glyph[0].length();
            if (column < at + width) {
                return glyph[row].charAt(column - at) == 'X';
            }
            if (column < (at += width) + 1) {
                return false;
            }
            ++at;
        }
        return false;
    }

    static int hash(int a, int b) {
        int h = a * 73856093 ^ b * 19349663;
        h ^= h >>> 13;
        return (h *= 1540483477) ^ h >>> 15;
    }

    static int grain(int px, int py, int block) {
        int gx = px / block;
        int gy = py / block;
        if ((gx + gy & 3) == 0 && (MenuLogo.hash(gx, gy) & 3) != 0) {
            return -9116033;
        }
        return FACE[(MenuLogo.hash(gx % 16, gy % 16) >>> 4 & Integer.MAX_VALUE) % FACE.length];
    }

    public static int withAlpha(int argb, float alpha) {
        int a = Math.round((float)(argb >>> 24 & 0xFF) * Math.max(0.0f, Math.min(1.0f, alpha)));
        return a << 24 | argb & 0xFFFFFF;
    }

    private static void cells(HudCanvas canvas, int x, int y, int cell, int grow, int argb) {
        int columns = MenuLogo.columns();
        for (int row = 0; row < 7; ++row) {
            for (int column = 0; column < columns; ++column) {
                if (!MenuLogo.filled(column, row)) continue;
                int left = x + column * cell;
                int top = y + row * cell;
                canvas.fill(left - grow, top - grow, left + cell + grow, top + cell + grow, argb);
            }
        }
    }

    public static void wordmark(HudCanvas canvas, int x, int y, int cell, float alpha) {
        if (MenuWordmark.paint(canvas, x, y, cell, alpha)) {
            return;
        }
        int w = MenuWordmark.width(cell);
        int h = MenuWordmark.height(cell);
        int blocks = Math.max(1, Math.min(w / MenuLogo.columns(), h / 7));
        MenuLogo.paint(canvas, x + (w - MenuLogo.width(blocks)) / 2, y + (h - MenuLogo.height(blocks)) / 2, blocks, alpha);
    }

    public static void paint(HudCanvas canvas, int x, int y, int cell, float alpha) {
        if (cell < 1 || alpha <= 0.0f) {
            return;
        }
        int depth = MenuLogo.depth(cell);
        int line = Math.max(1, cell / 3);
        int edge = Math.max(1, cell / 6);
        int columns = MenuLogo.columns();
        MenuLogo.cells(canvas, x + depth, y + depth, cell, line, MenuLogo.withAlpha(-16248821, alpha));
        for (int k = depth; k >= 1; --k) {
            int tier = Math.min(SIDE.length - 1, (depth - k) * SIDE.length / Math.max(1, depth));
            MenuLogo.cells(canvas, x + k, y + k, cell, 0, MenuLogo.withAlpha(SIDE[tier], alpha));
        }
        MenuLogo.cells(canvas, x, y, cell, line, MenuLogo.withAlpha(-16248821, alpha));
        int block = Math.max(1, cell / 3);
        for (int row = 0; row < 7; ++row) {
            for (int column = 0; column < columns; ++column) {
                if (!MenuLogo.filled(column, row)) continue;
                int left = x + column * cell;
                int top = y + row * cell;
                int right = left + cell;
                int bottom = top + cell;
                for (int sy = 0; sy < cell; sy += block) {
                    for (int sx = 0; sx < cell; sx += block) {
                        canvas.fill(left + sx, top + sy, Math.min(right, left + sx + block), Math.min(bottom, top + sy + block), MenuLogo.withAlpha(MenuLogo.grain(column * cell + sx, row * cell + sy, block), alpha));
                    }
                }
                if (!MenuLogo.filled(column, row - 1)) {
                    canvas.fill(left, top, right, top + edge, MenuLogo.withAlpha(-6491995, alpha));
                }
                if (!MenuLogo.filled(column - 1, row)) {
                    canvas.fill(left, top, left + edge, bottom, MenuLogo.withAlpha(-6491995, alpha));
                }
                if (!MenuLogo.filled(column, row + 1)) {
                    canvas.fill(left, bottom - edge, right, bottom, MenuLogo.withAlpha(-13731270, alpha));
                }
                if (MenuLogo.filled(column + 1, row)) continue;
                canvas.fill(right - edge, top, right, bottom, MenuLogo.withAlpha(-13731270, alpha));
            }
        }
    }
}

