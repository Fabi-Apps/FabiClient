/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.Random;
import net.millida.core.cosmetics.EffectLoadout;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.WorldLook;
import net.millida.core.hud.fight.CritWatch;
import net.millida.core.hud.fight.KillStreak;
import net.millida.core.hud.fight.Weapons;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.visual.Aspect;
import net.millida.core.hud.visual.CombatWatch;
import net.millida.core.hud.visual.HandPose;
import net.millida.core.hud.visual.MenuBlur;
import net.millida.core.hud.visual.MotionBlur;
import net.millida.core.hud.visual.Palette;
import net.millida.core.hud.visual.VisualFrame;
import net.millida.core.hud.visual.air.AirEffects;
import net.millida.core.hud.visual.anim.TotemMotion;
import net.millida.core.hud.visual.cinema.Cinema;
import net.millida.core.hud.visual.fall.FallWatch;
import net.millida.core.hud.visual.fx.FxAmbient;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxFlare;
import net.millida.core.hud.visual.fx.FxImpacts;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPaint;
import net.millida.core.hud.visual.fx.FxRarity;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.FxWorld;
import net.millida.core.hud.visual.fx.kill.KillTitle;
import net.millida.core.hud.visual.fx.totem.TotemScenes;
import net.millida.core.hud.visual.impact.HitStop;
import net.millida.core.hud.visual.post.LowHealth;
import net.millida.core.hud.visual.post.PostFx;
import net.millida.core.hud.visual.scan.SonarEffects;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.hud.visual.sky.SkyEffects;
import net.millida.core.hud.visual.step.StepFx;
import net.millida.core.hud.visual.world.FogStyle;
import net.millida.core.hud.visual.world.SeasonAir;
import net.millida.core.hud.visual.world.WorldGlows;
import net.millida.core.hud.visual.world.WorldMotes;
import net.millida.core.rewind.KillCam;
import net.millida.core.sound.Ambience;
import net.millida.core.sound.AmbientSounds;
import net.millida.core.sound.EffectSounds;
import net.millida.core.sound.WeatherSounds;

public final class VisualEffects {
    static final double JUMP_SPEED = 0.2;
    static final double LAND_FALL = 0.6;
    static final int MOTES_PER_DENSITY = 14;
    static final double HIT_SKIN = 0.08;
    static final int CRIT_COUNT = 10;
    static final int CRIT_SPEED = 4;
    static final int SHIELD_SPARKS = -14224;
    static final int SHIELD_SIZE = 5;
    static final int SHIELD_COUNT = 18;
    static final int SHIELD_SPEED = 6;
    static final double MINING_REACH = 6.0;
    static final float EYE_SHARE = 0.9f;
    static final long AMBIENCE_EVERY_MS = 1500L;
    private static final VisualEffects CLIENT = new VisualEffects(FxScene.client());
    private static final float[] SWING = new float[7];
    private static final float[] PLACE = new float[7];
    private static final float[] OLD = new float[7];
    private static final MotionBlur BLUR = new MotionBlur();
    private static final MenuBlur MENU_BLUR = new MenuBlur();
    static final float SHIELD_DROP_PER_PERCENT = 0.01f;
    private final FxScene fx;
    private final CombatWatch combat = new CombatWatch();
    private final FxLook jumpLook = new FxLook();
    private final FxLook hitLook = new FxLook();
    private final FxLook killLook = new FxLook();
    private final FxLook pickupLook = new FxLook();
    private final FxLook totemLook = new FxLook();
    private final FxLook critLook = new FxLook();
    private final FxLook shieldLook = new FxLook();
    private long pickups = -1L;
    private final StepFx steps = new StepFx(new Random());
    private final StepFx.Look stepLook = new StepFx.Look();
    private final Ambience ambience = new Ambience(new Random());
    private final Ambience.Look ambienceLook = new Ambience.Look();
    private final FxFlare flare = new FxFlare(new Random());
    private long ambienceAt = Long.MIN_VALUE;
    private boolean wasDead;
    private boolean primed;
    private boolean thirdPerson;
    private double lastMotionY;
    private double lastFall;
    private double lastY;
    private WorldProbe surroundings;

    VisualEffects(FxScene scene) {
        this.fx = scene;
    }

    public static VisualEffects client() {
        return CLIENT;
    }

    public FxScene fx() {
        return this.fx;
    }

    public void surroundings(WorldProbe probe) {
        this.surroundings = probe;
    }

    public WorldProbe probe() {
        return this.surroundings;
    }

    public static boolean combatWanted() {
        return HudHooks.active("hit_particles") || HudHooks.active("kill_effect") || HudHooks.active("target_marker") || HudHooks.active("hit_sounds") || HudHooks.active("hit_stop") || HudHooks.active("crit_ring") || HudHooks.active("killcam") || SonarEffects.wantsHits();
    }

    public static boolean sightWanted() {
        return HudHooks.active("target_marker");
    }

    public int prepare(VisualFrame frame, long now) {
        VisualEffects.crits(frame, now);
        if (!frame.inWorld || !VisualEffects.combatWanted()) {
            this.combat.reset();
            return -1;
        }
        this.combat.swing(frame.swingStarted, frame.aimedId, now);
        return this.combat.watchedId();
    }

    private static void crits(VisualFrame frame, long now) {
        CritWatch crits = CritWatch.client();
        if (!frame.inWorld) {
            crits.reset();
            return;
        }
        Hud hud = HudHooks.hud();
        HudSnapshot game = hud == null ? null : hud.game();
        crits.tick(now, frame.swingStarted, frame.fallDistance, frame.inFluid, game != null && game.sprinting, game == null ? -1.0f : game.attackStrength);
    }

    public void tick(VisualFrame frame, long now) {
        this.fx.paused(frame.paused);
        FallWatch.client().observe(frame);
        long at = this.fx.advance(now);
        AirEffects.client().tick(frame, this.surroundings, now);
        PostFx.client().tick(frame, this.surroundings, now);
        if (!frame.inWorld) {
            this.fx.leave();
            SeasonAir.client().tick(0, now);
            WeatherSounds.client().tick(0, false, now);
            this.primed = false;
            this.combat.reset();
            return;
        }
        this.fx.player(frame.x, frame.y, frame.z, frame.height, at);
        this.thirdPerson = frame.thirdPerson;
        this.fx.falling(frame.fallDistance, frame.swingStarted);
        if (VisualEffects.combatWanted()) {
            this.combat.observe(frame.target, now);
            this.combat(frame, now);
        } else {
            this.fx.marker(null, false, 0.0, 0.0, 0.0, 0.0f, 0.0f);
        }
        this.trail(frame, at);
        this.swing(frame);
        this.pickups(frame);
        this.steps(frame, at);
        this.ambience(frame, now);
        this.killcam(now);
        this.aura(frame);
        this.jumps(frame);
        this.world();
        this.ambient(frame);
        this.weather(frame, now);
    }

    private void weather(VisualFrame frame, long now) {
        WorldLook.storm(frame.thunderLevel);
        boolean on = WorldLook.millidaLook();
        boolean overworld = AirEffects.client().overworld();
        int season = overworld ? WorldLook.season() : 0;
        SeasonAir.client().tick(season, now);
        int drawn = on ? season : 0;
        this.fx.weather(on ? this.surroundings : null, frame.rainLevel, frame.thunderLevel, on ? frame.falls : 0, frame.dayTime, drawn);
        WeatherSounds.client().tick(frame.paused ? 0 : drawn, this.fx.weatherSheltered(), now);
    }

    private void ambient(VisualFrame frame) {
        FxAmbient ambient = this.fx.ambient();
        ModuleState dust = VisualEffects.state("cave_dust");
        boolean bl = ambient.dust.on = dust != null;
        if (dust != null) {
            ambient.dust.density = dust.integer("density");
            ambient.dust.embers = dust.bool("embers");
        }
        ModuleState fireflies = VisualEffects.state("fireflies");
        boolean bl2 = ambient.fireflies.on = fireflies != null;
        if (fireflies != null) {
            ambient.fireflies.density = fireflies.integer("density");
            ambient.fireflies.nightOnly = fireflies.bool("nightOnly");
            ambient.fireflies.color = fireflies.integer("color");
        }
        ModuleState leaves = VisualEffects.state("falling_leaves");
        boolean bl3 = ambient.leaves.on = leaves != null;
        if (leaves != null) {
            ambient.leaves.density = leaves.integer("density");
            ambient.leaves.wind = leaves.integer("wind");
            ambient.leaves.biomeColor = leaves.bool("biomeColor");
        }
        ModuleState splashes = VisualEffects.state("water_splashes");
        boolean bl4 = ambient.splashes.on = splashes != null;
        if (splashes != null) {
            ambient.splashes.amount = splashes.integer("amount");
            ambient.splashes.ripples = splashes.bool("ripples");
            ambient.splashes.waterfalls = splashes.bool("waterfalls");
        }
        WorldGlows.read(ambient, frame);
        this.fx.ambient(this.surroundings, frame.dayTime, frame.raining);
    }

    private void combat(VisualFrame frame, long now) {
        ModuleState marker;
        VisualFrame.Target target = frame.target;
        if (this.combat.hit()) {
            ModuleState hit = VisualEffects.state("hit_particles");
            if (hit != null) {
                VisualEffects.read(this.hitLook, hit);
                this.hitLook.count = hit.integer("count");
                this.hitLook.speed = hit.integer("speed");
                double towardX = frame.x - target.x;
                double towardZ = frame.z - target.z;
                double flat = Math.sqrt(towardX * towardX + towardZ * towardZ);
                double skin = flat > 0.001 && FxImpacts.owns(this.hitLook) ? Math.min(flat * 0.5, (double)target.width * 0.5 + 0.08) / flat : 0.0;
                this.fx.hit(this.hitLook, target.x + towardX * skin, target.y + (double)target.height * 0.6, target.z + towardZ * skin, hit.bool("fall"));
                this.fx.mace(this.hitLook, hit.text("mace"), target.x, target.y, target.z, target.height);
            }
            this.fx.markerHit();
            SonarEffects.hit();
            this.sound("hit");
            this.crit(frame, now);
        }
        if (this.combat.shieldDown()) {
            this.shieldBreak(frame);
        }
        if (this.combat.kill()) {
            ModuleState kill = VisualEffects.state("kill_effect");
            if (kill != null && (!kill.bool("playersOnly") || target.player)) {
                VisualEffects.read(this.killLook, kill);
                String shown = EffectLoadout.style(EffectLoadout.Kind.KILL_EFFECT, this.killLook.style);
                if (shown != null) {
                    this.killLook.style = shown;
                    this.killLook.entity = this.combat.watchedId();
                    this.killLook.player = target.player;
                    this.killLook.fall = kill.text("fall");
                    this.fx.kill(this.killLook, target.x, target.y, target.z, target.height);
                    KillTitle.show(shown, this.killLook.pick(0.0f, this.fx.now()), System.currentTimeMillis());
                }
            }
            this.sound("kill");
            this.hitStop(target, now);
            ModuleState cam = VisualEffects.state("killcam");
            if (cam != null && cam.bool("kills") && (!cam.bool("playersOnly") || target.player)) {
                KillCam.client().moment(now, false, cam.integer("before"), cam.integer("after"));
            }
        }
        if ((marker = VisualEffects.state("target_marker")) == null) {
            this.fx.marker(null, false, 0.0, 0.0, 0.0, 0.0f, 0.0f);
            return;
        }
        FxLook look = VisualEffects.read(this.fx.markerLook, marker);
        look.speed = marker.integer("speed");
        look.count = marker.integer("points");
        look.redHit = marker.bool("redOnHit");
        look.texture = marker.text("texture");
        this.fx.marker(look, this.combat.marked(target, now), target.x, target.y, target.z, target.width, target.height);
    }

    private void crit(VisualFrame frame, long now) {
        ModuleState state = VisualEffects.state("crit_ring");
        if (state == null || !CritWatch.client().crit(now)) {
            return;
        }
        if (state.bool("ring")) {
            this.critLook.set("neon", state.text("colorMode"), state.integer("color"), state.integer("color2"));
            this.critLook.size = state.integer("size");
            this.critLook.glow = (float)state.integer("glow") / 100.0f;
            this.critLook.count = 10;
            this.critLook.speed = 4;
            this.strike(this.critLook, frame, false);
        }
        EffectSounds.hit(state.text("critSound"), (float)state.integer("volume") / 100.0f);
    }

    private void shieldBreak(VisualFrame frame) {
        HudSnapshot game;
        ModuleState state = VisualEffects.state("crit_ring");
        Hud hud = HudHooks.hud();
        HudSnapshot hudSnapshot = game = hud == null ? null : hud.game();
        if (state == null || !state.bool("shield") || game == null || game.mainHand == null || !Weapons.isAxe(game.mainHand.id)) {
            return;
        }
        this.shieldLook.set("spark", "solid", -14224, -14224);
        this.shieldLook.size = 5;
        this.shieldLook.glow = (float)state.integer("glow") / 100.0f;
        this.shieldLook.count = 18;
        this.shieldLook.speed = 6;
        this.strike(this.shieldLook, frame, false);
        this.shieldLook.set("flash", "solid", -1, -1);
        this.strike(this.shieldLook, frame, false);
        EffectSounds.hit(state.text("shieldSound"), (float)state.integer("volume") / 100.0f);
    }

    private void strike(FxLook look, VisualFrame frame, boolean fall) {
        VisualFrame.Target target = frame.target;
        double towardX = frame.x - target.x;
        double towardZ = frame.z - target.z;
        double flat = Math.sqrt(towardX * towardX + towardZ * towardZ);
        double skin = flat > 0.001 && FxImpacts.owns(look) ? Math.min(flat * 0.5, (double)target.width * 0.5 + 0.08) / flat : 0.0;
        this.fx.hit(look, target.x + towardX * skin, target.y + (double)target.height * 0.6, target.z + towardZ * skin, fall);
    }

    private void hitStop(VisualFrame.Target target, long now) {
        ModuleState state = VisualEffects.state("hit_stop");
        if (state == null || state.bool("playersOnly") && !target.player) {
            return;
        }
        HitStop.client().trigger(now, state.integer("duration"), (float)state.integer("strength") / 100.0f, (float)state.integer("flash") / 100.0f);
    }

    private void swing(VisualFrame frame) {
        int tail;
        int head;
        HudSnapshot game;
        ModuleState state = VisualEffects.state("swing_trail");
        if (state == null || !frame.swingStarted || !frame.thirdPerson && !state.bool("firstPerson")) {
            return;
        }
        Hud hud = HudHooks.hud();
        HudSnapshot hudSnapshot = game = hud == null ? null : hud.game();
        if (game == null || game.mainHand == null || VisualEffects.miningBlock(frame, game)) {
            return;
        }
        HudSnapshot.Item held = game.mainHand;
        if (state.bool("weaponsOnly") && !Weapons.isWeapon(held.id)) {
            return;
        }
        long at = this.fx.now();
        if ("own".equals(state.text("source"))) {
            String mode = state.text("colorMode");
            head = FxColor.pick(mode, state.integer("color"), state.integer("color2"), 0.0f, at);
            tail = FxColor.pick(mode, state.integer("color"), state.integer("color2"), 1.0f, at);
        } else {
            tail = head = FxRarity.color(FxRarity.tierOf(held.rarity, held.enchanted, held.id));
        }
        this.fx.swing().start(at, frame.x, frame.y + (double)(frame.height * 0.9f), frame.z, game.yaw, game.pitch, false, state.integer("life"), head, tail, (float)state.integer("opacity") / 100.0f, (float)state.integer("width") / 5.0f, (float)state.integer("glow") / 100.0f);
    }

    static boolean miningBlock(VisualFrame frame, HudSnapshot game) {
        return frame.aimedId == -1 && game.surfaceDistance > 0.0 && game.surfaceDistance <= 6.0;
    }

    private void trail(VisualFrame frame, long at) {
        ModuleState state = VisualEffects.state("trails");
        if (state == null) {
            this.fx.trail(null, "full", false, at);
            return;
        }
        FxLook look = VisualEffects.read(this.fx.trailLook, state);
        look.size = state.integer("width");
        look.length = state.integer("length");
        look.count = state.integer("density");
        look.opacity = (float)state.integer("opacity") / 100.0f;
        look.sparks = state.bool("sparks");
        FxPaint tail = FxPaint.of(EffectLoadout.worn(EffectLoadout.Kind.WAKE_TRAIL));
        if (tail != null) {
            look.set(tail.style, "solid", tail.first, tail.second);
            look.glow = Math.max(look.glow, 0.6f);
            look.sparks = true;
        }
        this.fx.trail(look, state.text("height"), frame.thirdPerson || state.bool("firstPerson"), at);
    }

    private void pickups(VisualFrame frame) {
        Hud hud = HudHooks.hud();
        long seen = hud == null ? -1L : hud.pickups().gains();
        boolean fresh = this.pickups >= 0L && seen > this.pickups;
        this.pickups = seen;
        if (fresh) {
            this.rare(frame, hud.pickups().lastId());
        }
        ModuleState state = VisualEffects.state("pickup_burst");
        if (!fresh || state == null || !frame.thirdPerson && !state.bool("firstPerson")) {
            return;
        }
        this.fx.pickup(VisualEffects.read(this.pickupLook, state), frame.x, frame.y, frame.z, frame.height);
    }

    private void rare(VisualFrame frame, String id) {
        ModuleState state = VisualEffects.state("rare_flare");
        if (state == null || !frame.thirdPerson && !state.bool("firstPerson")) {
            return;
        }
        int tier = FxFlare.tier(id, state.bool("armour"));
        if (!(tier >= FxFlare.minTier(state.text("from")) || state.bool("armour") && FxFlare.armour(id))) {
            return;
        }
        float size = 0.6f + (float)state.integer("size") * 0.1f;
        this.flare.burst(this.fx.pool(), this.fx.limit(), Math.max(tier, 1), frame.x, frame.y, frame.z, frame.height, size, (float)state.integer("glow") / 100.0f, this.fx.now());
        String sound = state.text("sound");
        if (!"none".equals(sound)) {
            EffectSounds.kill(sound, (float)state.integer("volume") / 100.0f);
        }
    }

    private void steps(VisualFrame frame, long at) {
        ModuleState state = VisualEffects.state("step_effects");
        if (state == null) {
            this.steps.reset();
            return;
        }
        this.stepLook.amount = state.integer("amount");
        this.stepLook.walking = state.bool("walking");
        this.stepLook.sparks = state.bool("sparks");
        this.stepLook.splashes = state.bool("splashes");
        this.steps.tick(this.fx.pool(), this.fx.limit(), this.surroundings, this.stepLook, frame.x, frame.y, frame.z, frame.onGround, frame.sprinting, frame.swimming || frame.inFluid && !this.stepLook.splashes, at);
    }

    private void ambience(VisualFrame frame, long now) {
        ModuleState state = VisualEffects.state("ambient_sounds");
        if (state == null || !AmbientSounds.available()) {
            this.ambience.reset();
            this.ambienceAt = Long.MIN_VALUE;
            return;
        }
        if (frame.paused) {
            return;
        }
        if (this.ambienceAt != Long.MIN_VALUE && now - this.ambienceAt < 1500L) {
            return;
        }
        this.ambienceAt = now;
        this.ambienceLook.wind = state.bool("wind");
        this.ambienceLook.birds = state.bool("birds");
        this.ambienceLook.crickets = state.bool("crickets");
        this.ambienceLook.drips = state.bool("drips");
        this.ambienceLook.volume = (float)state.integer("volume") / 100.0f;
        this.ambienceLook.rate = (float)state.integer("rate") / 100.0f;
        Ambience.Call call = this.ambience.next(this.surroundings, this.ambienceLook, frame.x, frame.y, frame.z, frame.dayTime, frame.raining, frame.inFluid, now);
        if (call != null) {
            AmbientSounds.play(call.id, call.x, call.y, call.z, call.volume, call.pitch);
        }
    }

    private void killcam(long now) {
        boolean dead;
        ModuleState state = VisualEffects.state("killcam");
        if (state == null) {
            this.wasDead = false;
            KillCam.client().reset();
            return;
        }
        Hud hud = HudHooks.hud();
        HudSnapshot game = hud == null ? null : hud.game();
        boolean bl = dead = game != null && game.inWorld && game.health <= 0.0f;
        if (dead && !this.wasDead && state.bool("deaths")) {
            KillCam.client().moment(now, true, state.integer("before"), state.integer("after"));
        }
        this.wasDead = dead;
        KillCam.client().tick(now);
    }

    public static boolean hidesTotemParticles() {
        ModuleState state = VisualEffects.state("totem_animation");
        return state != null && state.bool("burst") && TotemScenes.ownParticles(state.text("burstStyle"));
    }

    public void totemPopped(long wall) {
        ModuleState state = VisualEffects.state("totem_animation");
        if (state == null) {
            return;
        }
        TotemMotion.start(wall);
        TotemScenes.sound(state.text("sound"), 1.0f);
        if (state.bool("burst")) {
            VisualEffects.read((FxLook)this.totemLook, (ModuleState)state).style = state.text("burstStyle");
            this.fx.totem(this.totemLook, this.thirdPerson);
        }
    }

    private void aura(VisualFrame frame) {
        ModuleState state = VisualEffects.state("aura");
        if (state == null) {
            this.fx.aura(null, false, frame.bodyYaw);
            return;
        }
        FxLook look = VisualEffects.read(this.fx.auraLook, state);
        String shown = EffectLoadout.style(EffectLoadout.Kind.AURA, look.style);
        if (shown == null) {
            this.fx.aura(null, false, frame.bodyYaw);
            return;
        }
        look.style = shown;
        look.count = state.integer("count");
        look.speed = state.integer("speed");
        this.fx.aura(look, frame.thirdPerson || state.bool("firstPerson"), frame.bodyYaw);
    }

    private void jumps(VisualFrame frame) {
        boolean jumped = this.primed && !frame.inFluid && frame.jumpKey && frame.motionY > 0.2 && this.lastMotionY <= 0.05;
        boolean landed = this.primed && !frame.inFluid && this.lastFall > 0.6 && frame.fallDistance <= 0.0;
        double floor = jumped ? Math.min(frame.y, this.lastY) : frame.y;
        this.primed = true;
        this.lastMotionY = frame.motionY;
        this.lastFall = frame.fallDistance;
        this.lastY = frame.y;
        ModuleState state = VisualEffects.state("jump_circles");
        if (!(state != null && (jumped && state.bool("onJump") || landed && state.bool("onLand")))) {
            return;
        }
        FxLook look = VisualEffects.read(this.jumpLook, state);
        look.life = state.integer("life");
        FxPaint circle = FxPaint.of(EffectLoadout.worn(EffectLoadout.Kind.JUMP_CIRCLE));
        if (circle != null) {
            look.set(circle.style, "solid", circle.first, circle.second);
        }
        this.fx.jumpCircle(look, frame.x, floor, frame.z, state.integer("points"));
    }

    private void world() {
        ModuleState state = VisualEffects.state("world_particles");
        if (state == null) {
            this.fx.world(null, "snow", 0.0f, 0);
            return;
        }
        String mode = state.text("mode");
        FxLook look = this.fx.worldLook;
        if (state.bool("ownColor")) {
            look.set(mode, state.text("colorMode"), state.integer("color"), state.integer("color2"));
        } else {
            look.set(mode, "gradient", FxWorld.defaultColor(mode), FxWorld.defaultColor2(mode));
        }
        look.size = state.integer("size");
        look.speed = state.integer("speed");
        look.glow = (float)state.integer("glow") / 100.0f;
        look.turbulence = WorldMotes.turbulence(state.text("turbulence"));
        look.blend = WorldMotes.blend(state.text("blend"));
        this.fx.world(look, mode, state.integer("radius"), state.integer("density") * 14);
    }

    private static FxLook read(FxLook look, ModuleState state) {
        look.set(state.text("style"), state.text("colorMode"), state.integer("color"), state.integer("color2"));
        look.size = state.integer("size");
        look.glow = (float)state.integer("glow") / 100.0f;
        return look;
    }

    private void sound(String which) {
        ModuleState state = VisualEffects.state("hit_sounds");
        if (state == null) {
            return;
        }
        float volume = (float)state.integer("volume") / 100.0f;
        if ("kill".equals(which)) {
            float pitch = 1.0f;
            if (state.bool("streakPitch")) {
                int run = KillStreak.sound().kill(System.currentTimeMillis(), (long)state.integer("streakSeconds") * 1000L);
                pitch = KillStreak.pitch(run);
            }
            EffectSounds.kill(state.text(which), volume, pitch);
        } else {
            float pitch = 1.0f;
            Hud hud = HudHooks.hud();
            if (state.bool("comboPitch") && hud != null) {
                pitch = KillStreak.pitch(Math.max(1, hud.tracker().combo()));
            }
            EffectSounds.hit(state.text(which), volume, pitch);
        }
    }

    static ModuleState state(String id) {
        return HudHooks.active(id) ? HudHooks.state(id) : null;
    }

    public static float blurKeep(float yaw, float pitch) {
        if (!HudHooks.active("motion_blur")) {
            return 0.0f;
        }
        return BLUR.keep(HudHooks.integer("motion_blur", "strength", 4), yaw, pitch, System.nanoTime());
    }

    public static int colorSaturation() {
        int own = HudHooks.active("color_saturation") ? HudHooks.integer("color_saturation", "saturation", 100) : 100;
        float fade = Cinema.desaturation(System.currentTimeMillis());
        float grey = LowHealth.grey();
        float kept = (1.0f - Math.max(0.0f, fade)) * (1.0f - grey);
        return kept >= 1.0f ? own : Math.round((float)own * kept);
    }

    public static int colorContrast() {
        return HudHooks.active("color_saturation") ? HudHooks.integer("color_saturation", "contrast", 100) : 100;
    }

    public static void menuBackdrop() {
        MENU_BLUR.backdrop(System.nanoTime());
    }

    public static float menuBlur(boolean open, boolean container, boolean own) {
        if (!HudHooks.active("menu_blur")) {
            return 0.0f;
        }
        long now = System.nanoTime();
        boolean wanted = MENU_BLUR.wanted(open, container, own, HudHooks.bool("menu_blur", "inventory"), now);
        return MENU_BLUR.radius(HudHooks.integer("menu_blur", "strength", 50), wanted, now);
    }

    public static float aspectStretch(int width, int height) {
        ModuleState state = VisualEffects.state("aspect_ratio");
        return state == null ? 1.0f : Aspect.stretch(width, height, state.text("ratio"));
    }

    public static boolean hideWaterOverlay() {
        ModuleState state = VisualEffects.state("no_fluid_overlay");
        return state != null && state.bool("water");
    }

    public static int sky(int vanilla) {
        AirEffects.client().skyColor(vanilla);
        int rgb = SeasonAir.client().sky(SkyEffects.tone(vanilla));
        ModuleState state = VisualEffects.state("atmosphere");
        if (state == null || !state.bool("sky")) {
            return rgb;
        }
        return Palette.lerp(rgb | 0xFF000000, state.integer("skyColor"), (float)state.integer("skyStrength") / 100.0f) & 0xFFFFFF;
    }

    public static int fog(int rgb) {
        return AirEffects.client().fog(VisualEffects.atmosphereFog(SeasonAir.client().fog(rgb)));
    }

    private static int atmosphereFog(int rgb) {
        ModuleState state = VisualEffects.state("atmosphere");
        if (state == null || !state.bool("fog")) {
            return rgb;
        }
        String style = state.text("fogStyle");
        int target = FogStyle.target(style, state.integer("fogColor"), state.integer("fogColor2"), System.currentTimeMillis());
        return Palette.lerp(rgb | 0xFF000000, target, FogStyle.strength(style, (float)state.integer("fogStrength") / 100.0f)) & 0xFFFFFF;
    }

    public static float fogStart(float start) {
        return SeasonAir.client().fogStart(start * VisualEffects.fogStart());
    }

    public static float fogEnd(float end) {
        return SeasonAir.client().fogEnd(end * VisualEffects.fogDistance());
    }

    public static int sunrise(int argb) {
        return SeasonAir.client().sunrise(argb);
    }

    public static float fogStart() {
        ModuleState state = VisualEffects.state("atmosphere");
        float tinted = state == null || !state.bool("fog") ? 1.0f : FogStyle.start(state.text("fogStyle"), (float)state.integer("fogStrength") / 100.0f);
        return VisualEffects.fogDistance() * tinted * SeasonAir.client().start();
    }

    public static float fogDistance() {
        ModuleState state = VisualEffects.state("atmosphere");
        return PlayTweaks.fogScale((state == null ? 1.0f : Math.min(1.0f, (float)state.integer("fogDistance") / 100.0f) * (state.bool("fog") ? FogStyle.distance(state.text("fogStyle")) : 1.0f)) * AirEffects.client().fogDistance() * SeasonAir.client().distance());
    }

    public static float[] swing(float progress, boolean right) {
        ModuleState state = VisualEffects.state("custom_hand");
        if (state == null || "vanilla".equals(state.text("swing"))) {
            return null;
        }
        HandPose.swing(state.text("swing"), progress, right ? 1 : -1, SWING);
        return SWING;
    }

    public static float[] place(boolean right) {
        ModuleState state = VisualEffects.state("custom_hand");
        if (state == null) {
            return null;
        }
        HandPose.place(state, right ? 1 : -1, PLACE);
        return PLACE;
    }

    public static int swingTicks(int vanillaTicks) {
        ModuleState state = VisualEffects.state("custom_hand");
        return state == null ? vanillaTicks : HandPose.swingTicks(vanillaTicks, state.integer("swingSpeed"));
    }

    public static float[] swordBlock(boolean right, boolean useHeld) {
        if (!(useHeld && HudHooks.active("old_animations") && HudHooks.bool("old_animations", "block"))) {
            return null;
        }
        HandPose.swordBlock(right ? 1 : -1, OLD);
        return OLD;
    }

    public static float[] useSwing(float progress, boolean right) {
        if (progress <= 0.0f || !HudHooks.active("old_animations") || !HudHooks.bool("old_animations", "swing")) {
            return null;
        }
        HandPose.useSwing(progress, right ? 1 : -1, OLD);
        return OLD;
    }

    public static float shieldDrop() {
        return HudHooks.active("low_shield") ? (float)HudHooks.integer("low_shield", "height", 20) * 0.01f : 0.0f;
    }

    public static boolean noEquip() {
        ModuleState state = VisualEffects.state("custom_hand");
        return state != null && state.bool("noEquip");
    }
}

