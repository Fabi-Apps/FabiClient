/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxSites {
    public static final double WATER_LEVEL = 0.8888888888888888;
    static final int DAY_TICKS = 24000;
    static final int DUSK_START = 12000;
    static final int NIGHT_START = 13000;
    static final int NIGHT_END = 22500;
    static final int DAWN_END = 23500;
    static final int DUST_SHALLOW = 3;
    static final int DUST_DEEP = 9;
    static final int DUST_SKY_GONE = 8;
    static final int DUST_DIM = 5;
    static final int DUST_LIT = 12;
    static final int FIREFLY_SKY = 9;
    static final float LUSH_BOOST = 1.6f;
    static final int BODY_REACH = 2;
    private static final String[] BARREN = new String[]{"snowy", "frozen", "ice", "desert", "badlands", "peaks", "nether", "basalt", "crimson", "warped", "soul", "end", "void"};
    private static final String[] LUSH = new String[]{"swamp", "jungle", "flower", "meadow"};

    private FxSites() {
    }

    public static float underground(WorldProbe probe, int x, int y, int z) {
        int top = probe.top(x, z);
        if (top == -2147483647 || probe.skyLight(x, top, z) < 15) {
            return 0.0f;
        }
        float depth = FxSites.ramp(top - y, 3.0f, 9.0f);
        if (depth <= 0.0f) {
            return 0.0f;
        }
        return depth * (1.0f - FxSites.ramp(probe.skyLight(x, y, z), 0.0f, 8.0f));
    }

    public static float caveDust(WorldProbe probe, int x, int y, int z) {
        float deep = FxSites.underground(probe, x, y, z);
        return deep <= 0.0f ? 0.0f : deep * FxSites.unlit(probe.blockLight(x, y, z));
    }

    static float unlit(int blockLight) {
        return 1.0f - FxSites.ramp(blockLight, 5.0f, 12.0f);
    }

    public static float night(long dayTime) {
        if (dayTime < 0L) {
            return 0.0f;
        }
        int time = (int)(dayTime % 24000L);
        if (time < 12000 || time >= 23500) {
            return 0.0f;
        }
        if (time < 13000) {
            return (float)(time - 12000) / 1000.0f;
        }
        if (time <= 22500) {
            return 1.0f;
        }
        return (float)(23500 - time) / 1000.0f;
    }

    public static float fireflyBiome(String biome) {
        int i;
        if (biome == null || biome.isEmpty()) {
            return 1.0f;
        }
        String name = biome.substring(biome.indexOf(58) + 1);
        if ("grove".equals(name)) {
            return 0.0f;
        }
        String words = '_' + name.replace('/', '_') + '_';
        for (i = 0; i < BARREN.length; ++i) {
            if (!words.contains('_' + BARREN[i] + '_')) continue;
            return 0.0f;
        }
        for (i = 0; i < LUSH.length; ++i) {
            if (!words.contains('_' + LUSH[i] + '_')) continue;
            return 1.6f;
        }
        return 1.0f;
    }

    public static int fireflySpot(WorldProbe probe, int x, int z, int fromY, int toY, boolean overWater) {
        int here = probe.kind(x, fromY, z);
        for (int y = fromY; y >= toY; --y) {
            boolean open;
            int below = probe.kind(x, y - 1, z);
            boolean bl = open = here == 0 || here == 6;
            if (open && (here == 6 || FxSites.green(below) || overWater && below == 2)) {
                return probe.skyLight(x, y, z) >= 9 ? y : -2147483647;
            }
            if (open && below != 0) {
                return -2147483647;
            }
            here = below;
        }
        return -2147483647;
    }

    private static boolean green(int kind) {
        return kind == 7 || kind == 6 || kind == 5;
    }

    public static int leafSource(WorldProbe probe, int x, int z, int fromY, int toY) {
        int here = probe.kind(x, fromY, z);
        for (int y = fromY; y > toY; --y) {
            int below = probe.kind(x, y - 1, z);
            if (here == 5 && below == 0 && probe.kind(x, y - 2, z) == 0) {
                return y;
            }
            here = below;
        }
        return -2147483647;
    }

    public static int obstacle(WorldProbe probe, int x, int fromY, int z, int depth) {
        for (int y = fromY; y > fromY - depth; --y) {
            int kind = probe.kind(x, y, z);
            if (kind == 0 || kind == 6) continue;
            return y;
        }
        return -2147483647;
    }

    public static double restingHeight(int kind, int y) {
        return (double)y + (FxSites.wet(kind) ? 0.8888888888888888 : 1.0);
    }

    public static int waterTop(WorldProbe probe, int x, int z, int fromY, int toY) {
        int above = probe.kind(x, fromY + 1, z);
        for (int y = fromY; y >= toY; --y) {
            int here = probe.kind(x, y, z);
            if (here == 2 && above == 0) {
                return y;
            }
            above = here;
        }
        return -2147483647;
    }

    public static int waterfallFoot(WorldProbe probe, int x, int z, int fromY, int toY) {
        int above = probe.kind(x, fromY + 1, z);
        for (int y = fromY; y >= toY; --y) {
            int here = probe.kind(x, y, z);
            if (above == 3 && (here == 2 || here == 1 || here == 7 || here == 5)) {
                return y;
            }
            above = here;
        }
        return -2147483647;
    }

    public static double bodySurface(WorldProbe probe, double x, double feetY, double z) {
        int bz;
        int by;
        int bx = FxSites.floor(x);
        if (!FxSites.wet(probe.kind(bx, by = FxSites.floor(feetY + 0.2), bz = FxSites.floor(z)))) {
            return Double.NaN;
        }
        for (int up = 0; up < 2; ++up) {
            int kind = probe.kind(bx, by + up + 1, bz);
            if (kind == 0 || kind == 6) {
                return (double)(by + up) + 0.8888888888888888;
            }
            if (FxSites.wet(kind)) continue;
            return Double.NaN;
        }
        return Double.NaN;
    }

    static boolean wet(int kind) {
        return kind == 2 || kind == 3;
    }

    static int floor(double value) {
        int whole = (int)value;
        return value < (double)whole ? whole - 1 : whole;
    }

    static float ramp(float value, float from, float to) {
        return FxEase.clamp((value - from) / (to - from));
    }
}

