/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.core.hud.visual.FrameBoost;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FrameGenStats;
import net.millida.mod.fg.GpuTimer;

public final class UpscaleGate {
    private static final double DEFAULT_COST_MS = 1.2;
    private static final double ENGAGE_SAVING_MS = 0.5;
    private static final double RELEASE_SAVING_MS = 0.2;
    private static final double ENGAGE_GPU_SHARE = 0.5;
    private static final double RELEASE_GPU_SHARE = 0.35;
    private static final int SETTLE_TICKS = 40;
    private static boolean engaged;
    private static int streak;
    private static double costMs;

    private UpscaleGate() {
    }

    public static boolean measuring() {
        return FrameBoost.upscaling() && FrameBoost.upscaleAuto();
    }

    public static boolean allows() {
        return !FrameBoost.upscaleAuto() || engaged;
    }

    static void tick(float scale) {
        if (!UpscaleGate.measuring()) {
            engaged = false;
            streak = 0;
            return;
        }
        double world = GpuTimer.millis(0);
        int fps = FrameGenStats.getDisplayRealFps();
        if (world <= 0.0 || fps <= 0) {
            return;
        }
        double area = Math.max(0.05, (double)scale * (double)scale);
        double upscale = GpuTimer.millis(1);
        if (engaged && upscale > 0.0) {
            costMs = upscale;
        }
        double nativeWorld = engaged ? world / area : world;
        double frame = 1000.0 / (double)fps;
        double saving = nativeWorld * (1.0 - area) - costMs;
        double share = nativeWorld / frame;
        boolean flip = engaged ? saving < 0.2 || share < 0.35 : saving > 0.5 && share > 0.5;
        int n = streak = flip ? streak + 1 : 0;
        if (streak >= 40) {
            streak = 0;
            engaged = !engaged;
            Fg.LOGGER.info("FabiClient FG: upscaling {} (world on the GPU {} ms at full resolution, frame {} ms, upscale costs {} ms)", new Object[]{engaged ? "engaged, the GPU is the bottleneck" : "paused, the GPU is not the bottleneck", String.format("%.2f", nativeWorld), String.format("%.2f", frame), String.format("%.2f", costMs)});
        }
    }

    static {
        costMs = 1.2;
    }
}

