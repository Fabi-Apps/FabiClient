/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;

public final class FrameGenStats {
    private static final long REPORT_INTERVAL_NANOS = 1000000000L;
    private static long windowStartNanos;
    private static int realFrames;
    private static int generatedFrames;
    private static volatile int displayRealFps;
    private static volatile int displayGeneratedFps;

    private FrameGenStats() {
    }

    public static void recordCycle(int generated) {
        ++realFrames;
        generatedFrames += Math.max(0, generated);
        FrameGenStats.report();
    }

    public static void recordRealOnly() {
        ++realFrames;
        FrameGenStats.report();
    }

    public static void reset() {
        windowStartNanos = 0L;
        realFrames = 0;
        generatedFrames = 0;
        displayRealFps = 0;
        displayGeneratedFps = 0;
    }

    public static int getDisplayRealFps() {
        return displayRealFps;
    }

    public static int getDisplayGeneratedFps() {
        return displayGeneratedFps;
    }

    private static void report() {
        long now = System.nanoTime();
        if (windowStartNanos == 0L) {
            windowStartNanos = now;
        } else {
            long elapsed = now - windowStartNanos;
            if (elapsed >= 1000000000L) {
                double seconds = (double)elapsed / 1.0E9;
                displayRealFps = (int)Math.round((double)realFrames / seconds);
                displayGeneratedFps = (int)Math.round((double)generatedFrames / seconds);
                if (generatedFrames > 0 && FgConfig.get().isPerformanceOverlayEnabled()) {
                    Fg.LOGGER.info("FabiClient FG: \u043d\u0430 \u044d\u043a\u0440\u0430\u043d \u0443\u0445\u043e\u0434\u0438\u0442 {} \u043a\u0430\u0434\u0440\u043e\u0432/\u0441 = {} \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0445 + {} \u0441\u0433\u0435\u043d\u0435\u0440\u0438\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0445 (F3 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0435)", new Object[]{displayRealFps + displayGeneratedFps, displayRealFps, displayGeneratedFps});
                }
                windowStartNanos = now;
                realFrames = 0;
                generatedFrames = 0;
            }
        }
    }
}

