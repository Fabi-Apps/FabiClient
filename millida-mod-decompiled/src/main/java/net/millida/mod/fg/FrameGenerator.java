/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  org.jetbrains.annotations.Nullable
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL13
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL30
 */
package net.millida.mod.fg;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Locale;
import net.millida.mod.fg.DepthConvention;
import net.millida.mod.fg.Encoder;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FgPipelines;
import net.millida.mod.fg.Filter;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.HandMotion;
import net.millida.mod.fg.IrisCompat;
import net.millida.mod.fg.LodDepth;
import net.millida.mod.fg.MappedBuffer;
import net.millida.mod.fg.Pass;
import net.millida.mod.fg.Sampler;
import net.millida.mod.fg.Std140;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.UboRing;
import net.millida.mod.fg.VersionCompat;
import net.millida.mod.fg.Vignette;
import net.millida.mod.fg.VoxyDepth;
import net.millida.mod.fg.WorldRenderHook;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class FrameGenerator {
    private static final int INFO_BYTES = 800;
    private static final int UI_MASK_INFO_BYTES = 48;
    private static final int SIMPLE_MASK_INFO_BYTES = 48;
    private static final float HUD_EPSILON = 0.004f;
    private static final float IRIS_HAND_DEPTH_MAX = 0.7f;
    private static Tex worldA;
    private static TexView worldAView;
    private static Tex worldB;
    private static TexView worldBView;
    private static Tex handMaskA;
    private static TexView handMaskAView;
    private static Tex handMaskB;
    private static TexView handMaskBView;
    private static boolean maskToA;
    private static TexView currMaskView;
    private static TexView prevMaskView;
    private static UboRing maskInfoBuffer;
    private static Tex uiMask;
    private static TexView uiMaskView;
    private static UboRing uiMaskInfoBuffer;
    private static Tex uiNearby;
    private static TexView uiNearbyView;
    private static Tex rejectMask;
    private static TexView rejectMaskView;
    private static int halfWidth;
    private static final Matrix4f handDelta;
    private static boolean handValid;
    private static int halfHeight;
    private static class_276 synthTarget;
    private static final int MAX_PHASES = 3;
    private static final class_276[] extraTargets;
    private static final Tex[] extraRejectMasks;
    private static final TexView[] extraRejectViews;
    private static final UboRing[] extraInfoBuffers;
    private static int syntheticThisCycle;
    private static class_276 heldTarget;
    private static boolean heldValid;
    private static int width;
    private static int height;
    private static boolean handMaskValid;
    private static boolean prevMaskFresh;
    private static boolean writeToA;
    private static TexView currWorldView;
    private static TexView prevWorldView;
    private static boolean hasPrevWorld;
    private static boolean capturedThisFrame;
    private static final Matrix4f invViewProjCurr;
    private static final Matrix4f viewProjPrev;
    private static final Matrix4f projPrevKept;
    private static final Matrix4f viewPrevKept;
    private static final Matrix4f projCurrKept;
    private static final Matrix4f viewCurrKept;
    private static final Matrix4f viewProjMid;
    private static final Quaternionf rotPrev;
    private static final Quaternionf rotCurr;
    private static float deltaX;
    private static float deltaY;
    private static float deltaZ;
    private static float jitterX;
    private static float jitterY;
    private static float jitterRotM00;
    private static float jitterRotM11;
    private static float prevJitterRotM00;
    private static float prevJitterRotM11;
    private static boolean hasMotion;
    private static TexView depthView;
    private static TexView entityVelView;
    private static Tex handFrame;
    private static TexView handFrameView;
    private static boolean handFrameValid;
    private static final Tex[] depthPair;
    private static final TexView[] depthPairView;
    private static int depthPairWidth;
    private static int depthPairHeight;
    private static int depthSlot;
    private static boolean depthPairHasPrev;
    private static TexView prevDepthView;
    private static boolean prevDepthValid;
    private static float prevJitterX;
    private static float prevJitterY;
    private static final Matrix4f invViewProjPrev;
    private static final Matrix4f viewProjCurr;
    private static final Matrix4f midFromCurr;
    private static final Matrix4f midFromPrev;
    private static final Matrix4f currFromMid;
    private static final Matrix4f prevFromMid;
    private static final Matrix4f invViewProjMid;
    private static Tex depthSnapshot;
    private static TexView depthSnapshotView;
    private static int depthSnapshotWidth;
    private static int depthSnapshotHeight;
    private static UboRing infoBuffer;
    private static boolean loggedActive;
    private static long handLogNanos;
    private static int handCycles;
    private static int handSmoothCycles;
    private static float handShiftMaxPx;
    private static final float[] voxyMap;
    private static boolean loggedVoxy;
    private static final UboRing[] blendInfoBuffers;
    private static final int BLEND_INFO_BYTES = 192;
    private static UboRing simpleMaskInfoBuffer;
    private static boolean loggedSimple;
    private static Tex levelSnap;
    private static TexView levelSnapView;
    private static Tex simpleMaskA;
    private static TexView simpleMaskAView;
    private static Tex simpleMaskB;
    private static TexView simpleMaskBView;
    private static Tex simpleHand;
    private static TexView simpleHandView;
    private static UboRing simpleHandInfoBuffer;
    private static boolean simpleMaskToA;
    private static boolean simplePrevMaskValid;
    private static boolean simpleCaptured;
    private static boolean simpleHasCamera;
    private static boolean simpleHasPrevCamera;
    private static final Matrix4f simpleProjPrev;
    private static final Matrix4f simpleViewPrev;
    private static final Matrix4f simpleProjCurr;
    private static final Matrix4f simpleViewCurr;
    private static final Quaternionf turnPrev;
    private static final Quaternionf turnCurr;
    private static final Quaternionf turnAt;
    private static final Matrix4f turnInvProjAt;
    private static final Matrix4f turnCurrFromT;
    private static final Matrix4f turnPrevFromT;
    private static final Quaternionf conjugated;
    private static final Matrix4f restPrev;
    private static final Matrix4f restCurr;
    private static final Matrix4f restMid;
    private static long viewRestLoggedAt;

    private FrameGenerator() {
    }

    public static void captureWorld(class_276 mainTarget, class_276 depthTarget, TexView depth, Matrix4f invVPCurr, Matrix4f vpPrev, Matrix4f projPrev, Matrix4f viewPrev, Matrix4f projCurr, Matrix4f viewCurr, float dX, float dY, float dZ, float jX, float jY, boolean hasPrevCamera, boolean snapshotDepth, @Nullable TexView entityVel) {
        Tex source = GpuCompat.colorTexture(mainTarget);
        if (source != null && depth != null) {
            boolean sizeChanged = FrameGenerator.ensure(mainTarget.field_1482, mainTarget.field_1481);
            if (sizeChanged) {
                hasPrevWorld = false;
            }
            prevMaskFresh = handMaskValid && !sizeChanged;
            Tex destination = writeToA ? worldA : worldB;
            GpuCompat.copyTexture(GpuCompat.encoder(), source, destination, width, height);
            currWorldView = writeToA ? worldAView : worldBView;
            prevWorldView = writeToA ? worldBView : worldAView;
            writeToA = !writeToA;
            invViewProjCurr.set((Matrix4fc)invVPCurr);
            viewProjPrev.set((Matrix4fc)vpPrev);
            projPrevKept.set((Matrix4fc)projPrev);
            viewPrevKept.set((Matrix4fc)viewPrev);
            projCurrKept.set((Matrix4fc)projCurr);
            viewCurrKept.set((Matrix4fc)viewCurr);
            deltaX = dX;
            deltaY = dY;
            deltaZ = dZ;
            prevJitterX = jitterX;
            prevJitterY = jitterY;
            jitterX = jX;
            jitterY = jY;
            prevJitterRotM00 = jitterRotM00;
            prevJitterRotM11 = jitterRotM11;
            jitterRotM00 = WorldRenderHook.jitterRotM00();
            jitterRotM11 = WorldRenderHook.jitterRotM11();
            hasMotion = hasPrevCamera;
            invViewProjPrev.set((Matrix4fc)vpPrev).invert();
            viewProjCurr.set((Matrix4fc)invVPCurr).invert();
            TexView kept = FrameGenerator.keepDepth(depthTarget, sizeChanged);
            if (kept != null) {
                depthView = kept;
                FrameGenerator.releaseDepthSnapshot();
            } else {
                prevDepthValid = false;
                TexView texView = depthView = snapshotDepth ? FrameGenerator.snapshotDepth(mainTarget, depth) : depth;
                if (!snapshotDepth) {
                    FrameGenerator.releaseDepthSnapshot();
                }
            }
            entityVelView = entityVel;
            capturedThisFrame = true;
            handMaskValid = false;
            handFrameValid = false;
        }
    }

    @Nullable
    private static TexView keepDepth(class_276 target, boolean sizeChanged) {
        Tex source = GpuCompat.depthTexture(target);
        if (source == null) {
            return null;
        }
        int w = target.field_1482;
        int h = target.field_1481;
        if (depthPair[0] == null || depthPairWidth != w || depthPairHeight != h) {
            FrameGenerator.releaseDepthPair();
            for (int i = 0; i < 2; ++i) {
                int slot = i;
                FrameGenerator.depthPair[i] = GpuCompat.createCopyTexture(() -> "millida_fg_framegen_depth_" + slot, TexFmt.DEPTH32, w, h);
                FrameGenerator.depthPairView[i] = GpuCompat.view(depthPair[i]);
            }
            depthPairWidth = w;
            depthPairHeight = h;
            depthPairHasPrev = false;
        }
        int slot = depthSlot;
        GpuCompat.copyDepthTexture(GpuCompat.encoder(), source, depthPair[slot], w, h);
        prevDepthValid = depthPairHasPrev && !sizeChanged;
        prevDepthView = depthPairView[1 - slot];
        depthSlot = 1 - slot;
        depthPairHasPrev = true;
        return depthPairView[slot];
    }

    private static void releaseDepthPair() {
        for (int i = 0; i < 2; ++i) {
            if (depthPair[i] == null) continue;
            depthPairView[i].close();
            depthPair[i].close();
            FrameGenerator.depthPair[i] = null;
            FrameGenerator.depthPairView[i] = null;
        }
        depthPairWidth = -1;
        depthPairHeight = -1;
        depthPairHasPrev = false;
        prevDepthValid = false;
        prevDepthView = null;
    }

    private static TexView snapshotDepth(class_276 mainTarget, TexView live) {
        Tex source = GpuCompat.depthTexture(mainTarget);
        if (source != null && FrameGenerator.ensureDepthSnapshot(width, height)) {
            GpuCompat.copyDepthTexture(GpuCompat.encoder(), source, depthSnapshot, width, height);
            return depthSnapshotView;
        }
        return live;
    }

    private static boolean ensureDepthSnapshot(int w, int h) {
        if (depthSnapshot != null && depthSnapshotWidth == w && depthSnapshotHeight == h) {
            return true;
        }
        FrameGenerator.releaseDepthSnapshot();
        depthSnapshot = GpuCompat.createCopyTexture(() -> "millida_fg_framegen_depth", TexFmt.DEPTH32, w, h);
        depthSnapshotView = GpuCompat.view(depthSnapshot);
        depthSnapshotWidth = w;
        depthSnapshotHeight = h;
        return true;
    }

    private static void releaseDepthSnapshot() {
        if (depthSnapshot != null) {
            depthSnapshotView.close();
            depthSnapshot.close();
            depthSnapshot = null;
            depthSnapshotView = null;
        }
        depthSnapshotWidth = -1;
        depthSnapshotHeight = -1;
    }

    public static void captureHandMask(class_276 mainTarget) {
        TexView mainDepthView;
        if (handMaskAView != null && mainTarget.field_1482 == width && mainTarget.field_1481 == height && (mainDepthView = GpuCompat.depthView(mainTarget)) != null && depthView != null) {
            FrameGenerator.ensureMaskBuffer();
            Encoder encoder = GpuCompat.encoder();
            Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
            float handDepthMax = IrisCompat.isShaderPackInUse() ? 0.7f : 0.0f;
            try (MappedBuffer mapped = GpuCompat.map(encoder, maskInfoBuffer.next());){
                GpuCompat.std140(mapped.data()).putVec4(handDepthMax, DepthConvention.reversed() ? 1.0f : 0.0f, 0.0f, 0.0f);
            }
            TexView target = maskToA ? handMaskAView : handMaskBView;
            try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG handmask", target);){
                pass.setPipeline(FgPipelines.HAND_MASK);
                pass.bindTexture("DepthSampler", mainDepthView, nearest);
                pass.bindTexture("LowDepthSampler", depthView, nearest);
                pass.setUniform("HandMaskInfo", maskInfoBuffer.current());
                GpuCompat.draw(pass, 3);
            }
            prevMaskView = prevMaskFresh ? (maskToA ? handMaskBView : handMaskAView) : target;
            currMaskView = target;
            FrameGenerator.logHandMask(maskToA ? handMaskA : handMaskB, handDepthMax, GpuCompat.depthTexture(mainTarget));
            maskToA = !maskToA;
            handMaskValid = true;
            FrameGenerator.captureHandFrame(encoder, mainTarget);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void logHandMask(@Nullable Tex mask, float handDepthMax, @Nullable Tex mainDepth) {
        long now = System.nanoTime();
        if (mask != null && now - handLogNanos >= 10000000000L && FgConfig.get().isPerformanceOverlayEnabled()) {
            handLogNanos = now;
            try {
                int depthId;
                int id = GpuCompat.glTextureIdOf(mask);
                if (id <= 0) {
                    return;
                }
                int active = GL11.glGetInteger((int)34016);
                GL13.glActiveTexture((int)33999);
                int bound = GL11.glGetInteger((int)32873);
                int prevPack = GL11.glGetInteger((int)35053);
                int prevAlign = GL11.glGetInteger((int)3333);
                ByteBuffer px = BufferUtils.createByteBuffer((int)(width * height));
                try {
                    GL15.glBindBuffer((int)35051, (int)0);
                    GL11.glPixelStorei((int)3333, (int)1);
                    GL11.glBindTexture((int)3553, (int)id);
                    GL11.glGetTexImage((int)3553, (int)0, (int)6403, (int)5121, (ByteBuffer)px);
                }
                finally {
                    GL11.glBindTexture((int)3553, (int)bound);
                    GL13.glActiveTexture((int)active);
                    GL11.glPixelStorei((int)3333, (int)prevAlign);
                    GL15.glBindBuffer((int)35051, (int)prevPack);
                }
                long hand = 0L;
                long bottomRight = 0L;
                for (int depthInfo = 0; depthInfo < height; ++depthInfo) {
                    for (int x = 0; x < width; ++x) {
                        if ((px.get(depthInfo * width + x) & 0xFF) <= 127) continue;
                        ++hand;
                        if (x <= width / 2 || depthInfo >= height / 2) continue;
                        ++bottomRight;
                    }
                }
                String depthInfo = "?";
                int n = depthId = mainDepth == null ? 0 : GpuCompat.glTextureIdOf(mainDepth);
                if (depthId > 0) {
                    int format;
                    int compare;
                    int prevRead = GL11.glGetInteger((int)36010);
                    int fbo = GL30.glGenFramebuffers();
                    FloatBuffer d = BufferUtils.createFloatBuffer((int)(width * height));
                    int active2 = GL11.glGetInteger((int)34016);
                    GL13.glActiveTexture((int)33999);
                    int bound2 = GL11.glGetInteger((int)32873);
                    try {
                        GL11.glBindTexture((int)3553, (int)depthId);
                        compare = GL11.glGetTexParameteri((int)3553, (int)34892);
                        format = GL11.glGetTexLevelParameteri((int)3553, (int)0, (int)4099);
                        GL30.glBindFramebuffer((int)36008, (int)fbo);
                        GL30.glFramebufferTexture2D((int)36008, (int)36096, (int)3553, (int)depthId, (int)0);
                        GL15.glBindBuffer((int)35051, (int)0);
                        GL11.glReadPixels((int)0, (int)0, (int)width, (int)height, (int)6402, (int)5126, (FloatBuffer)d);
                    }
                    finally {
                        GL30.glBindFramebuffer((int)36008, (int)prevRead);
                        GL30.glDeleteFramebuffers((int)fbo);
                        GL11.glBindTexture((int)3553, (int)bound2);
                        GL13.glActiveTexture((int)active2);
                    }
                    long near = 0L;
                    float min = 1.0f;
                    for (int i = 0; i < width * height; ++i) {
                        float v = d.get(i);
                        min = Math.min(min, v);
                        if (!(v < 0.9999f)) continue;
                        ++near;
                    }
                    depthInfo = String.format(Locale.ROOT, "\u0432 \u0433\u043b\u0443\u0431\u0438\u043d\u0435 \u043e\u0441\u043d\u043e\u0432\u043d\u043e\u0433\u043e \u0431\u0443\u0444\u0435\u0440\u0430 \u0431\u043b\u0438\u0436\u0435 0.9999 -- %.2f %% (\u043c\u0438\u043d\u0438\u043c\u0443\u043c %.4f), \u0441\u0440\u0430\u0432\u043d\u0435\u043d\u0438\u0435 %s, \u0444\u043e\u0440\u043c\u0430\u0442 0x%X", 100.0 * (double)near / (double)Math.max(1L, (long)width * (long)height), Float.valueOf(min), compare == 0 ? "\u0432\u044b\u043a\u043b" : "\u0412\u041a\u041b", format);
                }
                Fg.LOGGER.info("FabiClient FG: \u0440\u0443\u043a\u0430 \u0432 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u0438 -- {}", (Object)depthInfo);
                Fg.LOGGER.info("FabiClient FG: \u0440\u0443\u043a\u0430 \u0432 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u0438 -- \u043c\u0430\u0441\u043a\u0430 {} % \u044d\u043a\u0440\u0430\u043d\u0430 (\u0438\u0437 \u043d\u0438\u0445 \u0441\u043f\u0440\u0430\u0432\u0430 \u0432\u043d\u0438\u0437\u0443 {} %), {}; \u043f\u043b\u0430\u0432\u043d\u0430\u044f \u0440\u0443\u043a\u0430 \u0432 {} \u0438\u0437 {} \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u0439, \u0441\u0434\u0432\u0438\u0433 \u0432 \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u0435 \u0434\u043e {} px", new Object[]{String.format(Locale.ROOT, "%.2f", 100.0 * (double)hand / (double)Math.max(1L, (long)width * (long)height)), hand > 0L ? Math.round(100.0 * (double)bottomRight / (double)hand) : 0L, handDepthMax > 0.0f ? "\u0441 \u043f\u0430\u043a\u043e\u043c (\u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u043c\u0438\u0440\u0430 < " + handDepthMax + ")" : "\u0431\u0435\u0437 \u043f\u0430\u043a\u0430 (\u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u043e\u0441\u043d\u043e\u0432\u043d\u043e\u0433\u043e \u0431\u0443\u0444\u0435\u0440\u0430 < 0.9999)", handSmoothCycles, handCycles, Math.round(handShiftMaxPx)});
                handSmoothCycles = 0;
                handCycles = 0;
                handShiftMaxPx = 0.0f;
            }
            catch (Throwable var37) {
                Fg.LOGGER.warn("FabiClient FG: \u0434\u0438\u0430\u0433\u043d\u043e\u0441\u0442\u0438\u043a\u0430 \u0440\u0443\u043a\u0438 \u0432 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u0438 \u043d\u0435 \u0443\u0434\u0430\u043b\u0430\u0441\u044c", var37);
            }
        }
    }

    private static void captureHandFrame(Encoder encoder, class_276 mainTarget) {
        handFrameValid = false;
        if (!FgConfig.get().isFrameGenSmoothHand()) {
            FrameGenerator.releaseHandFrame();
        } else {
            Tex source = GpuCompat.colorTexture(mainTarget);
            if (source != null) {
                if (handFrame == null) {
                    handFrame = GpuCompat.createCopyTexture(() -> "millida_fg_framegen_handframe", TexFmt.RGBA8, width, height);
                    handFrameView = GpuCompat.view(handFrame);
                }
                GpuCompat.copyTexture(encoder, source, handFrame, width, height);
                handFrameValid = true;
            }
        }
    }

    private static void releaseHandFrame() {
        if (handFrame != null) {
            handFrameView.close();
            handFrame.close();
            handFrame = null;
            handFrameView = null;
        }
        handFrameValid = false;
    }

    @Nullable
    public static class_276 generate(class_276 realMain, int syntheticCount) {
        Vignette.latch();
        if (FrameGenerator.isSimple()) {
            return FrameGenerator.generateSimple(realMain, syntheticCount);
        }
        syntheticThisCycle = 0;
        if (!capturedThisFrame) {
            return null;
        }
        capturedThisFrame = false;
        boolean canInterpolate = hasPrevWorld && hasMotion && handMaskValid && realMain.field_1482 == width && realMain.field_1481 == height;
        hasPrevWorld = true;
        if (!canInterpolate) {
            return null;
        }
        TexView fullView = GpuCompat.colorView(realMain);
        if (fullView != null && synthTarget != null) {
            TexView voxyPrev;
            TexView voxyCurr;
            int phases = Math.max(1, Math.min(3, syntheticCount));
            for (int i = 1; i < phases; ++i) {
                if (FrameGenerator.ensureExtraPhase(i)) continue;
                phases = i;
                break;
            }
            FrameGenerator.ensureBuffer();
            Encoder encoder = GpuCompat.encoder();
            Sampler linear = GpuCompat.sampler(Filter.LINEAR);
            Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
            TexView entityVel = entityVelView != null ? entityVelView : currWorldView;
            TexView texView = voxyCurr = FgConfig.get().isVoxyFrameGen() ? VoxyDepth.view() : null;
            if (!(voxyCurr == null || VoxyDepth.width() == depthPairWidth && VoxyDepth.height() == depthPairHeight && LodDepth.worldDepthMap((Matrix4fc)invViewProjCurr, DepthConvention.zeroToOne(), DepthConvention.reversed(), voxyMap))) {
                voxyCurr = null;
            }
            TexView texView2 = voxyPrev = voxyCurr != null && prevDepthValid ? VoxyDepth.prevView() : null;
            if (voxyCurr != null) {
                FrameGenerator.voxyMap[3] = (LodDepth.reverseZ() ? 1.0f : 0.0f) + (voxyPrev != null ? 2.0f : 0.0f);
                if (!loggedVoxy) {
                    loggedVoxy = true;
                    Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u0431\u0435\u0440\u0451\u0442 \u0433\u043b\u0443\u0431\u0438\u043d\u0443 \u043b\u043e\u0434\u043e\u0432 {} (\u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u043c\u0438\u0440\u0430 = {} + {} x \u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u043b\u043e\u0434\u043e\u0432, \u043d\u0435\u0431\u043e {})", new Object[]{LodDepth.name(), Float.valueOf(voxyMap[0]), Float.valueOf(voxyMap[1]), Float.valueOf(voxyMap[2])});
                }
            } else {
                FrameGenerator.voxyMap[0] = 0.0f;
                FrameGenerator.voxyMap[1] = 0.0f;
                FrameGenerator.voxyMap[2] = 0.999999f;
                FrameGenerator.voxyMap[3] = 0.0f;
            }
            try (MappedBuffer mapped = GpuCompat.map(encoder, uiMaskInfoBuffer.next());){
                Vignette.putMap(Vignette.putCurr(GpuCompat.std140(mapped.data()).putVec4(0.004f, 0.0f, 0.0f, 0.0f)), height);
            }
            TexView vignette = Vignette.viewOr(currWorldView);
            try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG uimask", uiMaskView);){
                pass.setPipeline(FgPipelines.UI_MASK);
                pass.bindTexture("VignetteSampler", vignette, linear);
                pass.bindTexture("FullSampler", fullView, nearest);
                pass.bindTexture("WorldCurrSampler", currWorldView, nearest);
                pass.bindTexture("HandMaskSampler", currMaskView, nearest);
                pass.bindTexture("HandFrameSampler", handFrameValid ? handFrameView : currWorldView, nearest);
                pass.setUniform("UiMaskInfo", uiMaskInfoBuffer.current());
                GpuCompat.draw(pass, 3);
            }
                        Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG uidilate", uiNearbyView);
            try {
                pass.setPipeline(FgPipelines.UI_DILATE);
                pass.bindTexture("UiMaskSampler", uiMaskView, nearest);
                GpuCompat.draw(pass, 3);
            }
            finally {
                if (pass != null) {
                    pass.close();
                }
            }
            boolean bl = handValid = !VersionCompat.isScreenOpen(class_310.method_1551()) && HandMotion.delta(handDelta, (float)width / (float)height);
            if (!handValid) {
                handDelta.identity();
            }
            ++handCycles;
            if (handValid) {
                ++handSmoothCycles;
                handShiftMaxPx = Math.max(handShiftMaxPx, HandMotion.lastShiftNdc() * 0.5f * (float)height);
            }
            for (int ix = 0; ix < phases; ++ix) {
                float phase = ((float)ix + 1.0f) / ((float)phases + 1.0f);
                UboRing info = ix == 0 ? infoBuffer : extraInfoBuffers[ix - 1];
                TexView reject = ix == 0 ? rejectMaskView : extraRejectViews[ix - 1];
                class_276 out = ix == 0 ? synthTarget : extraTargets[ix - 1];
                try (MappedBuffer mapped = GpuCompat.map(encoder, info.next());){
                    Std140 block = GpuCompat.std140(mapped.data()).putVec4(width, height, halfWidth, halfHeight).putMat4f((Matrix4fc)invViewProjCurr).putMat4f((Matrix4fc)viewProjPrev).putVec4(deltaX, deltaY, deltaZ, FgConfig.get().isFrameGenCameraSolve() ? 2.0f : 1.0f).putVec4(jitterX, jitterY, phase, IrisCompat.isShaderPackInUse() ? 0.7f : 0.0f).putVec4(DepthConvention.reversed() ? 1.0f : 0.0f, DepthConvention.zeroToOne() ? 1.0f : 0.0f, entityVelView != null ? 1.0f : 0.0f, 0.25f).putMat4f((Matrix4fc)handDelta).putVec4(handValid ? 1.0f : 0.0f, HandMotion.TAN_HALF_FOV, (float)width / (float)height, 0.75f).putMat4f((Matrix4fc)FrameGenerator.viewProjAt(phase)).putMat4f((Matrix4fc)invViewProjPrev).putMat4f((Matrix4fc)viewProjCurr).putVec4(prevJitterX, prevJitterY, prevDepthValid ? 1.0f : 0.0f, FrameGenerator.edgeFlags()).putMat4f((Matrix4fc)midFromCurr.set((Matrix4fc)viewProjMid).translate((1.0f - phase) * deltaX, (1.0f - phase) * deltaY, (1.0f - phase) * deltaZ).mul((Matrix4fc)invViewProjCurr)).putMat4f((Matrix4fc)midFromPrev.set((Matrix4fc)viewProjMid).translate(-phase * deltaX, -phase * deltaY, -phase * deltaZ).mul((Matrix4fc)invViewProjPrev));
                    Vignette.putMap(Vignette.putCurr(block), height);
                    invViewProjMid.set((Matrix4fc)viewProjMid).invert();
                    block.putMat4f((Matrix4fc)currFromMid.set((Matrix4fc)viewProjCurr).translate(-(1.0f - phase) * deltaX, -(1.0f - phase) * deltaY, -(1.0f - phase) * deltaZ).mul((Matrix4fc)invViewProjMid)).putMat4f((Matrix4fc)prevFromMid.set((Matrix4fc)viewProjPrev).translate(phase * deltaX, phase * deltaY, phase * deltaZ).mul((Matrix4fc)invViewProjMid)).putVec4(voxyMap[0], voxyMap[1], voxyMap[2], voxyMap[3]).putVec4(jitterRotM00, jitterRotM11, prevJitterRotM00, prevJitterRotM11);
                }
                try (Pass rejectPass = GpuCompat.pass(encoder, () -> "FabiClient FG framegen reject", reject);){
                    rejectPass.setPipeline(voxyCurr != null ? FgPipelines.FRAMEGEN_REJECT_VOXY : FgPipelines.FRAMEGEN_REJECT);
                    FrameGenerator.bindVoxy(rejectPass, voxyCurr, voxyPrev, nearest);
                    rejectPass.bindTexture("WorldPrevSampler", prevWorldView, linear);
                    rejectPass.bindTexture("WorldCurrSampler", currWorldView, linear);
                    rejectPass.bindTexture("DepthSampler", depthView, nearest);
                    rejectPass.bindTexture("PrevDepthSampler", prevDepthValid ? prevDepthView : depthView, nearest);
                    rejectPass.bindTexture("HandCurrSampler", currMaskView, linear);
                    rejectPass.bindTexture("HandPrevSampler", prevMaskView, linear);
                    rejectPass.bindTexture("EntityVelSampler", entityVel, nearest);
                    rejectPass.setUniform("FrameGenInfo", info.current());
                    GpuCompat.draw(rejectPass, 3);
                }
                                pass = GpuCompat.pass(encoder, () -> "FabiClient FG framegen", GpuCompat.colorView(out));
                try {
                    pass.setPipeline(voxyCurr != null ? FgPipelines.FRAMEGEN_VOXY : FgPipelines.FRAMEGEN);
                    FrameGenerator.bindVoxy(pass, voxyCurr, voxyPrev, nearest);
                    pass.bindTexture("VignetteSampler", vignette, linear);
                    pass.bindTexture("WorldPrevSampler", prevWorldView, linear);
                    pass.bindTexture("WorldCurrSampler", currWorldView, linear);
                    pass.bindTexture("FullSampler", fullView, nearest);
                    pass.bindTexture("DepthSampler", depthView, nearest);
                    pass.bindTexture("PrevDepthSampler", prevDepthValid ? prevDepthView : depthView, nearest);
                    pass.bindTexture("UiMaskSampler", uiMaskView, nearest);
                    pass.bindTexture("UiNearbySampler", uiNearbyView, linear);
                    pass.bindTexture("HandCurrSampler", currMaskView, linear);
                    pass.bindTexture("HandPrevSampler", prevMaskView, linear);
                    pass.bindTexture("RejectSampler", reject, linear);
                    pass.bindTexture("EntityVelSampler", entityVel, nearest);
                    pass.setUniform("FrameGenInfo", info.current());
                    GpuCompat.draw(pass, 3);
                    continue;
                }
                finally {
                    if (pass != null) {
                        pass.close();
                    }
                }
            }
            syntheticThisCycle = phases;
            if (!loggedActive) {
                loggedActive = true;
                Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u0430\u043a\u0442\u0438\u0432\u043d\u0430 \u2014 \u0441\u0438\u043d\u0442\u0435\u0442\u0438\u0447\u0435\u0441\u043a\u0438\u0435 \u043a\u0430\u0434\u0440\u044b {}x{} \u0441\u0442\u0440\u043e\u044f\u0442\u0441\u044f \u0438 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u044e\u0442\u0441\u044f \u043f\u0435\u0440\u0435\u0434 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u043c", (Object)width, (Object)height);
            }
            return synthTarget;
        }
        return null;
    }

    private static void bindVoxy(Pass pass, @Nullable TexView curr, @Nullable TexView prev, Sampler nearest) {
        if (curr != null) {
            pass.bindTexture("VoxyDepthSampler", curr, nearest);
            pass.bindTexture("VoxyPrevDepthSampler", prev != null ? prev : curr, nearest);
        }
    }

    public static boolean isSimple() {
        return FgConfig.get().getFrameGenQuality() == FgConfig.FrameGenQuality.SIMPLE;
    }

    public static void captureSimple(class_276 main, @Nullable TexView worldDepth, Matrix4f proj, Matrix4f view, float handMax) {
        Tex source = GpuCompat.colorTexture(main);
        if (source != null) {
            if (FrameGenerator.ensure(main.field_1482, main.field_1481)) {
                simpleHasCamera = false;
                simplePrevMaskValid = false;
            }
            if (FrameGenerator.ensureSimple()) {
                Encoder encoder = GpuCompat.encoder();
                GpuCompat.copyTexture(encoder, source, levelSnap, width, height);
                if (simpleHandInfoBuffer == null) {
                    simpleHandInfoBuffer = new UboRing(() -> "millida_fg_simple_hand_info", 48);
                }
                try (MappedBuffer mapped = GpuCompat.map(encoder, simpleHandInfoBuffer.next());){
                    Std140 block = GpuCompat.std140(mapped.data()).putVec4(0.004f, worldDepth != null ? handMax : 0.0f, DepthConvention.reversed() ? 1.0f : 0.0f, 1.0f);
                    Vignette.putNone(Vignette.putNone(block));
                }
                Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
                try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG simplehand", simpleHandView);){
                    pass.setPipeline(FgPipelines.SIMPLE_MASK);
                    pass.bindTexture("FullSampler", levelSnapView, nearest);
                    pass.bindTexture("VignetteSampler", levelSnapView, nearest);
                    pass.bindTexture("LevelSampler", levelSnapView, nearest);
                    pass.bindTexture("WorldDepthSampler", worldDepth != null ? worldDepth : levelSnapView, nearest);
                    pass.bindTexture("HandSampler", levelSnapView, nearest);
                    pass.setUniform("SimpleMaskInfo", simpleHandInfoBuffer.current());
                    GpuCompat.draw(pass, 3);
                }
                simpleProjPrev.set((Matrix4fc)simpleProjCurr);
                simpleViewPrev.set((Matrix4fc)simpleViewCurr);
                simpleHasPrevCamera = simpleHasCamera;
                simpleProjCurr.set((Matrix4fc)proj);
                simpleViewCurr.set((Matrix4fc)view);
                simpleHasCamera = true;
                simpleCaptured = true;
            }
        }
    }

    private static boolean ensureSimple() {
        if (levelSnap != null) {
            return true;
        }
        try {
            levelSnap = GpuCompat.createCopyTexture(() -> "millida_fg_simple_level", TexFmt.RGBA8, width, height);
            levelSnapView = GpuCompat.view(levelSnap);
            simpleMaskA = GpuCompat.createTexture(() -> "millida_fg_simple_mask_a", TexFmt.RED8, width, height);
            simpleMaskAView = GpuCompat.view(simpleMaskA);
            simpleMaskB = GpuCompat.createTexture(() -> "millida_fg_simple_mask_b", TexFmt.RED8, width, height);
            simpleMaskBView = GpuCompat.view(simpleMaskB);
            simpleHand = GpuCompat.createTexture(() -> "millida_fg_simple_hand", TexFmt.RED8, width, height);
            simpleHandView = GpuCompat.view(simpleHand);
            simpleMaskToA = true;
            simplePrevMaskValid = false;
            return true;
        }
        catch (Throwable var1) {
            Fg.LOGGER.warn("FabiClient FG: \u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0432\u044b\u0434\u0435\u043b\u0438\u0442\u044c \u0431\u0443\u0444\u0435\u0440\u044b \u0443\u043f\u0440\u043e\u0449\u0451\u043d\u043d\u043e\u0439 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u0438", var1);
            FrameGenerator.releaseSimple();
            return false;
        }
    }

    private static void releaseSimple() {
        if (levelSnapView != null) {
            levelSnapView.close();
        }
        if (levelSnap != null) {
            levelSnap.close();
        }
        if (simpleMaskAView != null) {
            simpleMaskAView.close();
        }
        if (simpleMaskA != null) {
            simpleMaskA.close();
        }
        if (simpleMaskBView != null) {
            simpleMaskBView.close();
        }
        if (simpleMaskB != null) {
            simpleMaskB.close();
        }
        if (simpleHandView != null) {
            simpleHandView.close();
        }
        if (simpleHand != null) {
            simpleHand.close();
        }
        simpleHand = null;
        simpleHandView = null;
        levelSnap = null;
        levelSnapView = null;
        simpleMaskA = null;
        simpleMaskAView = null;
        simpleMaskB = null;
        simpleMaskBView = null;
        simplePrevMaskValid = false;
        simpleCaptured = false;
        simpleHasCamera = false;
        simpleHasPrevCamera = false;
    }

    private static class_276 generateSimple(class_276 realMain, int syntheticCount) {
        capturedThisFrame = false;
        boolean captured = simpleCaptured;
        simpleCaptured = false;
        if (captured && heldValid && simpleHasPrevCamera && levelSnap != null && realMain.field_1482 == width && realMain.field_1481 == height) {
            TexView curr = GpuCompat.colorView(realMain);
            TexView prev = GpuCompat.colorView(heldTarget);
            if (curr != null && prev != null && synthTarget != null) {
                Encoder encoder = GpuCompat.encoder();
                Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
                Sampler linear = GpuCompat.sampler(Filter.LINEAR);
                if (simpleMaskInfoBuffer == null) {
                    simpleMaskInfoBuffer = new UboRing(() -> "millida_fg_simple_mask_info", 48);
                }
                TexView currMask = simpleMaskToA ? simpleMaskAView : simpleMaskBView;
                TexView prevMask = simpleMaskToA ? simpleMaskBView : simpleMaskAView;
                TexView vignette = Vignette.viewOr(levelSnapView);
                try (MappedBuffer mapped = GpuCompat.map(encoder, simpleMaskInfoBuffer.next());){
                    Std140 block = GpuCompat.std140(mapped.data()).putVec4(0.004f, 0.0f, 0.0f, 0.0f);
                    Vignette.putMap(Vignette.putCurr(block), height);
                }
                try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG simplemask", currMask);){
                    pass.setPipeline(FgPipelines.SIMPLE_MASK);
                    pass.bindTexture("FullSampler", curr, nearest);
                    pass.bindTexture("VignetteSampler", vignette, linear);
                    pass.bindTexture("LevelSampler", levelSnapView, nearest);
                    pass.bindTexture("WorldDepthSampler", levelSnapView, nearest);
                    pass.bindTexture("HandSampler", simpleHandView, nearest);
                    pass.setUniform("SimpleMaskInfo", simpleMaskInfoBuffer.current());
                    GpuCompat.draw(pass, 3);
                }
                int phases = Math.max(1, Math.min(3, syntheticCount));
                for (int i = 1; i < phases; ++i) {
                    if (FrameGenerator.ensureExtraPhase(i)) continue;
                    phases = i;
                    break;
                }
                simpleViewPrev.getNormalizedRotation(turnPrev);
                simpleViewCurr.getNormalizedRotation(turnCurr);
                for (int ix = 0; ix < phases; ++ix) {
                    if (blendInfoBuffers[ix] == null) {
                        int slot = ix;
                        FrameGenerator.blendInfoBuffers[ix] = new UboRing(() -> "millida_fg_frameblend_info_" + slot, 192);
                    }
                    float phase = ((float)ix + 1.0f) / ((float)phases + 1.0f);
                    turnPrev.slerp((Quaternionfc)turnCurr, phase, turnAt);
                    simpleProjPrev.lerp((Matrix4fc)simpleProjCurr, phase, turnInvProjAt).invert();
                    turnAt.conjugate();
                    turnCurrFromT.set((Matrix4fc)simpleProjCurr).rotate((Quaternionfc)turnCurr).rotate((Quaternionfc)turnAt).mul((Matrix4fc)turnInvProjAt);
                    turnPrevFromT.set((Matrix4fc)simpleProjPrev).rotate((Quaternionfc)turnPrev).rotate((Quaternionfc)turnAt).mul((Matrix4fc)turnInvProjAt);
                    UboRing info = blendInfoBuffers[ix];
                    class_276 out = ix == 0 ? synthTarget : extraTargets[ix - 1];
                    try (MappedBuffer mapped = GpuCompat.map(encoder, info.next());){
                        Std140 block = GpuCompat.std140(mapped.data()).putMat4f((Matrix4fc)turnCurrFromT).putMat4f((Matrix4fc)turnPrevFromT).putVec4(phase, simplePrevMaskValid ? 1.0f : 0.0f, 0.0f, 0.0f);
                        Vignette.putMap(Vignette.putPrev(Vignette.putCurr(block)), height);
                    }
                    try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG frameblend", GpuCompat.colorView(out));){
                        pass.setPipeline(FgPipelines.FRAME_BLEND);
                        pass.bindTexture("VignetteSampler", vignette, linear);
                        pass.bindTexture("PrevSampler", prev, linear);
                        pass.bindTexture("CurrSampler", curr, linear);
                        pass.bindTexture("PrevMaskSampler", prevMask, nearest);
                        pass.bindTexture("CurrMaskSampler", currMask, nearest);
                        pass.setUniform("BlendInfo", info.current());
                        GpuCompat.draw(pass, 3);
                        continue;
                    }
                }
                simpleMaskToA = !simpleMaskToA;
                simplePrevMaskValid = true;
                syntheticThisCycle = phases;
                if (!loggedSimple) {
                    loggedSimple = true;
                    Fg.LOGGER.info("FabiClient FG: \u0443\u043f\u0440\u043e\u0449\u0451\u043d\u043d\u0430\u044f \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u0430\u043a\u0442\u0438\u0432\u043d\u0430 \u2014 \u0434\u043e\u0432\u043e\u0440\u043e\u0442 \u043a\u0430\u043c\u0435\u0440\u044b \u043c\u0435\u0436\u0434\u0443 \u043a\u0430\u0434\u0440\u0430\u043c\u0438, {}x{}", (Object)width, (Object)height);
                }
                return synthTarget;
            }
            simplePrevMaskValid = false;
            return null;
        }
        simplePrevMaskValid = false;
        return null;
    }

    private static Matrix4f viewProjAt(float phase) {
        viewPrevKept.getNormalizedRotation(rotPrev);
        viewCurrKept.getNormalizedRotation(rotCurr);
        FrameGenerator.restOf(viewPrevKept, rotPrev, restPrev);
        FrameGenerator.restOf(viewCurrKept, rotCurr, restCurr);
        FrameGenerator.noteViewRest();
        restPrev.lerp((Matrix4fc)restCurr, phase, restMid);
        rotPrev.slerp((Quaternionfc)rotCurr, phase);
        return projPrevKept.lerp((Matrix4fc)projCurrKept, phase, viewProjMid).rotate((Quaternionfc)rotPrev).mul((Matrix4fc)restMid);
    }

    private static void restOf(Matrix4f view, Quaternionf rotation, Matrix4f out) {
        out.rotation((Quaternionfc)rotation.conjugate(conjugated)).mul((Matrix4fc)view);
    }

    private static void noteViewRest() {
        float rest = Math.max(Math.max(Math.abs(restCurr.m30()), Math.abs(restCurr.m31())), Math.max(Math.abs(restCurr.m32()), Math.max(Math.abs(restCurr.m00() - 1.0f), Math.abs(restCurr.m11() - 1.0f))));
        long now = System.nanoTime();
        if (rest > 1.0E-4f && now - viewRestLoggedAt > 10000000000L && FgConfig.get().isPerformanceOverlayEnabled()) {
            viewRestLoggedAt = now;
            Fg.LOGGER.info("FabiClient FG: \u043c\u0430\u0442\u0440\u0438\u0446\u0430 \u0432\u0438\u0434\u0430 \u2014 \u043d\u0435 \u0447\u0438\u0441\u0442\u044b\u0439 \u043f\u043e\u0432\u043e\u0440\u043e\u0442: \u0441\u0434\u0432\u0438\u0433 ({}, {}, {}), \u043c\u0430\u0441\u0448\u0442\u0430\u0431 ({}, {}); \u043f\u0440\u043e\u043c\u0435\u0436\u0443\u0442\u043e\u0447\u043d\u0430\u044f \u043a\u0430\u043c\u0435\u0440\u0430 \u0435\u0433\u043e \u0443\u0447\u0438\u0442\u044b\u0432\u0430\u0435\u0442", new Object[]{Float.valueOf(restCurr.m30()), Float.valueOf(restCurr.m31()), Float.valueOf(restCurr.m32()), Float.valueOf(restCurr.m00()), Float.valueOf(restCurr.m11())});
        }
    }

    private static float edgeFlags() {
        FgConfig config = FgConfig.get();
        int bits = (config.isFrameGenEdgeSolve() ? 1 : 0) | (config.isFrameGenInpaint() ? 2 : 0) | (config.isFrameGenFastPath() ? 4 : 0);
        return bits;
    }

    public static int syntheticThisCycle() {
        return syntheticThisCycle;
    }

    @Nullable
    public static class_276 pendingFrame(int index) {
        if (index < 0) {
            return null;
        }
        int owedSynthetic = syntheticThisCycle - 1;
        if (index < owedSynthetic) {
            return extraTargets[index];
        }
        return index == owedSynthetic && heldValid ? heldTarget : null;
    }

    public static void holdRealFrame(class_276 realMain) {
        heldValid = false;
        if (heldTarget != null && realMain.field_1482 == width && realMain.field_1481 == height) {
            Tex source = GpuCompat.colorTexture(realMain);
            Tex destination = GpuCompat.colorTexture(heldTarget);
            if (source != null && destination != null) {
                GpuCompat.copyTexture(GpuCompat.encoder(), source, destination, width, height);
                heldValid = true;
            }
        }
    }

    @Nullable
    public static class_276 getHeldFrame() {
        return heldValid ? heldTarget : null;
    }

    public static void invalidate() {
        hasPrevWorld = false;
        heldValid = false;
        simpleCaptured = false;
        simpleHasCamera = false;
        simpleHasPrevCamera = false;
        simplePrevMaskValid = false;
        depthPairHasPrev = false;
        prevDepthValid = false;
        capturedThisFrame = false;
        entityVelView = null;
        handMaskValid = false;
        prevMaskFresh = false;
        syntheticThisCycle = 0;
    }

    private static boolean ensureExtraPhase(int slot) {
        if (slot >= 1 && slot <= 2) {
            int i = slot - 1;
            if (extraTargets[i] != null) {
                return true;
            }
            if (width > 0 && halfWidth > 0) {
                try {
                    FrameGenerator.extraTargets[i] = GpuCompat.createTarget("millida_fg_framegen_" + slot, width, height, false);
                    FrameGenerator.extraRejectMasks[i] = GpuCompat.createTexture(() -> "millida_fg_framegen_reject_" + slot, TexFmt.RGBA8, halfWidth, halfHeight);
                    FrameGenerator.extraRejectViews[i] = GpuCompat.view(extraRejectMasks[i]);
                    FrameGenerator.extraInfoBuffers[i] = new UboRing(() -> "millida_fg_framegen_info_" + slot, 800);
                    Fg.LOGGER.info("FabiClient FG: \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u2014 \u0432\u044b\u0434\u0435\u043b\u0435\u043d \u0441\u0438\u043d\u0442\u0435\u0442\u0438\u0447\u0435\u0441\u043a\u0438\u0439 \u043a\u0430\u0434\u0440 \u2116{} \u0440\u0430\u0437\u043c\u0435\u0440\u043e\u043c {}x{}", new Object[]{slot + 1, width, height});
                    return true;
                }
                catch (Throwable var3) {
                    Fg.LOGGER.warn("FabiClient FG: \u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0432\u044b\u0434\u0435\u043b\u0438\u0442\u044c \u0431\u0443\u0444\u0435\u0440\u044b \u0434\u043b\u044f \u0441\u0438\u043d\u0442\u0435\u0442\u0438\u0447\u0435\u0441\u043a\u043e\u0433\u043e \u043a\u0430\u0434\u0440\u0430 \u2116" + (slot + 1) + ", \u043e\u0441\u0442\u0430\u044e\u0441\u044c \u043d\u0430 \u043c\u0435\u043d\u044c\u0448\u0435\u043c \u043c\u043d\u043e\u0436\u0438\u0442\u0435\u043b\u0435", var3);
                    FrameGenerator.releaseExtraPhase(slot);
                    return false;
                }
            }
            return false;
        }
        return false;
    }

    private static void releaseExtraPhase(int slot) {
        int i = slot - 1;
        if (extraTargets[i] != null) {
            extraTargets[i].method_1238();
            FrameGenerator.extraTargets[i] = null;
        }
        if (extraRejectViews[i] != null) {
            extraRejectViews[i].close();
            FrameGenerator.extraRejectViews[i] = null;
        }
        if (extraRejectMasks[i] != null) {
            extraRejectMasks[i].close();
            FrameGenerator.extraRejectMasks[i] = null;
        }
        if (extraInfoBuffers[i] != null) {
            extraInfoBuffers[i].close();
            FrameGenerator.extraInfoBuffers[i] = null;
        }
        syntheticThisCycle = 0;
    }

    private static void releaseExtraPhases() {
        for (int slot = 1; slot < 3; ++slot) {
            FrameGenerator.releaseExtraPhase(slot);
        }
    }

    public static void releaseBuffers() {
        FrameGenerator.releaseExtraPhases();
        for (int i = 0; i < blendInfoBuffers.length; ++i) {
            if (blendInfoBuffers[i] == null) continue;
            blendInfoBuffers[i].close();
            FrameGenerator.blendInfoBuffers[i] = null;
        }
        loggedSimple = false;
        FrameGenerator.releaseSimple();
        if (simpleMaskInfoBuffer != null) {
            simpleMaskInfoBuffer.close();
            simpleMaskInfoBuffer = null;
        }
        if (simpleHandInfoBuffer != null) {
            simpleHandInfoBuffer.close();
            simpleHandInfoBuffer = null;
        }
        FrameGenerator.releaseDepthSnapshot();
        FrameGenerator.releaseDepthPair();
        FrameGenerator.releaseHandFrame();
        if (worldA != null) {
            worldAView.close();
            worldA.close();
            worldBView.close();
            worldB.close();
            handMaskAView.close();
            handMaskA.close();
            handMaskBView.close();
            handMaskB.close();
            uiMaskView.close();
            uiMask.close();
            uiNearbyView.close();
            uiNearby.close();
            rejectMaskView.close();
            rejectMask.close();
            synthTarget.method_1238();
            heldTarget.method_1238();
            worldA = null;
            worldAView = null;
            worldB = null;
            worldBView = null;
            handMaskA = null;
            handMaskAView = null;
            handMaskB = null;
            handMaskBView = null;
            uiMask = null;
            uiMaskView = null;
            uiNearby = null;
            uiNearbyView = null;
            rejectMask = null;
            rejectMaskView = null;
            halfWidth = -1;
            halfHeight = -1;
            synthTarget = null;
            heldTarget = null;
            heldValid = false;
            currWorldView = null;
            prevWorldView = null;
            currMaskView = null;
            prevMaskView = null;
            depthView = null;
            width = -1;
            height = -1;
            writeToA = true;
            maskToA = true;
            loggedActive = false;
            FrameGenerator.invalidate();
        }
    }

    private static boolean ensure(int w, int h) {
        if (worldA != null && width == w && height == h) {
            return false;
        }
        FrameGenerator.releaseExtraPhases();
        FrameGenerator.releaseSimple();
        FrameGenerator.releaseHandFrame();
        if (worldA != null) {
            worldAView.close();
            worldA.close();
            worldBView.close();
            worldB.close();
            handMaskAView.close();
            handMaskA.close();
            handMaskBView.close();
            handMaskB.close();
            uiMaskView.close();
            uiMask.close();
            uiNearbyView.close();
            uiNearby.close();
            rejectMaskView.close();
            rejectMask.close();
            synthTarget.method_1238();
            heldTarget.method_1238();
        }
        heldValid = false;
        worldA = GpuCompat.createCopyTexture(() -> "millida_fg_framegen_world_a", TexFmt.RGBA8, w, h);
        worldAView = GpuCompat.view(worldA);
        worldB = GpuCompat.createCopyTexture(() -> "millida_fg_framegen_world_b", TexFmt.RGBA8, w, h);
        worldBView = GpuCompat.view(worldB);
        handMaskA = GpuCompat.createTexture(() -> "millida_fg_framegen_handmask_a", TexFmt.RED8, w, h);
        handMaskAView = GpuCompat.view(handMaskA);
        handMaskB = GpuCompat.createTexture(() -> "millida_fg_framegen_handmask_b", TexFmt.RED8, w, h);
        handMaskBView = GpuCompat.view(handMaskB);
        uiMask = GpuCompat.createTexture(() -> "millida_fg_framegen_uimask", TexFmt.RGBA8, w, h);
        uiMaskView = GpuCompat.view(uiMask);
        halfWidth = Math.max(1, (w + 1) / 2);
        halfHeight = Math.max(1, (h + 1) / 2);
        uiNearby = GpuCompat.createTexture(() -> "millida_fg_framegen_uinearby", TexFmt.RGBA8, halfWidth, halfHeight);
        uiNearbyView = GpuCompat.view(uiNearby);
        rejectMask = GpuCompat.createTexture(() -> "millida_fg_framegen_reject", TexFmt.RGBA8, halfWidth, halfHeight);
        rejectMaskView = GpuCompat.view(rejectMask);
        maskToA = true;
        synthTarget = GpuCompat.createTarget("millida_fg_framegen", w, h, false);
        heldTarget = GpuCompat.createTarget("millida_fg_framegen_hold", w, h, false);
        width = w;
        height = h;
        writeToA = true;
        return true;
    }

    private static void ensureBuffer() {
        if (infoBuffer == null) {
            infoBuffer = new UboRing(() -> "millida_fg_framegen_info", 800);
        }
        if (uiMaskInfoBuffer == null) {
            uiMaskInfoBuffer = new UboRing(() -> "millida_fg_framegen_uimask_info", 48);
        }
    }

    private static void ensureMaskBuffer() {
        if (maskInfoBuffer == null) {
            maskInfoBuffer = new UboRing(() -> "millida_fg_framegen_maskinfo", 16);
        }
    }

    static {
        maskToA = true;
        halfWidth = -1;
        handDelta = new Matrix4f();
        halfHeight = -1;
        extraTargets = new class_276[2];
        extraRejectMasks = new Tex[2];
        extraRejectViews = new TexView[2];
        extraInfoBuffers = new UboRing[2];
        width = -1;
        height = -1;
        writeToA = true;
        invViewProjCurr = new Matrix4f();
        viewProjPrev = new Matrix4f();
        projPrevKept = new Matrix4f();
        viewPrevKept = new Matrix4f();
        projCurrKept = new Matrix4f();
        viewCurrKept = new Matrix4f();
        viewProjMid = new Matrix4f();
        rotPrev = new Quaternionf();
        rotCurr = new Quaternionf();
        depthPair = new Tex[2];
        depthPairView = new TexView[2];
        depthPairWidth = -1;
        depthPairHeight = -1;
        invViewProjPrev = new Matrix4f();
        viewProjCurr = new Matrix4f();
        midFromCurr = new Matrix4f();
        midFromPrev = new Matrix4f();
        currFromMid = new Matrix4f();
        prevFromMid = new Matrix4f();
        invViewProjMid = new Matrix4f();
        depthSnapshotWidth = -1;
        depthSnapshotHeight = -1;
        voxyMap = new float[4];
        blendInfoBuffers = new UboRing[3];
        simpleMaskToA = true;
        simpleProjPrev = new Matrix4f();
        simpleViewPrev = new Matrix4f();
        simpleProjCurr = new Matrix4f();
        simpleViewCurr = new Matrix4f();
        turnPrev = new Quaternionf();
        turnCurr = new Quaternionf();
        turnAt = new Quaternionf();
        turnInvProjAt = new Matrix4f();
        turnCurrFromT = new Matrix4f();
        turnPrevFromT = new Matrix4f();
        conjugated = new Quaternionf();
        restPrev = new Matrix4f();
        restCurr = new Matrix4f();
        restMid = new Matrix4f();
    }
}

