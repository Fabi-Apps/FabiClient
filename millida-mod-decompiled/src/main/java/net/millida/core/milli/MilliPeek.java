/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

public final class MilliPeek {
    public static final long[] WAITS = new long[]{180000L, 600000L, 1800000L};
    static final long TOUCH_SETTLE = 700L;
    static final long TOUCH_FRESH = 60000L;

    private MilliPeek() {
    }

    public static boolean may(Situation s) {
        if (!s.hidden || s.quiet || s.peeking || s.peekedThisLaunch || s.peeks < 0 || s.peeks >= WAITS.length) {
            return false;
        }
        if (s.inWorld || s.fighting || s.typing || s.bubbleOpen || s.held) {
            return false;
        }
        return s.menuMillis >= WAITS[s.peeks] && s.sinceTouch >= 700L && s.sinceTouch < 60000L;
    }

    public static String tipKey(int peek) {
        if (peek == 1) {
            return "milli.peek.first";
        }
        return peek == WAITS.length ? "milli.peek.last" : null;
    }

    public static final class Situation {
        public boolean hidden;
        public boolean quiet;
        public boolean peeking;
        public boolean peekedThisLaunch;
        public int peeks;
        public boolean inWorld;
        public boolean fighting;
        public boolean typing;
        public boolean bubbleOpen;
        public boolean held;
        public long menuMillis;
        public long sinceTouch;
    }
}

