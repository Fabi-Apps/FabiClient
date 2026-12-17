/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.post;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualFrame;
import net.millida.core.hud.visual.air.ShaderPacks;
import net.millida.core.hud.visual.air.SunPath;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.post.ColorFilter;
import net.millida.core.hud.visual.post.FilmLook;
import net.millida.core.hud.visual.post.PostLook;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class PostFx {
    public static final int MATRIX = 0;
    public static final int OFFSET = 9;
    public static final int VIGNETTE = 12;
    public static final int GRAIN = 13;
    public static final int BLOOM = 14;
    public static final int THRESHOLD = 15;
    public static final int TOON = 16;
    public static final int DOF = 17;
    public static final int DOF_FAR_ONLY = 18;
    public static final int SHARPEN = 19;
    public static final int RAIN = 20;
    public static final int FROST = 21;
    public static final int HEAT = 22;
    public static final int SECONDS = 23;
    public static final int ASPECT = 24;
    public static final int QUALITY = 25;
    public static final int NEAR = 26;
    public static final int FOCUS_ZONE = 27;
    public static final int FOCUS_FOLLOW = 28;
    public static final int CHROMA = 29;
    public static final int VALUES = 30;
    public static final int TEXELS = 32;
    public static final String LOOK = "look";
    public static final String LOOK_STRENGTH = "lookStrength";
    public static final int DEFAULT_LOOK_STRENGTH = 90;
    public static final String SHARPEN_OPTION = "sharpen";
    public static final String BLOOM_OPTION = "bloom";
    public static final String BLOOM_STRENGTH = "bloomStrength";
    public static final String TOON_OPTION = "toon";
    public static final String DOF_OPTION = "dof";
    public static final String DOF_STRENGTH = "dofStrength";
    public static final String DOF_ZONE = "dofFocus";
    public static final String DROPS_OPTION = "drops";
    public static final String OFF = "off";
    public static final String BLOOM_SOFT = "soft";
    public static final String BLOOM_BRIGHT = "bright";
    public static final String TOON_OUTLINE = "outline";
    public static final String TOON_CARTOON = "cartoon";
    public static final String DOF_FAR = "far";
    public static final String DOF_FOCUS = "focus";
    public static final String DROPS_WEATHER = "weather";
    public static final int DEFAULT_SHARPEN = 40;
    public static final int DEFAULT_BLOOM_STRENGTH = 50;
    public static final int DEFAULT_DOF_STRENGTH = 70;
    public static final int DEFAULT_DOF_ZONE = 40;
    static final float NEAR_PLANE = 0.05f;
    static final float FADE_SECONDS = 0.35f;
    static final float FOCUS_SECONDS = 0.2f;
    static final float ZONE_MIN = 0.02f;
    static final float ZONE_MAX = 0.45f;
    static final float LOOK_SECONDS = 2.5f;
    static final float PICKED_LOOK_SECONDS = 0.4f;
    static final float WEATHER_SECONDS = 1.5f;
    static final float MAX_STEP_SECONDS = 0.25f;
    static final float SOFT_THRESHOLD = 0.75f;
    static final float BRIGHT_THRESHOLD = 0.66f;
    static final float SOFT_SCALE = 1.0f;
    static final float BRIGHT_SCALE = 1.6f;
    static final float FROST_BASE = 0.35f;
    static final float HEAT_SCALE = 0.6f;
    static final float CARTOON_SHARE = 0.6f;
    static final float SETTLED = 0.004f;
    static final long BIOME_EVERY_MS = 500L;
    static final long SECONDS_PERIOD_MS = 3600000L;
    static final float[] CARTOON_DAY = new float[]{1.25f, 0.45f, 0.03f, 1.1f, 0.02f, 0.01f, 0.0f, 0.1f, 0.0f, 1.05f};
    static final float[] CARTOON_NIGHT = new float[]{1.05f, -0.85f, -0.05f, 1.1f, 0.0f, 0.02f, 0.06f, 0.2f, 0.0f, 1.0f};
    private static final float[] NEUTRAL_LOOK = PostFx.neutralLook();
    private static final PostFx CLIENT = new PostFx(ShaderPacks.client(), EffectBudget.client());
    private final ShaderPacks packs;
    private final EffectBudget budget;
    private final float[] lookTarget = new float[10];
    private final float[] lookNow = new float[10];
    private final float[] scratch = new float[10];
    private boolean inWorld;
    private boolean underwater;
    private boolean rainsHere;
    private float rainLevel;
    private long dayTime = -1L;
    private String biome = "";
    private long biomeAt = Long.MIN_VALUE;
    private boolean primed;
    private long lastNanos;
    private float sharpen;
    private float bloom;
    private float toon;
    private float dof;
    private float rain;
    private float frost;
    private float heat;
    private float filmChroma;
    private float filmGrain;
    private float filmVignette;
    private float filter;
    private String filterMode = "off";
    private float lookSeconds = 0.4f;

    PostFx(ShaderPacks packs, EffectBudget budget) {
        this.packs = packs;
        this.budget = budget;
        PostLook.neutral(this.lookNow);
    }

    private static float[] neutralLook() {
        float[] look = new float[10];
        PostLook.neutral(look);
        return look;
    }

    public static PostFx client() {
        return CLIENT;
    }

    public void tick(VisualFrame frame, WorldProbe probe, long now) {
        this.inWorld = frame.inWorld;
        if (!this.inWorld) {
            this.biome = "";
            this.biomeAt = Long.MIN_VALUE;
            this.rainsHere = false;
            return;
        }
        this.dayTime = frame.dayTime;
        this.rainLevel = frame.rainLevel;
        this.underwater = frame.inFluid;
        if (probe == null || !PostFx.wanted()) {
            this.rainsHere = false;
            return;
        }
        int x = PostFx.floor(frame.x);
        int y = PostFx.floor(frame.y + (double)frame.height);
        int z = PostFx.floor(frame.z);
        if (this.biomeAt == Long.MIN_VALUE || now < this.biomeAt || now - this.biomeAt >= 500L) {
            this.biomeAt = now;
            String seen = probe.biome(x, y, z);
            this.biome = seen == null ? "" : seen;
            this.rainsHere = frame.raining && probe.rainsAt(x, y, z);
        }
    }

    static boolean wanted() {
        return HudHooks.active("color_saturation") || HudHooks.active("graphics") || HudHooks.active("film_look") || HudHooks.active("color_filter");
    }

    public boolean prepare(float aspect, long wall, long nanos, float[] out) {
        boolean any;
        float rainTarget;
        for (int i = 0; i < 30; ++i) {
            out[i] = 0.0f;
        }
        if (!this.inWorld) {
            this.settle();
            return false;
        }
        float step = this.step(nanos);
        boolean pack = this.packs.active(wall);
        ModuleState graphics = !pack && HudHooks.active("graphics") ? HudHooks.state("graphics") : null;
        int quality = graphics == null ? 0 : this.budget.quality(this.budget.slot("graphics"), wall);
        boolean decorative = quality > 0;
        this.look(pack, graphics, decorative);
        String bloomMode = graphics == null ? OFF : graphics.text(BLOOM_OPTION);
        float bloomTarget = 0.0f;
        float threshold = 0.75f;
        if (decorative && !OFF.equals(bloomMode) && !bloomMode.isEmpty()) {
            boolean bright = BLOOM_BRIGHT.equals(bloomMode);
            bloomTarget = (float)graphics.integer(BLOOM_STRENGTH) / 100.0f * (bright ? 1.6f : 1.0f);
            threshold = bright ? 0.66f : 0.75f;
        }
        String toonMode = graphics == null ? OFF : graphics.text(TOON_OPTION);
        float toonTarget = decorative && PostFx.isOn(toonMode) ? 1.0f : 0.0f;
        String dofMode = graphics == null ? OFF : graphics.text(DOF_OPTION);
        float dofTarget = decorative && PostFx.isOn(dofMode) ? (float)graphics.integer(DOF_STRENGTH) / 100.0f : 0.0f;
        float focusZone = graphics == null ? 0.0f : 0.02f + 0.42999998f * PostFx.clamp01((float)graphics.integer(DOF_ZONE) / 100.0f);
        float sharpenTarget = graphics == null ? 0.0f : (float)graphics.integer(SHARPEN_OPTION) / 100.0f;
        boolean drops = decorative && !this.underwater && graphics != null && DROPS_WEATHER.equals(graphics.text(DROPS_OPTION));
        float daylight = SunPath.daylight(this.dayTime);
        boolean frozen = PostLook.frozen(this.biome);
        float f = rainTarget = drops && this.rainsHere && !frozen ? PostFx.clamp01(this.rainLevel) : 0.0f;
        float frostTarget = drops && frozen ? 0.35f + 0.65f * (this.rainsHere ? PostFx.clamp01(this.rainLevel) : 0.0f) : 0.0f;
        float heatTarget = drops && PostLook.hot(this.biome) && !this.rainsHere ? 0.6f * daylight : 0.0f;
        float fade = PostFx.follow(step, 0.35f);
        float weather = PostFx.follow(step, 1.5f);
        this.sharpen += (sharpenTarget - this.sharpen) * fade;
        this.bloom += (bloomTarget - this.bloom) * fade;
        this.toon += (toonTarget - this.toon) * fade;
        this.dof += (dofTarget - this.dof) * fade;
        this.rain += (rainTarget - this.rain) * weather;
        this.frost += (frostTarget - this.frost) * weather;
        this.heat += (heatTarget - this.heat) * weather;
        PostLook.mix(this.lookNow, this.lookTarget, PostFx.follow(step, this.lookSeconds), this.lookNow);
        this.film(fade);
        boolean graded = !PostFx.neutral(this.lookNow) || this.filter > 0.004f;
        boolean bl = any = graded || this.filmChroma > 0.004f || this.filmGrain > 0.004f || this.filmVignette > 0.004f || this.sharpen > 0.004f || this.bloom > 0.004f || this.toon > 0.004f || this.dof > 0.004f || this.rain > 0.004f || this.frost > 0.004f || this.heat > 0.004f;
        if (!any) {
            return false;
        }
        PostLook.matrix(this.lookNow, out, 0);
        if (this.filter > 0.004f) {
            ColorFilter.apply(this.filterMode, this.filter, out, 0);
        }
        out[12] = Math.max(this.lookNow[7], PostFx.settled(this.filmVignette));
        out[13] = Math.max(this.lookNow[8], PostFx.settled(this.filmGrain));
        out[29] = PostFx.settled(this.filmChroma);
        out[14] = PostFx.settled(this.bloom);
        out[15] = threshold;
        out[16] = PostFx.settled(this.toon);
        out[17] = PostFx.settled(this.dof);
        out[18] = DOF_FAR.equals(dofMode) ? 1.0f : 0.0f;
        out[19] = PostFx.settled(this.sharpen);
        out[20] = PostFx.settled(this.rain);
        out[21] = PostFx.settled(this.frost);
        out[22] = PostFx.settled(this.heat);
        out[23] = PostFx.seconds(wall);
        out[24] = aspect > 0.0f ? aspect : 1.0f;
        out[25] = Math.max(1, quality);
        out[26] = 0.05f;
        out[27] = focusZone;
        out[28] = step <= 0.0f ? 1.0f : PostFx.follow(step, 0.2f);
        return true;
    }

    public boolean wantsDepth() {
        if (this.toon > 0.004f || this.dof > 0.004f) {
            return true;
        }
        if (!HudHooks.active("graphics")) {
            return false;
        }
        ModuleState graphics = HudHooks.state("graphics");
        return graphics != null && (PostFx.isOn(graphics.text(TOON_OPTION)) || PostFx.isOn(graphics.text(DOF_OPTION)));
    }

    public static boolean bloom(float[] values) {
        return values[14] > 0.0f;
    }

    private void look(boolean pack, ModuleState graphics, boolean decorative) {
        ModuleState colour;
        PostLook.neutral(this.lookTarget);
        this.lookSeconds = 0.4f;
        if (pack) {
            return;
        }
        ModuleState moduleState = colour = HudHooks.active("color_saturation") ? HudHooks.state("color_saturation") : null;
        if (colour != null) {
            String id = colour.text(LOOK);
            if ("auto".equals(id)) {
                this.lookSeconds = 2.5f;
                PostLook.world(this.biome, SunPath.daylight(this.dayTime), SunPath.twilight(this.dayTime), this.scratch);
            } else {
                PostLook.fixed(id, this.scratch);
            }
            PostLook.mixInto(this.lookTarget, this.scratch, (float)colour.integer(LOOK_STRENGTH) / 100.0f);
        }
        if (graphics != null && decorative && TOON_CARTOON.equals(graphics.text(TOON_OPTION))) {
            PostLook.mix(CARTOON_NIGHT, CARTOON_DAY, SunPath.daylight(this.dayTime), this.scratch);
            PostLook.mixInto(this.lookTarget, this.scratch, 0.6f);
        }
    }

    private void film(float fade) {
        ModuleState film = HudHooks.active("film_look") ? HudHooks.state("film_look") : null;
        int strength = film == null ? 0 : film.integer("strength");
        float chromaTarget = film != null && film.bool("chroma") ? FilmLook.chroma(strength) : 0.0f;
        float grainTarget = film != null && film.bool("grain") ? FilmLook.grain(strength) : 0.0f;
        float vignetteTarget = film != null && film.bool("vignette") ? FilmLook.vignette(strength) : 0.0f;
        this.filmChroma += (chromaTarget - this.filmChroma) * fade;
        this.filmGrain += (grainTarget - this.filmGrain) * fade;
        this.filmVignette += (vignetteTarget - this.filmVignette) * fade;
        ModuleState colour = HudHooks.active("color_filter") ? HudHooks.state("color_filter") : null;
        float target = 0.0f;
        if (colour != null && ColorFilter.known(colour.text("mode"))) {
            this.filterMode = colour.text("mode");
            target = (float)Math.max(0, Math.min(100, colour.integer("strength"))) / 100.0f;
        }
        this.filter += (target - this.filter) * fade;
    }

    private float step(long nanos) {
        if (!this.primed || nanos <= this.lastNanos) {
            this.primed = true;
            this.lastNanos = nanos;
            return 0.0f;
        }
        float seconds = Math.min(0.25f, (float)(nanos - this.lastNanos) / 1.0E9f);
        this.lastNanos = nanos;
        return seconds;
    }

    private void settle() {
        this.primed = false;
        this.sharpen = 0.0f;
        this.bloom = 0.0f;
        this.toon = 0.0f;
        this.dof = 0.0f;
        this.rain = 0.0f;
        this.frost = 0.0f;
        this.heat = 0.0f;
        this.filmChroma = 0.0f;
        this.filmGrain = 0.0f;
        this.filmVignette = 0.0f;
        this.filter = 0.0f;
        PostLook.neutral(this.lookNow);
    }

    static float follow(float seconds, float timeConstant) {
        return seconds <= 0.0f ? 0.0f : 1.0f - (float)Math.exp(-seconds / timeConstant);
    }

    static boolean neutral(float[] look) {
        for (int i = 0; i < 10; ++i) {
            if (!(Math.abs(look[i] - NEUTRAL_LOOK[i]) > 0.004f)) continue;
            return false;
        }
        return true;
    }

    static float seconds(long wall) {
        long wrapped = wall % 3600000L;
        return (float)(wrapped < 0L ? wrapped + 3600000L : wrapped) / 1000.0f;
    }

    private static boolean isOn(String mode) {
        return mode != null && !mode.isEmpty() && !OFF.equals(mode);
    }

    private static float settled(float value) {
        return value > 0.004f ? value : 0.0f;
    }

    private static float clamp01(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    private static int floor(double value) {
        int truncated = (int)value;
        return value < (double)truncated ? truncated - 1 : truncated;
    }
}

