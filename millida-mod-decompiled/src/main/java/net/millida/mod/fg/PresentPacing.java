/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.AsyncPresenter;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.FrameThrottle;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.PassTimeline;
import net.millida.mod.fg.PresentClock;
import net.millida.mod.fg.VramMonitor;

public final class PresentPacing {
    private static final long REPORT_INTERVAL_NANOS = 1000000000L;
    private static final long MAX_PLAUSIBLE_GAP_NANOS = 200000000L;
    private static final double EVEN_TOLERANCE = 0.25;
    private static final double CLUMP_SHARE = 0.5;
    private static final int SLOTS = 4;
    public static final int SLOT_CYCLE_END = 0;
    private static long lastPresentNanos;
    private static long windowStartNanos;
    private static int gaps;
    private static int evenGaps;
    private static int clumpedGaps;
    private static long worstDeviationNanos;
    private static int shadowDefers;
    private static boolean shadowDeferPending;
    private static final int[] slotGaps;
    private static final int[] slotEvenGaps;
    private static final long[] slotGapSumNanos;
    private static final long[] slotGapMinNanos;
    private static final long[] slotGapMaxNanos;
    private static final int[] slotBlocks;
    private static final long[] slotBlockSumNanos;
    private static int unplacedMids;
    private static int tickPoints;
    private static int endHolds;
    private static long endHoldSumNanos;
    private static long cycleStartNanos;
    private static int cycles;
    private static long cycleSumNanos;
    private static long cycleMinNanos;
    private static long cycleMaxNanos;
    private static volatile int displayEvenPercent;
    private static volatile int displayClumped;
    private static volatile double displayWorstMs;
    private static volatile int displayShadowDefers;
    private static long lastShownNanos;
    private static long cycleShownStartNanos;
    private static final int CYCLE_GAP_CAP = 16;
    private static final long[] cycleGap;
    private static final int[] cycleGapSlot;
    private static int cycleGapCount;
    private static int shownGaps;
    private static int shownEven;
    private static int shownClumped;
    private static long shownWorstNanos;
    private static final int[] shownSlotGaps;
    private static final int[] shownSlotEven;
    private static final long[] shownSlotSumNanos;
    private static final long[] shownSlotMinNanos;
    private static final long[] shownSlotMaxNanos;
    private static volatile boolean displayFromScreen;
    private static int cpuEvenPercent;

    private PresentPacing() {
    }

    public static void onDisplayed(int slotId, long shownNanos) {
        int id;
        int n = id = slotId >= 0 && slotId < 4 ? slotId : 0;
        if (lastShownNanos != 0L) {
            long gap = shownNanos - lastShownNanos;
            if (gap >= 0L && gap < 200000000L && cycleGapCount < 16) {
                PresentPacing.cycleGap[PresentPacing.cycleGapCount] = gap;
                PresentPacing.cycleGapSlot[PresentPacing.cycleGapCount] = id;
                ++cycleGapCount;
            } else {
                cycleGapCount = 0;
                cycleShownStartNanos = 0L;
            }
        }
        lastShownNanos = shownNanos;
        if (id == 0) {
            if (cycleShownStartNanos != 0L && cycleGapCount > 0) {
                PresentPacing.judgeShownCycle(shownNanos - cycleShownStartNanos);
            }
            cycleShownStartNanos = shownNanos;
            cycleGapCount = 0;
        }
    }

    private static void judgeShownCycle(long cycleNanos) {
        double own = (double)cycleNanos / (double)cycleGapCount;
        for (int g = 0; g < cycleGapCount; ++g) {
            long gap = cycleGap[g];
            int id = cycleGapSlot[g];
            long deviation = (long)Math.abs((double)gap - own);
            boolean even = (double)deviation <= own * 0.25;
            ++shownGaps;
            if (even) {
                ++shownEven;
                int n = id;
                shownSlotEven[n] = shownSlotEven[n] + 1;
            }
            if ((double)gap < own * 0.5) {
                ++shownClumped;
            }
            if (deviation > shownWorstNanos) {
                shownWorstNanos = deviation;
            }
            if (shownSlotGaps[id] == 0 || gap < shownSlotMinNanos[id]) {
                PresentPacing.shownSlotMinNanos[id] = gap;
            }
            if (gap > shownSlotMaxNanos[id]) {
                PresentPacing.shownSlotMaxNanos[id] = gap;
            }
            int n = id;
            shownSlotGaps[n] = shownSlotGaps[n] + 1;
            PresentPacing.shownSlotSumNanos[id] = shownSlotSumNanos[id] + gap;
        }
    }

    public static void onPresented() {
        PresentPacing.onPresented(0);
    }

    public static void onPresented(int slotId) {
        PresentPacing.onPresented(slotId, System.nanoTime());
    }

    public static void onPresented(int slotId, long now) {
        long gap;
        int id;
        long slot = FramePacer.slotNanos();
        int n = id = slotId >= 0 && slotId < 4 ? slotId : 0;
        if (lastPresentNanos != 0L && slot > 0L && (gap = now - lastPresentNanos) > 0L && gap < 200000000L) {
            boolean even;
            ++gaps;
            long deviation = Math.abs(gap - slot);
            boolean bl = even = deviation <= (long)((double)slot * 0.25);
            if (even) {
                ++evenGaps;
            }
            if (gap < (long)((double)slot * 0.5)) {
                ++clumpedGaps;
            }
            if (deviation > worstDeviationNanos) {
                worstDeviationNanos = deviation;
            }
            if (slotGaps[id] == 0 || gap < slotGapMinNanos[id]) {
                PresentPacing.slotGapMinNanos[id] = gap;
            }
            if (gap > slotGapMaxNanos[id]) {
                PresentPacing.slotGapMaxNanos[id] = gap;
            }
            int n2 = id;
            slotGaps[n2] = slotGaps[n2] + 1;
            PresentPacing.slotGapSumNanos[id] = slotGapSumNanos[id] + gap;
            if (even) {
                int n3 = id;
                slotEvenGaps[n3] = slotEvenGaps[n3] + 1;
            }
        }
        if (id == 0) {
            long cycle;
            if (cycleStartNanos != 0L && (cycle = now - cycleStartNanos) > 0L && cycle < 200000000L) {
                if (cycles == 0 || cycle < cycleMinNanos) {
                    cycleMinNanos = cycle;
                }
                if (cycle > cycleMaxNanos) {
                    cycleMaxNanos = cycle;
                }
                ++cycles;
                cycleSumNanos += cycle;
            }
            cycleStartNanos = now;
        }
        if (shadowDeferPending) {
            shadowDeferPending = false;
            ++shadowDefers;
        }
        lastPresentNanos = now;
        PresentPacing.report(now);
    }

    public static void noteSwapBlock(int slotId, long blockedNanos) {
        int id;
        int n = id = slotId >= 0 && slotId < 4 ? slotId : 0;
        slotBlocks[n] = slotBlocks[n] + 1;
        PresentPacing.slotBlockSumNanos[id] = slotBlockSumNanos[id] + blockedNanos;
    }

    public static void noteUnplaced(int count) {
        unplacedMids += count;
    }

    public static void noteEndHold(long heldNanos) {
        ++endHolds;
        endHoldSumNanos += heldNanos;
    }

    public static void noteShadowDefer() {
        shadowDeferPending = true;
    }

    public static void noteTickPoint() {
        ++tickPoints;
    }

    public static void reset() {
        lastPresentNanos = 0L;
        windowStartNanos = 0L;
        gaps = 0;
        evenGaps = 0;
        clumpedGaps = 0;
        worstDeviationNanos = 0L;
        shadowDefers = 0;
        shadowDeferPending = false;
        cycleStartNanos = 0L;
        PresentPacing.clearBreakdown();
        displayEvenPercent = -1;
        displayClumped = 0;
        displayWorstMs = 0.0;
        displayShadowDefers = 0;
        displayFromScreen = false;
        cpuEvenPercent = -1;
        lastShownNanos = 0L;
        cycleShownStartNanos = 0L;
        cycleGapCount = 0;
        PresentClock.reset();
    }

    public static int evenPercent() {
        return displayEvenPercent;
    }

    public static int clumpedPerSecond() {
        return displayClumped;
    }

    public static double worstMillis() {
        return displayWorstMs;
    }

    public static int shadowDefersPerSecond() {
        return displayShadowDefers;
    }

    private static void report(long now) {
        if (windowStartNanos == 0L) {
            windowStartNanos = now;
        } else {
            long elapsed = now - windowStartNanos;
            if (elapsed >= 1000000000L) {
                double seconds = (double)elapsed / 1.0E9;
                if (gaps > 0) {
                    String vram;
                    double gen;
                    String async;
                    cpuEvenPercent = (int)Math.round(100.0 * (double)evenGaps / (double)gaps);
                    boolean bl = displayFromScreen = shownGaps > 0;
                    if (displayFromScreen) {
                        displayEvenPercent = (int)Math.round(100.0 * (double)shownEven / (double)shownGaps);
                        displayClumped = (int)Math.round((double)shownClumped / seconds);
                        displayWorstMs = (double)shownWorstNanos / 1000000.0;
                    } else {
                        displayEvenPercent = cpuEvenPercent;
                        displayClumped = (int)Math.round((double)clumpedGaps / seconds);
                        displayWorstMs = (double)worstDeviationNanos / 1000000.0;
                    }
                    displayShadowDefers = (int)Math.round((double)shadowDefers / seconds);
                    if (!FgConfig.get().isPerformanceOverlayEnabled()) {
                        windowStartNanos = now;
                        gaps = 0;
                        evenGaps = 0;
                        clumpedGaps = 0;
                        worstDeviationNanos = 0L;
                        shadowDefers = 0;
                        PresentPacing.clearBreakdown();
                        return;
                    }
                    Fg.LOGGER.info("FabiClient FG: \u0440\u0430\u0437\u043d\u043e\u0441 \u043a\u0430\u0440\u0442\u0438\u043d\u043e\u043a ({}) \u2014 \u0440\u043e\u0432\u043d\u043e {} % | \u0441\u043b\u0438\u043f\u0448\u0438\u0445\u0441\u044f {}/\u0441 | \u0445\u0443\u0434\u0448\u0435\u0435 \u043e\u0442\u043a\u043b\u043e\u043d\u0435\u043d\u0438\u0435 {} \u043c\u0441 | \u043e\u0442\u043b\u043e\u0436\u0435\u043d\u043e \u0442\u0435\u043d\u044f\u043c\u0438 {}/\u0441 | \u043f\u043e \u0447\u0430\u0441\u0430\u043c \u043f\u0440\u043e\u0446\u0435\u0441\u0441\u043e\u0440\u0430 \u0440\u043e\u0432\u043d\u043e {} % | \u043e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u044b {} \u043c\u0441 ({} % \u0433\u0440\u0430\u043d\u0438\u0446) | \u0437\u0430\u043f\u0430\u0441 \u043e\u0431\u043c\u0435\u043d\u0430 {} \u043c\u0441 | \u0441\u043e\u043d \u043b\u0438\u043c\u0438\u0442\u0435\u0440\u0430 {} \u043c\u0441", new Object[]{displayFromScreen ? "\u043f\u043e \u044d\u043a\u0440\u0430\u043d\u0443" : "\u043f\u043e \u043f\u0440\u043e\u0446\u0435\u0441\u0441\u043e\u0440\u0443", displayEvenPercent, displayClumped, String.format("%.1f", displayWorstMs), displayShadowDefers, cpuEvenPercent, String.format("%.1f", FrameThrottle.waitedMillis()), Math.round(100.0 * FrameThrottle.behindShare()), String.format("%.1f", FramePacer.slackMillis()), String.format("%.1f", FramePacer.limiterSleepMillis())});
                    PresentPacing.reportBreakdown(seconds);
                    String map = PassTimeline.describe(seconds);
                    if (map != null) {
                        Fg.LOGGER.info("FabiClient FG: {}", new Object[]{map});
                    }
                    if ((async = AsyncPresenter.describe(seconds)) != null) {
                        Fg.LOGGER.info("FabiClient FG: {}", new Object[]{async});
                    }
                    if ((gen = GpuTimer.millis(10)) > 0.0 && cycles > 0) {
                        double cycleMs = (double)cycleSumNanos / 1000000.0 / (double)cycles;
                        Fg.LOGGER.info("FabiClient FG: \u0446\u0435\u043d\u0430 \u043d\u0430 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0435 \u2014 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f {} \u043c\u0441 \u0437\u0430 \u0446\u0438\u043a\u043b ({} % \u0446\u0438\u043a\u043b\u0430), \u043c\u0438\u0440 {} \u043c\u0441, \u0430\u043f\u0441\u043a\u0435\u0439\u043b {} \u043c\u0441", new Object[]{String.format("%.2f", gen), Math.round(100.0 * gen / cycleMs), String.format("%.2f", GpuTimer.millis(0)), String.format("%.2f", GpuTimer.millis(1))});
                    }
                    if ((vram = VramMonitor.describe()) != null) {
                        Fg.LOGGER.info("FabiClient FG: {}", new Object[]{vram});
                    }
                }
                windowStartNanos = now;
                gaps = 0;
                evenGaps = 0;
                clumpedGaps = 0;
                worstDeviationNanos = 0L;
                shadowDefers = 0;
                PresentPacing.clearBreakdown();
            }
        }
    }

    public static boolean isFromScreen() {
        return displayFromScreen;
    }

    private static void reportBreakdown(double seconds) {
        int positions = Math.min(4, Math.max(1, FramePacer.multiplier()));
        if (positions >= 2 && !(seconds <= 0.0)) {
            StringBuilder line = new StringBuilder();
            for (int id = 0; id < positions; ++id) {
                if (id > 0) {
                    line.append(" | ");
                }
                line.append((String)(id == 0 ? "[\u043a\u043e\u043d\u0435\u0446] " : "[" + id + "] "));
                if (shownSlotGaps[id] > 0) {
                    line.append(String.format("%.1f (%.1f\u2013%.1f) \u0440\u043e\u0432\u043d\u043e %d %% [\u0426\u041f %s]", (double)shownSlotSumNanos[id] / 1000000.0 / (double)shownSlotGaps[id], (double)shownSlotMinNanos[id] / 1000000.0, (double)shownSlotMaxNanos[id] / 1000000.0, Math.round(100.0 * (double)shownSlotEven[id] / (double)shownSlotGaps[id]), slotGaps[id] == 0 ? "\u043d\u0435\u0442" : String.format("%.1f", (double)slotGapSumNanos[id] / 1000000.0 / (double)slotGaps[id])));
                } else if (slotGaps[id] == 0) {
                    line.append("\u043d\u0435\u0442");
                } else {
                    line.append(String.format("%.1f (%.1f\u2013%.1f) \u0440\u043e\u0432\u043d\u043e %d %%", (double)slotGapSumNanos[id] / 1000000.0 / (double)slotGaps[id], (double)slotGapMinNanos[id] / 1000000.0, (double)slotGapMaxNanos[id] / 1000000.0, Math.round(100.0 * (double)slotEvenGaps[id] / (double)slotGaps[id])));
                }
                line.append(slotBlocks[id] == 0 ? " \u0431\u043b\u043e\u043a \u043d\u0435\u0442" : String.format(" \u0431\u043b\u043e\u043a %.1f \u043c\u0441", (double)slotBlockSumNanos[id] / 1000000.0 / (double)slotBlocks[id]));
            }
            Fg.LOGGER.info("FabiClient FG: \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0445 {}/\u0441 | \u043c\u0435\u0441\u0442\u0430 \u043f\u043e\u043a\u0430\u0437\u0430 \u2014 {} || \u0441\u043b\u043e\u0442 {} \u043c\u0441, \u0446\u0438\u043a\u043b {} \u043c\u0441, \u043f\u0440\u0438\u0434\u0435\u0440\u0436\u043a\u0430 {}, \u043d\u0435 \u0440\u0430\u0437\u043c\u0435\u0449\u0435\u043d\u043e {}/\u0441, \u043c\u0435\u0436\u0434\u0443 \u043a\u0430\u0434\u0440\u0430\u043c\u0438 {}/\u0441", new Object[]{String.format("%.1f", (double)cycles / seconds), line.toString(), String.format("%.1f", (double)FramePacer.slotNanos() / 1000000.0), cycles == 0 ? "\u043d\u0435\u0442" : String.format("%.1f (%.1f\u2013%.1f)", (double)cycleSumNanos / 1000000.0 / (double)cycles, (double)cycleMinNanos / 1000000.0, (double)cycleMaxNanos / 1000000.0), endHolds == 0 ? "\u043d\u0435\u0442" : String.format("%.1f \u043c\u0441 x%d/\u0441", (double)endHoldSumNanos / 1000000.0 / (double)endHolds, (int)Math.round((double)endHolds / seconds)), (int)Math.round((double)unplacedMids / seconds), (int)Math.round((double)tickPoints / seconds)});
        }
    }

    private static void clearBreakdown() {
        for (int id = 0; id < 4; ++id) {
            PresentPacing.slotGaps[id] = 0;
            PresentPacing.slotEvenGaps[id] = 0;
            PresentPacing.slotGapSumNanos[id] = 0L;
            PresentPacing.slotGapMinNanos[id] = 0L;
            PresentPacing.slotGapMaxNanos[id] = 0L;
            PresentPacing.slotBlocks[id] = 0;
            PresentPacing.slotBlockSumNanos[id] = 0L;
            PresentPacing.shownSlotGaps[id] = 0;
            PresentPacing.shownSlotEven[id] = 0;
            PresentPacing.shownSlotSumNanos[id] = 0L;
            PresentPacing.shownSlotMinNanos[id] = 0L;
            PresentPacing.shownSlotMaxNanos[id] = 0L;
        }
        shownGaps = 0;
        shownEven = 0;
        shownClumped = 0;
        shownWorstNanos = 0L;
        unplacedMids = 0;
        tickPoints = 0;
        endHolds = 0;
        endHoldSumNanos = 0L;
        cycles = 0;
        cycleSumNanos = 0L;
        cycleMinNanos = 0L;
        cycleMaxNanos = 0L;
    }

    static {
        slotGaps = new int[4];
        slotEvenGaps = new int[4];
        slotGapSumNanos = new long[4];
        slotGapMinNanos = new long[4];
        slotGapMaxNanos = new long[4];
        slotBlocks = new int[4];
        slotBlockSumNanos = new long[4];
        displayEvenPercent = -1;
        cycleGap = new long[16];
        cycleGapSlot = new int[16];
        shownSlotGaps = new int[4];
        shownSlotEven = new int[4];
        shownSlotSumNanos = new long[4];
        shownSlotMinNanos = new long[4];
        shownSlotMaxNanos = new long[4];
        cpuEvenPercent = -1;
    }
}

