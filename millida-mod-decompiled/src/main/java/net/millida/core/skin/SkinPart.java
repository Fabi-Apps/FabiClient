/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

public enum SkinPart {
    HEAD(new int[][]{{8, 0, 24, 8}, {0, 8, 32, 16}}, null),
    HAT(new int[][]{{40, 0, 56, 8}, {32, 8, 64, 16}}, null),
    BODY(new int[][]{{20, 16, 36, 20}, {16, 20, 40, 32}}, null),
    JACKET(new int[][]{{20, 32, 36, 36}, {16, 36, 40, 48}}, null),
    RIGHT_ARM(new int[][]{{44, 16, 52, 20}, {40, 20, 56, 32}}, new int[][]{{44, 16, 50, 20}, {40, 20, 54, 32}}),
    RIGHT_SLEEVE(new int[][]{{44, 32, 52, 36}, {40, 36, 56, 48}}, new int[][]{{44, 32, 50, 36}, {40, 36, 54, 48}}),
    LEFT_ARM(new int[][]{{36, 48, 44, 52}, {32, 52, 48, 64}}, new int[][]{{36, 48, 42, 52}, {32, 52, 46, 64}}),
    LEFT_SLEEVE(new int[][]{{52, 48, 60, 52}, {48, 52, 64, 64}}, new int[][]{{52, 48, 58, 52}, {48, 52, 62, 64}}),
    RIGHT_LEG(new int[][]{{4, 16, 12, 20}, {0, 20, 16, 32}}, null),
    RIGHT_PANTS(new int[][]{{4, 32, 12, 36}, {0, 36, 16, 48}}, null),
    LEFT_LEG(new int[][]{{20, 48, 28, 52}, {16, 52, 32, 64}}, null),
    LEFT_PANTS(new int[][]{{4, 48, 12, 52}, {0, 52, 16, 64}}, null);

    private final int[][] wide;
    private final int[][] slim;

    private SkinPart(int[][] wide, int[][] slim) {
        this.wide = wide;
        this.slim = slim == null ? wide : slim;
    }

    public int[][] rects(boolean slimArms) {
        return slimArms ? this.slim : this.wide;
    }
}

