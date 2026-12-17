/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.BonePose;
import net.millida.core.animation.EmoteSequence;
import net.millida.core.animation.EmoteSkeleton;
import net.millida.core.animation.EmoteSounds;
import net.millida.core.model.PlayerAnchor;

public final class EmoteController {
    public static final long MAX_EMOTE_MILLIS = 30000L;
    static final float MAX_PARTICLE_STEP = 0.1f;
    private final Map<UUID, Playing> playing = new ConcurrentHashMap<UUID, Playing>();

    public EmoteController() {
        EmoteSounds.watch(this);
    }

    public Set<UUID> players() {
        return new HashSet<UUID>(this.playing.keySet());
    }

    public void start(UUID player, AnimationClip clip) {
        this.start(player, clip, null);
    }

    public void start(UUID player, AnimationClip clip, EmoteSkeleton skeleton) {
        this.start(player, clip, skeleton, null);
    }

    public void start(UUID player, AnimationClip clip, EmoteSkeleton skeleton, String itemId) {
        this.start(player, EmoteSequence.single(clip), skeleton, itemId);
    }

    public void start(UUID player, EmoteSequence sequence, EmoteSkeleton skeleton, String itemId) {
        this.startAt(player, sequence, skeleton, itemId, System.currentTimeMillis());
    }

    public void startAt(UUID player, EmoteSequence sequence, EmoteSkeleton skeleton, String itemId, long startedAt) {
        if (player == null || sequence == null) {
            return;
        }
        this.playing.put(player, new Playing(sequence, skeleton, startedAt, itemId));
    }

    public void stop(UUID player) {
        if (player != null) {
            this.playing.remove(player);
        }
    }

    public void clear() {
        this.playing.clear();
    }

    public boolean isPlaying(UUID player) {
        return this.current(player) != null;
    }

    public Playing current(UUID player) {
        if (player == null) {
            return null;
        }
        Playing active = this.playing.get(player);
        if (active == null) {
            return null;
        }
        if (active.finished(System.currentTimeMillis())) {
            this.playing.remove(player);
            return null;
        }
        return active;
    }

    public void movementDetected(UUID player, float speed) {
        if (speed > 0.02f) {
            this.stop(player);
        }
    }

    public void pose(UUID player, String bone, BonePose out) {
        Playing active = this.current(player);
        if (active == null) {
            return;
        }
        long now = System.currentTimeMillis();
        active.clipAt(now).pose(bone, active.timeAt(now), out, 1.0f);
    }

    public boolean poseAnchor(UUID player, PlayerAnchor anchor, float[] out) {
        Playing active = this.current(player);
        if (active == null || active.skeleton() == null || anchor == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        active.skeleton().poseAt(active.clipAt(now), active.timeAt(now));
        return active.skeleton().poseOf(anchor, out);
    }

    public static final class Playing {
        final EmoteSequence sequence;
        final EmoteSkeleton skeleton;
        final long startedAt;
        final String itemId;
        private float stepAt = -1.0f;

        Playing(EmoteSequence sequence, EmoteSkeleton skeleton, long startedAt, String itemId) {
            this.sequence = sequence;
            this.skeleton = skeleton;
            this.startedAt = startedAt;
            this.itemId = itemId;
        }

        public AnimationClip clip() {
            return this.sequence.clipAt(0.0f);
        }

        public AnimationClip clipAt(long now) {
            return this.sequence.clipAt(this.seconds(now));
        }

        public synchronized float step(long now) {
            float at = this.seconds(now);
            float step = this.stepAt < 0.0f ? 0.0f : Math.max(0.0f, Math.min(0.1f, at - this.stepAt));
            this.stepAt = at;
            return step;
        }

        public float timeAt(long now) {
            return this.sequence.timeAt(this.seconds(now));
        }

        public EmoteSkeleton skeleton() {
            return this.skeleton;
        }

        public String itemId() {
            return this.itemId;
        }

        public float seconds(long now) {
            return (float)(now - this.startedAt) / 1000.0f;
        }

        public boolean finished(long now) {
            if (now - this.startedAt > 30000L) {
                return true;
            }
            return this.sequence.finishedAt(this.seconds(now));
        }
    }
}

