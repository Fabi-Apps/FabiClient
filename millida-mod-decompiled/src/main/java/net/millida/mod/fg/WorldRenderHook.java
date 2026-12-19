/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package net.millida.mod.fg;

import java.util.Locale;
import net.millida.mod.fg.ColorGradeParams;
import net.millida.mod.fg.ColorGrader;
import net.millida.mod.fg.CompareView;
import net.millida.mod.fg.Denoiser;
import net.millida.mod.fg.DepthConvention;
import net.millida.mod.fg.EntityVelocity;
import net.millida.mod.fg.FailSafe;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FgHooks;
import net.millida.mod.fg.FrameGenerator;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.FsrUpscaler;
import net.millida.mod.fg.GeometryHistory;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.IrisCompat;
import net.millida.mod.fg.IrisDepthVersionFix;
import net.millida.mod.fg.LodDepth;
import net.millida.mod.fg.MipBias;
import net.millida.mod.fg.PackMatrixProbe;
import net.millida.mod.fg.PackProjectionScan;
import net.millida.mod.fg.PipelineProbe;
import net.millida.mod.fg.TaauTuning;
import net.millida.mod.fg.TemporalAccumulator;
import net.millida.mod.fg.TemporalJitter;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.TexelInfo;
import net.millida.mod.fg.UpscaleGate;
import net.millida.mod.fg.VersionCompat;
import net.millida.mod.fg.VoxyDepth;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class WorldRenderHook {
    private static class_276 worldTarget;
    private static int scaledWidth;
    private static int scaledHeight;
    private static class_276 realMainTarget;
    private static boolean upscaleHistoryLive;
    private static int lastJitterWidth;
    private static int lastJitterHeight;
    private static final Matrix4f projCurr;
    private static final Matrix4f viewCurr;
    private static final Matrix4f projPrev;
    private static final Matrix4f viewPrev;
    private static final Matrix4f invViewProjCurr;
    private static final Matrix4f viewProjPrev;
    private static final float[] jitterOut;
    private static double camXCurr;
    private static double camYCurr;
    private static double camZCurr;
    private static double camXPrev;
    private static double camYPrev;
    private static double camZPrev;
    private static float jitterNdcX;
    private static float jitterNdcY;
    private static final Matrix4f levelProjection;
    private static final Matrix4f levelView;
    private static boolean levelMatricesLive;
    private static boolean hasPrevFrame;
    private static boolean hasAccumFrame;
    private static TexView entityVelThisFrame;
    private static boolean entityCapturedThisFrame;
    private static final Matrix4f levelBob;
    private static final Matrix4f bobScratch;
    private static boolean levelBobLogged;
    private static double renderCamX;
    private static double renderCamY;
    private static double renderCamZ;
    private static boolean renderCamValid;
    private static long renderCamLogNanos;
    private static double renderCamWorst;
    private static boolean voxyDetailLogged;
    private static final Vector4f splitRow0;
    private static final Vector4f splitRow1;
    private static final Vector4f splitRow2;
    private static final Vector4f splitRow3;
    private static final Matrix4f bobSplit;
    private static final Matrix4f camSplit;
    private static boolean rotJitter;
    private static float rotM00;
    private static float rotM11;

    private WorldRenderHook() {
    }

    public static int renderWidth() {
        return worldTarget != null ? scaledWidth : -1;
    }

    public static int renderHeight() {
        return worldTarget != null ? scaledHeight : -1;
    }

    public static void captureViewRotation(Matrix4fc viewRotation) {
        viewCurr.set(viewRotation);
        levelBob.identity();
    }

    public static void levelRenderView(Matrix4fc finalView) {
        if (levelMatricesLive) {
            bobScratch.set((Matrix4fc)levelView).invert();
            levelBob.set(finalView).mul((Matrix4fc)bobScratch);
            float dev = 0.0f;
            for (int c = 0; c < 4; ++c) {
                for (int r = 0; r < 4; ++r) {
                    dev = Math.max(dev, Math.abs(levelBob.get(c, r) - (c == r ? 1.0f : 0.0f)));
                }
            }
            if (dev > 1.0E-6f && Float.isFinite(dev)) {
                viewCurr.mulLocal((Matrix4fc)levelBob);
                levelView.set(finalView);
                if (!levelBobLogged) {
                    levelBobLogged = true;
                    Fg.LOGGER.info("FabiClient FG: Iris \u043f\u0435\u0440\u0435\u043d\u0451\u0441 \u043f\u043e\u043a\u0430\u0447\u0438\u0432\u0430\u043d\u0438\u0435 \u043a\u0430\u043c\u0435\u0440\u044b \u0432 \u0432\u0438\u0434 \u043f\u043e\u0441\u043b\u0435 \u043d\u0430\u0448\u0435\u0433\u043e \u0441\u043d\u044f\u0442\u0438\u044f -- \u0432\u0438\u0434 \u043d\u0430\u043a\u043e\u043f\u0438\u0442\u0435\u043b\u044f \u0438 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u0438 \u0431\u0435\u0440\u0451\u0442\u0441\u044f \u0441 \u043d\u0438\u043c");
                }
            } else {
                levelBob.identity();
            }
        }
    }

    public static Matrix4fc levelBob() {
        return levelBob;
    }

    public static void noteRenderCamera(double x, double y, double z) {
        renderCamX = x;
        renderCamY = y;
        renderCamZ = z;
        renderCamValid = true;
    }

    private static void checkRenderCamera() {
        if (renderCamValid) {
            renderCamValid = false;
            double d = Math.sqrt((renderCamX - camXCurr) * (renderCamX - camXCurr) + (renderCamY - camYCurr) * (renderCamY - camYCurr) + (renderCamZ - camZCurr) * (renderCamZ - camZCurr));
            renderCamWorst = Math.max(renderCamWorst, d);
            long now = System.nanoTime();
            if (now - renderCamLogNanos > 10000000000L && FgConfig.get().isPerformanceOverlayEnabled()) {
                renderCamLogNanos = now;
                Fg.LOGGER.info("FabiClient FG: \u043f\u043e\u0437\u0438\u0446\u0438\u044f \u043a\u0430\u043c\u0435\u0440\u044b \u0440\u0435\u043d\u0434\u0435\u0440\u0430 \u043f\u0440\u043e\u0442\u0438\u0432 \u043d\u0430\u0448\u0435\u0439 -- \u0441\u0435\u0439\u0447\u0430\u0441 {} \u0431\u043b, \u0445\u0443\u0434\u0448\u0430\u044f \u0437\u0430 10 \u0441 {} \u0431\u043b; \u043f\u0435\u0440\u0435\u043c\u0435\u0449\u0435\u043d\u0438\u0435 \u0437\u0430 \u043a\u0430\u0434\u0440 {} \u0431\u043b", new Object[]{String.format(Locale.ROOT, "%.5f", d), String.format(Locale.ROOT, "%.5f", renderCamWorst), String.format(Locale.ROOT, "%.4f", Math.sqrt((camXCurr - camXPrev) * (camXCurr - camXPrev) + (camYCurr - camYPrev) * (camYCurr - camYPrev) + (camZCurr - camZPrev) * (camZCurr - camZPrev)))});
                renderCamWorst = 0.0;
            }
        }
    }

    public static Matrix4f jitterGpuProjection(Matrix4f projection) {
        Matrix4f out = WorldRenderHook.applyGpuJitter(projection);
        levelProjection.set((Matrix4fc)out);
        return out;
    }

    private static Matrix4f applyGpuJitter(Matrix4f projection) {
        projCurr.set((Matrix4fc)projection);
        DepthConvention.observe((Matrix4fc)projCurr);
        jitterNdcX = 0.0f;
        jitterNdcY = 0.0f;
        rotJitter = false;
        rotM00 = 0.0f;
        rotM11 = 0.0f;
        FgConfig config = FgConfig.get();
        if (!config.isUpscalingEnabled()) {
            TemporalJitter.reset();
            return projection;
        }
        if (!config.isTemporalUpscale()) {
            TemporalJitter.reset();
            return projection;
        }
        class_276 realMain = VersionCompat.mainTarget(class_310.method_1551());
        int width = Math.max(1, Math.round((float)realMain.field_1482 * config.getRenderScale()));
        int height = Math.max(1, Math.round((float)realMain.field_1481 * config.getRenderScale()));
        if (width != lastJitterWidth || height != lastJitterHeight) {
            TemporalJitter.reset();
            lastJitterWidth = width;
            lastJitterHeight = height;
        }
        int jitterPoints = config.getJitterPoints();
        int jitterOrder = TemporalJitter.orderForRate(config.isTaauSmoothJitterOrder(), TemporalAccumulator.sustainedFps(), jitterPoints, config.getRenderScale());
        boolean smoothOrder = jitterOrder != 0;
        TemporalJitter.next(jitterPoints, jitterOrder, config.getRenderScale(), jitterOut);
        float jitterScale = TemporalJitter.rateScale(TemporalAccumulator.sustainedFps(), smoothOrder);
        TemporalJitter.recordScale(jitterScale);
        TemporalJitter.logState(TemporalAccumulator.sustainedFps(), jitterPoints, width, height, config.getRenderScale());
        float jitterX = jitterOut[0] * jitterScale * 2.0f / (float)width;
        float jitterY = jitterOut[1] * jitterScale * 2.0f / (float)height;
        jitterNdcX = jitterX;
        jitterNdcY = jitterY;
        if (WorldRenderHook.viewJitterOnly(config)) {
            if (config.isTaauViewJitterRotate() && WorldRenderHook.splitBob((Matrix4fc)projection)) {
                projection.set((Matrix4fc)camSplit);
                rotJitter = true;
                rotM00 = camSplit.m00();
                rotM11 = camSplit.m11();
            }
            return projection;
        }
        projection.m20(projection.m20() + jitterX);
        projection.m21(projection.m21() + jitterY);
        return projection;
    }

    private static boolean viewJitterOnly(FgConfig config) {
        return !config.isTaauViewJitter() ? false : PackProjectionScan.dropsOffCenterProjection();
    }

    public static Matrix4f jitterView(Matrix4fc view) {
        Matrix4f out = WorldRenderHook.shearView(view);
        levelView.set((Matrix4fc)out);
        levelMatricesLive = true;
        return out;
    }

    public static Matrix4fc voxyProjection(Matrix4fc projection) {
        return levelMatricesLive && IrisCompat.isShaderPackInUse() ? new Matrix4f((Matrix4fc)levelProjection) : projection;
    }

    public static Matrix4fc voxyModelView(Matrix4fc modelView) {
        return levelMatricesLive && IrisCompat.isShaderPackInUse() ? new Matrix4f((Matrix4fc)levelView) : modelView;
    }

    public static float voxyDetailAreaScale() {
        class_276 real = realMainTarget;
        if (real != null && worldTarget != null && real.field_1482 > 0 && real.field_1481 > 0 && FgConfig.get().isVoxyNativeLodDetail()) {
            float scale = (float)Math.min(1.0, (double)scaledWidth * (double)scaledHeight / ((double)real.field_1482 * (double)real.field_1481));
            if (!voxyDetailLogged) {
                voxyDetailLogged = true;
                Fg.LOGGER.info("FabiClient FG: Voxy \u0432\u044b\u0431\u0438\u0440\u0430\u0435\u0442 \u0434\u0435\u0442\u0430\u043b\u0438\u0437\u0430\u0446\u0438\u044e \u043b\u043e\u0434\u043e\u0432 \u043f\u043e \u0432\u044b\u0445\u043e\u0434\u043d\u043e\u043c\u0443 \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u0438\u044e {}x{} (\u043f\u043e\u0440\u043e\u0433 \u043f\u043b\u043e\u0449\u0430\u0434\u0438 x{})", new Object[]{real.field_1482, real.field_1481, Float.valueOf(scale)});
            }
            return scale;
        }
        return 1.0f;
    }

    private static float voxyNearRatio() {
        float nearMain = LodDepth.effectiveNear((Matrix4fc)invViewProjCurr, DepthConvention.zeroToOne());
        float nearVoxy = LodDepth.effectiveNear((Matrix4fc)new Matrix4f(LodDepth.mvp()).invert(), LodDepth.zeroToOne());
        return nearMain > 1.0E-6f && nearVoxy > 0.0f ? nearVoxy / nearMain : 0.0f;
    }

    private static Matrix4f rotateView(Matrix4fc view) {
        return new Matrix4f().rotateX(-jitterNdcY / rotM11).rotateY(jitterNdcX / rotM00).mul((Matrix4fc)bobSplit).mul(view);
    }

    private static boolean splitBob(Matrix4fc p) {
        p.getRow(0, splitRow0);
        p.getRow(1, splitRow1);
        p.getRow(2, splitRow2);
        p.getRow(3, splitRow3);
        float c00 = (float)Math.sqrt(WorldRenderHook.splitRow0.x * WorldRenderHook.splitRow0.x + WorldRenderHook.splitRow0.y * WorldRenderHook.splitRow0.y + WorldRenderHook.splitRow0.z * WorldRenderHook.splitRow0.z);
        float c11 = (float)Math.sqrt(WorldRenderHook.splitRow1.x * WorldRenderHook.splitRow1.x + WorldRenderHook.splitRow1.y * WorldRenderHook.splitRow1.y + WorldRenderHook.splitRow1.z * WorldRenderHook.splitRow1.z);
        if (c00 > 1.0E-6f && c11 > 1.0E-6f) {
            splitRow0.div(c00);
            splitRow1.div(c11);
            splitRow3.negate();
            float n2 = WorldRenderHook.splitRow3.x * WorldRenderHook.splitRow3.x + WorldRenderHook.splitRow3.y * WorldRenderHook.splitRow3.y + WorldRenderHook.splitRow3.z * WorldRenderHook.splitRow3.z;
            float d01 = WorldRenderHook.splitRow0.x * WorldRenderHook.splitRow1.x + WorldRenderHook.splitRow0.y * WorldRenderHook.splitRow1.y + WorldRenderHook.splitRow0.z * WorldRenderHook.splitRow1.z;
            float d02 = WorldRenderHook.splitRow0.x * WorldRenderHook.splitRow3.x + WorldRenderHook.splitRow0.y * WorldRenderHook.splitRow3.y + WorldRenderHook.splitRow0.z * WorldRenderHook.splitRow3.z;
            float d12 = WorldRenderHook.splitRow1.x * WorldRenderHook.splitRow3.x + WorldRenderHook.splitRow1.y * WorldRenderHook.splitRow3.y + WorldRenderHook.splitRow1.z * WorldRenderHook.splitRow3.z;
            if (!(Math.abs(n2 - 1.0f) > 0.001f || Math.abs(d01) > 0.001f || Math.abs(d02) > 0.001f || Math.abs(d12) > 0.001f)) {
                float c22 = WorldRenderHook.splitRow2.x * WorldRenderHook.splitRow3.x + WorldRenderHook.splitRow2.y * WorldRenderHook.splitRow3.y + WorldRenderHook.splitRow2.z * WorldRenderHook.splitRow3.z;
                float c32 = WorldRenderHook.splitRow2.w - c22 * WorldRenderHook.splitRow3.w;
                bobSplit.identity().setRow(0, (Vector4fc)splitRow0).setRow(1, (Vector4fc)splitRow1).setRow(2, (Vector4fc)splitRow3);
                camSplit.zero().m00(c00).m11(c11).m22(c22).m23(-1.0f).m32(c32);
                return true;
            }
            return false;
        }
        return false;
    }

    public static boolean isViewRotated() {
        return rotJitter;
    }

    public static float jitterRotM00() {
        return rotM00;
    }

    public static float jitterRotM11() {
        return rotM11;
    }

    private static Matrix4f shearView(Matrix4fc view) {
        Matrix4f m;
        if (rotJitter) {
            return WorldRenderHook.rotateView(view);
        }
        FgConfig config = FgConfig.get();
        if ((jitterNdcX != 0.0f || jitterNdcY != 0.0f) && config.isTaauViewJitter() && !(Math.abs(projCurr.m00()) < 1.0E-6f) && !(Math.abs(projCurr.m11()) < 1.0E-6f) && WorldRenderHook.viewJitterOnly(config)) {
            return new Matrix4f().m20(jitterNdcX / projCurr.m00()).m21(jitterNdcY / projCurr.m11()).mul(view);
        }
        return view instanceof Matrix4f ? (m = (Matrix4f)view) : new Matrix4f(view);
    }

    public static Matrix4f captureProjection(Matrix4f projection) {
        return projection;
    }

    public static void beforeLevelRender(double camX, double camY, double camZ) {
        FgHooks.levelBefore();
        if (FailSafe.noGlContext()) {
            VersionCompat.syncSkyRenderTarget(class_310.method_1551());
        } else {
            try {
                WorldRenderHook.beforeLevelRenderUnguarded(camX, camY, camZ);
            }
            catch (Throwable var7) {
                FailSafe.trip("\u043f\u043e\u0434\u0433\u043e\u0442\u043e\u0432\u043a\u0430 \u043a\u0430\u0434\u0440\u0430 \u043c\u0438\u0440\u0430", var7);
                WorldRenderHook.restoreMainTargetAfterFailure();
            }
            VersionCompat.syncSkyRenderTarget(class_310.method_1551());
        }
    }

    private static void beforeLevelRenderUnguarded(double camX, double camY, double camZ) {
        FgConfig config = FgConfig.get();
        PipelineProbe.beginFrame();
        long cpuStart = PipelineProbe.mark();
        if (config.isPerformanceOverlayEnabled() || UpscaleGate.measuring()) {
            GpuTimer.beginFrame();
            GpuTimer.begin(0);
        }
        if (!config.isUpscalingEnabled()) {
            MipBias.apply(false, 1.0f, 0.0f, 1);
            if (config.isFrameGenerationEnabled()) {
                camXCurr = camX;
                camYCurr = camY;
                camZCurr = camZ;
            }
            if (upscaleHistoryLive) {
                upscaleHistoryLive = false;
                hasAccumFrame = false;
                TemporalAccumulator.release();
                VoxyDepth.release();
                GeometryHistory.release();
                TexelInfo.release();
                EntityVelocity.reset();
                EntityVelocity.release();
                Denoiser.release();
                PipelineProbe.reset();
            }
            WorldRenderHook.releaseWorldTarget();
        } else {
            if (!config.isTemporalUpscale() && hasAccumFrame) {
                hasAccumFrame = false;
                TemporalAccumulator.release();
                VoxyDepth.release();
                GeometryHistory.release();
                TexelInfo.release();
                EntityVelocity.reset();
                EntityVelocity.release();
            }
            class_310 mc = class_310.method_1551();
            class_276 realMain = VersionCompat.mainTarget(mc);
            upscaleHistoryLive = true;
            WorldRenderHook.ensureWorldTarget(Math.max(1, Math.round((float)realMain.field_1482 * config.getRenderScale())), Math.max(1, Math.round((float)realMain.field_1481 * config.getRenderScale())), config.getRenderScale());
            MipBias.apply(true, config.getRenderScale(), config.isTemporalUpscale() ? config.getTaauMipBias() : 0.0f, config.getTextureAnisotropy());
            camXCurr = camX;
            camYCurr = camY;
            camZCurr = camZ;
            realMainTarget = realMain;
            VersionCompat.setMainTarget(mc, worldTarget);
            IrisDepthVersionFix.bump(worldTarget);
        }
        PipelineProbe.addCpu(cpuStart);
    }

    private static void ensureWorldTarget(int w, int h, float scale) {
        if (worldTarget == null || scaledWidth != w || scaledHeight != h) {
            if (worldTarget != null) {
                worldTarget.method_1238();
            }
            if (GpuCompat.colorView(worldTarget = GpuCompat.createTarget("millida_fg_world", w, h, true)) != null && GpuCompat.depthView(worldTarget) != null) {
                scaledWidth = w;
                scaledHeight = h;
                hasPrevFrame = false;
                hasAccumFrame = false;
                Fg.LOGGER.info("FabiClient FG: world target {}x{} (scale={})", new Object[]{w, h, Float.valueOf(scale)});
            } else {
                worldTarget.method_1238();
                worldTarget = null;
                scaledWidth = -1;
                scaledHeight = -1;
                throw new IllegalStateException("\u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0441\u043e\u0437\u0434\u0430\u0442\u044c \u0431\u0443\u0444\u0435\u0440 \u043c\u0438\u0440\u0430 " + w + "x" + h + " (\u0446\u0432\u0435\u0442 \u0438\u043b\u0438 \u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u043e\u0442\u0441\u0443\u0442\u0441\u0442\u0432\u0443\u044e\u0442)");
            }
        }
    }

    private static void releaseWorldTarget() {
        if (worldTarget != null) {
            worldTarget.method_1238();
            worldTarget = null;
            scaledWidth = -1;
            scaledHeight = -1;
            PipelineProbe.reset();
        }
    }

    public static void afterLevelRender() {
        FgHooks.levelAfter();
        levelMatricesLive = false;
        if (FailSafe.noGlContext()) {
            WorldRenderHook.restoreMainTargetAfterFailure();
        } else {
            try {
                WorldRenderHook.afterLevelRenderUnguarded();
            }
            catch (Throwable var1) {
                FailSafe.trip("\u0441\u0431\u043e\u0440\u043a\u0430 \u043a\u0430\u0434\u0440\u0430 \u043c\u0438\u0440\u0430", var1);
                WorldRenderHook.restoreMainTargetAfterFailure();
            }
        }
    }

    private static void restoreMainTargetAfterFailure() {
        try {
            if (realMainTarget != null) {
                class_310 mc = class_310.method_1551();
                if (mc != null) {
                    VersionCompat.setMainTarget(mc, realMainTarget);
                }
                realMainTarget = null;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void probePackMatrices() {
        if (FgConfig.get().isPerformanceOverlayEnabled()) {
            PackMatrixProbe.probe((Matrix4fc)projCurr, (Matrix4fc)viewCurr, jitterNdcX, jitterNdcY, PackProjectionScan.dropsOffCenterProjection(), rotJitter);
        }
    }

    private static void afterLevelRenderUnguarded() {
        FgConfig config = FgConfig.get();
        long cpuStart = PipelineProbe.mark();
        GpuTimer.end(0);
        WorldRenderHook.probePackMatrices();
        WorldRenderHook.checkRenderCamera();
        entityVelThisFrame = null;
        entityCapturedThisFrame = false;
        invViewProjCurr.set((Matrix4fc)projCurr).mul((Matrix4fc)viewCurr).invert();
        viewProjPrev.set((Matrix4fc)projPrev).mul((Matrix4fc)viewPrev);
        if (realMainTarget == null) {
            class_276 graded;
            ColorGradeParams grade = ColorGrader.paramsFor(config.getColorGrading());
            if (!ColorGradeParams.IDENTITY.equals(grade) && (graded = VersionCompat.mainTarget(class_310.method_1551())) != null) {
                FsrUpscaler.postProcessInPlace(graded, config.getSharpness(), config.getMcasTuning(), grade);
            }
            if (config.isFrameGenerationEnabled()) {
                if (!FramePacer.isGenerationActive()) {
                    FrameGenerator.invalidate();
                } else if (!FrameGenerator.isSimple()) {
                    TexView fgDepth;
                    class_276 main = VersionCompat.mainTarget(class_310.method_1551());
                    TexView texView = fgDepth = main == null ? null : GpuCompat.depthView(main);
                    if (main != null && LodDepth.available() && config.isVoxyFrameGen()) {
                        VoxyDepth.copy(main.field_1482, main.field_1481);
                    } else {
                        VoxyDepth.release();
                    }
                    if (fgDepth != null) {
                        FrameGenerator.captureWorld(main, main, fgDepth, invViewProjCurr, viewProjPrev, projPrev, viewPrev, projCurr, viewCurr, (float)(camXCurr - camXPrev), (float)(camYCurr - camYPrev), (float)(camZCurr - camZPrev), 0.0f, 0.0f, hasPrevFrame, true, WorldRenderHook.entityMotionFor(Math.max(1, main.field_1482 / 2), Math.max(1, main.field_1481 / 2)));
                    }
                } else {
                    class_276 mainx = VersionCompat.mainTarget(class_310.method_1551());
                    if (mainx != null) {
                        FrameGenerator.captureSimple(mainx, GpuCompat.depthView(mainx), projCurr, viewCurr, WorldRenderHook.simpleHandMax());
                    }
                }
                WorldRenderHook.advanceHistory();
            } else {
                EntityVelocity.reset();
                EntityVelocity.release();
            }
        } else {
            TexView fgDepthx;
            class_310 mc = class_310.method_1551();
            VersionCompat.setMainTarget(mc, realMainTarget);
            int outWidth = WorldRenderHook.realMainTarget.field_1482;
            int outHeight = WorldRenderHook.realMainTarget.field_1481;
            GpuTimer.begin(1);
            WorldRenderHook.doAccumulate(config, outWidth, outHeight);
            GpuTimer.end(1);
            if (config.isFrameGenerationEnabled() && !FramePacer.isGenerationActive()) {
                FrameGenerator.invalidate();
            }
            if (config.isFrameGenerationEnabled() && FramePacer.isGenerationActive() && FrameGenerator.isSimple()) {
                FrameGenerator.captureSimple(realMainTarget, GpuCompat.depthView(worldTarget), projCurr, viewCurr, WorldRenderHook.simpleHandMax());
            }
            if (config.isFrameGenerationEnabled() && FramePacer.isGenerationActive() && !FrameGenerator.isSimple() && (fgDepthx = GpuCompat.depthView(worldTarget)) != null) {
                FrameGenerator.captureWorld(realMainTarget, worldTarget, fgDepthx, invViewProjCurr, viewProjPrev, projPrev, viewPrev, projCurr, viewCurr, (float)(camXCurr - camXPrev), (float)(camYCurr - camYPrev), (float)(camZCurr - camZPrev), jitterNdcX, jitterNdcY, hasPrevFrame, false, WorldRenderHook.entityMotionFor(WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481));
            }
            WorldRenderHook.advanceHistory();
            realMainTarget = null;
        }
        PipelineProbe.fenceHere();
        PipelineProbe.addCpu(cpuStart);
    }

    private static float simpleHandMax() {
        return IrisCompat.isShaderPackInUse() ? TemporalAccumulator.handDepthMax() : 0.0f;
    }

    public static void captureHandMask() {
        if (FgConfig.get().isFrameGenerationEnabled() && FramePacer.isGenerationActive() && !FrameGenerator.isSimple()) {
            FailSafe.guard("\u043c\u0430\u0441\u043a\u0430 \u0440\u0443\u043a\u0438", () -> FrameGenerator.captureHandMask(VersionCompat.mainTarget(class_310.method_1551())));
        }
    }

    private static TexView entityMotionFor(int w, int h) {
        if (!entityCapturedThisFrame) {
            entityCapturedThisFrame = true;
            entityVelThisFrame = EntityVelocity.capture(w, h, projCurr, viewCurr, projPrev, viewPrev, camXCurr, camYCurr, camZCurr, camXPrev, camYPrev, camZPrev, VersionCompat.partialTick(class_310.method_1551()), hasPrevFrame);
        }
        return entityVelThisFrame;
    }

    private static boolean generationWantsFrame(FgConfig config) {
        return config.isFrameGenerationEnabled() && FramePacer.isGenerationActive();
    }

    private static void advanceHistory() {
        projPrev.set((Matrix4fc)projCurr);
        viewPrev.set((Matrix4fc)viewCurr);
        camXPrev = camXCurr;
        camYPrev = camYCurr;
        camZPrev = camZCurr;
        hasPrevFrame = true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void doAccumulate(FgConfig config, int outWidth, int outHeight) {
        TexView depth = GpuCompat.depthView(worldTarget);
        float jitterPixX = jitterNdcX * (float)scaledWidth * 0.5f;
        float jitterPixY = jitterNdcY * (float)scaledHeight * 0.5f;
        CompareView.offer(GpuCompat.colorView(worldTarget), WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481, outWidth, jitterPixX, jitterPixY);
        try {
            WorldRenderHook.accumulateAndSharpen(config, outWidth, outHeight, depth, jitterPixX, jitterPixY);
        }
        finally {
            CompareView.clear();
        }
    }

    private static void accumulateAndSharpen(FgConfig config, int outWidth, int outHeight, TexView depth, float jitterPixX, float jitterPixY) {
        boolean temporal;
        boolean bl = temporal = depth != null && config.isTemporalUpscale();
        if (!(depth != null && LodDepth.available() && (temporal || config.isVoxyDenoiseAsGeometry() && config.getSkyNoiseStrength() > 0.0f || config.isVoxyFrameGen() && WorldRenderHook.generationWantsFrame(config)))) {
            VoxyDepth.release();
        } else {
            VoxyDepth.copy(scaledWidth, scaledHeight);
            VoxyDepth.logProbe(GpuCompat.depthTexture(worldTarget), scaledWidth, scaledHeight);
        }
        TexView voxyMask = config.isVoxyDenoiseAsGeometry() ? VoxyDepth.view() : null;
        TexView lowColor = Denoiser.filter(GpuCompat.colorView(worldTarget), depth, WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481, config.getShaderNoiseStrength(), config.getSkyNoiseStrength(), voxyMask, LodDepth.reverseZ(), voxyMask != null ? WorldRenderHook.voxyNearRatio() : 0.0f);
        if (depth != null && config.isTemporalUpscale()) {
            if (!config.isTemporalFxaa() || config.getFxaaStrengthPercent() <= 0) {
                FsrUpscaler.releaseSpatialTargets();
            }
            TaauTuning taau = config.getTaauTuning();
            TexView geomPrev = null;
            if (taau.needsGeometryHistory()) {
                geomPrev = GeometryHistory.capture(depth, lowColor, WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481, IrisCompat.isShaderPackInUse() ? TemporalAccumulator.handDepthMax() : 0.0f);
            } else {
                GeometryHistory.release();
            }
            TexView texInfoCurr = null;
            if (config.isTaauTexelGrid()) {
                TexelInfo.capture(depth, WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481, invViewProjCurr, jitterNdcX, jitterNdcY, (float)(camXCurr - Math.floor(camXCurr)), (float)(camYCurr - Math.floor(camYCurr)), (float)(camZCurr - Math.floor(camZCurr)), IrisCompat.isShaderPackInUse() ? TemporalAccumulator.handDepthMax() : 0.0f);
                texInfoCurr = TexelInfo.current();
            } else {
                TexelInfo.release();
            }
            TexView entityVel = null;
            if (taau.entityMotion()) {
                entityVel = WorldRenderHook.entityMotionFor(WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481);
            } else if (!WorldRenderHook.generationWantsFrame(config)) {
                EntityVelocity.reset();
                EntityVelocity.release();
            }
            TexView blended = TemporalAccumulator.accumulate(depth, lowColor, geomPrev, taau.needsGeometryHistory() ? GeometryHistory.current() : null, entityVel, texInfoCurr, (float)(camXCurr - Math.floor(camXCurr)), (float)(camYCurr - Math.floor(camYCurr)), (float)(camZCurr - Math.floor(camZCurr)), WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481, invViewProjCurr, viewProjPrev, (float)(camXCurr - camXPrev), (float)(camYCurr - camYPrev), (float)(camZCurr - camZPrev), jitterNdcX, jitterNdcY, jitterPixX, jitterPixY, hasPrevFrame, projCurr.equals((Object)projPrev) && viewCurr.equals((Object)viewPrev) && camXCurr == camXPrev && camYCurr == camYPrev && camZCurr == camZPrev, outWidth, outHeight, taau, hasAccumFrame);
            TexView sharpenSource = config.isTemporalFxaa() ? FsrUpscaler.antialias(blended, outWidth, outHeight, config.getFxaaTuning(), config.getFxaaStrengthPercent()) : blended;
            FsrUpscaler.sharpen(sharpenSource, outWidth, outHeight, GpuCompat.colorView(realMainTarget), config.getSharpness(), config.getMcasTuning(), ColorGrader.paramsFor(config.getColorGrading()));
            hasAccumFrame = true;
        } else {
            TexView classicTexInfo = null;
            if (depth != null && config.isClassicTexelSnap()) {
                TexelInfo.capture(depth, WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481, invViewProjCurr, 0.0f, 0.0f, (float)(camXCurr - Math.floor(camXCurr)), (float)(camYCurr - Math.floor(camYCurr)), (float)(camZCurr - Math.floor(camZCurr)), IrisCompat.isShaderPackInUse() ? TemporalAccumulator.handDepthMax() : 0.0f);
                classicTexInfo = TexelInfo.current();
            } else {
                TexelInfo.release();
            }
            FsrUpscaler.upscale(lowColor, depth, WorldRenderHook.worldTarget.field_1482, WorldRenderHook.worldTarget.field_1481, outWidth, outHeight, GpuCompat.colorView(realMainTarget), jitterPixX, jitterPixY, config.getSharpness(), config.getMcasTuning(), config.getFxaaTuning(), ColorGrader.paramsFor(config.getColorGrading()), classicTexInfo, invViewProjCurr, (float)(camXCurr - Math.floor(camXCurr)), (float)(camYCurr - Math.floor(camYCurr)), (float)(camZCurr - Math.floor(camZCurr)));
            hasAccumFrame = false;
            GeometryHistory.release();
            if (!WorldRenderHook.generationWantsFrame(config)) {
                EntityVelocity.reset();
                EntityVelocity.release();
            }
        }
    }

    static {
        projCurr = new Matrix4f();
        viewCurr = new Matrix4f();
        projPrev = new Matrix4f();
        viewPrev = new Matrix4f();
        invViewProjCurr = new Matrix4f();
        viewProjPrev = new Matrix4f();
        jitterOut = new float[2];
        levelProjection = new Matrix4f();
        levelView = new Matrix4f();
        levelBob = new Matrix4f();
        bobScratch = new Matrix4f();
        splitRow0 = new Vector4f();
        splitRow1 = new Vector4f();
        splitRow2 = new Vector4f();
        splitRow3 = new Vector4f();
        bobSplit = new Matrix4f();
        camSplit = new Matrix4f();
    }
}

