/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 */
package net.millida.mod.fg;

import java.util.Arrays;
import net.millida.mod.fg.DepthConvention;
import net.millida.mod.fg.Encoder;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FgPipelines;
import net.millida.mod.fg.Filter;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.IrisCompat;
import net.millida.mod.fg.LodDepth;
import net.millida.mod.fg.MappedBuffer;
import net.millida.mod.fg.Pass;
import net.millida.mod.fg.Sampler;
import net.millida.mod.fg.TaauTuning;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.UboRing;
import net.millida.mod.fg.VoxyDepth;
import net.millida.mod.fg.WorldRenderHook;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class TemporalAccumulator {
    private static final int ACCUM_INFO_BYTES = 400;
    private static final Matrix4f voxyInv = new Matrix4f();
    private static final Matrix4f voxyReproj = new Matrix4f();
    private static final Vector4f voxyProbe = new Vector4f();
    private static long voxyLogNanos;
    private static final Matrix4f reprojScratch;
    private static final double REFERENCE_FRAME_SECONDS = 0.008333333333333333;
    private static final double FRAME_SCALE_MIN = 0.25;
    private static final double FRAME_SCALE_MAX = 4.0;
    private static final double FPS_SMOOTHING_SECONDS = 0.5;
    private static final double FPS_RELEASE_SECONDS = 0.15;
    private static final float REFERENCE_SCALE = 0.7f;
    private static final float MAX_CLIP_GAMMA = 8.0f;
    private static final float DITHER_AUTO_SCALE = 0.6f;
    private static final float PHASE_WIDEN_K = 0.4053f;
    private static final double[] KERNEL_MASS;
    private static final float IRIS_HAND_DEPTH_MAX = 0.7f;
    private static final int PEAK_BUCKETS = 5;
    private static final long PEAK_BUCKET_NANOS = 1000000000L;
    private static final float[] peakFrameMs;
    private static final float[] peakWidth;
    private static final float[] troughGamma;
    private static final int[] cameraMoved;
    private static long peakBucketNanos;
    private static int peakBucket;
    private static long lastRecordNanos;
    private static float lastFrameMs;
    private static float lastWidth;
    private static float lastGamma;
    private static double lastFrameSeconds;
    private static long lastFrameNanos;
    private static double smoothedFrameSeconds;
    private static Tex historyA;
    private static TexView historyAView;
    private static Tex historyB;
    private static TexView historyBView;
    private static int width;
    private static int height;
    private static boolean readingA;
    private static boolean historyTenBit;
    private static UboRing accumInfoBuffer;
    private static int raceFrames;
    private static int raceTotal;
    private static long raceLogNanos;
    private static UboRing debugInfoBuffer;
    private static Tex debugTarget;
    private static TexView debugView;
    private static int debugWidth;
    private static int debugHeight;
    private static final long STALE_NANOS = 1000000000L;

    public static float handDepthMax() {
        return 0.7f;
    }

    private TemporalAccumulator() {
    }

    public static TexView accumulate(TexView depthView, TexView lowResView, TexView geomPrevView, TexView geomCurrView, TexView entityVelView, TexView texInfoView, float camFracX, float camFracY, float camFracZ, int lowWidth, int lowHeight, Matrix4f invViewProjCurr, Matrix4f viewProjPrev, float deltaX, float deltaY, float deltaZ, float jitterX, float jitterY, float jitterPixX, float jitterPixY, boolean hasPrev, boolean cameraStatic, int outWidth, int outHeight, TaauTuning taau, boolean hasHistory) {
        float clampFloor;
        boolean resized = TemporalAccumulator.ensure(outWidth, outHeight, FgConfig.get().isTaauHistory10Bit());
        TemporalAccumulator.ensureBuffer();
        boolean useHistory = hasHistory && !resized;
        TexView readHistory = readingA ? historyAView : historyBView;
        TexView writeHistory = readingA ? historyBView : historyAView;
        Encoder encoder = GpuCompat.encoder();
        Sampler linear = GpuCompat.sampler(Filter.LINEAR);
        Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
        float frameScale = TemporalAccumulator.frameScale();
        float renderScale = Math.max((float)lowWidth / (float)outWidth, (float)lowHeight / (float)outHeight);
        float clampGammaStatic = TemporalAccumulator.scaleClipGamma(taau.adaptiveTrust() ? TemporalAccumulator.adaptiveClampGammaStatic() : taau.clampGammaStatic(), renderScale);
        float f = clampFloor = taau.adaptiveTrust() ? TemporalAccumulator.adaptiveClampFloor(clampGammaStatic) : taau.clampFloor();
        float writeMode = historyTenBit ? 3.0f : (taau.errorFeedback() ? 2.0f : (!taau.dither() && !(renderScale < 0.6f) ? 0.0f : 1.0f));
        float resampleWidth = TemporalAccumulator.resampleWidth(taau.kernelWidth(), renderScale, smoothedFrameSeconds);
        float fallbackWidth = 1.0f / Math.max(renderScale, 0.05f);
        TemporalAccumulator.recordPeaks((float)(lastFrameSeconds * 1000.0), resampleWidth, clampGammaStatic, cameraStatic);
        TemporalAccumulator.recordRace();
        TexView voxyView = VoxyDepth.view();
        float voxyBits = 0.0f;
        float voxyJitterX = 0.0f;
        float voxyJitterY = 0.0f;
        if (voxyView != null) {
            voxyInv.set(LodDepth.mvp()).invert();
            voxyReproj.set((Matrix4fc)viewProjPrev).translate(deltaX, deltaY, deltaZ).mul((Matrix4fc)voxyInv);
            voxyProbe.set(0.0f, 0.0f, 0.5f, 1.0f).mul((Matrix4fc)invViewProjCurr);
            voxyProbe.div(TemporalAccumulator.voxyProbe.w);
            TemporalAccumulator.voxyProbe.w = 1.0f;
            voxyProbe.mul(LodDepth.mvp());
            if (Math.abs(TemporalAccumulator.voxyProbe.w) > 1.0E-6f) {
                voxyJitterX = -TemporalAccumulator.voxyProbe.x / TemporalAccumulator.voxyProbe.w;
                voxyJitterY = -TemporalAccumulator.voxyProbe.y / TemporalAccumulator.voxyProbe.w;
            }
            voxyBits = (LodDepth.zeroToOne() ? 1.0f : 0.0f) + (LodDepth.reverseZ() ? 2.0f : 0.0f);
            long now = System.nanoTime();
            if (now - voxyLogNanos > 10000000000L && FgConfig.get().isPerformanceOverlayEnabled()) {
                voxyLogNanos = now;
                Fg.LOGGER.info("FabiClient FG: \u043b\u043e\u0434\u044b {} -- \u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u0438 \u043c\u0430\u0442\u0440\u0438\u0446\u0430 \u0431\u0435\u0440\u0443\u0442\u0441\u044f \u043d\u0430\u043a\u043e\u043f\u0438\u0442\u0435\u043b\u0435\u043c; \u0434\u0436\u0438\u0442\u0442\u0435\u0440 \u043b\u043e\u0434\u043e\u0432 ({}, {}) \u043f\u0440\u043e\u0442\u0438\u0432 \u043d\u0430\u0448\u0435\u0433\u043e ({}, {}) \u0432 NDC", new Object[]{LodDepth.name(), Float.valueOf(voxyJitterX), Float.valueOf(voxyJitterY), Float.valueOf(jitterX), Float.valueOf(jitterY)});
            }
        } else {
            voxyInv.identity();
            voxyReproj.identity();
        }
        boolean debug = FgConfig.get().isTaauDebugHistory();
        if (debug && debugInfoBuffer == null) {
            debugInfoBuffer = new UboRing(() -> "millida_fg_accum_debug_info", 400);
        }
        for (int infoPass = 0; infoPass < (debug ? 2 : 1); ++infoPass) {
            UboRing infoRing = infoPass == 0 ? accumInfoBuffer : debugInfoBuffer;
            try (MappedBuffer mapped = GpuCompat.map(encoder, infoRing.next());){
                GpuCompat.std140(mapped.data()).putVec4(outWidth, outHeight, cameraStatic && useHistory ? 1.0f : 0.0f, useHistory ? 1.0f : 0.0f).putMat4f((Matrix4fc)invViewProjCurr).putMat4f((Matrix4fc)reprojScratch.set((Matrix4fc)viewProjPrev).translate(deltaX, deltaY, deltaZ).mul((Matrix4fc)invViewProjCurr)).putVec4(deltaX, deltaY, deltaZ, hasPrev ? 1.0f : 0.0f).putVec4(jitterX, jitterY, IrisCompat.isShaderPackInUse() ? 0.7f : 0.0f, DepthConvention.zeroToOne() ? 1.0f : 0.0f).putVec4(lowWidth, lowHeight, jitterPixX, jitterPixY).putVec4(taau.kernelShape(), resampleWidth, taau.accumStrength() * TemporalAccumulator.shapeStrengthScale(taau.kernelShape()), FgConfig.get().isTaauHandUnjitter() ? 1.0f : 0.0f).putVec4(clampGammaStatic, taau.clampGammaMotion(), taau.motionFullPx(), writeMode).putVec4(clampFloor, frameScale, taau.motionAccumScale(), fallbackWidth).putVec4(geomPrevView != null && taau.disocclusion() ? 1.0f : 0.0f, geomPrevView != null ? taau.shadingChange() : 0.0f, geomPrevView != null ? 1.0f : 0.0f, geomPrevView != null && geomCurrView != null ? taau.coverageReactive() : 0.0f).putVec4(entityVelView != null ? 1.0f : 0.0f, 0.25f, geomCurrView != null ? 1.0f : 0.0f, DepthConvention.reversed() ? 1.0f : 0.0f).putVec4(camFracX, camFracY, camFracZ, TemporalAccumulator.texelFlags(texInfoView, geomCurrView)).putVec4(WorldRenderHook.jitterRotM00(), WorldRenderHook.jitterRotM11(), TemporalAccumulator.stillScale(), 0.0f).putMat4f((Matrix4fc)voxyReproj).putVec4(voxyInv.m03(), voxyInv.m13(), voxyInv.m23(), voxyInv.m33()).putVec4(voxyBits, voxyView != null ? 1.0f : 0.0f, voxyJitterX, voxyJitterY);
                continue;
            }
        }
        GpuTimer.begin(5);
        try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG accumulate", writeHistory);){
            boolean voxyPass;
            boolean snap = texInfoView != null && FgConfig.get().isTaauTexelGrid();
            boolean bl = voxyPass = voxyView != null && !snap;
            pass.setPipeline(snap ? (historyTenBit ? FgPipelines.ACCUMULATE_SNAP_10 : FgPipelines.ACCUMULATE_SNAP) : (voxyPass ? (historyTenBit ? FgPipelines.ACCUMULATE_VOXY_10 : FgPipelines.ACCUMULATE_VOXY) : (historyTenBit ? FgPipelines.ACCUMULATE_10 : FgPipelines.ACCUMULATE)));
            if (voxyPass) {
                pass.bindTexture("VoxyDepthSampler", voxyView, nearest);
            }
            pass.bindTexture("HistorySampler", readHistory, linear);
            pass.bindTexture("DepthSampler", depthView, nearest);
            pass.bindTexture("LowResSampler", lowResView, nearest);
            pass.bindTexture("GeomPrevSampler", geomPrevView != null ? geomPrevView : lowResView, nearest);
            pass.bindTexture("GeomCurrSampler", geomCurrView != null ? geomCurrView : lowResView, nearest);
            pass.bindTexture("EntityVelSampler", entityVelView != null ? entityVelView : lowResView, nearest);
            if (snap) {
                pass.bindTexture("TexInfoSampler", texInfoView, nearest);
            }
            pass.setUniform("AccumInfo", accumInfoBuffer.current());
            GpuCompat.draw(pass, 3);
        }
        accumInfoBuffer.used();
        if (debug) {
            TemporalAccumulator.ensureDebugTarget(outWidth, outHeight);
                        Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG accumulate debug", debugView);
            try {
                pass.setPipeline(FgPipelines.ACCUMULATE_DEBUG);
                pass.bindTexture("HistorySampler", readHistory, linear);
                pass.bindTexture("DepthSampler", depthView, nearest);
                pass.bindTexture("LowResSampler", lowResView, nearest);
                pass.bindTexture("GeomPrevSampler", geomPrevView != null ? geomPrevView : lowResView, nearest);
                pass.bindTexture("GeomCurrSampler", geomCurrView != null ? geomCurrView : lowResView, nearest);
                pass.bindTexture("EntityVelSampler", entityVelView != null ? entityVelView : lowResView, nearest);
                pass.setUniform("AccumInfo", debugInfoBuffer.current());
                GpuCompat.draw(pass, 3);
            }
            finally {
                if (pass != null) {
                    pass.close();
                }
            }
            debugInfoBuffer.used();
        } else {
            TemporalAccumulator.releaseDebugTarget();
        }
        GpuTimer.end(5);
        readingA = !readingA;
        return debug && debugView != null ? debugView : writeHistory;
    }

    private static void ensureDebugTarget(int w, int h) {
        if (debugTarget == null || debugWidth != w || debugHeight != h) {
            TemporalAccumulator.releaseDebugTarget();
            debugTarget = GpuCompat.createTexture(() -> "millida_fg_accum_debug", TexFmt.RGBA8, w, h);
            debugView = GpuCompat.view(debugTarget);
            debugWidth = w;
            debugHeight = h;
        }
    }

    private static void releaseDebugTarget() {
        if (debugTarget != null) {
            debugView.close();
            debugTarget.close();
            debugTarget = null;
            debugView = null;
        }
        debugWidth = -1;
        debugHeight = -1;
    }

    private static float stillScale() {
        int frames = FgConfig.get().getTaauStillMinFrames();
        return frames > 0 ? 7.0f / (float)frames : 0.0f;
    }

    private static float texelFlags(TexView texInfo, TexView geomCurr) {
        FgConfig config = FgConfig.get();
        int flags = (texInfo != null && config.isTaauTexelGrid() ? 1 : 0) | (geomCurr != null && config.isTaauThinGuard() ? 2 : 0) | (config.isTaauTemporalBox() ? 4 : 0);
        return flags;
    }

    public static void release() {
        TemporalAccumulator.releaseDebugTarget();
        if (historyA != null) {
            historyAView.close();
            historyA.close();
            historyBView.close();
            historyB.close();
            historyA = null;
            historyAView = null;
            historyB = null;
            historyBView = null;
            width = -1;
            height = -1;
            lastFrameNanos = 0L;
        }
    }

    private static void recordRace() {
        if (accumInfoBuffer != null) {
            ++raceTotal;
            if (accumInfoBuffer.lastUsePending()) {
                ++raceFrames;
            }
        }
        long now = System.nanoTime();
        if (raceLogNanos == 0L) {
            raceLogNanos = now;
        } else if (now - raceLogNanos >= 5000000000L && raceTotal > 0) {
            if (FgConfig.get().isPerformanceOverlayEnabled()) {
                Fg.LOGGER.info("FabiClient FG: \u043f\u0430\u0440\u0430\u043c\u0435\u0442\u0440\u044b \u043d\u0430\u043a\u043e\u043f\u0438\u0442\u0435\u043b\u044f \u2014 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0430 \u0435\u0449\u0451 \u043d\u0435 \u043f\u0440\u043e\u0447\u043b\u0430 \u043f\u0440\u043e\u0448\u043b\u044b\u0435 \u0432 {} % \u043a\u0430\u0434\u0440\u043e\u0432 (\u043e\u0434\u0438\u043d\u043e\u0447\u043d\u044b\u0439 \u0431\u0443\u0444\u0435\u0440 \u0437\u0434\u0435\u0441\u044c \u0441\u043c\u0430\u0437\u044b\u0432\u0430\u043b), \u043e\u0436\u0438\u0434\u0430\u043d\u0438\u0439 \u043a\u043e\u043b\u044c\u0446\u0430 {}, \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0445 {} \u043a/\u0441", new Object[]{Math.round(100.0f * (float)raceFrames / (float)raceTotal), UboRing.takeWaits(), Math.round(TemporalAccumulator.sustainedFps())});
            }
            raceFrames = 0;
            raceTotal = 0;
            raceLogNanos = now;
        }
    }

    private static float frameScale() {
        double seconds;
        long now = System.nanoTime();
        long previous = lastFrameNanos;
        lastFrameNanos = now;
        if (previous == 0L) {
            return 1.0f;
        }
        lastFrameSeconds = seconds = (double)(now - previous) / 1.0E9;
        double constant = seconds < smoothedFrameSeconds ? 0.15 : 0.5;
        double weight = Math.min(1.0, seconds / constant);
        smoothedFrameSeconds += (seconds - smoothedFrameSeconds) * weight;
        double scale = seconds / 0.008333333333333333;
        return (float)Math.max(0.25, Math.min(4.0, scale));
    }

    private static void recordPeaks(float frameMs, float width, float gamma, boolean cameraStatic) {
        long now = System.nanoTime();
        if (peakBucketNanos == 0L || now - peakBucketNanos > 5000000000L) {
            Arrays.fill(peakFrameMs, 0.0f);
            Arrays.fill(peakWidth, 0.0f);
            Arrays.fill(troughGamma, Float.MAX_VALUE);
            Arrays.fill(cameraMoved, 0);
            peakBucketNanos = now;
            peakBucket = 0;
        }
        while (now - peakBucketNanos >= 1000000000L) {
            peakBucketNanos += 1000000000L;
            peakBucket = (peakBucket + 1) % 5;
            TemporalAccumulator.peakFrameMs[TemporalAccumulator.peakBucket] = 0.0f;
            TemporalAccumulator.peakWidth[TemporalAccumulator.peakBucket] = 0.0f;
            TemporalAccumulator.troughGamma[TemporalAccumulator.peakBucket] = Float.MAX_VALUE;
            TemporalAccumulator.cameraMoved[TemporalAccumulator.peakBucket] = 0;
        }
        TemporalAccumulator.peakFrameMs[TemporalAccumulator.peakBucket] = Math.max(peakFrameMs[peakBucket], frameMs);
        TemporalAccumulator.peakWidth[TemporalAccumulator.peakBucket] = Math.max(peakWidth[peakBucket], width);
        TemporalAccumulator.troughGamma[TemporalAccumulator.peakBucket] = Math.min(troughGamma[peakBucket], gamma);
        if (!cameraStatic) {
            int n = peakBucket;
            cameraMoved[n] = cameraMoved[n] + 1;
        }
        lastFrameMs = frameMs;
        lastWidth = width;
        lastGamma = gamma;
        lastRecordNanos = now;
    }

    private static boolean diagStale() {
        return lastRecordNanos == 0L || System.nanoTime() - lastRecordNanos > 1000000000L;
    }

    public static float sustainedFps() {
        return (float)(1.0 / Math.max(smoothedFrameSeconds, 1.0E-4));
    }

    public static float diagSustainedFps() {
        return TemporalAccumulator.diagStale() ? 0.0f : TemporalAccumulator.sustainedFps();
    }

    public static float diagPeakFrameMs() {
        if (TemporalAccumulator.diagStale()) {
            return 0.0f;
        }
        float peak = 0.0f;
        for (float value : peakFrameMs) {
            peak = Math.max(peak, value);
        }
        return peak;
    }

    public static float diagFrameMs() {
        return TemporalAccumulator.diagStale() ? 0.0f : lastFrameMs;
    }

    public static float diagResampleWidth() {
        return TemporalAccumulator.diagStale() ? 0.0f : lastWidth;
    }

    public static float diagPeakResampleWidth() {
        if (TemporalAccumulator.diagStale()) {
            return 0.0f;
        }
        float peak = 0.0f;
        for (float value : peakWidth) {
            peak = Math.max(peak, value);
        }
        return peak;
    }

    public static float diagClampGamma() {
        return TemporalAccumulator.diagStale() ? 0.0f : lastGamma;
    }

    public static float diagTroughClampGamma() {
        if (TemporalAccumulator.diagStale()) {
            return 0.0f;
        }
        float trough = Float.MAX_VALUE;
        for (float value : troughGamma) {
            trough = Math.min(trough, value);
        }
        return trough == Float.MAX_VALUE ? lastGamma : trough;
    }

    public static int diagCameraMovedFrames() {
        if (TemporalAccumulator.diagStale()) {
            return 0;
        }
        int moved = 0;
        for (int value : cameraMoved) {
            moved += value;
        }
        return moved;
    }

    private static float shapeStrengthScale(int shape) {
        if (shape > 0 && shape < KERNEL_MASS.length) {
            double ratio = KERNEL_MASS[shape] / KERNEL_MASS[0];
            return (float)(ratio * ratio);
        }
        return 1.0f;
    }

    private static float resampleWidth(float configured, float renderScale, double frameSeconds) {
        float scale = Math.max(renderScale, 0.05f);
        float maxWidth = 1.0f / scale;
        float width = Math.min(configured * Math.max(1.0f, 0.7f / scale), maxWidth);
        float lowWidth = width * scale;
        double phase = Math.max(1.0, Math.min(4.0, frameSeconds / 0.008333333333333333));
        lowWidth = (float)Math.sqrt((double)(lowWidth * lowWidth) + (double)0.4053f * Math.log(phase));
        return Math.min(lowWidth, 1.0f) / scale;
    }

    private static float adaptiveClampGammaStatic() {
        double fps = 1.0 / Math.max(smoothedFrameSeconds, 1.0E-4);
        float gamma = 1.7f;
        gamma = TemporalAccumulator.mix(gamma, 2.5f, TemporalAccumulator.smoothstep(92.0, 108.0, fps));
        gamma = TemporalAccumulator.mix(gamma, 3.5f, TemporalAccumulator.smoothstep(142.0, 158.0, fps));
        return TemporalAccumulator.mix(gamma, 6.0f, TemporalAccumulator.smoothstep(192.0, 208.0, fps));
    }

    private static float scaleClipGamma(float gamma, float renderScale) {
        float widened = gamma * Math.max(1.0f, 0.7f / Math.max(renderScale, 0.05f));
        return Math.min(widened, 8.0f);
    }

    private static float adaptiveClampFloor(float clampGamma) {
        return Math.max(0.25f, Math.min(1.0f, (clampGamma - 1.5f) / 2.0f));
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smoothstep(double edge0, double edge1, double x) {
        double t = Math.max(0.0, Math.min(1.0, (x - edge0) / (edge1 - edge0)));
        return (float)(t * t * (3.0 - 2.0 * t));
    }

    private static boolean ensure(int w, int h, boolean tenBit) {
        if (historyA != null && width == w && height == h && historyTenBit == tenBit) {
            return false;
        }
        if (historyA != null) {
            historyAView.close();
            historyA.close();
            historyBView.close();
            historyB.close();
        }
        TexFmt format = tenBit ? TexFmt.RGB10A2 : TexFmt.RGBA8;
        historyA = GpuCompat.createTexture(() -> "millida_fg_accum_history_a", format, w, h);
        historyAView = GpuCompat.view(historyA);
        historyB = GpuCompat.createTexture(() -> "millida_fg_accum_history_b", format, w, h);
        historyBView = GpuCompat.view(historyB);
        width = w;
        height = h;
        historyTenBit = tenBit;
        readingA = true;
        return true;
    }

    private static void ensureBuffer() {
        if (accumInfoBuffer == null) {
            accumInfoBuffer = new UboRing(() -> "millida_fg_accum_info", 400);
        }
    }

    static {
        reprojScratch = new Matrix4f();
        KERNEL_MASS = new double[]{1.07049, 0.5, 0.5};
        peakFrameMs = new float[5];
        peakWidth = new float[5];
        troughGamma = new float[5];
        cameraMoved = new int[5];
        lastFrameSeconds = 0.008333333333333333;
        smoothedFrameSeconds = 0.008333333333333333;
        width = -1;
        height = -1;
        readingA = true;
        debugWidth = -1;
        debugHeight = -1;
    }
}

