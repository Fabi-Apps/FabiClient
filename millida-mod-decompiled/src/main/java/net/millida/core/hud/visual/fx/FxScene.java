/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.Glow;
import net.millida.core.hud.visual.fx.FxAmbient;
import net.millida.core.hud.visual.fx.FxAura;
import net.millida.core.hud.visual.fx.FxBlast;
import net.millida.core.hud.visual.fx.FxBursts;
import net.millida.core.hud.visual.fx.FxContrails;
import net.millida.core.hud.visual.fx.FxDebris;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxGround;
import net.millida.core.hud.visual.fx.FxImpacts;
import net.millida.core.hud.visual.fx.FxJumps;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMarker;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxPath;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.FxShots;
import net.millida.core.hud.visual.fx.FxSwing;
import net.millida.core.hud.visual.fx.FxTrail;
import net.millida.core.hud.visual.fx.FxWeather;
import net.millida.core.hud.visual.fx.FxWorld;
import net.millida.core.hud.visual.fx.totem.TotemScenes;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.social.graffiti.SprayBoard;

public final class FxScene {
    public static final int POOL = 1024;
    public static final int POOL_LOW = 320;
    public static final int QUADS = 6144;
    public static final int QUADS_LOW = 1792;
    static final int RIBBON_POINTS = 160;
    static final float LOD_DISTANCE = 20.0f;
    static final float LOD_DISTANCE_LOW = 10.0f;
    static final long MAX_STEP_MS = 250L;
    static final int TICK_MS = 50;
    static final float EYE_SHARE = 0.9f;
    private static final FxScene CLIENT = new FxScene();
    private static volatile boolean lowQuality;
    private final Random random = new Random();
    private final FxPool pool = new FxPool(1024);
    private final FxMesh mesh = new FxMesh(6144);
    private final float[] translucent = new float[221184];
    private final FxRibbon ribbon = new FxRibbon(160);
    private final FxTrail trail = new FxTrail();
    private final FxMarker marker = new FxMarker();
    private final FxWorld world = new FxWorld(this.random);
    private final FxBursts bursts = new FxBursts(this.random);
    private final FxJumps jumps = new FxJumps(this.random);
    private final FxImpacts impacts = new FxImpacts(this.random);
    private final FxAura aura = new FxAura();
    private final FxAmbient ambient = new FxAmbient(this.random);
    private final FxWeather weather = new FxWeather(this.random);
    private final FxContrails contrails = new FxContrails();
    private final FxSwing swing = new FxSwing();
    private final FxBlast blast = new FxBlast(this.random);
    private final FxDebris debris = new FxDebris();
    private final FxPath path = new FxPath();
    private final TotemScenes totems = new TotemScenes();
    private float bodyYaw;
    private float contrailShare = 1.0f;
    public final FxLook trailLook = new FxLook();
    public final FxLook markerLook = new FxLook();
    public final FxLook worldLook = new FxLook();
    public final FxLook auraLook = new FxLook();
    private boolean inWorld;
    private boolean paused;
    private long clock;
    private long lastWall;
    private boolean trailOn;
    private boolean trailShown;
    private String trailHeight = "full";
    private boolean markerOn;
    private boolean worldOn;
    private boolean auraOn;
    private String worldMode = "snow";
    private float worldRadius = 12.0f;
    private int worldCount;
    private float bodyHeight = 1.8f;
    private double prevX;
    private double prevY;
    private double prevZ;
    private double curX;
    private double curY;
    private double curZ;
    private long curAt;
    private boolean placed;

    public static FxScene client() {
        return CLIENT;
    }

    public static void lowQuality(boolean low) {
        lowQuality = low;
    }

    public static boolean lowQuality() {
        return lowQuality;
    }

    public long advance(long wall) {
        if (this.lastWall != 0L && wall > this.lastWall && !this.paused) {
            this.clock += Math.min(250L, wall - this.lastWall);
        }
        this.lastWall = wall;
        return this.clock;
    }

    public long now() {
        return this.clock;
    }

    public void paused(boolean value) {
        this.paused = value;
    }

    public void leave() {
        this.inWorld = false;
        this.placed = false;
        this.pool.clear();
        this.trail.reset();
        this.marker.reset();
        this.world.reset();
        this.aura.reset();
        this.ambient.reset();
        this.weather.reset();
        this.contrails.reset();
        this.swing.reset();
        this.debris.clear();
        this.impacts.reset();
        FxShots.client().reset();
        FxGround.client().clear();
        SprayBoard.client().clear();
        this.trailOn = false;
        this.markerOn = false;
        this.worldOn = false;
        this.auraOn = false;
    }

    public void player(double x, double y, double z, float height, long now) {
        this.inWorld = true;
        this.bodyHeight = height;
        if (!this.placed || Math.abs(x - this.curX) + Math.abs(z - this.curZ) > 8.0) {
            this.prevX = x;
            this.prevY = y;
            this.prevZ = z;
        } else {
            this.prevX = this.curX;
            this.prevY = this.curY;
            this.prevZ = this.curZ;
        }
        this.curX = x;
        this.curY = y;
        this.curZ = z;
        this.curAt = now;
        this.placed = true;
    }

    public void trail(FxLook look, String height, boolean shown, long now) {
        boolean bl = this.trailOn = look != null;
        if (!this.trailOn) {
            this.trail.reset();
            return;
        }
        this.trailHeight = height;
        this.trailShown = shown;
        if (look.is("dash")) {
            this.trailOn = false;
            this.trail.reset();
            if (shown) {
                this.bursts.dash(this.pool, this.limit(), look, this.prevX, this.prevY, this.prevZ, this.curX, this.curY, this.curZ, this.bodyHeight, "feet".equals(height), this.clock);
            }
            return;
        }
        this.trail.tick(this.curX, this.curY, this.curZ, this.bodyHeight, now);
    }

    public void jumpCircle(FxLook look, double x, double y, double z, int sparkles) {
        if (FxJumps.owns(look)) {
            this.jumps.spawn(this.pool, this.limit(), look, x, y, z, sparkles, this.clock);
            return;
        }
        this.bursts.jumpCircle(this.pool, this.limit(), look, x, y, z, sparkles, this.clock);
    }

    public void hit(FxLook look, double x, double y, double z, boolean fall) {
        this.bursts.facing((float)(x - this.curX), (float)(y - this.curY - (double)(this.bodyHeight * 0.9f)), (float)(z - this.curZ));
        if (FxImpacts.owns(look)) {
            this.impacts.hit(this.pool, this.limit(), look, x, y, z, (float)(x - this.curX), (float)(y - this.curY - (double)(this.bodyHeight * 0.9f)), (float)(z - this.curZ), this.clock);
            return;
        }
        this.bursts.hit(this.pool, this.limit(), look, x, y, z, fall, this.clock);
    }

    public void falling(double fallDistance, boolean swing) {
        this.impacts.falling(fallDistance, swing, this.clock);
    }

    public void mace(FxLook look, String mode, double x, double y, double z, float height) {
        if (mode == null || "off".equals(mode) || !FxImpacts.maceHeld()) {
            return;
        }
        double power = this.impacts.smash(this.clock);
        if (power > 0.0) {
            this.impacts.mace(this.pool, this.limit(), look, mode, x, y, z, height, power, this.clock);
        }
    }

    public void kill(FxLook look, double x, double y, double z, float height) {
        this.bursts.facing((float)(x - this.curX), (float)(y + (double)height * 0.5 - this.curY - (double)(this.bodyHeight * 0.9f)), (float)(z - this.curZ));
        this.bursts.kill(this.pool, this.limit(), look, x, y, z, height, this.clock);
    }

    public void pickup(FxLook look, double x, double y, double z, float height) {
        this.bursts.pickup(this.pool, this.limit(), look, x, y, z, height, this.clock);
    }

    public void totem(FxLook look) {
        this.totem(look, true);
    }

    public void totem(FxLook look, boolean thirdPerson) {
        this.totems.view(thirdPerson);
        if (this.placed && !this.totems.play(this.pool, this.limit(), look, this.curX, this.curY, this.curZ, this.bodyHeight, this.bodyYaw, this.random, this.clock)) {
            this.bursts.totem(this.pool, this.limit(), look, this.curX, this.curY, this.curZ, this.bodyHeight, this.clock);
        }
    }

    public void markerHit() {
        this.marker.hit(this.clock);
    }

    public void marker(FxLook look, boolean show, double x, double y, double z, float width, float height) {
        boolean bl = this.markerOn = look != null;
        if (!this.markerOn) {
            this.marker.reset();
            return;
        }
        this.marker.tick(show, x, y, z, width, height, this.clock);
    }

    public void world(FxLook look, String mode, float radius, int count) {
        boolean bl = this.worldOn = look != null;
        if (!this.worldOn) {
            this.world.reset();
            return;
        }
        this.worldMode = mode;
        this.worldRadius = radius;
        this.worldCount = count;
    }

    public void aura(FxLook look, boolean shown, float bodyYaw) {
        this.bodyYaw = bodyYaw;
        this.aura.facing(bodyYaw);
        boolean bl = this.auraOn = look != null && shown;
        if (!this.auraOn) {
            this.aura.reset();
        }
    }

    public FxAmbient ambient() {
        return this.ambient;
    }

    public void ambient(WorldProbe probe, long dayTime, boolean raining) {
        this.ambient.tick(probe, this.pool, this.limit(), this.curX, this.curY, this.curZ, this.bodyHeight, dayTime, raining, this.clock, lowQuality);
    }

    public void weather(WorldProbe probe, float rain, float thunder, int falls, long dayTime) {
        this.weather(probe, rain, thunder, falls, dayTime, 0);
    }

    public void weather(WorldProbe probe, float rain, float thunder, int falls, long dayTime, int season) {
        this.weather.tick(probe, this.curX, this.curY, this.curZ, rain, thunder, falls, dayTime, lowQuality, season);
    }

    public boolean weatherSheltered() {
        return this.weather.sheltered();
    }

    public void strike(double side) {
        this.weather.strike(side);
    }

    public FxContrails contrails() {
        return this.contrails;
    }

    public FxSwing swing() {
        return this.swing;
    }

    public FxPath path() {
        return this.path;
    }

    public FxDebris debris() {
        return this.debris;
    }

    public void contrailShare(float share) {
        this.contrailShare = share;
    }

    public int blast(FxBlast.Look look, double x, double y, double z, float radius) {
        return this.blast.spawn(this.pool, this.limit(), look, x, y, z, radius, this.clock);
    }

    public boolean chunk(double centreX, double centreY, double centreZ, float radius, double fromX, double fromY, double fromZ, float u0, float v0, float u1, float v1, int tint, int light) {
        return this.blast.chunk(this.debris, centreX, centreY, centreZ, radius, fromX, fromY, fromZ, u0, v0, u1, v1, tint, light, this.clock);
    }

    public int limit() {
        return lowQuality ? 320 : 1024;
    }

    public FxPool pool() {
        return this.pool;
    }

    FxMesh mesh() {
        return this.mesh;
    }

    public boolean idle() {
        return this.idle(System.currentTimeMillis());
    }

    boolean idle(long wall) {
        return !this.inWorld || this.pool.size() == 0 && !this.path.showing(wall) && !this.trailOn && !this.worldOn && !this.auraOn && (!this.markerOn || !this.marker.showing()) && !this.ambient.showing() && !this.weather.showing() && !this.contrails.showing(this.clock) && !this.swing.showing(this.clock);
    }

    public int build(double cameraX, double cameraY, double cameraZ, float yaw, float pitch, long wall) {
        return this.build(cameraX, cameraY, cameraZ, yaw, pitch, wall, -1.0f);
    }

    public int build(double cameraX, double cameraY, double cameraZ, float yaw, float pitch, long wall, float partialTick) {
        float partial;
        boolean halos;
        long now = this.advance(wall);
        this.pool.expire(now);
        boolean low = lowQuality;
        this.mesh.begin(cameraX, cameraY, cameraZ, yaw, pitch, low ? 1792 : 6144);
        this.path.refresh(cameraX, cameraY, cameraZ, yaw, pitch, wall);
        if (this.idle(wall)) {
            return 0;
        }
        boolean bl = halos = !low;
        if (this.worldOn) {
            partial = FxEase.clamp((float)(now - this.curAt) / 50.0f);
            this.world.draw(this.mesh, this.ribbon, this.worldLook, this.worldMode, this.prevX + (this.curX - this.prevX) * (double)partial, this.prevY + (this.curY - this.prevY) * (double)partial, this.prevZ + (this.curZ - this.prevZ) * (double)partial, this.worldRadius, low ? this.worldCount / 2 : this.worldCount, now, halos);
        }
        if (this.auraOn) {
            partial = FxEase.clamp((float)(now - this.curAt) / 50.0f);
            this.aura.draw(this.mesh, this.ribbon, this.auraLook, this.prevX + (this.curX - this.prevX) * (double)partial, this.prevY + (this.curY - this.prevY) * (double)partial, this.prevZ + (this.curZ - this.prevZ) * (double)partial, this.bodyHeight, now, halos);
        }
        if (this.trailOn && this.trailShown) {
            this.trail.draw(this.mesh, this.ribbon, this.trailLook, this.trailHeight, now, partialTick, halos);
        }
        if (this.markerOn) {
            this.marker.draw(this.mesh, this.ribbon, this.markerLook, now, halos);
        }
        this.ambient.draw(this.mesh, now, halos);
        this.contrails.draw(this.mesh, this.ribbon, now, this.contrailShare);
        this.swing.draw(this.mesh, this.ribbon, now, this.contrailShare, halos);
        if (this.weather.showing()) {
            partial = FxEase.clamp((float)(now - this.curAt) / 50.0f);
            float perSecond = 20.0f;
            this.weather.draw(this.mesh, this.pool, FxAmbient.budget(this.limit()), this.prevX + (this.curX - this.prevX) * (double)partial, this.prevY + (this.curY - this.prevY) * (double)partial, this.prevZ + (this.curZ - this.prevZ) * (double)partial, (float)(this.curX - this.prevX) * perSecond, (float)(this.curZ - this.prevZ) * perSecond, now, halos);
        }
        this.path.draw(this.mesh, this.ribbon, wall, halos);
        this.pool.draw(this.mesh, now, halos, low ? 10.0f : 20.0f);
        return this.mesh.quads();
    }

    public int quads() {
        return this.mesh.quads();
    }

    public float[] vertices() {
        return this.mesh.vertices();
    }

    public float[] translucentVertices() {
        Glow.translucent(this.mesh.vertices(), this.mesh.quads(), this.translucent);
        return this.translucent;
    }
}

