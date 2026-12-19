/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL32
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FramePacer;
import org.lwjgl.opengl.GL32;

public final class FrameThrottle {
    private static final long MAX_WAIT_NANOS = 100000000L;
    private static final long MIN_MARK_INTERVAL_NANOS = 250000L;
    private static final long WAIT_SLICE_NANOS = 5000000L;
    private static final double EMA_ALPHA = 0.1;
    private static long lastMarkNanos;
    static Sync sync;
    static int lead;
    private static final int RING = 8;
    private static final long[] marks;
    private static int markCount;
    private static long waitedNanos;
    private static double waitedMsEma;
    private static int boundaries;
    private static int behind;
    private static double behindShareEma;
    private static boolean active;
    private static boolean failed;
    private static boolean loggedActive;
    public static final int OFF_TIMELINE = -1;

    private FrameThrottle() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static int onPassBoundary() {
        if (!failed && FramePacer.wantsThrottle()) {
            int flush;
            long here;
            long now = System.nanoTime();
            if (markCount > 0 && now - lastMarkNanos < 250000L) {
                return -1;
            }
            try {
                here = sync.mark();
            }
            catch (Throwable var17) {
                FrameThrottle.disable(var17);
                return -1;
            }
            lastMarkNanos = now;
            int slot = markCount % 8;
            if (marks[slot] != 0L) {
                FrameThrottle.freeQuietly(marks[slot]);
            }
            FrameThrottle.marks[slot] = here;
            int waitSlot = (++markCount - 1 - lead) % 8;
            long waitFor = markCount > lead ? marks[waitSlot] : 0L;
            active = true;
            if (!loggedActive) {
                loggedActive = true;
                Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u043d\u0438\u0436\u0435 \u0447\u0430\u0441\u0442\u043e\u0442\u044b \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0430 \u2014 \u043f\u043e\u0442\u043e\u043a \u0440\u0435\u043d\u0434\u0435\u0440\u0430 \u0434\u0435\u0440\u0436\u0438\u0442\u0441\u044f \u043d\u0435 \u0434\u0430\u043b\u044c\u0448\u0435 \u0442\u0440\u0451\u0445 \u043f\u0440\u043e\u0445\u043e\u0434\u043e\u0432 \u0432\u043f\u0435\u0440\u0435\u0434\u0438 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u044b, \u0447\u0442\u043e\u0431\u044b \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u043f\u043e\u043f\u0430\u0434\u0430\u043b\u0438 \u043d\u0430 \u044d\u043a\u0440\u0430\u043d \u0432 \u0441\u0432\u043e\u0438 \u043c\u043e\u043c\u0435\u043d\u0442\u044b");
            }
            try {
                long marker;
                if (waitFor != 0L) {
                    ++boundaries;
                    if (!sync.reached(waitFor, false)) {
                        ++behind;
                        long start = System.nanoTime();
                        while (!sync.await(waitFor, 5000000L) && System.nanoTime() - start <= 100000000L) {
                        }
                        waitedNanos += System.nanoTime() - start;
                    }
                }
                FramePacer.noteTimelineBoundary();
                int trailing = 0;
                boolean flushx = true;
                for (int back = 0; back < lead && back < markCount && (marker = marks[(markCount - 1 - back) % 8]) != 0L && !sync.reached(marker, flushx); ++back) {
                    flushx = false;
                    ++trailing;
                }
                int n = trailing;
                return n;
            }
            catch (Throwable var18) {
                FrameThrottle.disable(var18);
                flush = -1;
            }
            finally {
                if (waitFor != 0L && markCount > lead) {
                    FrameThrottle.freeQuietly(waitFor);
                    FrameThrottle.marks[waitSlot] = 0L;
                }
            }
            return flush;
        }
        FrameThrottle.release();
        return -1;
    }

    private static void freeQuietly(long marker) {
        try {
            sync.free(marker);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void onCycle() {
        if (active) {
            waitedMsEma += 0.1 * ((double)waitedNanos / 1000000.0 - waitedMsEma);
            if (boundaries > 0) {
                behindShareEma += 0.1 * ((double)behind / (double)boundaries - behindShareEma);
            }
            waitedNanos = 0L;
            boundaries = 0;
            behind = 0;
        }
    }

    public static void release() {
        if (markCount > 0) {
            for (int i = 0; i < 8; ++i) {
                if (marks[i] == 0L) continue;
                FrameThrottle.freeQuietly(marks[i]);
                FrameThrottle.marks[i] = 0L;
            }
            markCount = 0;
        }
        if (active) {
            active = false;
            waitedNanos = 0L;
            waitedMsEma = 0.0;
            boundaries = 0;
            behind = 0;
            behindShareEma = 0.0;
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static double waitedMillis() {
        return waitedMsEma;
    }

    public static double behindShare() {
        return behindShareEma;
    }

    private static void disable(Throwable t) {
        failed = true;
        FrameThrottle.release();
        Fg.LOGGER.warn("FabiClient FG: \u043e\u0433\u0440\u0430\u043d\u0438\u0447\u0438\u0442\u0435\u043b\u044c \u043e\u0447\u0435\u0440\u0435\u0434\u0438 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u044b \u043e\u0442\u043a\u043b\u044e\u0447\u0451\u043d \u0434\u043e \u043a\u043e\u043d\u0446\u0430 \u0441\u0435\u0441\u0441\u0438\u0438 \u2014 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043f\u0440\u043e\u0434\u043e\u043b\u0436\u0438\u0442 \u0440\u0430\u0431\u043e\u0442\u0430\u0442\u044c \u0431\u0435\u0437 \u043d\u0435\u0433\u043e", t);
    }

    static {
        sync = new GlSync();
        lead = 3;
        marks = new long[8];
    }

    static interface Sync {
        public long mark();

        public boolean reached(long var1, boolean var3);

        public boolean await(long var1, long var3);

        public void free(long var1);
    }

    private static final class GlSync
    implements Sync {
        private GlSync() {
        }

        @Override
        public long mark() {
            long handle = GL32.glFenceSync((int)37143, (int)0);
            if (handle == 0L) {
                throw new IllegalStateException("glFenceSync \u0432\u0435\u0440\u043d\u0443\u043b 0");
            }
            return handle;
        }

        @Override
        public boolean reached(long marker, boolean flush) {
            return this.clientWait(marker, flush, 0L);
        }

        @Override
        public boolean await(long marker, long timeoutNanos) {
            return this.clientWait(marker, true, timeoutNanos);
        }

        private boolean clientWait(long marker, boolean flush, long timeoutNanos) {
            int result = GL32.glClientWaitSync((long)marker, (int)(flush ? 1 : 0), (long)timeoutNanos);
            if (result == 37149) {
                throw new IllegalStateException("glClientWaitSync: GL_WAIT_FAILED");
            }
            return result == 37146 || result == 37148;
        }

        @Override
        public void free(long marker) {
            GL32.glDeleteSync((long)marker);
        }
    }
}

