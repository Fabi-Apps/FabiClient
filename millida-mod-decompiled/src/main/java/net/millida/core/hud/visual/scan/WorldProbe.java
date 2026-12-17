/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scan;

public interface WorldProbe {
    public static final int OPEN = 0;
    public static final int SOLID = 1;
    public static final int WATER = 2;
    public static final int FALLING_WATER = 3;
    public static final int LAVA = 4;
    public static final int LEAVES = 5;
    public static final int PLANT = 6;
    public static final int TURF = 7;
    public static final int NONE = -2147483647;
    public static final int NO_COLOR = 0;
    public static final int MAX_LIGHT = 15;
    public static final int BODY = 5;
    public static final int PLAYER = 4;
    public static final int THING = 6;
    public static final int THING_ITEM = 1;
    public static final int THING_CRYSTAL = 2;
    public static final int ENCHANTED = 10;
    public static final int ARROW = 6;
    public static final int ARROW_PLAIN = 0;
    public static final int ARROW_SPECTRAL = 1;
    public static final int ARROW_TRIDENT = 2;

    public int kind(int var1, int var2, int var3);

    public int skyLight(int var1, int var2, int var3);

    public int blockLight(int var1, int var2, int var3);

    default public String stepSound(int x, int y, int z) {
        return "";
    }

    public int top(int var1, int var2);

    public int foliage(int var1, int var2, int var3);

    public String biome(int var1, int var2, int var3);

    public boolean rainsAt(int var1, int var2, int var3);

    public int bodies(double var1, double var3, double var5, double var7, double[] var9);

    default public int players(double x, double y, double z, double radius, double[] out) {
        return 0;
    }

    default public int things(double x, double y, double z, double radius, double[] out, String[] ids) {
        return 0;
    }

    default public String itemName(int entityId) {
        return "";
    }

    default public String blockId(int x, int y, int z) {
        return "";
    }

    default public int arrows(double x, double y, double z, double radius, double[] out, String[] owners) {
        return 0;
    }
}

