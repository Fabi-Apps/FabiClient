/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package net.millida.mod.fg;

import net.millida.mod.fg.ColorGradeParams;
import net.millida.mod.fg.CompareView;
import net.millida.mod.fg.DepthConvention;
import net.millida.mod.fg.Encoder;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FgPipelines;
import net.millida.mod.fg.Filter;
import net.millida.mod.fg.FxaaTuning;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.MappedBuffer;
import net.millida.mod.fg.McasTuning;
import net.millida.mod.fg.Pass;
import net.millida.mod.fg.Sampler;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.UboRing;
import net.minecraft.class_276;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class FsrUpscaler {
    private static Tex intermediateTexture;
    private static TexView intermediateView;
    private static int intermediateWidth;
    private static int intermediateHeight;
    private static Tex fxaaTexture;
    private static TexView fxaaView;
    private static int fxaaWidth;
    private static int fxaaHeight;
    private static Tex inPlaceTexture;
    private static TexView inPlaceView;
    private static int inPlaceWidth;
    private static int inPlaceHeight;
    private static UboRing upscaleInfoBuffer;
    private static UboRing mcasInfoBuffer;
    private static UboRing fxaaInfoBuffer;
    private static UboRing texUpInfoBuffer;
    private static final float CLASSIC_MIN_TEXEL = 0.7f;
    private static UboRing classicInfoBuffer;
    private static final float CLASSIC_SHARPEN_MAX = 1.5f;
    private static final float NO_SHARPEN = Float.NEGATIVE_INFINITY;
    private static final Matrix4f IDENTITY;
    private static float lastSharpness;
    private static boolean lastAntiRing;
    private static float lastSuppression;
    private static float lastDeadZone;
    private static int lastOutWidth;
    private static int lastOutHeight;
    private static McasTuning lastMcas;
    private static ColorGradeParams lastGrade;
    private static float lastCompareSplit;
    private static float lastCompareU;
    private static float lastCompareV;

    private FsrUpscaler() {
    }

    public static void upscale(TexView inputView, TexView depthView, int inWidth, int inHeight, int outWidth, int outHeight, TexView outputView, float jitterPixX, float jitterPixY, float sharpness, McasTuning mcas, FxaaTuning fxaa, ColorGradeParams grade, TexView texInfoView, Matrix4f invViewProj, float camFracX, float camFracY, float camFracZ) {
        if (!FgConfig.get().isClassicLegacyChain()) {
            FsrUpscaler.upscaleOnePass(inputView, depthView, inWidth, inHeight, outWidth, outHeight, outputView, sharpness, mcas, grade, texInfoView, invViewProj, camFracX, camFracY, camFracZ);
        } else {
            boolean fxaaFirst;
            int fxaaPercent = FgConfig.get().getFxaaStrengthPercent();
            boolean wantFxaa = fxaaPercent > 0;
            boolean bl = fxaaFirst = wantFxaa && FgConfig.get().isClassicFxaaBeforeUpscale();
            if (wantFxaa) {
                FsrUpscaler.ensureFxaaTarget(fxaaFirst ? inWidth : outWidth, fxaaFirst ? inHeight : outHeight);
            } else {
                FsrUpscaler.releaseFxaaTarget();
            }
            TexView measuInput = inputView;
            if (fxaaFirst) {
                FsrUpscaler.ensureBuffers();
                GpuTimer.begin(6);
                FsrUpscaler.runFxaa(GpuCompat.encoder(), inWidth, inHeight, fxaa, inputView, fxaaView);
                GpuTimer.end(6);
                measuInput = fxaaView;
            }
            if (texInfoView != null && depthView != null && invViewProj != null) {
                FsrUpscaler.ensureIntermediate(outWidth, outHeight);
                if (texUpInfoBuffer == null) {
                    texUpInfoBuffer = new UboRing(() -> "millida_fg_texup_info", 112);
                }
                Encoder encoder = GpuCompat.encoder();
                try (MappedBuffer mapped = GpuCompat.map(encoder, texUpInfoBuffer.next());){
                    GpuCompat.std140(mapped.data()).putMat4f((Matrix4fc)invViewProj).putVec4(inWidth, inHeight, outWidth, outHeight).putVec4(DepthConvention.reversed() ? 1.0f : 0.0f, DepthConvention.zeroToOne() ? 1.0f : 0.0f, 0.7f, 0.0f).putVec4(camFracX, camFracY, camFracZ, 0.0f);
                }
                GpuTimer.begin(8);
                Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
                try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG texel upscale", intermediateView);){
                    pass.setPipeline(FgPipelines.TEXUP);
                    pass.bindTexture("RawSampler", inputView, nearest);
                    pass.bindTexture("InSampler", measuInput, GpuCompat.sampler(Filter.LINEAR));
                    pass.bindTexture("DepthSampler", depthView, nearest);
                    pass.bindTexture("TexInfoSampler", texInfoView, nearest);
                    pass.setUniform("TexUpInfo", texUpInfoBuffer.current());
                    GpuCompat.draw(pass, 3);
                }
                GpuTimer.end(8);
                FsrUpscaler.sharpen(intermediateView, outWidth, outHeight, outputView, Math.max(0.0f, sharpness - 0.5f), mcas, grade);
            } else {
                Encoder encoder = FsrUpscaler.renderMeasu(measuInput, depthView, inWidth, inHeight, outWidth, outHeight, jitterPixX, jitterPixY);
                TexView sharpenSource = intermediateView;
                if (wantFxaa && !fxaaFirst) {
                    GpuTimer.begin(6);
                    FsrUpscaler.runFxaa(encoder, outWidth, outHeight, fxaa, intermediateView, fxaaView);
                    sharpenSource = fxaaView;
                    if (fxaaPercent > 120) {
                        FsrUpscaler.runFxaa(encoder, outWidth, outHeight, fxaa, fxaaView, intermediateView);
                        sharpenSource = intermediateView;
                    }
                    GpuTimer.end(6);
                }
                FsrUpscaler.sharpen(sharpenSource, outWidth, outHeight, outputView, sharpness, mcas, grade);
            }
        }
    }

    private static void upscaleOnePass(TexView inputView, TexView depthView, int inWidth, int inHeight, int outWidth, int outHeight, TexView outputView, float sharpness, McasTuning mcas, ColorGradeParams grade, TexView texInfoView, Matrix4f invViewProj, float camFracX, float camFracY, float camFracZ) {
        TexView target;
        boolean post;
        FsrUpscaler.releaseFxaaTarget();
        boolean edges = depthView != null && invViewProj != null;
        boolean snap = edges && texInfoView != null;
        boolean bl = post = CompareView.source() != null || !ColorGradeParams.IDENTITY.equals(grade);
        if (post) {
            FsrUpscaler.ensureIntermediate(outWidth, outHeight);
            target = intermediateView;
        } else {
            FsrUpscaler.releaseIntermediate();
            target = outputView;
        }
        if (classicInfoBuffer == null) {
            classicInfoBuffer = new UboRing(() -> "millida_fg_classic_info", 112);
        }
        Encoder encoder = GpuCompat.encoder();
        try (MappedBuffer mapped = GpuCompat.map(encoder, classicInfoBuffer.next());){
            GpuCompat.std140(mapped.data()).putMat4f((Matrix4fc)(invViewProj != null ? invViewProj : IDENTITY)).putVec4(inWidth, inHeight, outWidth, outHeight).putVec4(DepthConvention.reversed() ? 1.0f : 0.0f, DepthConvention.zeroToOne() ? 1.0f : 0.0f, 0.7f, 1.5f * FsrUpscaler.sharpenAmount(sharpness)).putVec4(camFracX, camFracY, camFracZ, FgConfig.get().getSharpenDeadZone());
        }
        GpuTimer.begin(8);
        Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
        try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG classic upscale", target);){
            pass.setPipeline(snap ? FgPipelines.CLASSIC_SNAP : (edges ? FgPipelines.CLASSIC_EDGES : FgPipelines.CLASSIC));
            pass.bindTexture("InSampler", inputView, GpuCompat.sampler(Filter.LINEAR));
            if (edges) {
                pass.bindTexture("DepthSampler", depthView, nearest);
            }
            if (snap) {
                pass.bindTexture("TexInfoSampler", texInfoView, nearest);
            }
            pass.setUniform("ClassicInfo", classicInfoBuffer.current());
            GpuCompat.draw(pass, 3);
        }
        GpuTimer.end(8);
        if (post) {
            FsrUpscaler.sharpen(intermediateView, outWidth, outHeight, outputView, Float.NEGATIVE_INFINITY, mcas, grade);
        }
    }

    public static void releaseSpatialTargets() {
        FsrUpscaler.releaseIntermediate();
        FsrUpscaler.releaseFxaaTarget();
    }

    private static void releaseIntermediate() {
        if (intermediateTexture != null) {
            intermediateView.close();
            intermediateTexture.close();
            intermediateTexture = null;
            intermediateView = null;
            intermediateWidth = -1;
            intermediateHeight = -1;
        }
    }

    private static void releaseFxaaTarget() {
        if (fxaaTexture != null) {
            fxaaView.close();
            fxaaTexture.close();
            fxaaTexture = null;
            fxaaView = null;
            fxaaWidth = -1;
            fxaaHeight = -1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static TexView antialias(TexView source, int outWidth, int outHeight, FxaaTuning fxaa, int percent) {
        TexView var6;
        if (percent <= 0) {
            return source;
        }
        FsrUpscaler.ensureFxaaTarget(outWidth, outHeight);
        FsrUpscaler.ensureBuffers();
        Encoder encoder = GpuCompat.encoder();
        GpuTimer.begin(6);
        try {
            FsrUpscaler.runFxaa(encoder, outWidth, outHeight, fxaa, source, fxaaView);
            if (percent > 120) {
                FsrUpscaler.ensureIntermediate(outWidth, outHeight);
                FsrUpscaler.runFxaa(encoder, outWidth, outHeight, fxaa, fxaaView, intermediateView);
                TexView texView = intermediateView;
                return texView;
            }
            var6 = fxaaView;
        }
        finally {
            GpuTimer.end(6);
        }
        return var6;
    }

    public static void sharpen(TexView source, int outWidth, int outHeight, TexView outputView, float sharpness, McasTuning mcas, ColorGradeParams grade) {
        float compareV;
        FsrUpscaler.ensureBuffers();
        Encoder encoder = GpuCompat.encoder();
        Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
        float suppression = FgConfig.get().getSharpenSuppression();
        float deadZone = FgConfig.get().getSharpenDeadZone();
        boolean antiRing = FgConfig.get().isSharpenAntiRing();
        TexView compare = CompareView.source();
        float compareSplit = compare != null ? (float)outWidth * 0.5f : 0.0f;
        float compareU = compare != null ? CompareView.uvOffsetX() : 0.0f;
        float f = compareV = compare != null ? CompareView.uvOffsetY() : 0.0f;
        if (sharpness != lastSharpness || compareSplit != lastCompareSplit || compareU != lastCompareU || compareV != lastCompareV || mcas != lastMcas || grade != lastGrade || suppression != lastSuppression || deadZone != lastDeadZone || antiRing != lastAntiRing || outWidth != lastOutWidth || outHeight != lastOutHeight) {
            float sharpnessAmount = FsrUpscaler.sharpenAmount(sharpness);
            try (MappedBuffer mapped = GpuCompat.map(encoder, mcasInfoBuffer.next());){
                GpuCompat.std140(mapped.data()).putVec4(sharpnessAmount, 1.0f / (float)outWidth, 1.0f / (float)outHeight, grade.glowStrength()).putVec4(mcas.edgeLow(), mcas.edgeHigh(), mcas.edgeSuppression() * suppression, grade.glowThreshold()).putVec4(mcas.noiseLow(), mcas.noiseHigh(), mcas.noiseSuppression() * suppression, deadZone).putVec4(grade.saturation(), grade.contrast(), grade.brightness(), ColorGradeParams.IDENTITY.equals(grade) ? 0.0f : 1.0f).putVec4(grade.tintR(), grade.tintG(), grade.tintB(), antiRing ? 1.0f : 0.0f).putVec4(grade.shadowTintR(), grade.shadowTintG(), grade.shadowTintB(), grade.sCurve()).putVec4(grade.highlightTintR(), grade.highlightTintG(), grade.highlightTintB(), grade.filmic()).putVec4(compareSplit, compareU, compareV, Math.max(0.75f, (float)outHeight / 1440.0f));
            }
            lastCompareSplit = compareSplit;
            lastCompareU = compareU;
            lastCompareV = compareV;
            lastSharpness = sharpness;
            lastSuppression = suppression;
            lastDeadZone = deadZone;
            lastAntiRing = antiRing;
            lastOutWidth = outWidth;
            lastOutHeight = outHeight;
            lastMcas = mcas;
            lastGrade = grade;
        }
        GpuTimer.begin(7);
        try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG MCAS", outputView);){
            pass.setPipeline(FgPipelines.MCAS);
            pass.bindTexture("InSampler", source, nearest);
            pass.bindTexture("CompareSampler", compare != null ? compare : source, compare != null ? GpuCompat.sampler(Filter.LINEAR) : nearest);
            pass.setUniform("McasInfo", mcasInfoBuffer.current());
            GpuCompat.draw(pass, 3);
        }
        GpuTimer.end(7);
    }

    private static float sharpenAmount(float sharpness) {
        float sharpnessStops = (1.0f - sharpness) * 2.0f;
        return (float)Math.min(1.0, Math.pow(2.0, -sharpnessStops));
    }

    private static Encoder renderMeasu(TexView inputView, TexView depthView, int inWidth, int inHeight, int outWidth, int outHeight, float jitterPixX, float jitterPixY) {
        FsrUpscaler.ensureIntermediate(outWidth, outHeight);
        FsrUpscaler.ensureBuffers();
        Encoder encoder = GpuCompat.encoder();
        Sampler linear = GpuCompat.sampler(Filter.LINEAR);
        boolean hasDepth = depthView != null;
        try (MappedBuffer mapped = GpuCompat.map(encoder, upscaleInfoBuffer.next());){
            GpuCompat.std140(mapped.data()).putVec2(inWidth, inHeight).putVec2(outWidth, outHeight).putVec2(jitterPixX, jitterPixY).putVec2(FgConfig.get().getMeasuEdgeAaPixels(), hasDepth ? 1.0f : 0.0f);
        }
        GpuTimer.begin(8);
        try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG upscale", intermediateView);){
            pass.setPipeline(FgPipelines.MEASU);
            pass.bindTexture("InSampler", inputView, linear);
            pass.bindTexture("DepthSampler", hasDepth ? depthView : inputView, FsrUpscaler.nearestDepth());
            pass.setUniform("UpscaleInfo", upscaleInfoBuffer.current());
            GpuCompat.draw(pass, 3);
        }
        GpuTimer.end(8);
        return encoder;
    }

    private static Sampler nearestDepth() {
        return GpuCompat.sampler(Filter.NEAREST);
    }

    private static void runFxaa(Encoder encoder, int width, int height, FxaaTuning fxaa, TexView source, TexView output) {
        Sampler linear = GpuCompat.sampler(Filter.LINEAR);
        try (MappedBuffer mapped = GpuCompat.map(encoder, fxaaInfoBuffer.next());){
            GpuCompat.std140(mapped.data()).putVec4(1.0f / (float)width, 1.0f / (float)height, fxaa.edgeThreshold(), fxaa.subpixelQuality()).putVec4(FgConfig.get().getFxaaSearchStep(), 0.0f, 0.0f, 0.0f);
        }
        try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG FXAA", output);){
            pass.setPipeline(FgPipelines.FXAA);
            pass.bindTexture("InSampler", source, linear);
            pass.setUniform("FxaaInfo", fxaaInfoBuffer.current());
            GpuCompat.draw(pass, 3);
        }
    }

    public static void postProcessInPlace(class_276 mainTarget, float sharpness, McasTuning mcas, ColorGradeParams grade) {
        int width = mainTarget.field_1482;
        int height = mainTarget.field_1481;
        if (width > 0 && height > 0) {
            FsrUpscaler.ensureInPlace(width, height);
            GpuCompat.copyTexture(GpuCompat.encoder(), GpuCompat.colorTexture(mainTarget), inPlaceTexture, width, height);
            FsrUpscaler.sharpen(inPlaceView, width, height, GpuCompat.colorView(mainTarget), sharpness, mcas, grade);
        }
    }

    private static void ensureInPlace(int width, int height) {
        if (inPlaceTexture == null || inPlaceWidth != width || inPlaceHeight != height) {
            if (inPlaceTexture != null) {
                inPlaceView.close();
                inPlaceTexture.close();
            }
            inPlaceTexture = GpuCompat.createCopyTexture(() -> "millida_fg_inplace_source", TexFmt.RGBA8, width, height);
            inPlaceView = GpuCompat.view(inPlaceTexture);
            inPlaceWidth = width;
            inPlaceHeight = height;
        }
    }

    private static void ensureIntermediate(int width, int height) {
        if (intermediateTexture == null || intermediateWidth != width || intermediateHeight != height) {
            if (intermediateTexture != null) {
                intermediateView.close();
                intermediateTexture.close();
            }
            intermediateTexture = GpuCompat.createTexture(() -> "millida_fg_upscale_output", TexFmt.RGBA8, width, height);
            intermediateView = GpuCompat.view(intermediateTexture);
            intermediateWidth = width;
            intermediateHeight = height;
        }
    }

    private static void ensureFxaaTarget(int width, int height) {
        if (fxaaTexture == null || fxaaWidth != width || fxaaHeight != height) {
            if (fxaaTexture != null) {
                fxaaView.close();
                fxaaTexture.close();
            }
            fxaaTexture = GpuCompat.createTexture(() -> "millida_fg_fxaa_output", TexFmt.RGBA8, width, height);
            fxaaView = GpuCompat.view(fxaaTexture);
            fxaaWidth = width;
            fxaaHeight = height;
        }
    }

    private static void ensureBuffers() {
        if (upscaleInfoBuffer == null) {
            upscaleInfoBuffer = new UboRing(() -> "millida_fg_upscale_info", 32);
        }
        if (mcasInfoBuffer == null) {
            mcasInfoBuffer = new UboRing(() -> "millida_fg_mcas_info", 128);
        }
        if (fxaaInfoBuffer == null) {
            fxaaInfoBuffer = new UboRing(() -> "millida_fg_fxaa_info", 32);
        }
    }

    static {
        intermediateWidth = -1;
        intermediateHeight = -1;
        fxaaWidth = -1;
        fxaaHeight = -1;
        inPlaceWidth = -1;
        inPlaceHeight = -1;
        IDENTITY = new Matrix4f();
        lastSharpness = Float.NaN;
        lastSuppression = Float.NaN;
        lastDeadZone = Float.NaN;
        lastOutWidth = -1;
        lastOutHeight = -1;
        lastCompareSplit = Float.NaN;
        lastCompareU = Float.NaN;
        lastCompareV = Float.NaN;
    }
}

