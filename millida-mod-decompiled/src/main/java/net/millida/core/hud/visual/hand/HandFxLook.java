/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.Palette;

public final class HandFxLook {
    public static final String GLASS = "glass";
    public static final String SMOKE = "smoke";
    public static final String AURORA = "aurora";
    public static final String WARP = "warp";
    public static final String HOLOGRAM = "hologram";
    public static final String CRYSTAL = "crystal";
    public static final String OUTLINE = "outline";
    public static final int TINT_WIDTH = 4;
    public static final int UNIFORMS = 12;
    public static final int MIN_THICKNESS = 1;
    public static final int MAX_THICKNESS = 8;
    public static final int MIN_SOFTNESS = 1;
    public static final int MAX_SOFTNESS = 10;
    public static final int MAX_INTENSITY = 200;
    public static final float PHASE_SECONDS = 60.0f;
    static final int OUTLINE_FLAG = 1;
    static final int STARS_FLAG = 2;
    static final long PHASE_PERIOD_MS = 60000L;
    static final int PHASE_STEPS = 65535;
    static final float CHROMA_SPREAD = 0.35f;
    static final String[] ORDER = new String[]{"outline", "glass", "smoke", "aurora", "warp", "hologram", "crystal"};

    private HandFxLook() {
    }

    public static String[] styles() {
        return new String[]{GLASS, "\u0421\u0442\u0435\u043a\u043b\u043e", SMOKE, "\u0414\u044b\u043c", AURORA, "\u0410\u0432\u0440\u043e\u0440\u0430", WARP, "\u0412\u0430\u0440\u043f", HOLOGRAM, "\u0413\u043e\u043b\u043e\u0433\u0440\u0430\u043c\u043c\u0430", CRYSTAL, "\u041a\u0440\u0438\u0441\u0442\u0430\u043b\u043b", OUTLINE, "\u0422\u043e\u043b\u044c\u043a\u043e \u043a\u043e\u043d\u0442\u0443\u0440"};
    }

    public static int styleIndex(String style) {
        for (int i = 0; i < ORDER.length; ++i) {
            if (!ORDER[i].equals(style)) continue;
            return i;
        }
        return 0;
    }

    public static boolean wanted() {
        return HandFxLook.state() != null;
    }

    public static boolean itemsOnly() {
        ModuleState state = HandFxLook.state();
        return state != null && state.bool("itemsOnly");
    }

    public static boolean tint(long now, int[] out) {
        int second;
        ModuleState state = HandFxLook.state();
        if (state == null) {
            return false;
        }
        String mode = state.text("colorMode");
        int first = state.integer("color");
        int n = second = "gradient".equals(mode) ? state.integer("color2") : first;
        if ("chroma".equals(mode)) {
            first = Palette.pick("chroma", first, first, 0.0f, now);
            second = Palette.pick("chroma", first, first, 0.35f, now);
        }
        out[0] = 0xFF000000 | first;
        out[1] = 0xFF000000 | second;
        out[2] = HandFxLook.pixel(HandFxLook.clamp(state.integer("thickness"), 1, 8), HandFxLook.clamp(state.integer("softness"), 1, 10), Math.round((float)HandFxLook.clamp(state.integer("intensity"), 0, 200) * 255.0f / 200.0f));
        int phase = HandFxLook.phase(now, HandFxLook.clamp(state.integer("speed"), 10, 400));
        int flags = HandFxLook.styleIndex(state.text("style")) * 16 + (state.bool(OUTLINE) ? 1 : 0) + (state.bool("stars") ? 2 : 0);
        out[3] = HandFxLook.pixel(phase >>> 8 & 0xFF, phase & 0xFF, flags);
        return true;
    }

    static int phase(long now, int speedPercent) {
        long scaled = now * (long)speedPercent / 100L;
        return Math.round((float)Math.floorMod(scaled, 60000L) * 65535.0f / 60000.0f);
    }

    public static void uniforms(int[] tint, float[] out) {
        HandFxLook.channels(tint[0], out, 0);
        HandFxLook.channels(tint[1], out, 3);
        out[6] = tint[2] >>> 16 & 0xFF;
        out[7] = tint[2] >>> 8 & 0xFF;
        out[8] = (float)(tint[2] & 0xFF) * 2.0f / 255.0f;
        int phase = (tint[3] >>> 16 & 0xFF) << 8 | tint[3] >>> 8 & 0xFF;
        out[9] = (float)phase * 60.0f / 65535.0f;
        int flags = tint[3] & 0xFF;
        out[10] = flags >>> 4;
        out[11] = flags & 3;
    }

    private static void channels(int argb, float[] out, int at) {
        out[at] = (float)(argb >>> 16 & 0xFF) / 255.0f;
        out[at + 1] = (float)(argb >>> 8 & 0xFF) / 255.0f;
        out[at + 2] = (float)(argb & 0xFF) / 255.0f;
    }

    private static ModuleState state() {
        return HudHooks.active("hand_shaders") ? HudHooks.state("hand_shaders") : null;
    }

    private static int pixel(int red, int green, int blue) {
        return 0xFF000000 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

