/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.Locale;
import net.millida.core.hud.HudHooks;

public final class Borderless {
    private static final Borderless CLIENT = new Borderless();
    private boolean covering;
    private boolean fromFullscreen;

    Borderless() {
    }

    public static Borderless client() {
        return CLIENT;
    }

    public static boolean wanted() {
        return HudHooks.active("windowed_fullscreen");
    }

    public Step step(boolean wanted, boolean fullscreen, boolean onMonitor) {
        if (wanted) {
            if (fullscreen) {
                if (!this.covering) {
                    this.fromFullscreen = true;
                }
                return Step.LEAVE_FULLSCREEN;
            }
            if (onMonitor || this.covering) {
                return Step.NONE;
            }
            this.covering = true;
            return Step.COVER;
        }
        boolean back = this.fromFullscreen;
        this.fromFullscreen = false;
        if (this.covering) {
            this.covering = false;
            return back ? Step.UNCOVER_TO_FULLSCREEN : Step.UNCOVER;
        }
        return back && !fullscreen ? Step.FULLSCREEN : Step.NONE;
    }

    public void coverFailed() {
        this.covering = false;
    }

    public static int[] cover(int[] window, int[][] monitors) {
        return Borderless.cover(window, monitors, System.getProperty("os.name", ""));
    }

    static int[] cover(int[] window, int[][] monitors, String osName) {
        int[] nArray;
        int[] best = null;
        long bestShared = -1L;
        for (int[] monitor : monitors) {
            long shared;
            if (monitor == null || monitor.length < 4 || monitor[2] <= 0 || monitor[3] <= 0 || (shared = Borderless.overlap(window[0], window[2], monitor[0], monitor[2]) * Borderless.overlap(window[1], window[3], monitor[1], monitor[3])) <= bestShared) continue;
            bestShared = shared;
            best = monitor;
        }
        if (best == null) {
            nArray = null;
        } else {
            int[] nArray2 = new int[4];
            nArray2[0] = best[0];
            nArray2[1] = best[1];
            nArray2[2] = best[2];
            nArray = nArray2;
            nArray2[3] = Borderless.height((int)best[3], osName);
        }
        return nArray;
    }

    private static long overlap(int start, int length, int otherStart, int otherLength) {
        long from = Math.max(start, otherStart);
        long to = Math.min((long)start + (long)length, (long)otherStart + (long)otherLength);
        return Math.max(0L, to - from);
    }

    static int height(int monitorHeight, String osName) {
        String name = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        return name.startsWith("windows") ? monitorHeight + 1 : monitorHeight;
    }

    public static enum Step {
        NONE(false, false, false),
        LEAVE_FULLSCREEN(true, false, false),
        COVER(false, true, false),
        UNCOVER(false, false, true),
        UNCOVER_TO_FULLSCREEN(true, false, true),
        FULLSCREEN(true, false, false);

        public final boolean toggles;
        public final boolean covers;
        public final boolean uncovers;

        private Step(boolean toggles, boolean covers, boolean uncovers) {
            this.toggles = toggles;
            this.covers = covers;
            this.uncovers = uncovers;
        }
    }
}

