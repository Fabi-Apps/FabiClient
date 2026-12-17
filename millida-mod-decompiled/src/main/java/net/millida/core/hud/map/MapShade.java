/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map;

final class MapShade {
    static final int LOW = 180;
    static final int NORMAL = 220;
    static final int HIGH = 255;
    static final int NO_HEIGHT = Short.MIN_VALUE;
    private static final double SLOPE = 0.8;
    private static final double DITHER = 0.4;
    private static final double STEP = 0.6;
    private static final double SHALLOW = 0.5;
    private static final double DEEP = 0.9;

    private MapShade() {
    }

    static int land(int height, int north, int x, int z) {
        if (north == Short.MIN_VALUE) {
            return 220;
        }
        double slope = (double)(height - north) * 0.8 + ((double)(x + z & 1) - 0.5) * 0.4;
        if (slope > 0.6) {
            return 255;
        }
        return slope < -0.6 ? 180 : 220;
    }

    static int water(int depth, int x, int z) {
        double level = (double)depth * 0.1 + (double)(x + z & 1) * 0.2;
        if (level < 0.5) {
            return 255;
        }
        return level > 0.9 ? 180 : 220;
    }

    static int pixel(int rgb, int brightness) {
        if ((rgb & 0xFFFFFF) == 0) {
            return 0;
        }
        int r = (rgb >> 16 & 0xFF) * brightness / 255;
        int g = (rgb >> 8 & 0xFF) * brightness / 255;
        int b = (rgb & 0xFF) * brightness / 255;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    static int column(int rgb, int height, int depth, int north, int x, int z) {
        return MapShade.pixel(rgb, depth > 0 ? MapShade.water(depth, x, z) : MapShade.land(height, north, x, z));
    }
}

