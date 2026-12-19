/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Fg;
import net.millida.mod.fg.VersionCompat;

public final class DisplayResolutionDetector {
    private static final int QHD_WIDTH = 2560;
    private static final int QHD_HEIGHT = 1440;
    private static final int FALLBACK_REFRESH_HZ = 60;
    private static Boolean lowResolution;
    private static Integer refreshRateHz;

    private DisplayResolutionDetector() {
    }

    public static int getRefreshRateHz() {
        if (refreshRateHz == null) {
            refreshRateHz = DisplayResolutionDetector.detectRefreshRate();
        }
        return refreshRateHz;
    }

    private static int detectRefreshRate() {
        try {
            int[] mode = VersionCompat.primaryDisplayMode();
            if (mode != null && mode[2] > 0) {
                Fg.LOGGER.info("FabiClient FG: \u0447\u0430\u0441\u0442\u043e\u0442\u0430 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u044f \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0430 {} \u0413\u0446", (Object)mode[2]);
                return mode[2];
            }
        }
        catch (Throwable var1) {
            Fg.LOGGER.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u043f\u0440\u0435\u0434\u0435\u043b\u0438\u0442\u044c \u0447\u0430\u0441\u0442\u043e\u0442\u0443 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u044f \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0430", var1);
        }
        return 60;
    }

    public static boolean isLowResolution() {
        if (lowResolution == null) {
            lowResolution = DisplayResolutionDetector.detect();
        }
        return lowResolution;
    }

    private static boolean detect() {
        try {
            int[] mode = VersionCompat.primaryDisplayMode();
            if (mode == null) {
                return false;
            }
            boolean low = mode[0] < 2560 || mode[1] < 1440;
            Fg.LOGGER.info("FabiClient FG: \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u0438\u0435 \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0430 {}x{} -> {}", new Object[]{mode[0], mode[1], low ? "<= FullHD (\u043d\u0430\u0434\u0431\u0430\u0432\u043a\u0430 \u043a renderScale)" : ">= QHD (\u0431\u0435\u0437 \u043d\u0430\u0434\u0431\u0430\u0432\u043a\u0438)"});
            return low;
        }
        catch (Throwable var2) {
            Fg.LOGGER.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u043f\u0440\u0435\u0434\u0435\u043b\u0438\u0442\u044c \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u0438\u0435 \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0430 \u2014 \u043d\u0430\u0434\u0431\u0430\u0432\u043a\u0430 \u043a renderScale \u043d\u0435 \u043f\u0440\u0438\u043c\u0435\u043d\u044f\u0435\u0442\u0441\u044f", var2);
            return false;
        }
    }
}

