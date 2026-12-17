/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.play.CommandGuard;
import net.millida.core.hud.play.FarParticles;
import net.millida.core.i18n.Lang;

public final class PlayTweaks {
    public static final String[] SOUND_CATEGORIES = new String[]{"music", "record", "weather", "block", "hostile", "neutral", "player", "ambient", "voice"};
    static final int HOTBAR = 9;
    static final double FOG_FREE = 64.0;
    private static final CommandGuard GUARD = new CommandGuard();
    private static double particleCredit;
    private static final FarParticles FAR_PARTICLES;
    public static final int KIND_OTHER = 0;
    public static final int KIND_ARMOR_STAND = 1;
    public static final int KIND_FRAME = 2;
    public static final int KIND_ITEM = 3;
    public static final int KIND_ORB = 4;
    public static final int KIND_FALLING = 5;
    public static final int KIND_STUCK_ARROW = 6;
    static final long SPEED_REFRESH_NANOS = 50000000L;
    private static volatile Speed speed;
    private static volatile long speedAt;

    private PlayTweaks() {
    }

    private static ModuleState on(String moduleId) {
        Hud hud = HudHooks.hud();
        return hud != null && hud.active(moduleId) ? hud.state(moduleId) : null;
    }

    public static String commandNotice(String line, long now) {
        ModuleState state = PlayTweaks.on("command_safe");
        CommandGuard.Kind kind = CommandGuard.kind(line);
        if (state == null || kind == null || !state.bool(kind.option)) {
            return null;
        }
        int seconds = state.integer("window");
        if (GUARD.confirmed(line, now, (long)seconds * 1000L)) {
            return null;
        }
        return Lang.tr("chat.command_guard", CommandGuard.root(line), seconds);
    }

    public static boolean hidesName(boolean own) {
        ModuleState state = PlayTweaks.on("streamer_mode");
        return state != null && state.bool(own ? "ownName" : "otherNames");
    }

    public static boolean streamerHides(Hud hud, String option) {
        return hud != null && hud.active("streamer_mode") && hud.state("streamer_mode").bool(option);
    }

    public static float soundVolume(String category) {
        ModuleState state = PlayTweaks.on("sound_controller");
        if (state == null || category == null) {
            return 1.0f;
        }
        for (String known : SOUND_CATEGORIES) {
            if (!known.equals(category)) continue;
            return (float)state.integer(known) / 100.0f;
        }
        return 1.0f;
    }

    public static boolean keepParticle() {
        ModuleState state = PlayTweaks.on("optimization");
        if (state == null) {
            return true;
        }
        int share = state.integer("particles");
        if (share >= 100) {
            return true;
        }
        return PlayTweaks.spendParticle(share);
    }

    private static synchronized boolean spendParticle(int share) {
        if ((particleCredit += (double)share / 100.0) >= 1.0) {
            particleCredit -= 1.0;
            return true;
        }
        return false;
    }

    public static boolean entityHidden(boolean player, double distanceSquared) {
        ModuleState state = PlayTweaks.on("optimization");
        if (state == null || !state.bool("limitEntities") || player && state.bool("keepPlayers")) {
            return false;
        }
        double limit = state.integer("entityDistance");
        return distanceSquared > limit * limit;
    }

    static Speed speed() {
        Speed fresh;
        long now = System.nanoTime();
        if (now - speedAt < 50000000L) {
            return speed;
        }
        speed = fresh = new Speed(PlayTweaks.on("optimization"), PlayTweaks.on("culling"), PlayTweaks.on("light_entities"));
        speedAt = now;
        return fresh;
    }

    public static void speedChanged() {
        speedAt = -4611686018427387904L;
    }

    public static boolean lightHidden(int kind, boolean hologram, double distanceSquared) {
        if (kind == 0) {
            return false;
        }
        Speed now = PlayTweaks.speed();
        if (!now.light) {
            return false;
        }
        switch (kind) {
            case 1: {
                return !hologram && now.stands;
            }
            case 2: {
                return now.frames && distanceSquared > now.framesSquared;
            }
            case 3: {
                return now.items && distanceSquared > now.itemsSquared;
            }
            case 4: {
                return now.orbs;
            }
            case 5: {
                return now.falling;
            }
            case 6: {
                return now.arrows;
            }
        }
        return false;
    }

    public static boolean cullsEntity(boolean player) {
        Speed now = PlayTweaks.speed();
        return now.cullEntities && (!player || now.cullPlayers);
    }

    public static boolean cullsBlockEntities() {
        return PlayTweaks.speed().cullBlocks;
    }

    public static boolean blockEntityHidden(double distanceSquared) {
        Speed now = PlayTweaks.speed();
        return now.blockLimit && distanceSquared > now.blockLimitSquared;
    }

    public static boolean texturesStill() {
        return PlayTweaks.speed().still;
    }

    public static boolean singleItems() {
        return PlayTweaks.speed().single;
    }

    public static boolean hidesFoliage() {
        return PlayTweaks.speed().foliage;
    }

    public static boolean hidesFoliageNow() {
        return PlayTweaks.speed.foliage;
    }

    public static boolean smoothChunks() {
        return PlayTweaks.speed().smoothChunks;
    }

    public static boolean hidesSkulls() {
        return PlayTweaks.speed().skulls;
    }

    public static boolean hidesPortals() {
        return PlayTweaks.speed().portals;
    }

    public static boolean noBreakParticles() {
        return PlayTweaks.speed().breakParticles;
    }

    public static boolean simpleParticles() {
        return PlayTweaks.speed().simpleParticles;
    }

    public static boolean hidesBodyArrows() {
        return PlayTweaks.speed().bodyArrows;
    }

    public static boolean mobNameHidden(double distanceSquared) {
        Speed now = PlayTweaks.speed();
        return now.mobNames && distanceSquared > now.mobNamesSquared;
    }

    public static boolean farMobSimplified(double distanceSquared) {
        Speed now = PlayTweaks.speed();
        return now.farMobs && distanceSquared > now.farMobsSquared;
    }

    public static boolean farPlayerSimplified(double distanceSquared) {
        Speed now = PlayTweaks.speed();
        return now.farPlayers && distanceSquared > now.farPlayersSquared;
    }

    public static boolean restingItemsSkipped() {
        return PlayTweaks.speed().restingItems;
    }

    public static boolean keepFarParticle(double distanceSquared) {
        return !PlayTweaks.speed().thinParticles || FAR_PARTICLES.keep(distanceSquared);
    }

    public static boolean offscreenHologramsCulled() {
        return PlayTweaks.speed().holograms;
    }

    public static boolean spawnerMobHidden(double distanceSquared) {
        Speed now = PlayTweaks.speed();
        return now.spawnerMobs && distanceSquared > now.spawnerMobsSquared;
    }

    public static boolean fogRemoved() {
        ModuleState state = PlayTweaks.on("optimization");
        return state != null && state.bool("noFog");
    }

    public static float fogScale(float scale) {
        return PlayTweaks.fogRemoved() ? 64.0f : scale;
    }

    public static boolean slotLocked(int slot) {
        ModuleState state = PlayTweaks.on("lock_slot");
        return state != null && slot >= 0 && slot < 9 && state.bool(PlayTweaks.slotOption(slot));
    }

    public static String slotOption(int slot) {
        return "slot" + (slot + 1);
    }

    public static long respawnDelayMillis() {
        ModuleState state = PlayTweaks.on("auto_respawn");
        return state == null ? -1L : (long)state.integer("delay") * 1000L;
    }

    public static boolean particleChanger() {
        return PlayTweaks.on("particle_changer") != null;
    }

    public static int particleBursts() {
        ModuleState state = PlayTweaks.on("particle_changer");
        return state == null ? 0 : state.integer("multiplier");
    }

    public static boolean sharpnessAlways() {
        ModuleState state = PlayTweaks.on("particle_changer");
        return state != null && state.bool("sharpness");
    }

    public static boolean critsAlways() {
        ModuleState state = PlayTweaks.on("particle_changer");
        return state != null && state.bool("crits");
    }

    static {
        FAR_PARTICLES = new FarParticles();
        speed = Speed.OFF;
        speedAt = -4611686018427387904L;
    }

    static final class Speed {
        static final Speed OFF = new Speed(null, null, null);
        final boolean blockLimit;
        final double blockLimitSquared;
        final boolean still;
        final boolean single;
        final boolean cullEntities;
        final boolean cullPlayers;
        final boolean cullBlocks;
        final boolean light;
        final boolean stands;
        final boolean frames;
        final double framesSquared;
        final boolean items;
        final double itemsSquared;
        final boolean orbs;
        final boolean falling;
        final boolean arrows;
        final boolean foliage;
        final boolean smoothChunks;
        final boolean skulls;
        final boolean portals;
        final boolean breakParticles;
        final boolean simpleParticles;
        final boolean bodyArrows;
        final boolean mobNames;
        final double mobNamesSquared;
        final boolean farMobs;
        final double farMobsSquared;
        final boolean farPlayers;
        final double farPlayersSquared;
        final boolean restingItems;
        final boolean thinParticles;
        final boolean holograms;
        final boolean spawnerMobs;
        final double spawnerMobsSquared;

        Speed(ModuleState speed, ModuleState culling, ModuleState lightOn) {
            this.blockLimit = speed != null && speed.bool("limitBlockEntities");
            this.blockLimitSquared = speed == null ? 0.0 : Speed.square(speed.integer("blockEntityDistance"));
            this.still = speed != null && speed.bool("staticTextures");
            this.single = speed != null && speed.bool("singleItems");
            this.cullEntities = culling != null && culling.bool("entities");
            this.cullPlayers = culling != null && culling.bool("players");
            this.cullBlocks = culling != null && culling.bool("blockEntities");
            this.light = lightOn != null;
            this.stands = this.light && lightOn.bool("armorStands");
            this.frames = this.light && lightOn.bool("frames");
            this.framesSquared = this.light ? Speed.square(lightOn.integer("framesDistance")) : 0.0;
            this.items = this.light && lightOn.bool("items");
            this.itemsSquared = this.light ? Speed.square(lightOn.integer("itemsDistance")) : 0.0;
            this.orbs = this.light && lightOn.bool("orbs");
            this.falling = this.light && lightOn.bool("falling");
            this.arrows = this.light && lightOn.bool("arrows");
            this.foliage = speed != null && speed.bool("hideFoliage");
            this.smoothChunks = speed != null && speed.bool("smoothChunks");
            this.skulls = speed != null && speed.bool("hideSkulls");
            this.portals = speed != null && speed.bool("hidePortals");
            this.breakParticles = speed != null && speed.bool("noBreakParticles");
            this.simpleParticles = speed != null && speed.bool("simpleParticles");
            this.bodyArrows = this.light && lightOn.bool("bodyArrows");
            this.mobNames = this.light && lightOn.bool("mobNames");
            this.mobNamesSquared = this.light ? Speed.square(lightOn.integer("mobNamesDistance")) : 0.0;
            this.farMobs = speed != null && speed.bool("simplifyFarMobs");
            this.farMobsSquared = speed == null ? 0.0 : Speed.square(speed.integer("farMobDistance"));
            this.farPlayers = speed != null && speed.bool("simplifyFarPlayers");
            this.farPlayersSquared = speed == null ? 0.0 : Speed.square(speed.integer("farPlayerDistance"));
            this.restingItems = speed != null && speed.bool("restingItems");
            this.thinParticles = speed != null && speed.bool("thinFarParticles");
            this.holograms = speed != null && speed.bool("cullHolograms");
            this.spawnerMobs = speed != null && speed.bool("hideSpawnerMobs");
            this.spawnerMobsSquared = speed == null ? 0.0 : Speed.square(speed.integer("spawnerDistance"));
        }

        private static double square(int blocks) {
            return (double)blocks * (double)blocks;
        }
    }
}

