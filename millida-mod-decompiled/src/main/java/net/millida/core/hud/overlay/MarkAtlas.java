/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

public final class MarkAtlas {
    public static final int CELL = 32;
    static final int COLUMNS = 8;
    static final int ROWS = 4;
    public static final int WIDTH = 256;
    public static final int HEIGHT = 128;
    static final int NUMBERS = 16;
    static final int SOLID = 16;
    static final int CROSS = 17;
    static final int DIGIT_WIDTH = 3;
    static final int DIGIT_HEIGHT = 5;
    static final int DOT = 4;
    static final int CROSS_MARGIN = 5;
    static final int CROSS_HALF = 2;
    private static final String[] DIGITS = new String[]{"111101101101111", "010110010010111", "111001111100111", "111001111001111", "101101111001001", "111100111001111", "111100111101111", "111001001001001", "111101111101111", "111101111001111"};
    private static int[] pixels;

    private MarkAtlas() {
    }

    public static synchronized int[] pixels() {
        if (pixels == null) {
            pixels = MarkAtlas.build();
        }
        return pixels;
    }

    static float u0(int cell) {
        return ((float)(cell % 8 * 32) + 0.5f) / 256.0f;
    }

    static float u1(int cell) {
        return ((float)(cell % 8 * 32 + 32) - 0.5f) / 256.0f;
    }

    static float v0(int cell) {
        return ((float)(cell / 8 * 32) + 0.5f) / 128.0f;
    }

    static float v1(int cell) {
        return ((float)(cell / 8 * 32 + 32) - 0.5f) / 128.0f;
    }

    static float midU(int cell) {
        return ((float)(cell % 8 * 32) + 16.0f) / 256.0f;
    }

    static float midV(int cell) {
        return ((float)(cell / 8 * 32) + 16.0f) / 128.0f;
    }

    static int[] build() {
        int[] out = new int[32768];
        for (int cell = 0; cell <= 17; ++cell) {
            int left = cell % 8 * 32;
            int top = cell / 8 * 32;
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 32; ++x) {
                    if (!MarkAtlas.lit(cell, x, y)) continue;
                    out[(top + y) * 256 + left + x] = -1;
                }
            }
        }
        return out;
    }

    static boolean lit(int cell, int x, int y) {
        if (cell == 16) {
            return true;
        }
        if (cell == 17) {
            boolean inside = x >= 5 && x < 27 && y >= 5 && y < 27;
            return inside && (Math.abs(x - y) <= 2 || Math.abs(x + y - 31) <= 2);
        }
        return cell >= 0 && cell < 16 && MarkAtlas.numberLit(cell, x, y);
    }

    private static boolean numberLit(int number, int x, int y) {
        int digits = number >= 10 ? 2 : 1;
        int columns = digits * 3 + (digits - 1);
        int left = (32 - columns * 4) / 2;
        int top = 6;
        if (x < left || y < top) {
            return false;
        }
        int column = (x - left) / 4;
        int row = (y - top) / 4;
        if (column >= columns || row >= 5) {
            return false;
        }
        int place = column / 4;
        int inDigit = column % 4;
        if (inDigit >= 3) {
            return false;
        }
        int digit = digits == 1 ? number : (place == 0 ? number / 10 : number % 10);
        return DIGITS[digit].charAt(row * 3 + inDigit) == '1';
    }
}

