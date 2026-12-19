/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL33
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.UpscaleGate;
import org.lwjgl.opengl.GL33;

public final class GpuTimer {
    public static final int SPAN_WORLD = 0;
    public static final int SPAN_UPSCALE = 1;
    public static final int SPAN_DENOISE = 2;
    public static final int SPAN_GEOM = 3;
    public static final int SPAN_ENTITY_VEL = 4;
    public static final int SPAN_ACCUM = 5;
    public static final int SPAN_FXAA = 6;
    public static final int SPAN_SHARPEN = 7;
    public static final int SPAN_SPATIAL = 8;
    public static final int SPAN_TEXINFO = 9;
    public static final int SPAN_FRAMEGEN = 10;
    private static final int FIRST_PART = 2;
    private static final int LAST_PART = 9;
    private static final int SPANS = 11;
    private static final int RING = 4;
    private static final int GL_TIME_ELAPSED = 35007;
    private static final double EMA_ALPHA = 0.1;
    private static final int[][] queries = new int[11][4];
    private static final boolean[][] issued = new boolean[11][4];
    private static final double[] emaMs = new double[11];
    private static final int STALE_FRAMES = 8;
    private static final int[] lastIssuedFrame = new int[11];
    private static int frames;
    private static int slot;
    private static int active;
    private static boolean created;
    private static boolean broken;
    private static boolean enabled;
    private static boolean partsFrame;

    private GpuTimer() {
    }

    public static double otherMillis() {
        double parts = 0.0;
        for (int span = 2; span <= 9; ++span) {
            parts += emaMs[span];
        }
        return Math.max(0.0, emaMs[1] - parts);
    }

    public static void beginFrame() {
        enabled = FgConfig.get().isPerformanceOverlayEnabled() || UpscaleGate.measuring();
        boolean bl = partsFrame = !partsFrame;
        if (enabled && !broken) {
            GpuTimer.ensureCreated();
            if (!broken) {
                if (active >= 0) {
                    try {
                        GL33.glEndQuery((int)35007);
                    }
                    catch (RuntimeException var1) {
                        GpuTimer.fail(var1);
                    }
                    active = -1;
                }
                ++frames;
                slot = (slot + 1) % 4;
                GpuTimer.collect(slot);
                GpuTimer.expireStale();
            }
        }
    }

    private static void expireStale() {
        for (int span = 0; span < 11; ++span) {
            if (emaMs[span] == 0.0 || frames - lastIssuedFrame[span] <= 8) continue;
            GpuTimer.emaMs[span] = 0.0;
        }
    }

    public static void begin(int span) {
        if ((span == 0 || span == 10 || partsFrame == span >= 2) && enabled && !broken && created && active < 0) {
            try {
                GL33.glBeginQuery((int)35007, (int)queries[span][slot]);
                active = span;
            }
            catch (RuntimeException var2) {
                GpuTimer.fail(var2);
            }
        }
    }

    public static void end(int span) {
        if (!broken && created && active == span) {
            try {
                GL33.glEndQuery((int)35007);
                GpuTimer.issued[span][GpuTimer.slot] = true;
                GpuTimer.lastIssuedFrame[span] = frames;
                active = -1;
            }
            catch (RuntimeException var2) {
                GpuTimer.fail(var2);
            }
        }
    }

    public static double millis(int span) {
        return emaMs[span];
    }

    public static boolean isAvailable() {
        return enabled && created && !broken;
    }

    private static void collect(int readSlot) {
        for (int span = 0; span < 11; ++span) {
            if (!issued[span][readSlot]) continue;
            GpuTimer.issued[span][readSlot] = false;
            try {
                if (GL33.glGetQueryObjecti((int)queries[span][readSlot], (int)34919) == 0) continue;
                long nanos = GL33.glGetQueryObjecti64((int)queries[span][readSlot], (int)34918);
                double ms = (double)nanos / 1000000.0;
                GpuTimer.emaMs[span] = emaMs[span] == 0.0 ? ms : emaMs[span] + 0.1 * (ms - emaMs[span]);
                continue;
            }
            catch (RuntimeException var6) {
                GpuTimer.fail(var6);
                return;
            }
        }
    }

    private static void ensureCreated() {
        if (!created) {
            try {
                for (int span = 0; span < 11; ++span) {
                    for (int i = 0; i < 4; ++i) {
                        GpuTimer.queries[span][i] = GL33.glGenQueries();
                    }
                }
                created = true;
            }
            catch (RuntimeException var2) {
                GpuTimer.fail(var2);
            }
        }
    }

    private static void fail(RuntimeException e) {
        broken = true;
        active = -1;
        Fg.LOGGER.info("FabiClient FG: \u0437\u0430\u043c\u0435\u0440 \u0432\u0440\u0435\u043c\u0435\u043d\u0438 GPU \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d ({})", (Object)e.toString());
    }

    static {
        active = -1;
    }
}

