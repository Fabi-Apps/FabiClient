/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualFrame;
import net.millida.core.hud.visual.air.AirAtlas;
import net.millida.core.hud.visual.air.AirMesh;
import net.millida.core.hud.visual.air.BiomeFog;
import net.millida.core.hud.visual.air.CloudLayer;
import net.millida.core.hud.visual.air.CloudShadows;
import net.millida.core.hud.visual.air.PrintTrail;
import net.millida.core.hud.visual.air.RayPass;
import net.millida.core.hud.visual.air.ShaderPacks;
import net.millida.core.hud.visual.air.SunPath;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.post.FilmLook;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.hud.visual.world.SeasonAir;

public final class AirEffects {
    static final long BIOME_EVERY_MS = 500L;
    static final long CLOUDS_GAP_MS = 1000L;
    static final float CLOUDS_FADE_IN_MS = 1500.0f;
    static final int DEFAULT_SKY = 7907327;
    private static final AirEffects CLIENT = new AirEffects();
    private final PrintTrail prints = new PrintTrail();
    private final PrintTrail.Look printLook = new PrintTrail.Look();
    private final AirMesh printMesh = new AirMesh(256);
    private final AirMesh shadowMesh = new AirMesh(1024);
    private final CloudShadows shadows = new CloudShadows();
    private final CloudShadows.Look shadowLook = new CloudShadows.Look();
    private final CloudLayer clouds = new CloudLayer();
    private final CloudLayer.Look cloudLook = new CloudLayer.Look();
    private final AirMesh cloudMesh = new AirMesh(720);
    private final BiomeFog fog = new BiomeFog();
    private final RayPass rays = new RayPass();
    private final RayPass.Look rayLook = new RayPass.Look();
    private final ShaderPacks packs;
    private final EffectBudget budget;
    private long dayTime = -1L;
    private float rain;
    private boolean underwater;
    private boolean overworld = true;
    private boolean fogPrimed;
    private float fogStrength;
    private long biomeAt = Long.MIN_VALUE;
    private long cloudsDrawnAt = Long.MIN_VALUE;
    private long cloudsShownSince = Long.MIN_VALUE;
    private volatile int skyColor = 7907327;
    private final Callable<Boolean> cloudsProvided = HudHooks.whenProvided("visual.clouds");
    private final Callable<Boolean> shadowsProvided = HudHooks.whenProvided("visual.cloud_shadows");

    AirEffects(ShaderPacks packs, EffectBudget budget) {
        this.packs = packs;
        this.budget = budget;
    }

    private AirEffects() {
        this(ShaderPacks.client(), EffectBudget.client());
    }

    public static AirEffects client() {
        return CLIENT;
    }

    public void tick(VisualFrame frame, WorldProbe probe, long now) {
        if (!frame.inWorld) {
            this.prints.clear();
            this.clouds.reset();
            this.shadows.clear();
            this.fog.clear();
            this.fog.snap();
            this.fogPrimed = false;
            this.biomeAt = Long.MIN_VALUE;
            this.dayTime = -1L;
            return;
        }
        this.dayTime = frame.dayTime;
        this.rain = frame.rainLevel;
        this.underwater = frame.inFluid;
        this.biome(frame, probe, now);
        this.footprints(frame, probe, now);
        this.shadows(frame, probe, now);
    }

    private void shadows(VisualFrame frame, WorldProbe probe, long now) {
        if (!this.shadowsWanted(now)) {
            this.shadows.clear();
            return;
        }
        this.shadows.sample(probe, frame.x, frame.z, now);
    }

    private boolean shadowsWanted(long now) {
        ModuleState state = AirEffects.state("clouds_fog");
        return state != null && state.bool("clouds") && state.bool("shadows") && this.overworld && !this.packs.active(now) && AirEffects.provided(this.shadowsProvided);
    }

    private void biome(VisualFrame frame, WorldProbe probe, long now) {
        boolean wanted;
        ModuleState state = AirEffects.state("clouds_fog");
        boolean bl = wanted = state != null && state.bool("fog") && !this.packs.active(now);
        if (wanted) {
            this.fogStrength = (float)state.integer("fogStrength") / 100.0f;
        }
        if (probe != null && (this.biomeAt == Long.MIN_VALUE || now < this.biomeAt || now - this.biomeAt >= 500L)) {
            this.biomeAt = now;
            String biome = probe.biome(AirEffects.floor(frame.x), AirEffects.floor(frame.y + 1.0), AirEffects.floor(frame.z));
            this.overworld = BiomeFog.overworld(biome);
            if (wanted) {
                this.fog.observe(biome);
            }
        }
        if (!wanted) {
            this.fog.clear();
        }
        if (!this.fogPrimed && wanted && probe != null) {
            this.fog.snap();
            this.fogPrimed = true;
        }
        this.fog.settle(now);
    }

    private void footprints(VisualFrame frame, WorldProbe probe, long now) {
        ModuleState state = AirEffects.state("footprints");
        if (state == null) {
            this.prints.clear();
            return;
        }
        this.printLook.others = state.bool("others");
        this.printLook.grass = state.bool("grass");
        this.printLook.lifeMs = (long)state.integer("life") * 1000L;
        this.printLook.depth = (float)state.integer("depth") / 100.0f;
        EffectBudget.Slot slot = this.budget.slot("footprints");
        boolean placing = this.budget.quality(slot, now) > 0;
        this.prints.tick(probe, frame.x, frame.y, frame.z, this.printLook, placing, now);
    }

    public int buildPrints(double cameraX, double cameraY, double cameraZ, long wall) {
        return this.buildFootprints(cameraX, cameraY, cameraZ, wall);
    }

    public int buildShadows(double cameraX, double cameraY, double cameraZ, long wall) {
        if (!this.shadowsWanted(wall)) {
            return 0;
        }
        ModuleState state = AirEffects.state("clouds_fog");
        this.shadowMesh.begin();
        this.shadowLook.strength = (float)state.integer("shadowStrength") / 100.0f;
        this.shadowLook.base = state.integer("height");
        this.shadowLook.amount = (float)state.integer("amount") / 100.0f;
        this.shadowLook.rain = this.rain;
        this.shadowLook.dayTime = this.dayTime;
        this.shadows.build(this.shadowMesh, this.clouds, cameraX, cameraY, cameraZ, this.shadowLook);
        return this.shadowMesh.quads();
    }

    public float[] shadowVertices() {
        return this.shadowMesh.vertices();
    }

    private int buildFootprints(double cameraX, double cameraY, double cameraZ, long wall) {
        if (AirEffects.state("footprints") == null || this.prints.count() == 0) {
            return 0;
        }
        EffectBudget.Slot slot = this.budget.slot("footprints");
        float share = this.budget.share(slot, wall);
        if (share <= 0.0f) {
            return 0;
        }
        long started = System.nanoTime();
        int quads = this.prints.build(this.printMesh, cameraX, cameraY, cameraZ, this.printLook, SunPath.daylight(this.dayTime), share, wall);
        slot.spent(System.nanoTime() - started, wall);
        return quads;
    }

    public float[] printVertices() {
        return this.printMesh.vertices();
    }

    public int buildClouds(double cameraX, double cameraY, double cameraZ, float yaw, float pitch, long wall) {
        ModuleState state = AirEffects.state("clouds_fog");
        if (state == null || !state.bool("clouds") || !this.overworld || this.packs.active(wall) || SeasonAir.client().hidesSky()) {
            this.clouds.reset();
            return 0;
        }
        EffectBudget.Slot slot = this.budget.slot("clouds_fog");
        int quality = this.budget.quality(slot, wall);
        if (quality == 0) {
            return 0;
        }
        long started = System.nanoTime();
        this.cloudLook.amount = (float)state.integer("amount") / 100.0f;
        this.cloudLook.base = state.integer("height");
        this.cloudLook.wind = state.integer("wind");
        this.cloudLook.dayTime = this.dayTime;
        this.cloudLook.rain = this.rain;
        this.cloudLook.sky = this.skyColor;
        if (this.cloudsDrawnAt == Long.MIN_VALUE || wall < this.cloudsDrawnAt || wall - this.cloudsDrawnAt > 1000L) {
            this.cloudsShownSince = wall;
        }
        this.cloudLook.opacity = AirEffects.fadeIn(wall - this.cloudsShownSince) * (1.0f - SeasonAir.client().veil());
        this.clouds.advance(wall, this.cloudLook.wind);
        int quads = this.clouds.build(this.cloudMesh, cameraX, cameraY, cameraZ, yaw, pitch, this.cloudLook, quality);
        this.cloudsDrawnAt = wall;
        slot.spent(System.nanoTime() - started, wall);
        return quads;
    }

    public float[] cloudVertices() {
        return this.cloudMesh.vertices();
    }

    public boolean replacesVanillaClouds(long wall) {
        ModuleState state = AirEffects.state("clouds_fog");
        return AirEffects.hidesVanilla(state != null, state != null && state.bool("clouds"), AirEffects.provided(this.cloudsProvided), this.packs.active(wall));
    }

    static boolean hidesVanilla(boolean moduleOn, boolean cloudsOn, boolean ownClouds, boolean shaderPack) {
        return moduleOn && cloudsOn && ownClouds && !shaderPack;
    }

    static float fadeIn(long shownMs) {
        return SunPath.smooth(0.0f, 1.0f, (float)shownMs / 1500.0f);
    }

    public void skyColor(int rgb) {
        this.skyColor = rgb & 0xFFFFFF;
    }

    private static boolean provided(Callable<Boolean> capability) {
        try {
            return Boolean.TRUE.equals(capability.call());
        }
        catch (Exception unknown) {
            return false;
        }
    }

    public int fog(int rgb) {
        return this.fog.apply(rgb, this.fogStrength);
    }

    public float fogDistance() {
        return this.fog.distance(this.fogStrength);
    }

    public boolean overworld() {
        return this.overworld;
    }

    public boolean rays(float[] view, float[] projection, float aspect, boolean overworldLevel, long wall, float[] out) {
        boolean flare;
        ModuleState state = AirEffects.state("sun_rays");
        ModuleState film = AirEffects.state("film_look");
        boolean bl = flare = film != null && film.bool("flare");
        if (state == null && !flare || this.packs.active(wall)) {
            return false;
        }
        EffectBudget.Slot slot = this.budget.slot("sun_rays");
        int quality = this.budget.quality(slot, wall);
        long started = System.nanoTime();
        this.rayLook.strength = state == null ? 0.0f : (float)state.integer("strength") / 100.0f;
        this.rayLook.halo = state != null && state.bool("halo");
        boolean bl2 = this.rayLook.moon = state != null && state.bool("moon");
        if (flare) {
            this.rayLook.strength = Math.max(this.rayLook.strength, (float)FilmLook.rays(film.integer("strength")) / 100.0f);
            this.rayLook.halo = true;
        }
        this.rayLook.dayTime = this.dayTime;
        this.rayLook.rain = this.rain;
        this.rayLook.underwater = this.underwater;
        this.rayLook.overworld = overworldLevel && this.overworld;
        boolean drawn = this.rays.prepare(view, projection, aspect, this.rayLook, quality, out);
        slot.spent(System.nanoTime() - started, wall);
        return drawn;
    }

    public static int[] atlas() {
        return AirAtlas.pixels();
    }

    private static ModuleState state(String id) {
        return HudHooks.active(id) ? HudHooks.state(id) : null;
    }

    private static int floor(double value) {
        return (int)Math.floor(value);
    }
}

