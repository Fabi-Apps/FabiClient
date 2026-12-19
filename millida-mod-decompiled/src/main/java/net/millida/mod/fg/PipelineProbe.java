/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Fence;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.GpuCompat;

public final class PipelineProbe {
    private static final double EMA_ALPHA = 0.1;
    private static final long MAX_PLAUSIBLE_CPU_NANOS = 100000000L;
    private static boolean enabled;
    private static boolean broken;
    private static Fence pending;
    private static long cpuNanos;
    private static double cpuMsEma;
    private static double caughtUpEma;

    private PipelineProbe() {
    }

    public static void beginFrame() {
        enabled = FgConfig.get().isPerformanceOverlayEnabled();
        if (!enabled) {
            PipelineProbe.closePending();
            cpuNanos = 0L;
        } else {
            if (cpuNanos > 0L && cpuNanos < 100000000L) {
                double ms = (double)cpuNanos / 1000000.0;
                cpuMsEma = cpuMsEma == 0.0 ? ms : cpuMsEma + 0.1 * (ms - cpuMsEma);
            }
            cpuNanos = 0L;
            if (pending != null && !broken) {
                try {
                    double caughtUp = pending.signalled() ? 100.0 : 0.0;
                    caughtUpEma = caughtUpEma < 0.0 ? caughtUp : caughtUpEma + 0.1 * (caughtUp - caughtUpEma);
                }
                catch (RuntimeException var5) {
                    PipelineProbe.fail(var5);
                }
                finally {
                    PipelineProbe.closePending();
                }
            }
        }
    }

    public static long mark() {
        return enabled && !broken ? System.nanoTime() : 0L;
    }

    public static void addCpu(long startNanos) {
        if (startNanos != 0L) {
            cpuNanos += System.nanoTime() - startNanos;
        }
    }

    public static void fenceHere() {
        if (enabled && !broken && pending == null) {
            try {
                pending = GpuCompat.fence();
            }
            catch (RuntimeException var1) {
                PipelineProbe.fail(var1);
            }
        }
    }

    public static double cpuMillis() {
        return cpuMsEma;
    }

    public static double caughtUpPercent() {
        return caughtUpEma;
    }

    public static boolean isAvailable() {
        return enabled && !broken;
    }

    public static void reset() {
        PipelineProbe.closePending();
        cpuNanos = 0L;
        cpuMsEma = 0.0;
        caughtUpEma = -1.0;
    }

    private static void closePending() {
        if (pending != null) {
            try {
                pending.close();
            }
            catch (RuntimeException var1) {
                PipelineProbe.fail(var1);
            }
            pending = null;
        }
    }

    private static void fail(RuntimeException e) {
        broken = true;
        Fg.LOGGER.info("FabiClient FG: \u0437\u0430\u043c\u0435\u0440 \u043a\u043e\u043d\u0432\u0435\u0439\u0435\u0440\u0430 CPU/GPU \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d ({})", (Object)e.toString());
    }

    static {
        caughtUpEma = -1.0;
    }
}

