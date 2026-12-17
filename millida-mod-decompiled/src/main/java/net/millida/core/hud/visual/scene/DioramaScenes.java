/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.Arrays;
import net.millida.core.hud.visual.scene.BlockScene;

public final class DioramaScenes {
    public static final int OVERWORLD = 0;
    public static final int NETHER = 1;
    public static final int END = 2;
    static final float FAR = 512.0f;
    static final float NO_FOG = 4096.0f;

    private DioramaScenes() {
    }

    public static BlockScene build(int width, int height, int depth, String[] palette, short[] cells, int dimension, float day) {
        if (palette.length == 0 || !"minecraft:air".equals(palette[0])) {
            throw new IllegalArgumentException("A diorama palette starts with air");
        }
        if (cells.length != width * height * depth) {
            throw new IllegalArgumentException("A diorama of " + width + "x" + height + "x" + depth + " has " + cells.length + " cells");
        }
        int[] lights = new int[palette.length];
        Arrays.fill(lights, 16763024);
        float[] gains = new float[palette.length];
        Arrays.fill(gains, 1.0f);
        return new BlockScene(width, height, depth, (String[])palette.clone(), lights, gains, new int[palette.length], new float[palette.length], (short[])cells.clone(), DioramaScenes.look(dimension, day));
    }

    public static float daylight(float day) {
        float height = (float)Math.sin((double)day * Math.PI * 2.0);
        return Math.max(0.0f, Math.min(1.0f, height * 2.0f + 0.35f));
    }

    public static float day(long dayTime) {
        long tick = dayTime % 24000L;
        return (float)(tick < 0L ? tick + 24000L : tick) / 24000.0f;
    }

    static BlockScene.Look look(int dimension, float day) {
        BlockScene.Look look = new BlockScene.Look();
        look.fogStart = 4096.0f;
        look.fogEnd = 8192.0f;
        look.far = 512.0f;
        look.flicker = 0.02f;
        look.wind = 0.0f;
        look.bloomStrength = 0.0f;
        look.vignette = 0.0f;
        if (dimension == 2) {
            look.ambient = new float[]{0.42f, 0.38f, 0.5f};
            look.fogColor = 1709092;
            return look;
        }
        if (dimension == 1) {
            look.ambient = new float[]{0.5f, 0.32f, 0.28f};
            look.fogColor = 3803911;
            return look;
        }
        float angle = day * ((float)Math.PI * 2);
        float light = DioramaScenes.daylight(day);
        look.openSky = true;
        look.ambient = new float[]{DioramaScenes.mix(0.1f, 0.24f, light), DioramaScenes.mix(0.11f, 0.25f, light), DioramaScenes.mix(0.18f, 0.3f, light)};
        look.skyLight = new float[]{DioramaScenes.mix(0.22f, 1.05f, light), DioramaScenes.mix(0.25f, 0.97f, light), DioramaScenes.mix(0.4f, 0.88f, light)};
        look.fogColor = look.skyHorizon = DioramaScenes.blend(1712696, 16773340, light);
        look.sun = new float[]{(float)Math.cos(angle), Math.max(0.3f, Math.abs((float)Math.sin(angle))), -0.4f};
        look.sunStrength = light * 0.8f;
        return look;
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int blend(int a, int b, float t) {
        int r = Math.round(DioramaScenes.mix(a >> 16 & 0xFF, b >> 16 & 0xFF, t));
        int g = Math.round(DioramaScenes.mix(a >> 8 & 0xFF, b >> 8 & 0xFF, t));
        int bl = Math.round(DioramaScenes.mix(a & 0xFF, b & 0xFF, t));
        return r << 16 | g << 8 | bl;
    }
}

