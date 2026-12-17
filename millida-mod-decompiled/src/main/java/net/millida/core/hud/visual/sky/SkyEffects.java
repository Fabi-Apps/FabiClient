/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.Glow;
import net.millida.core.hud.visual.Palette;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.sky.SkyDome;
import net.millida.core.hud.visual.sky.SkyFriends;
import net.millida.core.hud.visual.sky.SkyLook;
import net.millida.core.hud.visual.sky.SkyPresets;
import net.millida.core.hud.visual.sky.SkyTone;
import net.millida.core.hud.visual.world.SeasonAir;

public final class SkyEffects {
    static final int STARS_PER_STEP = 90;
    static final float SPEED_PER_STEP = 0.25f;
    static final float UNKNOWN_LIGHT = -1.0f;
    static final float CLOUD_LIFT = 0.35f;
    static final float CLOUD_TONE = 0.6f;
    static final float CLOUD_FADE = 0.55f;
    private static final SkyDome DOME = new SkyDome();
    private static final SkyLook LOOK = new SkyLook();
    private static final SkyFriends FRIENDS = new SkyFriends();
    private static final float[] OUT = new float[165888];
    private static volatile float vanillaLight = -1.0f;

    private SkyEffects() {
    }

    static ModuleState state() {
        return HudHooks.active("sky") ? HudHooks.state("sky") : null;
    }

    public static int tone(int rgb) {
        vanillaLight = SkyTone.luminance(rgb);
        ModuleState state = SkyEffects.state();
        if (state == null || !state.bool("tone")) {
            return rgb;
        }
        return SkyTone.toned(rgb, SkyPresets.base(state.text("style"), state.integer("color")), SkyEffects.night());
    }

    public static int clouds(int argb) {
        return SeasonAir.client().clouds(SkyEffects.toned(argb));
    }

    static int toned(int argb) {
        ModuleState state = SkyEffects.state();
        if (state == null || SkyEffects.classic(state.text("style"))) {
            return argb;
        }
        float dark = SkyEffects.night();
        if (dark <= 0.0f) {
            return argb;
        }
        int lifted = Palette.lerp(SkyPresets.base(state.text("style"), state.integer("color")) | 0xFF000000, -1, 0.35f);
        int toned = Palette.lerp(argb | 0xFF000000, lifted, 0.6f * dark);
        int alpha = Math.round((float)(argb >>> 24 & 0xFF) * (1.0f - 0.55f * dark));
        return alpha << 24 | toned & 0xFFFFFF;
    }

    static boolean classic(String style) {
        return "nebula".equals(style) || "aurora".equals(style) || "vortex".equals(style) || "galaxy".equals(style) || "clouds".equals(style) || "gradient".equals(style);
    }

    static float night() {
        float light = vanillaLight;
        return light < 0.0f ? 1.0f : SkyTone.night(light);
    }

    public static int build(long wall) {
        ModuleState state = SkyEffects.state();
        if (state == null || SeasonAir.client().hidesSky()) {
            DOME.reset();
            FRIENDS.reset();
            return 0;
        }
        SkyEffects.read(LOOK, state, SkyEffects.night());
        SkyEffects.LOOK.figures = FRIENDS.update(state.text("constellations"), SkyEffects.LOOK.friendStars, DOME, wall);
        int quads = DOME.build(LOOK, wall, FxScene.lowQuality());
        Glow.translucent(DOME.vertices(), quads, OUT);
        return quads;
    }

    public static float[] vertices() {
        return OUT;
    }

    static SkyLook read(SkyLook look, ModuleState state, float night) {
        String style = look.style = state.text("style");
        look.colors(SkyPresets.base(style, state.integer("color")), SkyPresets.accent(style, state.integer("color2")));
        look.strength = (float)state.integer("strength") / 100.0f;
        look.speed = (float)state.integer("speed") * 0.25f;
        look.stars = state.bool("stars") ? state.integer("starCount") * 90 : 0;
        look.meteors = state.bool("meteors");
        look.friendStars = state.bool("friendStar");
        look.dayKeep = (float)state.integer("day") / 100.0f;
        look.night = night;
        return look;
    }
}

