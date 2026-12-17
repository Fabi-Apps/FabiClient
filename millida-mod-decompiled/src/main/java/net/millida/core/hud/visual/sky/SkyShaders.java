/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import net.millida.core.hud.visual.sky.SkyField;
import net.millida.core.hud.visual.sky.SkyLook;
import net.millida.core.hud.visual.sky.SkyNoise;
import net.millida.core.hud.visual.sky.SkyTone;

final class SkyShaders {
    static final float ANIM_PER_CLOCK = 10.0f;
    private static final float[] MOON = SkyField.unit(0.15f, 0.38f, 0.91f);
    private static final float[] BAND = SkyField.unit(-0.15f, 0.83f, 0.52f);
    private static final float[] MOON_HORIZON = new float[]{0.3f, 0.15f, 0.35f};
    private static final float[] MOON_MIDDLE = new float[]{0.025f, 0.035f, 0.15f};
    private static final float[] MOON_ZENITH = new float[]{0.008f, 0.012f, 0.06f};
    private static final float[] NEB_DEEP = new float[]{0.04f, 0.02f, 0.15f};
    private static final float[] NEB_MID = new float[]{0.12f, 0.25f, 0.65f};
    private static final float[] NEB_BRIGHT = new float[]{0.25f, 0.5f, 0.95f};
    private static final float[] CLOUD_DARK = new float[]{0.05f, 0.07f, 0.12f};
    private static final float[] CLOUD_LIT = new float[]{0.2f, 0.25f, 0.4f};
    private static final float[] CREAM = new float[]{1.0f, 0.9f, 0.8f};
    private static final float[] HORIZON_GLOW_A = new float[]{0.3f, 0.08f, 0.4f};
    private static final float[] HORIZON_GLOW_B = new float[]{0.15f, 0.1f, 0.3f};
    private static final float[] MOON_GLOW = new float[]{0.4f, 0.55f, 1.0f};
    private static final float[] MOON_DISC = new float[]{0.9f, 0.98f, 1.0f};
    private static final float[] MOON_ATMOS_A = new float[]{0.35f, 0.5f, 0.85f};
    private static final float[] MOON_ATMOS_B = new float[]{0.25f, 0.4f, 0.7f};
    private static final float[] MOON_CORONA = new float[]{0.5f, 0.65f, 0.95f};
    private static final float[] BAND_DUST = new float[]{0.55f, 0.65f, 0.9f};
    private static final float[] BAND_CORE = new float[]{0.7f, 0.8f, 1.0f};
    private static final float[] CLOUD_EDGE = new float[]{0.6f, 0.7f, 0.9f};
    private static final float[] JUICE_HOT = new float[]{1.0f, 0.95f, 0.7f};
    private static final float[] JUICE_BLOOM = new float[]{0.9f, 0.8f, 1.0f};
    static final int NEST_STEPS = 10;
    static final int NEST_ITERATIONS = 14;
    static final float NEST_FORM = 0.53f;
    static final float NEST_STEP = 0.1f;
    static final float NEST_TILE = 0.85f;
    static final float NEST_BRIGHTNESS = 0.0015f;
    static final float NEST_DARK = 0.3f;
    static final float NEST_FADING = 0.73f;
    static final float NEST_GAIN = 0.03f;

    private SkyShaders() {
    }

    static void moonlit(float x, float y, float z, float t, float[] out, int at) {
        float anim = t * 10.0f * 2.5f;
        float level = SkyTone.clamp(y * 0.5f + 0.5f);
        float horizonA = (float)Math.pow(SkyTone.clamp(1.0f - Math.abs(y)), 3.2);
        float horizonB = (float)Math.pow(SkyTone.clamp(1.0f - Math.abs(y)), 5.5);
        float facing = x * MOON[0] + y * MOON[1] + z * MOON[2];
        float angle = (float)Math.acos(Math.max(-1.0f, Math.min(1.0f, facing)));
        float square = angle * angle;
        float disc = SkyTone.smooth(0.925f, 0.991f, facing);
        float glow = (float)Math.exp(-square / 0.055f);
        float atmosA = (float)Math.exp(-square / 0.12f);
        float atmosB = (float)Math.exp(-square / 0.22f);
        float corona = (float)Math.pow(Math.exp(-square / 0.18f), 3.0) * (1.0f - disc);
        float nebula = SkyTone.smooth(0.25f, 0.8f, SkyNoise.fbm(x * 3.15f + anim * 0.015f, y * 3.15f + anim * 0.008f, z * 3.15f, 4) * 0.6f + SkyShaders.ridged(x * 5.4f - anim * 0.022f, y * 5.4f - anim * 0.012f, z * 5.4f, 4) * 0.3f + SkyNoise.fbm(x * 9.0f + anim * 0.018f, y * 9.0f - anim * 0.01f, z * 9.0f, 3) * 0.2f);
        float band = (float)Math.pow(Math.exp((double)(-Math.abs(x * BAND[0] + y * BAND[1] + z * BAND[2])) * 5.0), 1.3);
        float bandDetail = SkyNoise.fbm(x * 25.0f + anim * 0.005f, y * 25.0f, z * 25.0f, 3) * 0.6f + SkyNoise.fbm(x * 12.0f - anim * 0.003f, y * 12.0f, z * 12.0f, 3) * 0.4f;
        float cx = x * 10.0f + anim * 0.01f;
        float cy = y * 10.0f + (float)Math.sin(anim * 0.006f) * 0.4f;
        float cz = z * 10.0f + (float)Math.cos(anim * 0.004f) * 0.2f;
        float clouds = SkyTone.smooth(0.45f, 0.75f, SkyNoise.fbm(cx * 0.6f, cy * 0.6f, cz * 0.6f, 4) * 0.55f + SkyShaders.ridged(cx * 1.3f + anim * 0.015f, cy * 1.3f, cz * 1.3f, 4) * 0.3f + SkyNoise.fbm(cx * 2.2f - anim * 0.02f, cy * 2.2f, cz * 2.2f, 3) * 0.25f);
        float moonLight = SkyTone.clamp((float)Math.exp(-square / 0.6f));
        float edge = (1.0f - (clouds *= 0.3f + 0.7f * (1.0f - SkyTone.smooth(0.12f, 0.9f, Math.abs(y))))) * clouds * moonLight;
        float aura = (float)Math.pow(1.0f - Math.abs(y), 4.0);
        for (int c = 0; c < 3; ++c) {
            float gradient = level < 0.5f ? MOON_HORIZON[c] + (MOON_MIDDLE[c] - MOON_HORIZON[c]) * SkyTone.smooth(0.0f, 0.5f, level) : MOON_MIDDLE[c] + (MOON_ZENITH[c] - MOON_MIDDLE[c]) * SkyTone.smooth(0.5f, 1.0f, level);
            float color = gradient + HORIZON_GLOW_A[c] * horizonA + HORIZON_GLOW_B[c] * horizonB * 0.5f;
            color += MOON_GLOW[c] * glow * 3.0f + MOON_DISC[c] * disc * 8.0f;
            color += MOON_ATMOS_A[c] * atmosA * 1.5f + MOON_ATMOS_B[c] * atmosB * 0.8f + MOON_CORONA[c] * corona * 1.2f;
            float nebColor = nebula < 0.5f ? NEB_DEEP[c] + (NEB_MID[c] - NEB_DEEP[c]) * nebula / 0.5f : NEB_MID[c] + (NEB_BRIGHT[c] - NEB_MID[c]) * (nebula - 0.5f) / 0.5f;
            color += nebColor * nebula * 0.8f;
            color += BAND_DUST[c] * band * bandDetail * 0.8f + BAND_CORE[c] * band * band * 0.5f;
            float cloudColor = CLOUD_DARK[c] + (CLOUD_LIT[c] - CLOUD_DARK[c]) * moonLight + CLOUD_EDGE[c] * edge * 1.5f;
            color += (cloudColor - color) * clouds * 0.6f * 0.65f;
            out[at + c] = SkyShaders.aces(color += HORIZON_GLOW_B[c] * aura * 0.2f);
        }
    }

    static void juice(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float anim = t * 10.0f;
        float up = SkyTone.clamp(y);
        float px = x;
        float py = z + anim * 0.036f + y * 0.2f;
        float time = anim * 0.045f;
        float qx = SkyShaders.flat(px + time * 0.12f, py + time * 0.12f);
        float qy = SkyShaders.flat(px + 5.2f + time * 0.09f, py + 1.3f + time * 0.09f);
        float rx = SkyShaders.flat(px + 4.0f * qx + 1.7f + time * 0.06f, py + 4.0f * qy + 9.2f + time * 0.06f);
        float ry = SkyShaders.flat(px + 4.0f * qx + 8.3f + time * 0.07f, py + 4.0f * qy + 2.8f + time * 0.07f);
        float wx = px + 1.8f * rx;
        float wy = py + 1.8f * ry;
        float juice = SkyShaders.flat(wx * 0.9f, wy * 0.9f) * 0.4f + SkyShaders.flat(wx * 1.5f + 2.7f, wy * 1.5f + 4.3f) * 0.25f + SkyShaders.flat(wx * 0.5f - 1.8f, wy * 0.5f + 3.1f) * 0.2f + SkyShaders.flat(wx * 2.2f - 3.0f, wy * 2.2f + 1.2f) * 0.15f;
        juice = SkyTone.smooth(0.15f, 0.85f, juice);
        float flicker = (0.8f + 0.2f * (float)Math.sin(anim * 0.5f + x * 14.0f + z * 10.0f)) * (0.9f + 0.1f * (float)Math.sin(anim * 0.9f + y * 18.0f));
        float first = 0.5f + 0.5f * (float)Math.sin(anim * 0.06f + px * 1.2f + py * 0.8f + (juice *= (0.7f + 0.3f * SkyTone.smooth(0.0f, 0.6f, up)) * flicker) * 1.5f);
        float second = 0.5f + 0.5f * (float)Math.cos(anim * 0.08f + px * 0.9f - py * 1.1f + juice * 2.0f);
        float hot = (float)Math.exp(-Math.abs(juice - 0.4f) * 6.0f) * 0.6f;
        float bloom = (float)Math.exp(-juice * 3.0f) * 0.2f;
        float intensity = juice * 1.3f + hot * 0.3f;
        float alpha = SkyTone.clamp(intensity * 1.5f) * SkyTone.clamp(1.0f - (float)Math.sqrt(x * x + z * z) * 0.15f);
        for (int c = 0; c < 3; ++c) {
            float one = look.baseRgb[c] + (look.accentRgb[c] - look.baseRgb[c]) * first;
            float two = look.accentRgb[c] + (CREAM[c] - look.accentRgb[c]) * 0.3f;
            float color = one + (two - one) * second;
            out[at + c] = SkyTone.clamp((color += JUICE_HOT[c] * hot + JUICE_BLOOM[c] * bloom * juice) * intensity) * alpha;
        }
    }

    static void space(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float time = t * 0.1f + 0.25f;
        float a1 = 0.5f + time * 0.1f;
        float a2 = 0.8f + time * 0.15f;
        float c1 = (float)Math.cos(a1);
        float s1 = (float)Math.sin(a1);
        float c2 = (float)Math.cos(a2);
        float s2 = (float)Math.sin(a2);
        float dx = x * c1 + z * s1;
        float dz = -x * s1 + z * c1;
        float dy = y;
        float rx = dx * c2 + dy * s2;
        float ry = -dx * s2 + dy * c2;
        dx = rx;
        dy = ry;
        float fx = 1.0f + time * 2.0f;
        float fy = 0.5f + time;
        float fz = -1.5f;
        float gx = fx * c1 + fz * s1;
        float gz = -fx * s1 + fz * c1;
        float hx = gx * c2 + fy * s2;
        float hy = -gx * s2 + fy * c2;
        fx = hx;
        fy = hy;
        fz = gz;
        float s = 0.1f;
        float fade = 1.0f;
        float vr = 0.0f;
        float vg = 0.0f;
        float vb = 0.0f;
        for (int r = 0; r < 10; ++r) {
            float dot;
            float px = SkyShaders.fold(fx + s * dx * 0.5f);
            float py = SkyShaders.fold(fy + s * dy * 0.5f);
            float pz = SkyShaders.fold(fz + s * dz * 0.5f);
            float last = 0.0f;
            float a = 0.0f;
            for (int i = 0; i < 14 && !((dot = px * px + py * py + pz * pz) < 1.0E-6f); ++i) {
                px = Math.abs(px) / dot - 0.53f;
                py = Math.abs(py) / dot - 0.53f;
                pz = Math.abs(pz) / dot - 0.53f;
                float length = (float)Math.sqrt(px * px + py * py + pz * pz);
                a += Math.abs(length - last);
                last = length;
            }
            float dark = Math.max(0.0f, 0.3f - a * a * 0.001f);
            a *= a * a;
            if (r > 6) {
                fade *= 1.0f - dark;
            }
            vr += fade + s * a * 0.0015f * fade;
            vg += fade + s * s * a * 0.0015f * fade;
            vb += fade + s * s * s * s * a * 0.0015f * fade;
            fade *= 0.73f;
            s += 0.1f;
        }
        out[at] = SkyTone.clamp(vr * 0.03f) * (0.6f + 0.6f * look.baseRgb[0]);
        out[at + 1] = SkyTone.clamp(vg * 0.03f) * (0.6f + 0.6f * look.baseRgb[1]);
        out[at + 2] = SkyTone.clamp(vb * 0.03f) * (0.6f + 0.6f * look.accentRgb[2]);
    }

    static float fold(float value) {
        float period = 1.7f;
        float wrapped = value - period * (float)Math.floor(value / period);
        return Math.abs(0.85f - wrapped);
    }

    static float flat(float x, float y) {
        return SkyNoise.fbm(x, 0.37f, y, 4);
    }

    static float ridged(float x, float y, float z, int octaves) {
        float value = 0.0f;
        float amplitude = 0.5f;
        float frequency = 1.0f;
        for (int i = 0; i < octaves; ++i) {
            float n = 1.0f - Math.abs(SkyNoise.value(x * frequency, y * frequency, z * frequency) * 2.0f - 1.0f);
            value += n * n * amplitude;
            frequency *= 2.05f;
            amplitude *= 0.5f;
        }
        return value;
    }

    static float aces(float x) {
        float v = Math.max(0.0f, x);
        return SkyTone.clamp(v * (2.51f * v + 0.03f) / (v * (2.43f * v + 0.59f) + 0.14f));
    }
}

