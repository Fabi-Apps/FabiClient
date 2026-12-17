/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.pose;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.millida.core.hud.visual.pose.BodyAct;
import net.millida.core.hud.visual.pose.BodyAnims;
import net.millida.core.hud.visual.pose.BodyPose;

public final class BodyAnimator {
    static final float SLOWEST = 0.3f;
    static final float POSE_SHARE = 0.25f;
    static final float MAX_STEP = 0.25f;
    static final long STALE_MILLIS = 500L;
    static final long SWEEP_MILLIS = 5000L;
    static final float ROW_RATE = 5.6f;
    static final float ENGAGED = 0.001f;
    private static final float TURN = (float)Math.PI * 2;
    private final Map<Integer, Track> tracks = new HashMap<Integer, Track>();
    private final BodyPose target = new BodyPose();
    private long swept;

    public Track advance(int entityId, BodyAct act, BodyAnims.Groups groups, int smoothing, long nowMillis) {
        Integer key = entityId;
        Track track = this.tracks.get(key);
        if (track == null) {
            track = new Track();
            this.tracks.put(key, track);
        }
        long idle = nowMillis - track.seen;
        boolean snap = track.fresh || idle > 500L || idle < 0L || smoothing <= 0;
        float step = track.fresh || idle < 0L ? 0.0f : Math.min((float)idle / 1000.0f, 0.25f);
        float time = (float)Math.min(smoothing, 100) / 100.0f * 0.3f;
        float weightEase = snap ? 1.0f : BodyAnimator.ease(step, time);
        float poseEase = snap ? 1.0f : BodyAnimator.ease(step, time * 0.25f);
        track.row = (track.row + step * 5.6f * BodyAnims.rowPower(act)) % ((float)Math.PI * 2);
        track.fresh = false;
        track.seen = nowMillis;
        BodyAnims.pose(act, groups, track.row, this.target);
        BodyPose pose = track.pose;
        for (int joint = 0; joint < 6; ++joint) {
            boolean starting = pose.weight[joint] < 0.001f;
            for (int axis = 0; axis < 3; ++axis) {
                int at = joint * 3 + axis;
                if (this.target.weight[joint] > 0.0f) {
                    pose.set[at] = starting ? this.target.set[at] : BodyAnimator.mix(pose.set[at], this.target.set[at], poseEase);
                }
                pose.add[at] = BodyAnimator.mix(pose.add[at], this.target.add[at], weightEase);
            }
            pose.weight[joint] = BodyAnimator.mix(pose.weight[joint], this.target.weight[joint], weightEase);
        }
        this.sweep(nowMillis);
        return track;
    }

    int tracked() {
        return this.tracks.size();
    }

    private void sweep(long nowMillis) {
        if (nowMillis - this.swept < 5000L && nowMillis >= this.swept) {
            return;
        }
        this.swept = nowMillis;
        Iterator<Map.Entry<Integer, Track>> each = this.tracks.entrySet().iterator();
        while (each.hasNext()) {
            long idle = nowMillis - each.next().getValue().seen;
            if (idle <= 5000L && idle >= 0L) continue;
            each.remove();
        }
    }

    private static float ease(float step, float time) {
        if (time <= 0.0f) {
            return 1.0f;
        }
        return 1.0f - (float)Math.exp(-step / time);
    }

    private static float mix(float from, float to, float share) {
        return from + (to - from) * share;
    }

    public static final class Track {
        final BodyPose pose = new BodyPose();
        long seen;
        float row;
        boolean fresh = true;

        public void turn(int joint, float[] rotation) {
            float weight = this.pose.weight[joint];
            for (int axis = 0; axis < 3; ++axis) {
                int at = joint * 3 + axis;
                int n = axis;
                rotation[n] = rotation[n] + ((this.pose.set[at] - rotation[axis]) * weight + this.pose.add[at]);
            }
        }

        public float weight(int joint) {
            return this.pose.weight[joint];
        }
    }
}

