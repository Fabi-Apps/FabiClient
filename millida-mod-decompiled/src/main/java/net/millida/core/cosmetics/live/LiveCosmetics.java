/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics.live;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.millida.core.animation.AnimationClip;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.cosmetics.live.LiveMotion;
import net.millida.core.cosmetics.live.LiveWear;
import net.millida.core.cosmetics.live.MusicPulse;
import net.millida.core.cosmetics.live.PetCompanion;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.fight.HitFeed;
import net.millida.core.hud.visual.CapeCloth;
import net.millida.core.model.MeshPose;
import net.millida.core.model.PlayerAnchor;
import net.millida.core.telemetry.ModTelemetry;

public final class LiveCosmetics {
    public static final String PET_NEAR = "near";
    public static final String PET_HEAD = "head";
    public static final String SIDE_RIGHT = "right";
    public static final String SIDE_LEFT = "left";
    public static final String PHYSICS_OFF = "off";
    public static final String PHYSICS_CLOTH = "cloth";
    public static final String PULSE_OFF = "off";
    public static final String PULSE_MUSIC = "music";
    public static final int AFK_SECONDS = 30;
    public static final float DASH_RANGE_BLOCKS = 4.0f;
    static final int LIMIT = 256;
    static final long FORGET_MILLIS = 30000L;
    static final String[] SLEEP_CLIPS = new String[]{"sleep", "rest", "nap"};
    static final String[] MOVE_CLIPS = new String[]{"walk", "hop", "run", "move"};
    static final String[] GLIDE_CLIPS = new String[]{"fly", "glide", "elytra", "flying", "gliding"};
    private static final Map<UUID, LiveMotion> MOTION = new HashMap<UUID, LiveMotion>();
    private static final Map<String, PetCompanion> PETS = new HashMap<String, PetCompanion>();
    private static final Map<String, LiveWear> WEAR = new HashMap<String, LiveWear>();
    private static long lastHitSeen;
    private static boolean broken;

    private LiveCosmetics() {
    }

    public static boolean active() {
        return !broken && HudHooks.active("live_cosmetics");
    }

    public static void pose(MeshPose pose, CosmeticSlot slot, String itemId, Map<String, AnimationClip> clips, UUID player, float[] cloth, float seconds) {
        if (pose == null || player == null || cloth == null || cloth.length < 3 || !LiveCosmetics.active()) {
            return;
        }
        ModuleState state = HudHooks.state("live_cosmetics");
        if (state == null) {
            return;
        }
        try {
            boolean clothWanted;
            long now = System.currentTimeMillis();
            LiveMotion motion = LiveCosmetics.motion(player, now);
            motion.update(cloth[0], cloth[1], cloth[2], now);
            String key = player + "/" + itemId;
            if (slot == CosmeticSlot.PET && PET_NEAR.equals(state.text("petPlace"))) {
                LiveCosmetics.pet(pose, key, itemId, clips, player, state, motion, seconds, now);
            } else if (state.bool("stateClips")) {
                AnimationClip special;
                AnimationClip animationClip = motion.gliding() ? LiveCosmetics.clip(clips, GLIDE_CLIPS) : (special = motion.moving() ? LiveCosmetics.clip(clips, MOVE_CLIPS) : null);
                if (special != null) {
                    pose.clearMotion();
                    pose.animate(special, seconds);
                }
            }
            LiveWear wear = null;
            float step = 0.0f;
            boolean wingsWanted = state.bool("wings") && (slot == CosmeticSlot.WINGS || slot == CosmeticSlot.BACK) && LiveWear.hasWings(pose.mesh());
            boolean bl = clothWanted = PHYSICS_CLOTH.equals(state.text("physics")) && LiveWear.hasCloth(pose.mesh());
            if (wingsWanted || clothWanted) {
                wear = LiveCosmetics.wear(key, now);
                step = wear.step(now);
            }
            if (wingsWanted) {
                wear.wings(pose, motion, step, now);
            }
            if (slot == CosmeticSlot.BACK && state.bool("backpack") && LiveWear.isBackpack(itemId, pose.mesh())) {
                LiveWear.backpack(pose, motion);
            }
            if (clothWanted) {
                wear.cloth(pose, motion, CapeCloth.wind(), CapeCloth.phaseOf(player.hashCode()), step);
            }
            if (PULSE_MUSIC.equals(state.text("pulse")) && player.equals(CosmeticVisibility.get().self())) {
                LiveWear.pulse(pose, MusicPulse.beat(now));
            }
        }
        catch (RuntimeException failure) {
            broken = true;
            ModTelemetry.error("render", failure);
        }
    }

    private static void pet(MeshPose pose, String key, String itemId, Map<String, AnimationClip> clips, UUID player, ModuleState state, LiveMotion motion, float seconds, long now) {
        float distance;
        PlayerAnchor carrier = PetCompanion.carrier(pose.mesh());
        if (carrier == null) {
            return;
        }
        PetCompanion pet = PETS.get(key);
        if (pet == null) {
            if (PETS.size() >= 256) {
                PETS.clear();
            }
            pet = new PetCompanion();
            PETS.put(key, pet);
        }
        if (state.bool("petDash") && player.equals(CosmeticVisibility.get().self()) && (distance = LiveCosmetics.freshHit(now)) > 0.0f) {
            pet.dash(now, distance);
        }
        long afk = (long)Math.max(5, state.integer("afk")) * 1000L;
        boolean sleepy = state.bool("petSleep") && motion.idleMillis(now) >= afk;
        float side = SIDE_LEFT.equals(state.text("petSide")) ? 1.0f : -1.0f;
        pet.update(motion, side, sleepy, now);
        AnimationClip special = null;
        if (pet.sleep() > 0.5f) {
            special = LiveCosmetics.clip(clips, SLEEP_CLIPS);
        } else if (pet.moving()) {
            special = LiveCosmetics.clip(clips, MOVE_CLIPS);
        }
        if (special != null) {
            pose.clearMotion();
            pose.animate(special, seconds);
        }
        pet.place(pose, carrier, PetCompanion.flies(itemId), seconds);
    }

    static float freshHit(long now) {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return 0.0f;
        }
        List<HitFeed.Damage> hits = hud.hits().damage();
        HitFeed.Damage newest = null;
        for (HitFeed.Damage hit : hits) {
            if (hit.at <= lastHitSeen || now - hit.at >= 900L || newest != null && hit.at <= newest.at) continue;
            newest = hit;
        }
        if (newest == null) {
            return 0.0f;
        }
        lastHitSeen = newest.at;
        double dx = newest.x - hud.game().x;
        double dz = newest.z - hud.game().z;
        float distance = (float)Math.sqrt(dx * dx + dz * dz);
        return distance > 4.0f ? 0.0f : Math.max(1.0f, distance);
    }

    static AnimationClip clip(Map<String, AnimationClip> clips, String[] words) {
        if (clips == null || clips.isEmpty()) {
            return null;
        }
        for (String word : words) {
            for (Map.Entry<String, AnimationClip> entry : clips.entrySet()) {
                String name = entry.getKey() == null ? "" : entry.getKey().toLowerCase(Locale.ROOT);
                int dot = name.lastIndexOf(46);
                String tail = dot < 0 ? name : name.substring(dot + 1);
                for (String token : tail.split("[_-]")) {
                    if (!token.equals(word) || entry.getValue() == null) continue;
                    return entry.getValue();
                }
            }
        }
        return null;
    }

    static LiveMotion motion(UUID player, long now) {
        LiveMotion motion = MOTION.get(player);
        if (motion == null) {
            if (MOTION.size() >= 256) {
                LiveCosmetics.forget(now);
            }
            motion = new LiveMotion();
            MOTION.put(player, motion);
        }
        return motion;
    }

    private static LiveWear wear(String key, long now) {
        LiveWear wear = WEAR.get(key);
        if (wear == null) {
            if (WEAR.size() >= 256) {
                WEAR.clear();
            }
            wear = new LiveWear();
            WEAR.put(key, wear);
        }
        return wear;
    }

    private static void forget(long now) {
        Iterator<LiveMotion> each = MOTION.values().iterator();
        while (each.hasNext()) {
            if (now - each.next().updatedAt() <= 30000L) continue;
            each.remove();
        }
        if (MOTION.size() >= 256) {
            MOTION.clear();
        }
    }

    public static void clear() {
        MOTION.clear();
        PETS.clear();
        WEAR.clear();
        lastHitSeen = 0L;
    }
}

