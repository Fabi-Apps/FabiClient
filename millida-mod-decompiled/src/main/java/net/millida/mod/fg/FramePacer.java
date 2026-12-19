/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.fg;

import java.util.Locale;
import net.millida.mod.fg.AsyncPresenter;
import net.millida.mod.fg.DisplayResolutionDetector;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FramePresentHook;
import net.millida.mod.fg.FramePresenter;
import net.millida.mod.fg.FrameThrottle;
import net.millida.mod.fg.PassTimeline;
import net.millida.mod.fg.PreciseSleep;
import net.millida.mod.fg.PresentClock;
import net.millida.mod.fg.PresentPacing;
import net.millida.mod.fg.SpinMargin;
import net.millida.mod.fg.VersionCompat;
import net.minecraft.class_310;

public final class FramePacer {
    private static final int MIN_REFRESH_HZ = 30;
    private static final double WORK_EMA_ALPHA = 0.1;
    private static final long MAX_PLAUSIBLE_PERIOD_NANOS = 200000000L;
    private static final double BYPASS_ENTER = 0.9;
    private static final double BYPASS_LEAVE = 1.1;
    private static final int FLIP_COOLDOWN_FRAMES = 120;
    private static long bypassEnteredAt;
    private static double bypassBackoffSeconds;
    private static long bypassBlockedUntil;
    private static final long SPIN_MARGIN_NANOS = 1500000L;
    private static final SpinMargin SPIN;
    private static final PreciseSleep SLEEP;
    private static final long SPIN_LOG_INTERVAL_NANOS = 10000000000L;
    private static long spinLogNanos;
    private static final long GRID_RESYNC_NANOS = 100000000L;
    private static final long LATENCY_GUARD_NANOS = 2000000L;
    private static final long CUSHION_MARGIN_NANOS = 500000L;
    private static final double CUSHION_HALF_LIFE_NANOS = 2.0E9;
    private static double overshootPeakNanos;
    private static long overshootPeakAtNanos;
    private static final long MIN_SLACK_NANOS = 2000000L;
    private static final double SLACK_USE = 0.9;
    private static final long SLACK_GUARD_NANOS = 2000000L;
    private static final double END_HOLD_SHARE = 0.25;
    private static long refreshIntervalNanos;
    private static boolean logged;
    private static boolean loggedGrid;
    private static boolean loggedExtraImageAdvice;
    private static long lastMeasureNanos;
    private static long parkedNanos;
    private static double parkedMsEma;
    private static double workEma;
    private static double slackEma;
    private static long slackParkedNanos;
    private static long presentTargetNanos;
    private static long slotNanos;
    private static boolean gridBinding;
    private static int multiplier;
    private static int loggedMultiplier;
    static final int MAX_MULTIPLIER = 4;
    private static final long[] midTargetNanos;
    private static int midCount;
    private static int midFired;
    private static long limiterEnterNanos;
    private static double limiterSpanEma;
    private static final long LIMITER_GUARD_NANOS = 1000000L;
    private static boolean bypassing;
    private static int cooldown;
    private static boolean generating;
    private static final int MAX_BOUNDARIES = 512;
    private static final long[] boundaryAt;
    private static final long[] prevBoundaryAt;
    private static int boundaryCount;
    private static int prevBoundaryCount;
    private static int framesSinceArm;
    private static double endShownDelayNanos;
    private static long cycleAnchorNanos;
    private static long prevCycleNanos;
    private static final double MIN_PROGRESS_NANOS = 1000000.0;
    private static final double SPEED_MIN = 0.6;
    private static final double SPEED_MAX = 1.8;
    private static int autoCurrent;
    private static int autoFrames;
    private static final double AUTO_UP_MARGIN = 1.03;
    private static final double AUTO_DOWN_MARGIN = 0.96;
    private static final double AUTO_UP_SECONDS = 0.5;
    private static final double AUTO_DOWN_SECONDS = 1.0;
    private static final double AUTO_FLAP_WINDOW_SECONDS = 10.0;
    private static final double AUTO_BACKOFF_FIRST_SECONDS = 30.0;
    private static final double AUTO_BACKOFF_MAX_SECONDS = 120.0;
    private static final long[] autoDownIntoAt;
    private static final double[] autoBackoffSeconds;
    private static final long[] autoDownBlockedUntil;
    private static final int CYCLE_STARTS = 16;
    private static final long[] cycleStartAt;
    private static int cycleStarts;
    private static long lastEndShownNanos;
    private static long lastEndIssuedNanos;
    private static double gpuBusyEma;
    private static long generatedAtNanos;
    private static long generatingAtNanos;
    private static double genPerImageEma;
    private static int windowLimit;
    private static int windowCandidate;
    private static int windowHeld;
    private static final int WINDOW_HOLD_CYCLES = 30;
    private static final long AUTO_HOLD_GRACE_NANOS = 1000000000L;
    private static long autoHoldUntil;

    private FramePacer() {
    }

    public static void reset() {
        generating = false;
        gpuBusyEma = 0.0;
        genPerImageEma = 0.0;
        generatingAtNanos = 0L;
        lastEndShownNanos = 0L;
        lastEndIssuedNanos = 0L;
        FrameThrottle.release();
        PassTimeline.reset();
        boundaryCount = 0;
        prevBoundaryCount = 0;
        framesSinceArm = 0;
        cycleAnchorNanos = 0L;
        prevCycleNanos = 0L;
        endShownDelayNanos = 0.0;
        lastMeasureNanos = 0L;
        parkedNanos = 0L;
        parkedMsEma = 0.0;
        workEma = 0.0;
        slackEma = 0.0;
        slackParkedNanos = 0L;
        presentTargetNanos = 0L;
        slotNanos = 0L;
        gridBinding = false;
        midCount = 0;
        midFired = 0;
        limiterEnterNanos = 0L;
        limiterSpanEma = 0.0;
        overshootPeakNanos = 0.0;
        overshootPeakAtNanos = 0L;
        multiplier = 2;
        loggedMultiplier = 0;
        bypassing = false;
        cooldown = 0;
        bypassEnteredAt = 0L;
        bypassBackoffSeconds = 0.0;
        bypassBlockedUntil = 0L;
        loggedGrid = false;
        loggedExtraImageAdvice = false;
        PresentPacing.reset();
    }

    public static void onFrameBoundary() {
        long work;
        PresentClock.collect();
        long now = System.nanoTime();
        if (lastMeasureNanos != 0L && (work = now - lastMeasureNanos - parkedNanos) > 0L && work < 200000000L) {
            if (workEma > 0.0) {
                FramePacer.noteOvershoot((double)work - workEma, now);
            }
            workEma = workEma == 0.0 ? (double)work : workEma + 0.1 * ((double)work - workEma);
        }
        double slackSample = FramePresenter.takeSwapBlockedNanos() + slackParkedNanos;
        slackEma = slackEma == 0.0 ? slackSample : slackEma + 0.1 * (slackSample - slackEma);
        double parkedMs = (double)(parkedNanos + slackParkedNanos) / 1000000.0;
        parkedMsEma += 0.1 * (parkedMs - parkedMsEma);
        lastMeasureNanos = now;
        parkedNanos = 0L;
        slackParkedNanos = 0L;
        ++framesSinceArm;
        PassTimeline.onFrame();
        FrameThrottle.onCycle();
        FramePacer.updateRefreshInterval();
        multiplier = FramePacer.effectiveMultiplier();
        slotNanos = FramePacer.computeSlot();
        if (multiplier != loggedMultiplier) {
            loggedMultiplier = multiplier;
            Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u043a\u0430\u043a x{}", (Object)multiplier);
        }
        if (!loggedExtraImageAdvice && FramePacer.isExtraImagePointless()) {
            loggedExtraImageAdvice = true;
            Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f x{} \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u0430, \u043d\u043e \u043c\u0430\u0448\u0438\u043d\u0430 \u0431\u044b\u0441\u0442\u0440\u0435\u0435 1/{} \u0433\u0435\u0440\u0446\u043e\u0432\u043a\u0438 ({} \u043c\u043a\u0441 \u043d\u0430 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0439 \u043a\u0430\u0434\u0440 \u043f\u0440\u043e\u0442\u0438\u0432 {} \u043c\u043a\u0441 \u043d\u0430 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 \u044d\u043a\u0440\u0430\u043d\u0430). \u041a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u0431\u0443\u0434\u0443\u0442 \u0440\u0430\u0437\u043d\u0435\u0441\u0435\u043d\u044b \u0440\u043e\u0432\u043d\u043e, \u043e\u0434\u043d\u0430\u043a\u043e \u044d\u043a\u0440\u0430\u043d \u0438 \u043d\u0430 x{} \u043f\u043e\u043b\u0443\u0447\u0430\u0435\u0442 \u043d\u043e\u0432\u0443\u044e \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0443 \u043a\u0430\u0436\u0434\u043e\u0435 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 \u2014 x{} \u0437\u0434\u0435\u0441\u044c \u0442\u043e\u043b\u044c\u043a\u043e \u0443\u0431\u0430\u0432\u043b\u044f\u0435\u0442 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0435 \u043a\u0430\u0434\u0440\u044b \u0438 \u0434\u043e\u0431\u0430\u0432\u043b\u044f\u0435\u0442 \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0443. \u0421\u043c\u044b\u0441\u043b x{} \u043f\u043e\u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043d\u0438\u0436\u0435 1/{} \u0433\u0435\u0440\u0446\u043e\u0432\u043a\u0438", new Object[]{multiplier, multiplier, (long)(workEma / 1000.0), refreshIntervalNanos / 1000L, multiplier - 1, multiplier, multiplier, multiplier});
        }
    }

    public static int multiplier() {
        return multiplier;
    }

    static boolean wantsThrottle() {
        return generating && slotNanos > 0L && !gridBinding && FgConfig.get().isFrameGenQueueLimit();
    }

    static boolean wantsTimeline() {
        return generating && slotNanos > 0L && !gridBinding && FgConfig.get().isFrameGenGpuTimeline() && !AsyncPresenter.isActive();
    }

    public static long slotNanos() {
        return slotNanos;
    }

    public static int refreshHz() {
        return refreshIntervalNanos > 0L ? (int)Math.round(1.0E9 / (double)refreshIntervalNanos) : 0;
    }

    public static boolean isExtraImagePointless() {
        return FgConfig.get().getFrameGenMode() != FgConfig.FrameGenMode.AUTO && multiplier >= 3 && gridBinding && workEma > 0.0 && refreshIntervalNanos > 0L && workEma < (double)refreshIntervalNanos * (double)(multiplier - 1);
    }

    public static int enoughMultiplier() {
        if (refreshIntervalNanos > 0L && !(workEma <= 0.0)) {
            int fits = (int)(workEma / (double)refreshIntervalNanos) + 1;
            return Math.max(2, Math.min(multiplier - 1, fits));
        }
        return Math.max(2, multiplier - 1);
    }

    public static int syntheticCount() {
        return multiplier - 1;
    }

    public static double parkedMillis() {
        return parkedMsEma;
    }

    public static double slackMillis() {
        return slackEma / 1000000.0;
    }

    private static int effectiveMultiplier() {
        if (FgConfig.get().getFrameGenMode() == FgConfig.FrameGenMode.AUTO) {
            return FramePacer.avoidHeavyPass(FramePacer.autoMultiplier());
        }
        int chosen = Math.max(2, Math.min(4, FgConfig.get().getFrameGenMultiplier()));
        if (FgConfig.get().isFrameGenLockToRefresh()) {
            return Math.min(chosen, FramePacer.autoMultiplier());
        }
        autoFrames = 0;
        return chosen;
    }

    private static int avoidHeavyPass(int auto) {
        if (FgConfig.get().isFrameGenAvoidHeavyPass() && AsyncPresenter.isActive()) {
            int safe = AsyncPresenter.windowSafeMultiplier(4);
            if (safe != windowCandidate) {
                windowCandidate = safe;
                windowHeld = 0;
            } else if (++windowHeld >= 30 && safe != windowLimit) {
                Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u00ab\u0430\u0432\u0442\u043e\u00bb: \u043e\u043a\u043d\u043e \u0442\u044f\u0436\u0451\u043b\u043e\u0433\u043e \u043f\u0440\u043e\u0445\u043e\u0434\u0430 [{}] \u2014 {}", (Object)AsyncPresenter.windowProfile(), safe < 4 ? "\u043d\u0435 \u0431\u043e\u043b\u044c\u0448\u0435 x" + safe + ", \u0447\u0442\u043e\u0431\u044b \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u043d\u0435 \u0441\u043b\u0438\u043f\u0430\u043b\u0438\u0441\u044c" : "\u043e\u0433\u0440\u0430\u043d\u0438\u0447\u0435\u043d\u0438\u0435 \u0441\u043d\u044f\u0442\u043e");
                windowLimit = safe;
            }
            return Math.min(auto, windowLimit);
        }
        windowLimit = 4;
        windowCandidate = 4;
        windowHeld = 0;
        return auto;
    }

    private static boolean autoHeld(long now) {
        class_310 mc = class_310.method_1551();
        if (mc == null || !mc.method_1493() && !VersionCompat.isScreenOpen(mc) && mc.method_1569()) {
            return now - autoHoldUntil < 0L;
        }
        autoHoldUntil = now + 1000000000L;
        return true;
    }

    private static int autoMultiplier() {
        double framesPerSecond;
        if (refreshIntervalNanos <= 0L || workEma <= 0.0) {
            return Math.max(2, Math.min(4, autoCurrent));
        }
        if (FramePacer.autoHeld(System.nanoTime())) {
            autoFrames = 0;
            return Math.max(2, Math.min(4, autoCurrent));
        }
        double cost = Math.max(workEma, gpuBusyEma);
        int need = (int)Math.ceil((cost - genPerImageEma) / (double)refreshIntervalNanos);
        if (need >= autoCurrent) {
            need = (int)Math.ceil(cost / (double)refreshIntervalNanos);
        }
        need = Math.max(2, Math.min(4, need));
        long now = System.nanoTime();
        autoFrames = need > autoCurrent && cost > (double)(refreshIntervalNanos * (long)autoCurrent) * 1.03 ? (autoFrames > 0 ? autoFrames + 1 : 1) : (need < autoCurrent && now - autoDownBlockedUntil[autoCurrent - 1] >= 0L && cost - genPerImageEma < (double)(refreshIntervalNanos * (long)(autoCurrent - 1)) * 0.96 ? (autoFrames < 0 ? autoFrames - 1 : -1) : 0);
        if ((double)autoFrames >= Math.max(3.0, (framesPerSecond = 1.0E9 / Math.max(cost, (double)refreshIntervalNanos * (double)autoCurrent)) * 0.5) || (double)autoFrames <= -Math.max(6.0, framesPerSecond * 1.0)) {
            int from = autoCurrent;
            boolean up = autoFrames > 0;
            autoCurrent = up ? autoCurrent + 1 : autoCurrent - 1;
            autoFrames = 0;
            String blocked = "";
            if (up) {
                long since = now - autoDownIntoAt[from];
                if (autoDownIntoAt[from] != 0L && since < 10000000000L) {
                    FramePacer.autoBackoffSeconds[from] = autoBackoffSeconds[from] == 0.0 ? 30.0 : Math.min(120.0, autoBackoffSeconds[from] * 2.0);
                    FramePacer.autoDownBlockedUntil[from] = now + (long)(autoBackoffSeconds[from] * 1.0E9);
                    blocked = String.format("; \u0441\u043f\u0443\u0441\u043a \u0432 x%d \u043e\u0442\u043b\u043e\u0436\u0435\u043d \u043d\u0430 %.0f \u0441 \u2014 \u043e\u0442\u0441\u043a\u043e\u043a \u0447\u0435\u0440\u0435\u0437 %.1f \u0441", from, autoBackoffSeconds[from], (double)since / 1.0E9);
                } else {
                    FramePacer.autoBackoffSeconds[from] = 0.0;
                }
            } else {
                FramePacer.autoDownIntoAt[FramePacer.autoCurrent] = now;
            }
            Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u00ab\u0430\u0432\u0442\u043e\u00bb: x{} \u2192 x{} (\u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0439 \u043a\u0430\u0434\u0440 {} \u043c\u0441, \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 \u044d\u043a\u0440\u0430\u043d\u0430 {} \u043c\u0441){}", new Object[]{from, autoCurrent, String.format("%.1f", cost / 1000000.0), String.format("%.1f", (double)refreshIntervalNanos / 1000000.0), blocked});
        }
        return autoCurrent;
    }

    public static void awaitPresentSlot() {
        if (slotNanos > 0L && gridBinding) {
            long now = System.nanoTime();
            if (presentTargetNanos == 0L || now - presentTargetNanos > 100000000L) {
                presentTargetNanos = now;
            } else if (presentTargetNanos - now > 0L) {
                if (!loggedGrid) {
                    loggedGrid = true;
                    Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u043f\u0440\u0438\u0432\u044f\u0437\u0430\u043d\u0430 \u043a \u0447\u0430\u0441\u0442\u043e\u0442\u0435 \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0430 \u2014 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0445 \u043a\u0430\u0434\u0440\u043e\u0432 {} \u0432 \u0441\u0435\u043a\u0443\u043d\u0434\u0443, \u043f\u043e {} \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u043d\u0430 \u043a\u0430\u0436\u0434\u044b\u0439, \u043f\u043e\u043a\u0430\u0437 \u043a\u0430\u0436\u0434\u044b\u0435 {} \u043c\u043a\u0441. F3 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0435", new Object[]{1000000000L / (slotNanos * (long)multiplier), multiplier, slotNanos / 1000L});
                }
                FramePacer.parkThroughMids(presentTargetNanos);
                parkedNanos += System.nanoTime() - now;
            }
        } else {
            FramePacer.awaitLastGapBelowGrid();
            presentTargetNanos = System.nanoTime();
        }
    }

    public static void drainMidPresents() {
        if (FramePacer.isMidPending()) {
            long now = System.nanoTime();
            long lastOwed = midTargetNanos[midCount - 1];
            long until = Math.min(presentTargetNanos, lastOwed);
            if (slotNanos > 0L && gridBinding && until > now && midTargetNanos[midFired] <= until) {
                FramePacer.parkThroughMids(until);
                parkedNanos += System.nanoTime() - now;
            }
            FramePresenter.flushPending();
        }
    }

    private static void parkThroughMids(long deadlineNanos) {
        long due;
        while (midFired < midCount && (due = midTargetNanos[midFired]) <= deadlineNanos) {
            FramePacer.park(due);
            FramePresenter.presentOne();
        }
        FramePacer.park(deadlineNanos);
    }

    public static void awaitNextCycle() {
        if (slotNanos > 0L) {
            long now;
            long earlyUntil;
            if (!gridBinding) {
                FramePacer.placeBelowGrid();
            } else if (presentTargetNanos != 0L && FgConfig.get().isFrameGenLowLatency() && (earlyUntil = (presentTargetNanos += slotNanos * (long)multiplier) - (long)workEma - FramePacer.cushionNanos()) > (now = System.nanoTime())) {
                FramePacer.parkThroughMids(earlyUntil);
                parkedNanos += System.nanoTime() - now;
            }
        }
    }

    private static void awaitLastGapBelowGrid() {
        long budget;
        long now;
        long until;
        long lastMid = FramePresenter.lastMidPresentNanos();
        if (lastMid != 0L && midFired != 0 && slotNanos > 0L && (until = Math.min(lastMid + slotNanos, (now = System.nanoTime()) + (long)((double)slotNanos * 0.25))) > now && (budget = FramePacer.belowGridBudgetNanos()) > 0L) {
            long deadline = Math.min(until, now + budget);
            FramePacer.park(deadline);
            long held = System.nanoTime() - now;
            slackParkedNanos += held;
            PresentPacing.noteEndHold(held);
        }
    }

    private static long belowGridBudgetNanos() {
        if (FrameThrottle.isActive()) {
            return 0L;
        }
        if (!PassTimeline.isRecording() && !AsyncPresenter.isActive()) {
            long slack = (long)slackEma;
            return slack < 2000000L ? 0L : Math.min((long)((double)slack * 0.9), slack - 2000000L);
        }
        return 0L;
    }

    private static void placeBelowGrid() {
        if (midFired < midCount) {
            long until;
            long now = System.nanoTime();
            long budget = FramePacer.belowGridBudgetNanos();
            if (budget > 0L && (until = Math.min(midTargetNanos[midCount - 1], now + budget)) > now && midTargetNanos[midFired] <= until) {
                FramePacer.parkThroughMids(until);
                slackParkedNanos += System.nanoTime() - now;
            }
        }
    }

    private static void park(long deadlineNanos) {
        long spinFrom = deadlineNanos - SPIN.margin();
        long now = System.nanoTime();
        if (now < spinFrom) {
            SLEEP.sleep(spinFrom - now);
            now = System.nanoTime();
            SPIN.recordPark(spinFrom, now, deadlineNanos);
        }
        long spinStart = now;
        while (now < deadlineNanos) {
            Thread.onSpinWait();
            now = System.nanoTime();
        }
        SPIN.recordSpin(now - spinStart);
        FramePacer.logSpinIfDue(now);
    }

    private static void logSpinIfDue(long now) {
        if (spinLogNanos == 0L) {
            spinLogNanos = now;
        } else {
            long span = now - spinLogNanos;
            if (span >= 10000000000L) {
                spinLogNanos = now;
                long parks = SPIN.takeSamples();
                long spun = SPIN.takeSpunNanos();
                long late = SPIN.takeLateWakes();
                if (parks > 0L && FgConfig.get().isPerformanceOverlayEnabled()) {
                    Fg.LOGGER.info("FabiClient FG: \u043e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u043a\u0430\u0434\u0440\u0430 \u2014 \u0437\u0430\u043f\u0430\u0441 \u0432\u0440\u0430\u0449\u0435\u043d\u0438\u044f {} \u043c\u043a\u0441 (\u0431\u044b\u043b\u043e {}), \u0432\u0440\u0430\u0449\u0435\u043d\u0438\u0435 {} \u043c\u0441/\u0441, \u0437\u0430\u0441\u044b\u043f\u0430\u043d\u0438\u0439 {}/\u0441, \u043f\u0440\u043e\u0441\u043f\u0430\u043b\u0438 \u0441\u0440\u043e\u043a {}", new Object[]{SPIN.margin() / 1000L, 1500L, String.format(Locale.ROOT, "%.1f", (double)spun / 1000000.0 / ((double)span / 1.0E9)), parks * 1000000000L / span, late});
                }
            }
        }
    }

    public static void armMidPresents(int count) {
        block4: {
            generating = true;
            FramePacer.rotateTimeline();
            midFired = 0;
            midCount = Math.max(0, Math.min(midTargetNanos.length, count));
            if (midCount == 0) break block4;
            if (slotNanos <= 0L) {
                for (int i = 0; i < midCount; ++i) {
                    FramePacer.midTargetNanos[i] = Long.MAX_VALUE;
                }
            } else {
                long anchor = Math.max(System.nanoTime(), presentTargetNanos);
                for (int i = 0; i < midCount; ++i) {
                    FramePacer.midTargetNanos[i] = anchor + slotNanos * ((long)i + 1L);
                }
            }
        }
    }

    private static void rotateTimeline() {
        long now = System.nanoTime();
        if (cycleAnchorNanos != 0L && boundaryCount >= 2 && framesSinceArm == 1) {
            long cycle = now - cycleAnchorNanos;
            if (cycle > 0L && cycle < 200000000L) {
                System.arraycopy(boundaryAt, 0, prevBoundaryAt, 0, boundaryCount);
                prevBoundaryCount = boundaryCount;
                prevCycleNanos = cycle;
            } else {
                prevBoundaryCount = 0;
            }
        } else {
            prevBoundaryCount = 0;
        }
        framesSinceArm = 0;
        boundaryCount = 0;
        cycleAnchorNanos = now;
    }

    public static boolean isMidDue() {
        return midFired < midCount && System.nanoTime() >= midTargetNanos[midFired];
    }

    static void onDisplayed(int slotId, long shownNanos, long issuedNanos) {
        if (slotId == 0) {
            long delay = Math.max(0L, shownNanos - issuedNanos);
            if (delay < 200000000L) {
                endShownDelayNanos = endShownDelayNanos == 0.0 ? (double)delay : endShownDelayNanos + 0.1 * ((double)delay - endShownDelayNanos);
            }
            FramePacer.noteGpuBusy(shownNanos, issuedNanos);
        }
    }

    private static void noteGpuBusy(long shownNanos, long issuedNanos) {
        if (lastEndShownNanos != 0L && lastEndIssuedNanos != 0L) {
            long cycle = shownNanos - lastEndShownNanos;
            long start = 0L;
            for (int i = 0; i < Math.min(cycleStarts, 16); ++i) {
                long s = cycleStartAt[i];
                if (s <= lastEndIssuedNanos || start != 0L && s >= start) continue;
                start = s;
            }
            if (cycle > 0L && cycle < 200000000L && start != 0L && start - lastEndIssuedNanos < 200000000L) {
                long idle = Math.max(0L, start - lastEndShownNanos);
                if (generatedAtNanos != 0L && generatedAtNanos > lastEndShownNanos && generatedAtNanos < shownNanos) {
                    idle += Math.max(0L, issuedNanos - generatedAtNanos);
                }
                long busy = Math.max(0L, cycle - idle);
                gpuBusyEma = gpuBusyEma == 0.0 ? (double)busy : gpuBusyEma + 0.1 * ((double)busy - gpuBusyEma);
            }
        }
        lastEndShownNanos = shownNanos;
        lastEndIssuedNanos = issuedNanos;
    }

    static double[] autoInputsMillis() {
        return new double[]{workEma / 1000000.0, gpuBusyEma / 1000000.0};
    }

    static void onGenerated(long shownNanos) {
        generatedAtNanos = shownNanos;
        if (generatingAtNanos != 0L && shownNanos > generatingAtNanos && shownNanos - generatingAtNanos < 200000000L && multiplier > 1) {
            double perImage = (double)(shownNanos - generatingAtNanos) / (double)(multiplier - 1);
            genPerImageEma = genPerImageEma == 0.0 ? perImage : genPerImageEma + 0.1 * (perImage - genPerImageEma);
        }
        generatingAtNanos = 0L;
    }

    static void onGenerating(long shownNanos) {
        generatingAtNanos = shownNanos;
    }

    public static void noteCycleStart() {
        FramePacer.cycleStartAt[FramePacer.cycleStarts % 16] = System.nanoTime();
        ++cycleStarts;
    }

    private static double timelineAt(int k) {
        return k < prevBoundaryCount ? (double)prevBoundaryAt[k] : (double)prevCycleNanos;
    }

    static void noteTimelineBoundary() {
        if (cycleAnchorNanos != 0L && boundaryCount < 512) {
            FramePacer.boundaryAt[FramePacer.boundaryCount++] = System.nanoTime() - cycleAnchorNanos;
        }
    }

    static boolean isMidDueOnTimeline(int trailing) {
        if (midFired >= midCount) {
            return false;
        }
        long now = System.nanoTime();
        if (cycleAnchorNanos != 0L && boundaryCount != 0 && prevBoundaryCount >= 2 && prevCycleNanos > 0L) {
            double shownNext;
            int k = boundaryCount - 1;
            double elapsed = boundaryAt[k];
            int kk = Math.min(k, prevBoundaryCount - 1);
            double before = prevBoundaryAt[kk];
            double speed = before > 1000000.0 ? Math.max(0.6, Math.min(1.8, elapsed / before)) : 1.0;
            double cycle = Math.max(elapsed, speed * (double)prevCycleNanos);
            double target = endShownDelayNanos + (double)(midFired + 1) * cycle / (double)multiplier;
            if (elapsed >= target) {
                return true;
            }
            int ahead = Math.max(0, trailing);
            double shownNow = elapsed + speed * Math.max(0.0, FramePacer.timelineAt(kk + ahead) - before);
            return target <= (shownNow + (shownNext = elapsed + speed * Math.max(0.0, FramePacer.timelineAt(kk + ahead + 1) - before))) * 0.5;
        }
        return now >= midTargetNanos[midFired];
    }

    public static void onLimiterEnter() {
        long until;
        long budget;
        limiterEnterNanos = System.nanoTime();
        FramePresentHook.setPastFramePresent(true);
        if (midFired < midCount && slotNanos > 0L && !(limiterSpanEma <= 0.0) && (budget = (long)limiterSpanEma - 1000000L) > 0L && (until = Math.min(midTargetNanos[midCount - 1], limiterEnterNanos + budget)) > limiterEnterNanos && midTargetNanos[midFired] <= until) {
            FramePacer.parkThroughMids(until);
        }
    }

    public static void onLimiterExit() {
        if (limiterEnterNanos != 0L) {
            long span = System.nanoTime() - limiterEnterNanos;
            limiterEnterNanos = 0L;
            if (span > 0L && span < 200000000L) {
                limiterSpanEma = limiterSpanEma == 0.0 ? (double)span : limiterSpanEma + 0.1 * ((double)span - limiterSpanEma);
            }
        }
    }

    public static double limiterSleepMillis() {
        return limiterSpanEma / 1000000.0;
    }

    public static boolean isMidBadlyLate() {
        return midFired < midCount && slotNanos > 0L ? System.nanoTime() - midTargetNanos[midFired] > slotNanos / 2L : false;
    }

    public static boolean isMidPending() {
        return midFired < midCount;
    }

    public static int pendingMidCount() {
        return Math.max(0, midCount - midFired);
    }

    public static int midIndex() {
        return midFired;
    }

    public static void clearMidPending() {
        if (midFired < midCount) {
            ++midFired;
        }
    }

    public static void handOffMids() {
        midFired = midCount;
    }

    public static void noteParked(long nanos) {
        if (nanos > 0L) {
            parkedNanos += nanos;
        }
    }

    private static long computeSlot() {
        boolean wasBinding = gridBinding;
        gridBinding = false;
        if (workEma <= 0.0) {
            return 0L;
        }
        long share = (long)(workEma / (double)multiplier);
        if (FgConfig.get().isFrameGenLockToRefresh() && refreshIntervalNanos > 0L) {
            double budget = (double)refreshIntervalNanos * (double)multiplier;
            gridBinding = wasBinding ? workEma <= budget : workEma + (double)FramePacer.cushionNanos() <= budget;
            return Math.max(refreshIntervalNanos, share);
        }
        return share;
    }

    private static void noteOvershoot(double overshoot, long now) {
        if (overshootPeakAtNanos != 0L) {
            double age = now - overshootPeakAtNanos;
            overshootPeakNanos *= Math.pow(0.5, age / 2.0E9);
        }
        overshootPeakAtNanos = now;
        if (overshoot > overshootPeakNanos) {
            overshootPeakNanos = overshoot;
        }
    }

    private static long cushionNanos() {
        long cushion = Math.max(2000000L, (long)overshootPeakNanos + 500000L);
        return refreshIntervalNanos > 0L ? Math.min(cushion, refreshIntervalNanos) : cushion;
    }

    public static double cushionMillis() {
        return (double)FramePacer.cushionNanos() / 1000000.0;
    }

    public static boolean generationWorthwhile() {
        FramePacer.updateRefreshInterval();
        boolean auto = FramePacer.isAutoMode();
        if (FgConfig.get().isFrameGenLockToRefresh() && !auto) {
            bypassing = false;
            return true;
        }
        if (cooldown > 0) {
            --cooldown;
            return !bypassing;
        }
        if (!(workEma <= 0.0) && refreshIntervalNanos > 0L) {
            long now = System.nanoTime();
            if (FramePacer.autoHeld(now)) {
                return !bypassing;
            }
            double cost = auto ? Math.max(workEma, gpuBusyEma) : workEma;
            boolean wasBypassing = bypassing;
            if (bypassing) {
                if (cost > (double)refreshIntervalNanos * 1.1) {
                    bypassing = false;
                    if (bypassEnteredAt != 0L && now - bypassEnteredAt < 10000000000L) {
                        bypassBackoffSeconds = bypassBackoffSeconds == 0.0 ? 30.0 : Math.min(120.0, bypassBackoffSeconds * 2.0);
                        bypassBlockedUntil = now + (long)(bypassBackoffSeconds * 1.0E9);
                    } else {
                        bypassBackoffSeconds = 0.0;
                    }
                }
            } else if (cost < (double)refreshIntervalNanos * 0.9 && now - bypassBlockedUntil >= 0L) {
                bypassing = true;
                bypassEnteredAt = now;
                generating = false;
            }
            if (bypassing != wasBypassing) {
                cooldown = 120;
                Fg.LOGGER.info(bypassing ? "FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u043f\u0440\u0438\u043e\u0441\u0442\u0430\u043d\u043e\u0432\u043b\u0435\u043d\u0430 \u2014 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0445 \u043a\u0430\u0434\u0440\u043e\u0432 \u0438 \u0442\u0430\u043a \u0445\u0432\u0430\u0442\u0430\u0435\u0442 \u043d\u0430 \u0432\u0435\u0441\u044c \u043c\u043e\u043d\u0438\u0442\u043e\u0440 ({} \u043c\u043a\u0441 \u043d\u0430 \u043a\u0430\u0434\u0440 \u043f\u0440\u043e\u0442\u0438\u0432 {} \u043c\u043a\u0441 \u043d\u0430 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 \u044d\u043a\u0440\u0430\u043d\u0430)" : "FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u0432\u043e\u0437\u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0430 \u2014 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0445 \u043a\u0430\u0434\u0440\u043e\u0432 \u043d\u0435 \u0445\u0432\u0430\u0442\u0430\u0435\u0442 \u043d\u0430 \u0432\u0435\u0441\u044c \u043c\u043e\u043d\u0438\u0442\u043e\u0440 ({} \u043c\u043a\u0441 \u043d\u0430 \u043a\u0430\u0434\u0440 \u043f\u0440\u043e\u0442\u0438\u0432 {} \u043c\u043a\u0441 \u043d\u0430 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 \u044d\u043a\u0440\u0430\u043d\u0430)", new Object[]{(long)(cost / 1000.0), refreshIntervalNanos / 1000L});
            }
            return !bypassing;
        }
        return !bypassing;
    }

    private static boolean isAutoMode() {
        return FgConfig.get().getFrameGenMode() == FgConfig.FrameGenMode.AUTO;
    }

    public static boolean bypassAllowed() {
        return FgConfig.get().isFrameGenAutoDisable() || FramePacer.isAutoMode();
    }

    public static boolean isGenerationActive() {
        return !bypassing || !FramePacer.bypassAllowed();
    }

    private static void updateRefreshInterval() {
        if (refreshIntervalNanos <= 0L) {
            int hz = Math.max(30, DisplayResolutionDetector.getRefreshRateHz());
            refreshIntervalNanos = 1000000000L / (long)hz;
            if (!logged) {
                logged = true;
                Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0439 \u043a\u0430\u0434\u0440 \u0432 \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u0435 \u0440\u0430\u0431\u043e\u0442\u044b \u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0435\u0433\u043e (\u043c\u043e\u043d\u0438\u0442\u043e\u0440 {} \u0413\u0446, \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 {} \u043c\u043a\u0441)", new Object[]{hz, refreshIntervalNanos / 1000L});
            }
        }
    }

    static {
        SPIN = new SpinMargin(200000L, 1500000L);
        SLEEP = new PreciseSleep("\u043f\u043e\u0442\u043e\u043a \u0440\u0435\u043d\u0434\u0435\u0440\u0430");
        multiplier = 2;
        midTargetNanos = new long[3];
        boundaryAt = new long[512];
        prevBoundaryAt = new long[512];
        autoCurrent = 2;
        autoDownIntoAt = new long[5];
        autoBackoffSeconds = new double[5];
        autoDownBlockedUntil = new long[5];
        cycleStartAt = new long[16];
        windowLimit = 4;
        windowCandidate = 4;
    }
}

