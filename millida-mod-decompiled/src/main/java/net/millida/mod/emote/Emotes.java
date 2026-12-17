/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_630
 */
package net.millida.mod.emote;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.AnimationCodec;
import net.millida.core.animation.BonePose;
import net.millida.core.animation.EmoteController;
import net.millida.core.animation.EmoteSequence;
import net.millida.core.animation.EmoteSkeleton;
import net.millida.core.animation.PartShift;
import net.millida.core.model.PlayerAnchor;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.minecraft.class_630;

public final class Emotes {
    public static final String WAVE = "animation.player.wave";
    private static final EmoteController CONTROLLER = new EmoteController();
    private static final Map<String, AnimationClip> CLIPS = new LinkedHashMap<String, AnimationClip>();
    private static final BonePose SCRATCH = new BonePose();
    private static final float[] POSE = new float[6];
    private static boolean loaded;
    private static final float[] BASE;
    private static final float[] OUT;

    private Emotes() {
    }

    public static EmoteController controller() {
        return CONTROLLER;
    }

    public static Map<String, AnimationClip> clips() {
        Emotes.load();
        return CLIPS;
    }

    public static void play(UUID player, String name) {
        Emotes.load();
        AnimationClip clip = CLIPS.get(name);
        if (clip != null) {
            CONTROLLER.start(player, clip);
        }
    }

    public static void play(UUID player, EmoteSequence sequence, EmoteSkeleton skeleton, String itemId) {
        if (sequence != null) {
            CONTROLLER.start(player, sequence, skeleton != null && skeleton.usable() ? skeleton : null, itemId);
        }
    }

    public static void playAt(UUID player, String name, long startedAt) {
        Emotes.load();
        AnimationClip clip = CLIPS.get(name);
        if (clip != null) {
            CONTROLLER.startAt(player, EmoteSequence.single(clip), null, null, startedAt);
        }
    }

    public static void stop(UUID player) {
        CONTROLLER.stop(player);
    }

    public static boolean apply(UUID player, String boneName, class_630 part) {
        float[] base = BASE;
        Emotes.read(part, base);
        PartShift.undo(part, base);
        if (!(player != null && Millida.started() && Millida.settings().animationsEnabled() && CONTROLLER.isPlaying(player))) {
            Emotes.write(part, base);
            PartShift.forget(part);
            return false;
        }
        float[] out = OUT;
        System.arraycopy(base, 0, out, 0, out.length);
        if (CONTROLLER.poseAnchor(player, PlayerAnchor.of(boneName), POSE)) {
            out[3] = POSE[3];
            out[4] = POSE[4];
            out[5] = POSE[5];
            out[0] = out[0] + POSE[0];
            out[1] = out[1] + POSE[1];
            out[2] = out[2] + POSE[2];
        } else {
            SCRATCH.reset();
            CONTROLLER.pose(player, boneName, SCRATCH);
            if (SCRATCH.isIdentity()) {
                Emotes.write(part, base);
                PartShift.forget(part);
                return false;
            }
            out[3] = out[3] + (float)Math.toRadians(Emotes.SCRATCH.rotationX);
            out[4] = out[4] + (float)Math.toRadians(Emotes.SCRATCH.rotationY);
            out[5] = out[5] + (float)Math.toRadians(Emotes.SCRATCH.rotationZ);
            out[0] = out[0] + Emotes.SCRATCH.positionX;
            out[1] = out[1] - Emotes.SCRATCH.positionY;
            out[2] = out[2] + Emotes.SCRATCH.positionZ;
        }
        Emotes.write(part, out);
        PartShift.remember(part, base, out);
        return true;
    }

    private static void read(class_630 part, float[] pose) {
        pose[0] = part.field_3657;
        pose[1] = part.field_3656;
        pose[2] = part.field_3655;
        pose[3] = part.field_3654;
        pose[4] = part.field_3675;
        pose[5] = part.field_3674;
    }

    private static void write(class_630 part, float[] pose) {
        part.field_3657 = pose[0];
        part.field_3656 = pose[1];
        part.field_3655 = pose[2];
        part.field_3654 = pose[3];
        part.field_3675 = pose[4];
        part.field_3674 = pose[5];
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        for (String file : new String[]{"emotes/player.json", "emotes/duo.json"}) {
            String json = Compat.readResource(Compat.id("millida", file));
            if (json == null) continue;
            CLIPS.putAll(AnimationCodec.parse(json));
        }
    }

    static {
        BASE = new float[6];
        OUT = new float[6];
    }
}

