/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.core.hud.visual.FrameBoost;
import net.millida.mod.fg.DisplayResolutionDetector;
import net.millida.mod.fg.FxaaTuning;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.IrisCompat;
import net.millida.mod.fg.McasTuning;
import net.millida.mod.fg.TaauTuning;
import net.millida.mod.fg.UpscaleGate;
import net.millida.mod.fg.VersionCompat;

public final class FgConfig {
    private static final FgConfig INSTANCE = new FgConfig();
    private static final boolean DIAGNOSTICS = Boolean.getBoolean("millida.fg.diag");
    private static final float TEMPORAL_SCALE_BONUS = 0.05f;
    private static final float LOW_RES_PIXEL_BONUS = 1.2f;
    private static final int JITTER_POINTS_BASE = 8;
    private static final int JITTER_POINTS_MIN = 8;
    private static final int JITTER_POINTS_MAX = 64;
    private static final int FXAA_STRENGTH_PERCENT = 167;
    private static final float DENOISE_DEAD_ZONE = 0.06f;
    private static final float SKY_NOISE_STRENGTH = 0.6f;
    private static final int SKY_DETAIL_GUARD_PERCENT = 60;
    private static final int STILL_MIN_FRAMES = 7;

    private FgConfig() {
    }

    public static FgConfig get() {
        return INSTANCE;
    }

    public boolean isUpscalingEnabled() {
        return FrameBoost.upscaling() && UpscaleGate.allows() && VersionCompat.upscalingSupported();
    }

    public boolean isFrameGenerationEnabled() {
        return this.getFrameGenMode() != FrameGenMode.OFF;
    }

    public FrameGenMode getFrameGenMode() {
        if (!FrameBoost.frameGeneration()) {
            return FrameGenMode.OFF;
        }
        return switch (FrameBoost.multiplier()) {
            default -> throw new MatchException(null, null);
            case FrameBoost.Multiplier.AUTO -> FrameGenMode.AUTO;
            case FrameBoost.Multiplier.X2 -> FrameGenMode.X2;
            case FrameBoost.Multiplier.X3 -> FrameGenMode.X3;
            case FrameBoost.Multiplier.X4 -> FrameGenMode.X4;
        };
    }

    public int getFrameGenMultiplier() {
        return this.getFrameGenMode().multiplier();
    }

    public FrameGenQuality getFrameGenQuality() {
        return FrameGenQuality.QUALITY;
    }

    public boolean isFrameGenLockToRefresh() {
        return FrameBoost.lockToRefresh();
    }

    public boolean isFrameGenLowLatency() {
        return FrameBoost.lowLatency();
    }

    public boolean isFrameGenAutoDisable() {
        return FrameBoost.autoDisable();
    }

    public boolean isFrameGenSmoothHand() {
        return FrameBoost.smoothHand();
    }

    public boolean isFrameGenAvoidHeavyPass() {
        return FrameBoost.heavyShaders();
    }

    public boolean isFrameGenAsyncPresent() {
        return FrameBoost.separateThread();
    }

    public boolean isFrameGenQueueLimit() {
        return true;
    }

    public boolean isFrameGenGpuTimeline() {
        return true;
    }

    public boolean isFrameGenVignette() {
        return true;
    }

    public boolean isFrameGenCameraSolve() {
        return true;
    }

    public boolean isFrameGenEdgeSolve() {
        return true;
    }

    public boolean isFrameGenInpaint() {
        return true;
    }

    public boolean isFrameGenFastPath() {
        return true;
    }

    public Preset getPreset() {
        return switch (FrameBoost.preset()) {
            default -> throw new MatchException(null, null);
            case FrameBoost.Preset.QUALITY -> Preset.QUALITY;
            case FrameBoost.Preset.BALANCED -> Preset.BALANCED;
            case FrameBoost.Preset.PERFORMANCE -> Preset.PERFORMANCE;
            case FrameBoost.Preset.CUSTOM -> Preset.CUSTOM;
        };
    }

    public boolean isTemporalUpscale() {
        return FrameBoost.method() == FrameBoost.Method.TEMPORAL;
    }

    public float getRenderScale() {
        float base = FrameBoost.renderScale();
        if (this.getPreset() != Preset.CUSTOM) {
            if (this.isTemporalUpscale()) {
                base -= 0.05f;
            }
            if (DisplayResolutionDetector.isLowResolution()) {
                base *= (float)Math.sqrt(1.2f);
            }
        }
        return Math.max(0.3f, Math.min(1.0f, base));
    }

    public float getSharpness() {
        return Math.max(0.0f, Math.min(1.5f, this.getPreset().sharpness() * ((float)FrameBoost.sharpnessPercent() / 100.0f)));
    }

    public int getJitterPoints() {
        float scale = this.getRenderScale();
        int points = Math.round(8.0f / (scale * scale));
        return Math.max(8, Math.min(64, points));
    }

    public TaauTuning getTaauTuning() {
        return new TaauTuning(2, 1.13f, 4.0f, 4.0f, 0.75f, 1.0f, true, 1.0f, true, this.getTaauMotionAccumScale(), true, true, 0.5f, true, 0.0f);
    }

    public float getTaauMotionAccumScale() {
        return 1.0f - 0.75f * ((float)FrameBoost.motionSharpnessPercent() / 100.0f);
    }

    public float getTaauMipBias() {
        return FrameBoost.textureBias();
    }

    public int getTextureAnisotropy() {
        return 1;
    }

    public boolean isTaauTexelGrid() {
        return FrameBoost.blockTexels();
    }

    public boolean isCompareView() {
        return FrameBoost.compare();
    }

    public boolean isTaauHistory10Bit() {
        return GpuCompat.hasTenBitTargets();
    }

    public boolean isTaauSmoothJitterOrder() {
        return true;
    }

    public boolean isTaauThinGuard() {
        return true;
    }

    public boolean isTaauTemporalBox() {
        return true;
    }

    public int getTaauStillMinFrames() {
        return 7;
    }

    public boolean isTaauDebugHistory() {
        return false;
    }

    public boolean isTaauViewJitter() {
        return true;
    }

    public boolean isTaauViewJitterRotate() {
        return true;
    }

    public boolean isTaauHandUnjitter() {
        return true;
    }

    public boolean isTemporalFxaa() {
        return false;
    }

    public boolean isClassicFxaaBeforeUpscale() {
        return true;
    }

    public boolean isClassicTexelSnap() {
        return true;
    }

    public boolean isClassicLegacyChain() {
        return false;
    }

    public boolean isSharpenAntiRing() {
        return true;
    }

    public float getSharpenSuppression() {
        return 1.0f;
    }

    public float getMeasuEdgeAaPixels() {
        return 1.0f;
    }

    public int getFxaaStrengthPercent() {
        return 167;
    }

    public FxaaTuning getFxaaTuning() {
        FxaaTuning base = this.getPreset().fxaaTuning();
        float strength = 1.67f;
        float threshold = Math.max(0.05f, Math.min(0.5f, base.edgeThreshold() / strength));
        float subpixel = Math.max(0.0f, Math.min(1.0f, base.subpixelQuality() * strength));
        return new FxaaTuning(threshold, subpixel);
    }

    public float getFxaaSearchStep() {
        return Math.max(1.0f, Math.min(3.0f, 1.0f / this.getRenderScale()));
    }

    public McasTuning getMcasTuning() {
        return this.getPreset().mcasTuning();
    }

    public float getSharpenDeadZone() {
        return 0.06f;
    }

    public float getShaderNoiseStrength() {
        return 0.0f;
    }

    public float getSkyNoiseStrength() {
        return IrisCompat.isShaderPackInUse() ? 0.6f : 0.0f;
    }

    public int getSkyDetailGuardPercent() {
        return 60;
    }

    public ColorGradingPreset getColorGrading() {
        return ColorGradingPreset.OFF;
    }

    public boolean isPerformanceOverlayEnabled() {
        return DIAGNOSTICS;
    }

    public boolean isVoxyNativeLodDetail() {
        return false;
    }

    public boolean isVoxyMipBias() {
        return false;
    }

    public boolean isVoxyDenoiseAsGeometry() {
        return false;
    }

    public boolean isVoxyFrameGen() {
        return false;
    }

    public boolean isDhViewJitter() {
        return false;
    }

    public static enum FrameGenMode {
        OFF(1),
        AUTO(2),
        X2(2),
        X3(3),
        X4(4);

        private final int multiplier;

        private FrameGenMode(int multiplier) {
            this.multiplier = multiplier;
        }

        public int multiplier() {
            return this.multiplier;
        }
    }

    public static enum FrameGenQuality {
        QUALITY,
        SIMPLE;

    }

    public static enum Preset {
        QUALITY(0.768f, new McasTuning(0.1f, 0.4f, 0.85f, 0.012f, 0.07f, 0.8f), new FxaaTuning(0.125f, 0.6f)),
        BALANCED(0.898f, McasTuning.DEFAULT, FxaaTuning.DEFAULT),
        PERFORMANCE(0.968f, new McasTuning(0.07f, 0.3f, 0.92f, 0.008f, 0.05f, 0.88f), new FxaaTuning(0.083f, 0.5f)),
        CUSTOM(0.798f, McasTuning.DEFAULT, FxaaTuning.DEFAULT);

        private final float sharpness;
        private final McasTuning mcasTuning;
        private final FxaaTuning fxaaTuning;

        private Preset(float sharpness, McasTuning mcasTuning, FxaaTuning fxaaTuning) {
            this.sharpness = sharpness;
            this.mcasTuning = mcasTuning;
            this.fxaaTuning = fxaaTuning;
        }

        public float sharpness() {
            return this.sharpness;
        }

        public McasTuning mcasTuning() {
            return this.mcasTuning;
        }

        public FxaaTuning fxaaTuning() {
            return this.fxaaTuning;
        }
    }

    public static enum ColorGradingPreset {
        OFF,
        FANTASY,
        REALISTIC,
        CINEMATIC,
        NEON,
        NIGHT,
        WARM;

    }
}

