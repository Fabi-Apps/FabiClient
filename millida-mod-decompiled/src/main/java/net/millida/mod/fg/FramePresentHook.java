/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  org.lwjgl.opengl.GL32C
 */
package net.millida.mod.fg;

import net.millida.mod.fg.AsyncPresenter;
import net.millida.mod.fg.FailSafe;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FgHooks;
import net.millida.mod.fg.FrameGenStats;
import net.millida.mod.fg.FrameGenerator;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.FramePresenter;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.HandMotion;
import net.millida.mod.fg.PresentClock;
import net.millida.mod.fg.PresentPacing;
import net.millida.mod.fg.VersionCompat;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL32C;

public final class FramePresentHook {
    private static boolean inEndOfFramePresent;
    private static boolean inRenderFrame;
    private static boolean pastFramePresent;
    private static final int[] OWED_TEXTURES;

    private FramePresentHook() {
    }

    public static boolean mayTakeAnotherImage() {
        return inRenderFrame && !inEndOfFramePresent && !pastFramePresent;
    }

    public static void setPastFramePresent(boolean past) {
        pastFramePresent = past;
    }

    public static boolean isInEndOfFramePresent() {
        return inEndOfFramePresent;
    }

    public static boolean isInRenderFrame() {
        return inRenderFrame;
    }

    public static void setInRenderFrame(boolean inFrame) {
        inRenderFrame = inFrame;
    }

    public static void present(class_276 mainTarget) {
        FgHooks.present();
        FramePresenter.clearWindowSwapped();
        inEndOfFramePresent = true;
        try {
            FramePacer.noteParked(AsyncPresenter.drain());
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            if (FailSafe.noGlContext() || FailSafe.oldIntelDriver()) {
                VersionCompat.blitToScreen(mainTarget);
                FailSafe.notifyPlayerIfNeeded();
                return;
            }
            try {
                FramePresentHook.presentGenerated(mainTarget);
            }
            catch (Throwable var9) {
                FailSafe.trip("\u043f\u043e\u043a\u0430\u0437 \u043a\u0430\u0434\u0440\u0430", var9);
                try {
                    VersionCompat.blitToScreen(mainTarget);
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }
        }
        finally {
            inEndOfFramePresent = false;
            HandMotion.endFrame();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void presentGenerated(class_276 mainTarget) {
        FailSafe.notifyPlayerIfNeeded();
        FgConfig config = FgConfig.get();
        if (!config.isFrameGenerationEnabled()) {
            FrameGenerator.releaseBuffers();
            FramePacer.reset();
            FrameGenStats.recordRealOnly();
            VersionCompat.blitToScreen(mainTarget);
        } else {
            FramePacer.drainMidPresents();
            FramePacer.onFrameBoundary();
            boolean worthwhile = FramePacer.generationWorthwhile();
            if (FramePacer.bypassAllowed() && !worthwhile) {
                FrameGenStats.recordRealOnly();
                VersionCompat.blitToScreen(mainTarget);
                PresentClock.stamp(0);
                PresentPacing.onPresented();
            } else {
                class_276 synthetic;
                PresentClock.stamp(-3);
                GpuTimer.begin(10);
                try {
                    synthetic = FrameGenerator.generate(mainTarget, FramePacer.syntheticCount());
                    if (synthetic != null || FrameGenerator.isSimple()) {
                        FrameGenerator.holdRealFrame(mainTarget);
                    }
                }
                finally {
                    GpuTimer.end(10);
                }
                if (synthetic != null) {
                    PresentClock.stamp(-2);
                }
                GL32C.glFlush();
                if (synthetic == null) {
                    FrameGenStats.recordRealOnly();
                    VersionCompat.blitToScreen(mainTarget);
                    PresentClock.stamp(0);
                    PresentPacing.onPresented();
                } else if (FrameGenerator.getHeldFrame() == null) {
                    FrameGenStats.recordRealOnly();
                    VersionCompat.blitToScreen(mainTarget);
                    PresentClock.stamp(0);
                    PresentPacing.onPresented();
                } else {
                    FramePacer.awaitPresentSlot();
                    FramePresenter.presentCycleEnd(synthetic);
                    int synthetics = FrameGenerator.syntheticThisCycle();
                    FramePacer.armMidPresents(synthetics);
                    FramePresentHook.handOffToPresentThread();
                    FrameGenStats.recordCycle(synthetics);
                    FramePacer.awaitNextCycle();
                    FramePacer.noteCycleStart();
                }
            }
        }
    }

    private static boolean isFullscreenInBackground() {
        return VersionCompat.isFullscreenInBackground(class_310.method_1551());
    }

    private static void handOffToPresentThread() {
        if (AsyncPresenter.isActive() && !FramePresentHook.isFullscreenInBackground()) {
            int owed = Math.min(FramePacer.pendingMidCount(), OWED_TEXTURES.length);
            int width = 0;
            int height = 0;
            for (int i = 0; i < owed; ++i) {
                int id;
                class_276 image = FrameGenerator.pendingFrame(i);
                int n = id = image == null ? 0 : GpuCompat.glTextureId(image);
                if (id <= 0) {
                    return;
                }
                FramePresentHook.OWED_TEXTURES[i] = id;
                width = image.field_1482;
                height = image.field_1481;
            }
            if (AsyncPresenter.submit(OWED_TEXTURES, owed, width, height, FramePacer.multiplier(), FramePacer.slotNanos())) {
                FramePacer.handOffMids();
            }
        }
    }

    static {
        OWED_TEXTURES = new int[4];
    }
}

