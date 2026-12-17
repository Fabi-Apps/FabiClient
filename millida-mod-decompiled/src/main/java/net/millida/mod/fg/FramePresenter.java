/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.system.MemoryStack
 */
package net.millida.mod.fg;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.millida.mod.fg.AsyncPresenter;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FrameGenerator;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.FramePresentHook;
import net.millida.mod.fg.FrameThrottle;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.IrisCompat;
import net.millida.mod.fg.PassTimeline;
import net.millida.mod.fg.PresentClock;
import net.millida.mod.fg.PresentPacing;
import net.millida.mod.fg.VersionCompat;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;

public final class FramePresenter {
    private static boolean presenting;
    private static boolean loggedFailure;
    private static boolean loggedShadowSkip;
    private static boolean loggedCycleEndFailure;
    private static boolean windowSwapped;
    private static long swapBlockedNanos;
    private static long lastMidPresentNanos;
    private static boolean presentingByPlan;
    private static final int[] savedViewport;
    private static final int[] savedScissorBox;
    private static final boolean[] savedColorMask;
    private static boolean savedScissorEnabled;
    private static boolean savedDepthMask;
    private static int savedDrawFbo;
    private static int savedReadFbo;

    private FramePresenter() {
    }

    public static void onRenderPassFinished() {
        if (!presenting && GpuCompat.onRenderThread()) {
            boolean shadows = PassTimeline.isRecording() && IrisCompat.areShadowsBeingRendered();
            int planned = PassTimeline.onPassBoundary(!shadows);
            int timeline = FrameThrottle.onPassBoundary();
            if (planned != -1) {
                while (planned == 1 && FramePacer.isMidPending()) {
                    block8: {
                        presentingByPlan = true;
                        try {
                            if (FramePresenter.presentGuarded()) break block8;
                            break;
                        }
                        finally {
                            presentingByPlan = false;
                        }
                    }
                    planned = PassTimeline.decideAgain();
                }
            } else if (timeline != -1 || !FrameThrottle.isActive()) {
                FramePresenter.presentIfDue(timeline);
            }
        }
    }

    private static void presentIfDue(int timeline) {
        if (FramePacer.isMidPending() && !presenting) {
            boolean due;
            boolean bl = due = timeline == -1 ? FramePacer.isMidDue() : FramePacer.isMidDueOnTimeline(timeline);
            if (due) {
                FramePresenter.presentGuarded();
            }
        }
    }

    private static boolean presentGuarded() {
        if (!VersionCompat.canPresentMidFrame()) {
            return false;
        }
        if (IrisCompat.areShadowsBeingRendered() && !FramePacer.isMidBadlyLate()) {
            PresentPacing.noteShadowDefer();
            if (!loggedShadowSkip) {
                loggedShadowSkip = true;
                Fg.LOGGER.info("Millida FG: \u043f\u043e\u043a\u0430\u0437 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0435\u0433\u043e \u043a\u0430\u0434\u0440\u0430 \u0441\u0434\u0432\u0438\u043d\u0443\u0442 \u0437\u0430 \u043f\u0440\u043e\u0445\u043e\u0434 \u0442\u0435\u043d\u0435\u0439 \u0448\u0435\u0439\u0434\u0435\u0440\u043f\u0430\u043a\u0430 \u2014 \u0432\u043d\u0443\u0442\u0440\u0438 \u043d\u0435\u0433\u043e Iris \u043d\u0435 \u0432\u043e\u0441\u0441\u0442\u0430\u043d\u0430\u0432\u043b\u0438\u0432\u0430\u0435\u0442 \u0432\u044c\u044e\u043f\u043e\u0440\u0442, \u0438 \u043f\u043e\u043a\u0430\u0437 \u043b\u043e\u043c\u0430\u043b \u0431\u044b \u043a\u0430\u0440\u0442\u0443 \u0442\u0435\u043d\u0435\u0439");
            }
            return false;
        }
        FramePresenter.present();
        return true;
    }

    public static void onTickPoint(boolean knownOutsideFrame) {
        if (!presenting && FramePacer.isMidPending()) {
            if (knownOutsideFrame) {
                FramePresentHook.setInRenderFrame(false);
            } else if (FramePresentHook.isInRenderFrame()) {
                return;
            }
            if (GpuCompat.onRenderThread() && !PassTimeline.isPlanning() && FramePacer.isMidDue()) {
                PresentPacing.noteTickPoint();
                FramePresenter.present();
            }
        }
    }

    public static void flushPending() {
        if (FramePacer.isMidPending()) {
            PresentPacing.noteUnplaced(FramePacer.pendingMidCount());
        }
        while (FramePacer.isMidPending() && !presenting) {
            FramePresenter.present();
        }
    }

    public static void presentOne() {
        if (FramePacer.isMidPending() && !presenting) {
            FramePresenter.present();
        }
    }

    public static boolean presentCycleEnd(class_276 frame) {
        if (frame == null) {
            return false;
        }
        try {
            VersionCompat.blitToScreen(frame);
            PresentClock.stamp(0);
            PassTimeline.onCycleEnd();
            if (!FramePresenter.swapWindow(0)) {
                return false;
            }
            AsyncPresenter.ensureStarted();
            AsyncPresenter.onCycleEndSwapped();
            windowSwapped = true;
            PresentPacing.onPresented(0);
            return true;
        }
        catch (Throwable var2) {
            if (!loggedCycleEndFailure) {
                loggedCycleEndFailure = true;
                Fg.LOGGER.warn("Millida FG: \u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u043e\u043a\u0430\u0437\u0430\u0442\u044c \u043a\u0430\u0434\u0440 \u0432 \u043a\u043e\u043d\u0446\u0435 \u0446\u0438\u043a\u043b\u0430 \u2014 \u043f\u043e\u043a\u0430\u0437 \u0432\u0435\u0440\u043d\u0451\u0442\u0441\u044f \u043a \u043e\u0431\u044b\u0447\u043d\u043e\u043c\u0443 \u043f\u043e\u0440\u044f\u0434\u043a\u0443 Minecraft", var2);
            }
            return false;
        }
    }

    public static boolean takeWindowSwapped() {
        boolean swapped = windowSwapped;
        windowSwapped = false;
        return swapped;
    }

    public static void clearWindowSwapped() {
        windowSwapped = false;
    }

    public static long takeSwapBlockedNanos() {
        long blocked = swapBlockedNanos;
        swapBlockedNanos = 0L;
        return blocked;
    }

    public static long lastMidPresentNanos() {
        return lastMidPresentNanos;
    }

    private static boolean swapWindow(int slotId) {
        class_310 mc = class_310.method_1551();
        if (mc != null && mc.method_22683() != null) {
            long start = System.nanoTime();
            VersionCompat.swapBuffers(mc);
            long blocked = System.nanoTime() - start;
            swapBlockedNanos += blocked;
            PresentPacing.noteSwapBlock(slotId, blocked);
            return true;
        }
        return false;
    }

    private static void present() {
        block9: {
            presenting = true;
            try {
                block10: {
                    int slotId = FramePacer.midIndex() + 1;
                    class_276 held = FrameGenerator.pendingFrame(FramePacer.midIndex());
                    if (held == null) break block9;
                    FramePresenter.saveState();
                    try {
                        VersionCompat.blitToScreen(held);
                        PresentClock.stamp(slotId);
                        FramePresenter.swapWindow(slotId);
                        lastMidPresentNanos = System.nanoTime();
                        PresentPacing.onPresented(slotId);
                        if (!PassTimeline.isRecording()) break block10;
                        PassTimeline.notePresented(presentingByPlan);
                    }
                    catch (Throwable throwable) {
                        try {
                            FramePresenter.restoreState();
                            throw throwable;
                        }
                        catch (Throwable var11) {
                            if (!loggedFailure) {
                                loggedFailure = true;
                                Fg.LOGGER.warn("Millida FG: \u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u043e\u043a\u0430\u0437\u0430\u0442\u044c \u0443\u0434\u0435\u0440\u0436\u0430\u043d\u043d\u044b\u0439 \u043a\u0430\u0434\u0440 \u0432 \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u0435 \u043a\u0430\u0434\u0440\u0430 \u2014 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043f\u0440\u043e\u0434\u043e\u043b\u0436\u0438\u0442 \u0440\u0430\u0431\u043e\u0442\u0430\u0442\u044c \u0431\u0435\u0437 \u0440\u0430\u0437\u043d\u043e\u0441\u0430 \u043f\u043e \u0432\u0440\u0435\u043c\u0435\u043d\u0438", var11);
                            }
                            return;
                        }
                        catch (Throwable throwable2) {
                            throw throwable2;
                        }
                    }
                }
                FramePresenter.restoreState();
                return;
            }
            finally {
                FramePacer.clearMidPending();
                presenting = false;
            }
        }
    }

    private static void saveState() {
        GpuCompat.saveVersionState();
        try (MemoryStack stack = MemoryStack.stackPush();){
            IntBuffer ints = stack.mallocInt(4);
            GL11.glGetIntegerv((int)2978, (IntBuffer)ints);
            FramePresenter.savedViewport[0] = ints.get(0);
            FramePresenter.savedViewport[1] = ints.get(1);
            FramePresenter.savedViewport[2] = ints.get(2);
            FramePresenter.savedViewport[3] = ints.get(3);
            GL11.glGetIntegerv((int)3088, (IntBuffer)ints);
            FramePresenter.savedScissorBox[0] = ints.get(0);
            FramePresenter.savedScissorBox[1] = ints.get(1);
            FramePresenter.savedScissorBox[2] = ints.get(2);
            FramePresenter.savedScissorBox[3] = ints.get(3);
            ByteBuffer bytes = stack.malloc(4);
            GL11.glGetBooleanv((int)3107, (ByteBuffer)bytes);
            FramePresenter.savedColorMask[0] = bytes.get(0) != 0;
            FramePresenter.savedColorMask[1] = bytes.get(1) != 0;
            FramePresenter.savedColorMask[2] = bytes.get(2) != 0;
            FramePresenter.savedColorMask[3] = bytes.get(3) != 0;
        }
        savedScissorEnabled = GL11.glIsEnabled((int)3089);
        savedDepthMask = GL11.glGetBoolean((int)2930);
        savedDrawFbo = GL11.glGetInteger((int)36006);
        savedReadFbo = GL11.glGetInteger((int)36010);
    }

    private static void restoreState() {
        GpuCompat.bindFramebuffer(36008, savedReadFbo);
        GpuCompat.bindFramebuffer(36009, savedDrawFbo);
        GpuCompat.viewport(savedViewport[0], savedViewport[1], savedViewport[2], savedViewport[3]);
        GpuCompat.scissorBox(savedScissorBox[0], savedScissorBox[1], savedScissorBox[2], savedScissorBox[3]);
        GpuCompat.scissorTest(savedScissorEnabled);
        GpuCompat.depthMask(savedDepthMask);
        GpuCompat.colorMask(savedColorMask[0], savedColorMask[1], savedColorMask[2], savedColorMask[3]);
        GpuCompat.restoreVersionState();
    }

    static {
        savedViewport = new int[4];
        savedScissorBox = new int[4];
        savedColorMask = new boolean[4];
    }
}

