/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import net.millida.core.hud.visual.sky.SkyField;
import net.millida.core.hud.visual.sky.SkyLook;
import net.millida.core.hud.visual.sky.SkyNoise;
import net.millida.core.hud.visual.sky.SkyShaders;
import net.millida.core.hud.visual.sky.SkyTone;

public final class SkyPresets {
    public static final String SUNSET = "sunset";
    public static final String MOONLIT = "moonlit";
    public static final String LAVA = "lava";
    public static final String EMBERS = "embers";
    public static final String VOID = "void";
    public static final String JUICE = "juice";
    public static final String ETHEREAL = "ethereal";
    public static final String SPACE = "space";
    static final String[] ALL = new String[]{"sunset", "moonlit", "lava", "embers", "void", "juice", "ethereal", "space"};
    static final String[] PLUS = new String[]{"lava", "embers", "void", "juice", "ethereal", "space"};
    static final int[] BASE = new int[]{-34215, -13944217, -46564, -4705766, -14020795, -45149, -4740865, -14800277};
    static final int[] ACCENT = new int[]{-14997, -3152897, -20434, -26052, -7582209, -11542273, -7948, -37936};
    private static final float[] SUN = SkyField.unit(0.15f, 0.06f, 1.0f);
    private static final float[] RIFT = SkyField.unit(0.25f, 0.9f, -0.35f);
    private static final float[] HOLE = SkyField.unit(0.45f, 0.5f, 0.75f);
    static final float HOLE_RADIUS = 0.2f;
    static final float HOLE_RING = 0.06f;

    private SkyPresets() {
    }

    public static String[] plus() {
        return (String[])PLUS.clone();
    }

    public static boolean has(String style) {
        return SkyPresets.index(style) >= 0;
    }

    static int index(String style) {
        for (int i = 0; i < ALL.length; ++i) {
            if (!ALL[i].equals(style)) continue;
            return i;
        }
        return -1;
    }

    public static int base(String style, int fallback) {
        int at = SkyPresets.index(style);
        return at < 0 ? fallback : BASE[at];
    }

    public static int accent(String style, int fallback) {
        int at = SkyPresets.index(style);
        return at < 0 ? fallback : ACCENT[at];
    }

    static boolean turning(String style) {
        return SPACE.equals(style) || VOID.equals(style) || EMBERS.equals(style);
    }

    static float veil(String style) {
        if (LAVA.equals(style)) {
            return 0.8f;
        }
        if (JUICE.equals(style)) {
            return 0.6f;
        }
        return SUNSET.equals(style) || ETHEREAL.equals(style) ? 0.45f : 0.0f;
    }

    static void sample(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        String style = look.style;
        if (SUNSET.equals(style)) {
            SkyPresets.sunset(look, x, y, z, t, out, at);
        } else if (MOONLIT.equals(style)) {
            SkyShaders.moonlit(x, y, z, t, out, at);
        } else if (LAVA.equals(style)) {
            SkyPresets.lava(look, x, y, z, t, out, at);
        } else if (EMBERS.equals(style)) {
            SkyPresets.embers(look, x, y, z, t, out, at);
        } else if (VOID.equals(style)) {
            SkyPresets.voidSky(look, x, y, z, t, out, at);
        } else if (JUICE.equals(style)) {
            SkyShaders.juice(look, x, y, z, t, out, at);
        } else if (ETHEREAL.equals(style)) {
            SkyPresets.ethereal(look, x, y, z, t, out, at);
        } else {
            SkyShaders.space(look, x, y, z, t, out, at);
        }
    }

    static void sunset(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float rise = SkyTone.smooth(0.0f, 0.9f, y);
        float facing = x * SUN[0] + y * SUN[1] + z * SUN[2];
        float glow = (float)Math.exp((facing - 1.0f) * 5.0f) * 0.7f + (float)Math.exp((facing - 1.0f) * 40.0f) * 0.6f;
        float streak = SkyTone.smooth(0.55f, 0.78f, SkyNoise.fbm(x * 1.3f + t * 0.2f, y * 9.0f, z * 1.3f, 3)) * (1.0f - rise) * SkyTone.smooth(0.02f, 0.12f, y);
        float low = SkyTone.smooth(0.0f, 0.35f, y);
        for (int c = 0; c < 3; ++c) {
            float horizon = look.accentRgb[c] + (look.baseRgb[c] - look.accentRgb[c]) * low;
            float top = look.deepRgb[c] * 0.9f + 0.12f * (c == 2 ? 1.0f : (c == 0 ? 0.5f : 0.0f));
            float sky = horizon + (top - horizon) * rise;
            out[at + c] = sky * (0.42f + 0.38f * (1.0f - rise)) + look.accentRgb[c] * glow + look.baseRgb[c] * streak * 0.45f;
        }
    }

    static void lava(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float flow = t * 0.4f;
        float warp = SkyNoise.fbm(x * 1.5f + flow, y * 1.5f, z * 1.5f - flow, 3);
        float ridge = 1.0f - Math.abs(2.0f * SkyNoise.fbm(x * 2.2f + warp * 1.6f, y * 2.2f - flow * 0.5f, z * 2.2f + warp * 1.6f, 4) - 1.0f);
        float crack = SkyTone.smooth(0.8f, 0.97f, ridge);
        float crust = 0.35f + 0.65f * warp;
        float pulse = 0.85f + 0.15f * (float)Math.sin(t * 3.0f + warp * 6.0f);
        for (int c = 0; c < 3; ++c) {
            out[at + c] = (look.deepRgb[c] * 0.5f * crust + look.baseRgb[c] * crack * 0.7f + look.accentRgb[c] * crack * crack * 0.9f) * pulse;
        }
    }

    static void embers(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float rise = SkyTone.smooth(0.0f, 0.8f, y);
        float smoke = SkyNoise.fbm(x * 1.6f, y * 1.6f - t * 0.3f, z * 1.6f, 3);
        float speck = SkyTone.smooth(0.84f, 0.96f, SkyNoise.value(x * 26.0f + t * 0.2f, y * 26.0f - t * 2.0f, z * 26.0f));
        float flicker = 0.6f + 0.4f * (float)Math.sin(t * 7.0f + x * 40.0f + z * 31.0f);
        for (int c = 0; c < 3; ++c) {
            out[at + c] = look.deepRgb[c] * 0.4f * (1.0f - 0.5f * rise) + look.baseRgb[c] * 0.22f * (1.0f - rise) * smoke + look.accentRgb[c] * speck * flicker * 1.3f;
        }
    }

    static void voidSky(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float side = x * RIFT[0] + y * RIFT[1] + z * RIFT[2];
        float grain = SkyNoise.fbm(x * 5.0f + t * 0.06f, y * 5.0f, z * 5.0f, 4);
        float rift = (float)Math.exp(-side * side / 0.004f) * (0.3f + 0.7f * grain);
        float halo = (float)Math.exp(-side * side / 0.05f) * 0.18f;
        float facing = x * HOLE[0] + y * HOLE[1] + z * HOLE[2];
        float angle = (float)Math.acos(Math.max(-1.0f, Math.min(1.0f, facing)));
        float ring = angle < 0.2f ? 0.0f : (float)Math.exp(-(angle - 0.2f - 0.03f) * (angle - 0.2f - 0.03f) / 0.0018f);
        float swirl = 0.6f + 0.4f * (float)Math.sin(Math.atan2(y - HOLE[1], x - HOLE[0]) * 3.0 + (double)(t * 1.5f));
        float shade = angle < 0.2f ? 0.0f : 1.0f;
        for (int c = 0; c < 3; ++c) {
            out[at + c] = shade * (look.baseRgb[c] * (halo + 0.05f) + look.accentRgb[c] * rift * 0.8f + (look.accentRgb[c] + (1.0f - look.accentRgb[c]) * 0.4f) * ring * swirl * 1.2f);
        }
    }

    static void ethereal(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float rise = SkyTone.smooth(0.05f, 0.9f, y);
        float veil = SkyTone.smooth(0.4f, 0.8f, SkyNoise.fbm(x * 1.4f + t * 0.2f, y * 3.0f, z * 1.4f - t * 0.1f, 4));
        float turn = (float)Math.atan2(z, x);
        float ray = (float)Math.pow(0.5 + 0.5 * Math.sin(turn * 9.0f + veil * 4.0f + t * 0.3f), 6.0) * rise;
        for (int c = 0; c < 3; ++c) {
            float color = look.baseRgb[c] + (look.accentRgb[c] - look.baseRgb[c]) * veil;
            out[at + c] = color * (0.22f + 0.5f * veil) + look.accentRgb[c] * ray * 0.25f + 0.04f;
        }
    }
}

