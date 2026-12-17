/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.cinema;

import java.util.Random;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.visual.cinema.Overlays;
import net.millida.core.hud.visual.fx.FxEase;

public final class CinemaLook {
    public static final String WIDE = "2.39";
    public static final String UNIVISIUM = "2.00";
    public static final String FLAT = "1.85";
    public static final String GRADE_NONE = "none";
    public static final String GRADE_MUTED = "muted";
    public static final String GRADE_WARM = "warm";
    public static final String GRADE_COLD = "cold";
    public static final String GRADE_NOIR = "noir";
    public static final String FORMAT = "format";
    public static final String SMOOTH = "smooth";
    public static final String GRAIN = "grain";
    public static final String GRADE = "grade";
    public static final String VIGNETTE = "vignette";
    public static final String HIDE_HUD = "hideHud";
    public static final int GRAIN_SIZE = 256;
    public static final int GRAIN_FRAMES = 3;
    public static final long GRAIN_FRAME_MS = 60L;
    static final int GRAIN_MAX_ALPHA = 46;
    static final long APPEAR_MS = 700L;
    static final long GONE_MS = 400L;
    static final float MUTED_SHARE = 0.35f;
    static final float TINT_ALPHA = 0.07f;
    static final int WARM_RGB = 16753754;
    static final int COLD_RGB = 5934335;
    static final double RATE_PER_STEP = 1.6;
    static final double NANOS_PER_SECOND = 1.0E9;
    static final double FIRST_FRAME_SECONDS = 0.016666666666666666;
    static final double MAX_FRAME_SECONDS = 0.1;
    private static int[][] grain;
    private static long shownSince;
    private static long lastDrawn;
    private static double pendingX;
    private static double pendingY;
    private static boolean mouseTimed;
    private static long mouseNanos;

    private CinemaLook() {
    }

    static boolean on() {
        return HudHooks.active("cinema_mode");
    }

    public static float barHeight(String format, int width, int height, float appear) {
        float ratio = CinemaLook.ratio(format);
        float visible = (float)width / ratio;
        if (visible >= (float)height) {
            return 0.0f;
        }
        return ((float)height - visible) / 2.0f * FxEase.clamp(appear);
    }

    static float ratio(String format) {
        if (UNIVISIUM.equals(format)) {
            return 2.0f;
        }
        if (FLAT.equals(format)) {
            return 1.85f;
        }
        return 2.39f;
    }

    public static float appear(long now) {
        if (lastDrawn == Long.MIN_VALUE || now - lastDrawn > 400L || now < lastDrawn) {
            shownSince = now;
        }
        lastDrawn = now;
        return FxEase.outCubic(FxEase.clamp((float)(now - shownSince) / 700.0f));
    }

    static float desaturation() {
        if (!CinemaLook.on()) {
            return 0.0f;
        }
        String grade = HudHooks.state("cinema_mode").text(GRADE);
        if (GRADE_NOIR.equals(grade)) {
            return 1.0f;
        }
        return GRADE_MUTED.equals(grade) ? 0.35f : 0.0f;
    }

    static boolean hidesHud() {
        return CinemaLook.on() && HudHooks.bool("cinema_mode", HIDE_HUD);
    }

    public static void tint(HudCanvas canvas, int width, int height, String grade, float appear) {
        if (GRADE_WARM.equals(grade)) {
            Overlays.fill(canvas, width, height, 16753754, 0.07f * appear);
        } else if (GRADE_COLD.equals(grade)) {
            Overlays.fill(canvas, width, height, 5934335, 0.07f * appear);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void grain(HudCanvas canvas, int width, int height, float strength, long now) {
        if (strength <= 0.004f) {
            return;
        }
        int frame = (int)(now / 60L % 3L);
        int[] pixels = CinemaLook.grainPixels(frame);
        int scale = Math.max(1, canvas.guiScale());
        float tile = 256.0f / (float)scale;
        int offset = (int)(now / 60L * 37L % 256L);
        Gfx.pushAlpha(strength);
        try {
            for (float y = (float)(-offset) / (float)scale; y < (float)height; y += tile) {
                for (float x = (float)(-offset) / (float)scale; x < (float)width; x += tile) {
                    if (Gfx.image(canvas, "cinema.grain." + frame, pixels, 256, 256, x, y, tile, tile)) continue;
                    return;
                }
            }
        }
        finally {
            Gfx.popAlpha();
        }
    }

    static synchronized int[] grainPixels(int frame) {
        if (grain == null) {
            grain = new int[3][];
            for (int f = 0; f < 3; ++f) {
                CinemaLook.grain[f] = CinemaLook.noise(new Random(794170L + (long)f * 104729L));
            }
        }
        return grain[Math.max(0, Math.min(2, frame))];
    }

    static int[] noise(Random random) {
        int[] out = new int[65536];
        for (int i = 0; i < out.length; ++i) {
            double value = random.nextGaussian() * 0.5;
            int alpha = (int)Math.min(46.0, Math.abs(value) * 46.0);
            out[i] = alpha << 24 | (value >= 0.0 ? 0xFFFFFF : 0);
        }
        return out;
    }

    public static synchronized void smooth(double[] turn, long nanos) {
        int speed;
        ModuleState state = CinemaLook.on() ? HudHooks.state("cinema_mode") : null;
        int n = speed = state == null ? 0 : state.integer(SMOOTH);
        if (speed <= 0) {
            pendingX = 0.0;
            pendingY = 0.0;
            mouseTimed = false;
            return;
        }
        double seconds = mouseTimed ? (double)(nanos - mouseNanos) / 1.0E9 : 0.016666666666666666;
        mouseTimed = true;
        mouseNanos = nanos;
        seconds = Math.max(0.0, Math.min(0.1, seconds));
        double share = 1.0 - Math.exp((double)(-(11 - Math.min(10, speed))) * 1.6 * seconds);
        turn[0] = (pendingX += turn[0]) * share;
        turn[1] = (pendingY += turn[1]) * share;
        pendingX -= turn[0];
        pendingY -= turn[1];
    }

    static {
        shownSince = Long.MIN_VALUE;
        lastDrawn = Long.MIN_VALUE;
    }
}

