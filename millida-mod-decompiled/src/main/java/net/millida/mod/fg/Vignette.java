/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.Std140;
import net.millida.mod.fg.TexView;

public final class Vignette {
    private static boolean seen;
    private static float pendingR;
    private static float pendingG;
    private static float pendingB;
    private static int pendingQuadW;
    private static int pendingQuadH;
    private static boolean currOn;
    private static float currR;
    private static float currG;
    private static float currB;
    private static int quadW;
    private static int quadH;
    private static boolean prevOn;
    private static float prevR;
    private static float prevG;
    private static float prevB;
    private static long loggedAt;
    private static TexView view;

    private Vignette() {
    }

    public static TexView viewOr(TexView fallback) {
        return view != null ? view : fallback;
    }

    public static Std140 putNone(Std140 s) {
        return s.putVec4(0.0f, 0.0f, 0.0f, 0.0f);
    }

    public static void record(float r, float g, float b, int quadW, int quadH) {
        seen = true;
        pendingR = r;
        pendingG = g;
        pendingB = b;
        pendingQuadW = Math.max(1, quadW);
        pendingQuadH = Math.max(1, quadH);
    }

    public static void recordArgb(int argb, int quadW, int quadH) {
        Vignette.record((float)(argb >> 16 & 0xFF) / 255.0f, (float)(argb >> 8 & 0xFF) / 255.0f, (float)(argb & 0xFF) / 255.0f, quadW, quadH);
    }

    public static void latch() {
        prevOn = currOn;
        prevR = currR;
        prevG = currG;
        prevB = currB;
        currOn = seen && FgConfig.get().isFrameGenVignette() && Math.max(pendingR, Math.max(pendingG, pendingB)) > 0.0f;
        boolean bl = prevOn = prevOn && FgConfig.get().isFrameGenVignette();
        if (currOn) {
            currR = pendingR;
            currG = pendingG;
            currB = pendingB;
            quadW = pendingQuadW;
            quadH = pendingQuadH;
        } else {
            currR = 0.0f;
            currG = 0.0f;
            currB = 0.0f;
        }
        seen = false;
        TexView texView = view = !currOn && !prevOn ? null : GpuCompat.vignetteView();
        if (view == null) {
            currOn = false;
            prevOn = false;
        }
        long now = System.nanoTime();
        if (currOn && now - loggedAt > 10000000000L && FgConfig.get().isPerformanceOverlayEnabled()) {
            loggedAt = now;
            Fg.LOGGER.info("FabiClient FG: \u0432\u0438\u043d\u044c\u0435\u0442\u043a\u0430 \u0432\u0430\u043d\u0438\u043b\u0438 ({}, {}, {}) -- \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u043d\u0430\u043a\u043b\u0430\u0434\u044b\u0432\u0430\u0435\u0442 \u0435\u0451 \u0441\u0430\u043c\u0430, \u043a\u0440\u0430\u044f \u043d\u0435 \u0431\u0435\u0440\u0443\u0442\u0441\u044f \u0438\u0437 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0435\u0433\u043e \u043a\u0430\u0434\u0440\u0430", new Object[]{Float.valueOf(currR), Float.valueOf(currG), Float.valueOf(currB)});
        }
    }

    public static boolean active() {
        return currOn;
    }

    public static boolean anyActive() {
        return currOn || prevOn;
    }

    public static Std140 putCurr(Std140 s) {
        return s.putVec4(currR, currG, currB, currOn ? 1.0f : 0.0f);
    }

    public static Std140 putPrev(Std140 s) {
        return s.putVec4(prevR, prevG, prevB, prevOn ? 1.0f : 0.0f);
    }

    public static Std140 putMap(Std140 s, int frameHeight) {
        return s.putVec4(1.0f / (float)quadW, 1.0f / (float)quadH, frameHeight, 0.0f);
    }

    static {
        quadW = 1;
        quadH = 1;
    }
}

