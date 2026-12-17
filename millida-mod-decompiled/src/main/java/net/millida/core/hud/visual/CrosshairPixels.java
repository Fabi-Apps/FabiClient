/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class CrosshairPixels {
    public static final int SIZE = 15;
    public static final int CELLS = 225;
    public static final int CENTRE = 7;
    public static final int TEXT_LENGTH = 57;
    public static final String[] TEMPLATES = new String[]{"cross", "circle", "dot", "x"};
    public static final int SETS = 4;
    public static final int SETS_LENGTH = 232;

    private CrosshairPixels() {
    }

    public static String[] sets(String text) {
        String[] out = new String[4];
        String[] parts = text == null ? new String[]{} : text.split(",", -1);
        for (int i = 0; i < 4; ++i) {
            out[i] = i < parts.length && parts[i].matches("[0-9a-f]{57}") ? parts[i] : "";
        }
        return out;
    }

    public static String join(String[] sets) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 4; ++i) {
            out.append(i == 0 ? "" : ",").append(i < sets.length && sets[i] != null ? sets[i] : "");
        }
        return out.toString();
    }

    public static boolean[] decode(String text) {
        boolean[] cells = new boolean[225];
        if (text == null || text.length() != 57) {
            return CrosshairPixels.template("cross");
        }
        for (int i = 0; i < 57; ++i) {
            int digit = Character.digit(text.charAt(i), 16);
            if (digit < 0) {
                return CrosshairPixels.template("cross");
            }
            for (int b = 0; b < 4; ++b) {
                int cell = i * 4 + b;
                if (cell >= 225) continue;
                cells[cell] = (digit & 8 >> b) != 0;
            }
        }
        return cells;
    }

    public static String encode(boolean[] cells) {
        StringBuilder out = new StringBuilder(57);
        for (int i = 0; i < 57; ++i) {
            int digit = 0;
            for (int b = 0; b < 4; ++b) {
                int cell = i * 4 + b;
                if (cell >= 225 || !cells[cell]) continue;
                digit |= 8 >> b;
            }
            out.append(Character.forDigit(digit, 16));
        }
        return out.toString();
    }

    public static int index(int column, int row) {
        return row * 15 + column;
    }

    public static boolean[] template(String name) {
        boolean[] cells = new boolean[225];
        int c = 7;
        if ("circle".equals(name)) {
            for (int row = 0; row < 15; ++row) {
                for (int col = 0; col < 15; ++col) {
                    double d = Math.hypot(col - c, row - c);
                    cells[CrosshairPixels.index((int)col, (int)row)] = Math.abs(d - 4.6) < 0.6;
                }
            }
            cells[CrosshairPixels.index((int)c, (int)c)] = true;
        } else if ("dot".equals(name)) {
            for (int row = c - 1; row <= c + 1; ++row) {
                for (int col = c - 1; col <= c + 1; ++col) {
                    cells[CrosshairPixels.index((int)col, (int)row)] = Math.abs(col - c) + Math.abs(row - c) < 2;
                }
            }
        } else if ("x".equals(name)) {
            for (int i = 2; i <= 5; ++i) {
                cells[CrosshairPixels.index((int)(c - i), (int)(c - i))] = true;
                cells[CrosshairPixels.index((int)(c + i), (int)(c - i))] = true;
                cells[CrosshairPixels.index((int)(c - i), (int)(c + i))] = true;
                cells[CrosshairPixels.index((int)(c + i), (int)(c + i))] = true;
            }
            cells[CrosshairPixels.index((int)c, (int)c)] = true;
        } else {
            for (int i = 2; i <= 6; ++i) {
                cells[CrosshairPixels.index((int)c, (int)(c - i))] = true;
                cells[CrosshairPixels.index((int)c, (int)(c + i))] = true;
                cells[CrosshairPixels.index((int)(c - i), (int)c)] = true;
                cells[CrosshairPixels.index((int)(c + i), (int)c)] = true;
            }
            cells[CrosshairPixels.index((int)c, (int)c)] = true;
        }
        return cells;
    }
}

