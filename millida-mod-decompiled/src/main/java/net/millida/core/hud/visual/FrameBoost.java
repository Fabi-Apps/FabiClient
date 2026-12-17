/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.Locale;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Labeled;

public final class FrameBoost {
    public static final String MODE = "mode";
    public static final String LOCK_TO_REFRESH = "lockToMonitor";
    public static final String LOW_LATENCY = "lowLatency";
    public static final String AUTO_DISABLE = "autoDisable";
    public static final String SMOOTH_HAND = "smoothHand";
    public static final String HEAVY_SHADERS = "heavyShaders";
    public static final String SEPARATE_THREAD = "separateThread";
    public static final String PRESET = "preset";
    public static final String AUTO = "auto";
    public static final String SCALE = "scale";
    public static final String METHOD = "method";
    public static final String SHARPNESS = "sharpness";
    public static final String MOTION_SHARPNESS = "motionSharpness";
    public static final String TEXTURE_SHARPNESS = "textureSharpness";
    public static final String BLOCK_TEXELS = "blockTexels";
    public static final String COMPARE = "compare";
    public static final int MIN_SCALE_PERCENT = 30;
    public static final int MAX_SCALE_PERCENT = 100;
    public static final int DEFAULT_SCALE_PERCENT = 70;
    public static final int DEFAULT_SHARPNESS_PERCENT = 100;
    public static final int DEFAULT_MOTION_SHARPNESS_PERCENT = 100;
    public static final int DEFAULT_TEXTURE_SHARPNESS_PERCENT = 75;
    private static volatile int shown = -1;
    private static volatile int real = -1;
    private static volatile int generated = -1;
    private static volatile Work work = Work.OFF;
    private static volatile int refreshHz;
    private static volatile boolean upscaleLive;

    private FrameBoost() {
    }

    public static boolean frameGeneration() {
        return HudHooks.active("frame_generation");
    }

    public static boolean upscaling() {
        return HudHooks.active("upscaling");
    }

    public static Multiplier multiplier() {
        return FrameBoost.choice("frame_generation", MODE, Multiplier.class, Multiplier.AUTO);
    }

    public static boolean lockToRefresh() {
        return FrameBoost.flag("frame_generation", LOCK_TO_REFRESH, false);
    }

    public static boolean lowLatency() {
        return FrameBoost.flag("frame_generation", LOW_LATENCY, true);
    }

    public static boolean autoDisable() {
        return FrameBoost.flag("frame_generation", AUTO_DISABLE, false);
    }

    public static boolean smoothHand() {
        return FrameBoost.flag("frame_generation", SMOOTH_HAND, true);
    }

    public static boolean heavyShaders() {
        return FrameBoost.flag("frame_generation", HEAVY_SHADERS, true);
    }

    public static boolean separateThread() {
        return FrameBoost.flag("frame_generation", SEPARATE_THREAD, true);
    }

    public static boolean upscaleAuto() {
        return FrameBoost.flag("upscaling", AUTO, true);
    }

    public static Preset preset() {
        return FrameBoost.choice("upscaling", PRESET, Preset.class, Preset.QUALITY);
    }

    public static Method method() {
        return FrameBoost.choice("upscaling", METHOD, Method.class, Method.TEMPORAL);
    }

    public static float renderScale() {
        return FrameBoost.renderScale(FrameBoost.preset(), FrameBoost.number("upscaling", SCALE, 70));
    }

    public static float renderScale(Preset preset, int customPercent) {
        int percent = preset == Preset.CUSTOM ? customPercent : preset.scalePercent;
        return (float)FrameBoost.clamp(percent, 30, 100) / 100.0f;
    }

    public static int sharpnessPercent() {
        return FrameBoost.clamp(FrameBoost.number("upscaling", SHARPNESS, 100), 0, 200);
    }

    public static int motionSharpnessPercent() {
        return FrameBoost.clamp(FrameBoost.number("upscaling", MOTION_SHARPNESS, 100), 0, 100);
    }

    public static float textureBias() {
        return FrameBoost.textureBias(FrameBoost.number("upscaling", TEXTURE_SHARPNESS, 75));
    }

    public static float textureBias(int percent) {
        return (float)(-FrameBoost.clamp(percent, 0, 150)) / 100.0f;
    }

    public static boolean blockTexels() {
        return FrameBoost.flag("upscaling", BLOCK_TEXELS, false);
    }

    public static boolean compare() {
        return FrameBoost.flag("upscaling", COMPARE, false);
    }

    public static void readout(int shownPerSecond, int realPerSecond, int generatedPerSecond) {
        shown = shownPerSecond;
        real = realPerSecond;
        generated = generatedPerSecond;
    }

    public static void work(Work value, int monitorHz) {
        work = value;
        refreshHz = monitorHz;
    }

    public static Work work() {
        return work;
    }

    public static void upscaleLive(boolean value) {
        upscaleLive = value;
    }

    public static boolean upscaleLive() {
        return upscaleLive;
    }

    public static int refreshHz() {
        return refreshHz;
    }

    public static int shownPerSecond() {
        return shown;
    }

    public static int realPerSecond() {
        return real;
    }

    public static int generatedPerSecond() {
        return generated;
    }

    static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static boolean flag(String module, String option, boolean fallback) {
        ModuleState state = HudHooks.state(module);
        if (state == null || !(state.get(option) instanceof Boolean)) {
            return fallback;
        }
        return state.bool(option);
    }

    private static int number(String module, String option, int fallback) {
        ModuleState state = HudHooks.state(module);
        if (state == null || !(state.get(option) instanceof Number)) {
            return fallback;
        }
        return state.integer(option);
    }

    static <E extends Enum<E>> E choice(String module, String option, Class<E> type, E fallback) {
        ModuleState state = HudHooks.state(module);
        return FrameBoost.parse(state == null ? null : state.text(option), type, fallback);
    }

    static <E extends Enum<E>> E parse(String stored, Class<E> type, E fallback) {
        if (stored == null) {
            return fallback;
        }
        for (Enum each : (Enum[])type.getEnumConstants()) {
            if (!each.name().toLowerCase(Locale.ROOT).equals(stored)) continue;
            return (E)each;
        }
        return fallback;
    }

    public static enum Multiplier implements Labeled
    {
        AUTO("\u0410\u0432\u0442\u043e", 0),
        X2("x2", 2),
        X3("x3", 3),
        X4("x4", 4);

        private final String label;
        public final int frames;

        private Multiplier(String label, int frames) {
            this.label = label;
            this.frames = frames;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    public static enum Preset implements Labeled
    {
        QUALITY("\u041a\u0430\u0447\u0435\u0441\u0442\u0432\u043e", 70),
        BALANCED("\u0411\u0430\u043b\u0430\u043d\u0441", 60),
        PERFORMANCE("\u041f\u0440\u043e\u0438\u0437\u0432\u043e\u0434\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 52),
        CUSTOM("\u0421\u0432\u043e\u0451", -1);

        private final String label;
        public final int scalePercent;

        private Preset(String label, int scalePercent) {
            this.label = label;
            this.scalePercent = scalePercent;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    public static enum Method implements Labeled
    {
        TEMPORAL("\u0422\u0435\u043c\u043f\u043e\u0440\u0430\u043b\u044c\u043d\u044b\u0439"),
        CLASSIC("\u041a\u043b\u0430\u0441\u0441\u0438\u0447\u0435\u0441\u043a\u0438\u0439");

        private final String label;

        private Method(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    public static enum Work {
        OFF,
        WORKING,
        RESTING,
        FAILED;

    }
}

