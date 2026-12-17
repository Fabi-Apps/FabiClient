/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class TotemMotion {
    public static final String CIRCLE = "circle";
    public static final String PULSE = "pulse";
    public static final String SPIRAL = "spiral";
    public static final String BOUNCE = "bounce";
    public static final String WAVE = "wave";
    public static final String FLIP = "flip";
    public static final String DRIFT = "drift";
    public static final String BLAST = "blast";
    public static final String PORTAL = "portal";
    public static final int X = 0;
    public static final int Y = 1;
    public static final int Z = 2;
    public static final int SCALE = 3;
    public static final int TURN_X = 4;
    public static final int TURN_Y = 5;
    public static final int TURN_Z = 6;
    public static final int SIZE = 7;
    static final long SLOWEST_MS = 2000L;
    static final long STEP_MS = 130L;
    static final float BASE_SCALE = 0.8f;
    static final float VIEW_HALF = 0.7f;
    static final float FADE_FROM = 0.85f;
    private static final float[] FRAME = new float[7];
    private static volatile long started = -1L;

    private TotemMotion() {
    }

    public static void start(long now) {
        started = now;
    }

    public static long durationMs(int speed) {
        return 2000L - (long)(Math.max(1, Math.min(10, speed)) - 1) * 130L;
    }

    public static float[] frame(long now) {
        ModuleState state;
        ModuleState moduleState = state = HudHooks.active("totem_animation") ? HudHooks.state("totem_animation") : null;
        if (state == null || started < 0L) {
            return null;
        }
        float progress = (float)(now - started) / (float)TotemMotion.durationMs(state.integer("speed"));
        TotemMotion.pose(state.text("style"), progress, now, FRAME);
        return FRAME;
    }

    static float pop(float p) {
        float p2 = p * p;
        float p3 = p2 * p;
        return 10.25f * p3 * p2 - 24.95f * p2 * p2 + 25.5f * p3 - 13.8f * p2 + 4.0f * p;
    }

    public static void pose(String style, float progress, long now, float[] out) {
        float a;
        float reach;
        float p = Math.max(0.0f, Math.min(1.0f, progress));
        double rad = Math.PI / 180;
        float near = (float)Math.sin((double)TotemMotion.pop(p) * Math.PI);
        float depth = -10.0f + 9.0f * near;
        float sx = 0.0f;
        float sy = 0.0f;
        float grow = 1.0f;
        float rx = 0.0f;
        float ry = 0.0f;
        float rz = 0.0f;
        if (CIRCLE.equals(style)) {
            reach = p * 0.9f;
            a = p * 720.0f;
            sx = (float)Math.cos((double)a * rad) * reach;
            sy = (float)Math.sin((double)a * rad) * reach;
            rz = -a;
        } else if (PULSE.equals(style)) {
            grow = 1.0f + 0.25f * (float)Math.sin((double)p * Math.PI * 4.0);
        } else if (SPIRAL.equals(style)) {
            reach = (1.0f - p) * 1.1f;
            a = p * 1080.0f;
            sx = (float)Math.cos((double)a * rad) * reach;
            sy = (float)Math.sin((double)a * rad) * reach + p * 0.6f;
            ry = a;
        } else if (BOUNCE.equals(style)) {
            sy = (float)Math.abs(Math.sin((double)p * Math.PI * 3.0)) * (1.0f - p) * 0.9f;
            rx = p * 180.0f;
        } else if (WAVE.equals(style)) {
            sx = (float)Math.sin((double)p * Math.PI * 2.0) * 0.6f;
            sy = (float)Math.cos((double)p * Math.PI * 3.0) * 0.3f;
            rz = (float)Math.sin((double)p * Math.PI * 2.0) * 45.0f;
        } else if (FLIP.equals(style)) {
            rx = p * 360.0f;
            ry = p * 180.0f;
            rz = p * 90.0f;
        } else if (DRIFT.equals(style)) {
            sx = p * p * 1.8f;
            sy = (float)Math.sin((double)p * Math.PI) * 0.3f;
            rz = p * 720.0f;
        } else if (BLAST.equals(style)) {
            float shake = 0.12f * (1.0f - p);
            sx = (TotemMotion.jitter(now, 1) - 0.5f) * shake;
            sy = (TotemMotion.jitter(now, 2) - 0.5f) * shake;
            grow = 1.0f + p * 1.5f;
            rz = TotemMotion.jitter(now, 3) * 360.0f;
        } else if (PORTAL.equals(style)) {
            grow = 1.0f - p * p;
            rz = p * 1440.0f;
            ry = p * 180.0f;
        } else {
            ry = 900.0f * Math.abs(near);
        }
        float fade = p < 0.85f ? 1.0f : Math.max(0.0f, (1.0f - p) / 0.14999998f);
        float view = -depth * 0.7f;
        out[0] = sx * view;
        out[1] = sy * view;
        out[2] = depth;
        out[3] = progress >= 1.0f ? 0.0f : 0.8f * grow * fade;
        out[4] = rx;
        out[5] = ry;
        out[6] = rz;
    }

    static float jitter(long now, int salt) {
        long h = now / 16L * -7046029254386353131L + (long)salt * -4417276706812531889L;
        h ^= h >>> 31;
        h *= -4658895280553007687L;
        h ^= h >>> 29;
        return (float)(h >>> 40 & 0xFFFFFFL) / 1.6777216E7f;
    }
}

