/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

public final class LwjglKeys {
    private static final int[] FROM = new int[]{1, 28, 156, 14, 15, 211, 203, 205, 200, 208, 199, 207};
    private static final int[] TO = new int[]{256, 257, 257, 259, 258, 261, 263, 262, 265, 264, 268, 269};
    private static final String[] ROWS = new String[]{"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};
    private static final int[] ROW_START = new int[]{16, 30, 44};

    private LwjglKeys() {
    }

    public static int glfw(int lwjgl) {
        for (int i = 0; i < FROM.length; ++i) {
            if (FROM[i] != lwjgl) continue;
            return TO[i];
        }
        for (int row = 0; row < ROWS.length; ++row) {
            int index = lwjgl - ROW_START[row];
            if (index < 0 || index >= ROWS[row].length()) continue;
            return ROWS[row].charAt(index);
        }
        return lwjgl;
    }
}

