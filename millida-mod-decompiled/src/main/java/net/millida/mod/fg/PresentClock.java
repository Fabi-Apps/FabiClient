/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL32
 *  org.lwjgl.opengl.GL33
 */
package net.millida.mod.fg;

import net.millida.mod.fg.AsyncPresenter;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.PresentPacing;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;

public final class PresentClock {
    private static final int RING = 64;
    private static final long CALIBRATE_EVERY_NANOS = 1000000000L;
    static Stamps stamps = new GlStamps();
    private static final int[] slotOf = new int[64];
    private static final long[] issuedAt = new long[64];
    private static long issued;
    private static long collected;
    private static long offsetNanos;
    private static long calibratedAt;
    private static boolean failed;
    public static final int MARK_GENERATED = -2;
    public static final int MARK_GENERATING = -3;

    private PresentClock() {
    }

    public static void stamp(int slotId) {
        if (!failed) {
            if (issued - collected >= 64L) {
                collected = issued - 64L + 1L;
            }
            int i = (int)(issued % 64L);
            try {
                stamps.issue(i);
            }
            catch (Throwable var3) {
                PresentClock.fail(var3);
                return;
            }
            PresentClock.slotOf[i] = slotId;
            PresentClock.issuedAt[i] = System.nanoTime();
            ++issued;
        }
    }

    public static void collect() {
        if (!(failed || collected == issued && AsyncPresenter.peekShown() == null)) {
            try {
                long now = System.nanoTime();
                if (calibratedAt == 0L || now - calibratedAt > 1000000000L) {
                    offsetNanos = stamps.gpuNow() - System.nanoTime();
                    calibratedAt = now;
                }
                while (true) {
                    int i = (int)(collected % 64L);
                    boolean ready = collected != issued && stamps.ready(i);
                    long[] other = AsyncPresenter.peekShown();
                    if (ready) {
                        long raw = stamps.read(i);
                        if (other != null && other[1] < raw) {
                            AsyncPresenter.pollShown();
                            PresentPacing.onDisplayed((int)other[0], other[1] - offsetNanos);
                            continue;
                        }
                        if (other != null || !AsyncPresenter.hasUnreported()) {
                            long shown = raw - offsetNanos;
                            ++collected;
                            if (slotOf[i] == -2) {
                                FramePacer.onGenerated(shown);
                                continue;
                            }
                            if (slotOf[i] == -3) {
                                FramePacer.onGenerating(shown);
                                continue;
                            }
                            PresentPacing.onDisplayed(slotOf[i], shown);
                            FramePacer.onDisplayed(slotOf[i], shown, issuedAt[i]);
                            continue;
                        }
                    } else if (other != null) {
                        AsyncPresenter.pollShown();
                        PresentPacing.onDisplayed((int)other[0], other[1] - offsetNanos);
                        continue;
                    }
                    break;
                }
            }
            catch (Throwable var9) {
                PresentClock.fail(var9);
            }
        }
    }

    public static boolean isAvailable() {
        return !failed && issued > 0L;
    }

    public static void reset() {
        collected = issued;
        while (AsyncPresenter.peekShown() != null) {
            AsyncPresenter.pollShown();
        }
    }

    private static void fail(Throwable t) {
        failed = true;
        Fg.LOGGER.warn("FabiClient FG: \u043c\u0435\u0442\u043a\u0438 \u0432\u0440\u0435\u043c\u0435\u043d\u0438 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u044b \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u043d\u044b \u2014 \u0440\u0430\u0437\u043d\u043e\u0441 \u043a\u0430\u0440\u0442\u0438\u043d\u043e\u043a \u043c\u0435\u0440\u044f\u0435\u0442\u0441\u044f \u043f\u043e \u0447\u0430\u0441\u0430\u043c \u043f\u0440\u043e\u0446\u0435\u0441\u0441\u043e\u0440\u0430", t);
    }

    static interface Stamps {
        public void issue(int var1);

        public boolean ready(int var1);

        public long read(int var1);

        public long gpuNow();
    }

    private static final class GlStamps
    implements Stamps {
        private int[] ids;

        private GlStamps() {
        }

        @Override
        public void issue(int i) {
            if (this.ids == null) {
                if (GL15.glGetQueryi((int)36392, (int)34916) <= 0) {
                    throw new IllegalStateException("GL_TIMESTAMP: 0 \u0431\u0438\u0442 \u0441\u0447\u0451\u0442\u0447\u0438\u043a\u0430");
                }
                this.ids = new int[64];
                GL15.glGenQueries((int[])this.ids);
            }
            GL33.glQueryCounter((int)this.ids[i], (int)36392);
        }

        @Override
        public boolean ready(int i) {
            return GL15.glGetQueryObjecti((int)this.ids[i], (int)34919) != 0;
        }

        @Override
        public long read(int i) {
            return GL33.glGetQueryObjecti64((int)this.ids[i], (int)34918);
        }

        @Override
        public long gpuNow() {
            return GL32.glGetInteger64((int)36392);
        }
    }
}

