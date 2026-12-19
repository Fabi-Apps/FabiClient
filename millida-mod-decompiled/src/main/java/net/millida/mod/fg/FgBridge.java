/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.FrameBoost;
import net.millida.mod.fg.FailSafe;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FgHooks;
import net.millida.mod.fg.FrameGenStats;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.UpscaleGate;

public final class FgBridge {
    private static boolean upscalingProvided;
    private static boolean frameGenerationProvided;
    private static boolean wantedBefore;
    private static long diagnosedAt;

    private FgBridge() {
    }

    public static void tick() {
        boolean wanted;
        if (!HudHooks.started()) {
            return;
        }
        if (!upscalingProvided && FgHooks.upscalingReady()) {
            upscalingProvided = true;
            HudHooks.provide("upscaling");
            Fg.LOGGER.info("FabiClient FG: upscaling hooks are in place, the module is available");
        }
        if (!frameGenerationProvided && FgHooks.frameGenerationReady()) {
            frameGenerationProvided = true;
            HudHooks.provide("frame_generation");
            Fg.LOGGER.info("FabiClient FG: frame generation hooks are in place, the module is available");
        }
        boolean bl = wanted = FrameBoost.upscaling() || FrameBoost.frameGeneration();
        if (wanted && !wantedBefore && FailSafe.isTripped()) {
            FailSafe.rearm();
            Fg.LOGGER.info("FabiClient FG: the module was switched on again after a failure, trying once more");
        }
        wantedBefore = wanted;
        UpscaleGate.tick(FgConfig.get().getRenderScale());
        FrameBoost.upscaleLive(FrameBoost.upscaling() && UpscaleGate.allows() && !FailSafe.isTripped());
        FgBridge.logTimings();
        if (!FgConfig.get().isFrameGenerationEnabled()) {
            FrameBoost.work(FrameBoost.Work.OFF, FramePacer.refreshHz());
        } else if (FailSafe.isTripped()) {
            FrameBoost.work(FrameBoost.Work.FAILED, FramePacer.refreshHz());
        } else {
            FrameBoost.work(FramePacer.isGenerationActive() ? FrameBoost.Work.WORKING : FrameBoost.Work.RESTING, FramePacer.refreshHz());
        }
        if (FgConfig.get().isFrameGenerationEnabled() && !FailSafe.isTripped()) {
            int real = FrameGenStats.getDisplayRealFps();
            int generated = FrameGenStats.getDisplayGeneratedFps();
            FrameBoost.readout(real + generated, real, generated);
        } else {
            FrameBoost.readout(-1, -1, -1);
        }
    }

    private static void logTimings() {
        if (!FgConfig.get().isPerformanceOverlayEnabled()) {
            return;
        }
        long now = System.nanoTime();
        if (now - diagnosedAt < 5000000000L) {
            return;
        }
        diagnosedAt = now;
        Fg.LOGGER.info("FabiClient FG diag: upscaling={} scale={} world GPU {} ms, upscale GPU {} ms, real {} fps", new Object[]{FgConfig.get().isUpscalingEnabled(), Float.valueOf(FgConfig.get().getRenderScale()), String.format("%.2f", GpuTimer.millis(0)), String.format("%.2f", GpuTimer.millis(1)), FrameGenStats.getDisplayRealFps()});
    }
}

