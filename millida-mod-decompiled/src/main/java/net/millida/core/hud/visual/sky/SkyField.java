/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import net.millida.core.hud.visual.sky.SkyLook;
import net.millida.core.hud.visual.sky.SkyNoise;
import net.millida.core.hud.visual.sky.SkyPresets;
import net.millida.core.hud.visual.sky.SkyTone;

public final class SkyField {
    static final float HORIZON_LOW = -0.1f;
    static final float HORIZON_HIGH = 0.28f;
    static final float NEBULA_SCALE = 1.9f;
    static final float NEBULA_WARP = 1.8f;
    static final int OCTAVES = 4;
    static final int VORTEX_ARMS = 3;
    static final float VORTEX_TWIST = 6.0f;
    static final float GALAXY_WIDTH = 0.03f;
    static final float GALAXY_HALO = 0.15f;
    static final float GALAXY_RIFT = 0.012f;
    static final float CLOUD_LIFT = 0.28f;
    static final float AURORA_HEIGHT = 0.35f;
    private static final float[] WHITE = new float[]{1.0f, 1.0f, 1.0f};
    private static final float[] GALAXY_NORMAL = SkyField.unit(0.46f, 0.58f, 0.67f);
    private static final float[] GALAXY_CORE = SkyField.core();

    private SkyField() {
    }

    public static float horizon(float y) {
        return SkyTone.smooth(-0.1f, 0.28f, y);
    }

    public static void sample(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        out[at] = 0.0f;
        out[at + 1] = 0.0f;
        out[at + 2] = 0.0f;
        float fade = SkyField.horizon(y);
        if (fade <= 0.0f) {
            return;
        }
        String style = look.style;
        if (SkyPresets.has(style)) {
            SkyPresets.sample(look, x, y, z, t, out, at);
        } else if ("vortex".equals(style)) {
            SkyField.vortex(look, x, y, z, t, out, at);
        } else if ("aurora".equals(style)) {
            SkyField.aurora(look, y, out, at);
        } else if ("galaxy".equals(style)) {
            SkyField.galaxy(look, x, y, z, t, out, at);
        } else if ("clouds".equals(style)) {
            SkyField.clouds(look, x, y, z, t, out, at);
        } else if ("gradient".equals(style)) {
            SkyField.gradient(look, x, y, z, t, out, at);
        } else {
            SkyField.nebula(look, x, y, z, t, out, at);
        }
        out[at] = SkyTone.clamp(out[at] * fade);
        out[at + 1] = SkyTone.clamp(out[at + 1] * fade);
        out[at + 2] = SkyTone.clamp(out[at + 2] * fade);
    }

    static void nebula(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float px = x * 1.9f;
        float py = y * 1.9f;
        float pz = z * 1.9f;
        float drift = t * 0.3f;
        float qx = SkyNoise.fbm(px + drift, py, pz, 4);
        float qy = SkyNoise.fbm(px + 5.2f, py - drift, pz + 1.3f, 4);
        float qz = SkyNoise.fbm(px - 3.1f, py + 2.8f, pz + drift, 4);
        float f = SkyNoise.fbm(px + 1.8f * qx + 1.7f, py + 1.8f * qy + 9.2f, pz + 1.8f * qz - 4.4f + t * 0.15f, 4);
        float density = SkyTone.smooth(0.4f, 0.82f, f);
        float bright = SkyTone.clamp(density * density * 1.6f);
        float vein = SkyTone.clamp(Math.abs(qx - qy) * 2.2f) * 0.6f;
        float glow = density * (0.2f + 0.85f * density);
        for (int c = 0; c < 3; ++c) {
            float dim = look.baseRgb[c] * 0.45f + (look.deepRgb[c] - look.baseRgb[c] * 0.45f) * 0.5f;
            float lit = look.baseRgb[c] * 1.25f + (look.accentRgb[c] - look.baseRgb[c] * 1.25f) * 0.4f;
            float color = dim + (lit - dim) * bright;
            color += (look.accentRgb[c] - color) * vein;
            out[at + c] = color * glow;
        }
    }

    static void vortex(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float radius = (float)Math.sqrt(x * x + z * z);
        float angle = (float)Math.atan2(z, x);
        float spiral = angle + radius * 6.0f - t * 0.6f;
        float arm = 0.5f + 0.5f * (float)Math.cos(3.0f * spiral);
        float grain = SkyNoise.fbm(x * 3.0f + t * 0.1f, y * 3.0f, z * 3.0f - t * 0.1f, 4);
        float mask = SkyTone.smooth(0.45f, 0.95f, arm * 0.65f + grain * 0.55f);
        float core = (float)Math.exp(-radius * 5.0f) * (0.6f + 0.6f * grain);
        for (int c = 0; c < 3; ++c) {
            float armColor = look.baseRgb[c] + (look.accentRgb[c] - look.baseRgb[c]) * mask * mask;
            float coreColor = look.accentRgb[c] + (WHITE[c] - look.accentRgb[c]) * 0.45f;
            out[at + c] = armColor * mask * 0.75f + coreColor * core + look.deepRgb[c] * (1.0f - mask) * 0.18f;
        }
    }

    static void aurora(SkyLook look, float y, float[] out, int at) {
        float d = y - 0.35f;
        float glow = (float)Math.exp(-d * d / 0.08f);
        for (int c = 0; c < 3; ++c) {
            out[at + c] = look.deepRgb[c] * 0.35f * (0.4f + 0.6f * y) + look.accentRgb[c] * glow * 0.12f;
        }
    }

    static void galaxy(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float side = x * GALAXY_NORMAL[0] + y * GALAXY_NORMAL[1] + z * GALAXY_NORMAL[2];
        float band = (float)Math.exp(-side * side / 0.03f);
        float halo = (float)Math.exp(-side * side / 0.15f) * 0.15f;
        float cloud = SkyNoise.fbm(x * 4.0f + t * 0.05f, y * 4.0f, z * 4.0f, 4);
        float dust = SkyField.dust(x, y, z, t) * (float)Math.exp(-side * side / 0.012f);
        float glow = (band * (0.3f + 1.1f * cloud * cloud) + halo) * (1.0f - 0.8f * dust);
        float dx = x - GALAXY_CORE[0];
        float dy = y - GALAXY_CORE[1];
        float dz = z - GALAXY_CORE[2];
        float core = (float)Math.exp(-(dx * dx + dy * dy + dz * dz) * 5.0f) * 0.9f * (1.0f - 0.5f * dust);
        float warm = SkyTone.clamp(band * 0.8f + core);
        for (int c = 0; c < 3; ++c) {
            float hot = look.accentRgb[c] + (WHITE[c] - look.accentRgb[c]) * 0.35f;
            float color = look.baseRgb[c] + (hot - look.baseRgb[c]) * warm;
            out[at + c] = color * (glow + core) + look.deepRgb[c] * 0.2f * (0.5f + 0.5f * y);
        }
    }

    static float dust(float x, float y, float z, float t) {
        return SkyTone.smooth(0.33f, 0.83f, SkyNoise.fbm(x * 2.0f + 3.0f, y * 2.0f, z * 2.0f - t * 0.04f, 2));
    }

    static float[] galaxyNormal() {
        return (float[])GALAXY_NORMAL.clone();
    }

    static float[] galaxyCore() {
        return (float[])GALAXY_CORE.clone();
    }

    static void clouds(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float lift = 1.0f / Math.max(0.16f, y + 0.28f);
        float u = x * lift * 0.8f + t * 0.5f;
        float v = z * lift * 0.8f + t * 0.18f;
        float shape = SkyNoise.fbm(u, 0.7f, v, 4);
        float detail = SkyNoise.fbm(u * 2.7f + 5.0f, 3.1f + t * 0.1f, v * 2.7f, 3);
        float cloud = SkyTone.smooth(0.5f, 0.7f, shape * 0.75f + detail * 0.35f);
        float rim = SkyTone.smooth(0.2f, 0.6f, cloud) * (1.0f - SkyTone.smooth(0.6f, 1.0f, cloud));
        for (int c = 0; c < 3; ++c) {
            float tone = look.baseRgb[c] + (look.accentRgb[c] - look.baseRgb[c]) * 0.55f;
            float sky = look.deepRgb[c] * 0.15f + look.baseRgb[c] * 0.08f * (0.5f + 0.5f * y);
            out[at + c] = sky + tone * (0.45f + 0.55f * detail) * cloud * 0.85f + look.accentRgb[c] * rim * 0.3f;
        }
    }

    static void gradient(SkyLook look, float x, float y, float z, float t, float[] out, int at) {
        float rise = SkyTone.smooth(0.0f, 0.85f, y);
        float sweep = 0.5f + 0.5f * (float)Math.sin(Math.atan2(z, x) * 2.0 + (double)(t * 0.4f));
        float glowLine = (float)Math.exp(-(y - 0.12f) * (y - 0.12f) / 0.01f) * (0.25f + 0.2f * sweep);
        for (int c = 0; c < 3; ++c) {
            float color = look.accentRgb[c] + (look.baseRgb[c] - look.accentRgb[c]) * rise;
            out[at + c] = color * (0.62f - 0.12f * rise) + look.accentRgb[c] * glowLine;
        }
    }

    static float[] unit(float x, float y, float z) {
        float length = (float)Math.sqrt(x * x + y * y + z * z);
        return new float[]{x / length, y / length, z / length};
    }

    private static float[] core() {
        float[] n = GALAXY_NORMAL;
        float upX = 0.35f;
        float upY = 1.0f;
        float upZ = 0.2f;
        float along = upX * n[0] + upY * n[1] + upZ * n[2];
        return SkyField.unit(upX - n[0] * along, upY - n[1] * along, upZ - n[2] * along);
    }
}

