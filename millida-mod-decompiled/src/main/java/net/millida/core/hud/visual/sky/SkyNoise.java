/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

public final class SkyNoise {
    static final float OCTAVE_SCALE = 2.03f;
    static final float OCTAVE_SHIFT = 17.17f;

    private SkyNoise() {
    }

    public static float lattice(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        h ^= h >>> 16;
        return (float)(h & 0xFFFFFF) / 1.6777216E7f;
    }

    public static float value(float x, float y, float z) {
        int x0 = SkyNoise.floor(x);
        int y0 = SkyNoise.floor(y);
        int z0 = SkyNoise.floor(z);
        float fx = SkyNoise.ease(x - (float)x0);
        float fy = SkyNoise.ease(y - (float)y0);
        float fz = SkyNoise.ease(z - (float)z0);
        float c000 = SkyNoise.lattice(x0, y0, z0);
        float c100 = SkyNoise.lattice(x0 + 1, y0, z0);
        float c010 = SkyNoise.lattice(x0, y0 + 1, z0);
        float c110 = SkyNoise.lattice(x0 + 1, y0 + 1, z0);
        float c001 = SkyNoise.lattice(x0, y0, z0 + 1);
        float c101 = SkyNoise.lattice(x0 + 1, y0, z0 + 1);
        float c011 = SkyNoise.lattice(x0, y0 + 1, z0 + 1);
        float c111 = SkyNoise.lattice(x0 + 1, y0 + 1, z0 + 1);
        float near = SkyNoise.mix(SkyNoise.mix(c000, c100, fx), SkyNoise.mix(c010, c110, fx), fy);
        float far = SkyNoise.mix(SkyNoise.mix(c001, c101, fx), SkyNoise.mix(c011, c111, fx), fy);
        return SkyNoise.mix(near, far, fz);
    }

    public static float fbm(float x, float y, float z, int octaves) {
        float sum = 0.0f;
        float weight = 0.0f;
        float amplitude = 0.5f;
        for (int octave = 0; octave < octaves; ++octave) {
            sum += amplitude * SkyNoise.value(x, y, z);
            weight += amplitude;
            x = x * 2.03f + 17.17f;
            y = y * 2.03f - 17.17f;
            z = z * 2.03f + 8.585f;
            amplitude *= 0.5f;
        }
        return weight <= 0.0f ? 0.0f : sum / weight;
    }

    static int floor(float value) {
        int whole = (int)value;
        return value < (float)whole ? whole - 1 : whole;
    }

    static float ease(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    static float mix(float from, float to, float t) {
        return from + (to - from) * t;
    }
}

