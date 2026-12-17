/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.millida.core.animation.Interpolation;
import net.millida.core.animation.Keyframe;

public final class AnimationChannel {
    private final List<Keyframe> frames;
    private final float[] fallback;

    public AnimationChannel(List<Keyframe> frames, float[] fallback) {
        ArrayList<Keyframe> sorted = new ArrayList<Keyframe>(frames);
        Collections.sort(sorted, new Comparator<Keyframe>(){

            @Override
            public int compare(Keyframe left, Keyframe right) {
                return Float.compare(left.time(), right.time());
            }
        });
        this.frames = Collections.unmodifiableList(sorted);
        this.fallback = (float[])fallback.clone();
    }

    public static AnimationChannel constant(float x, float y, float z) {
        ArrayList<Keyframe> single = new ArrayList<Keyframe>();
        single.add(new Keyframe(0.0f, x, y, z, Interpolation.LINEAR));
        return new AnimationChannel(single, new float[]{x, y, z});
    }

    public List<Keyframe> frames() {
        return this.frames;
    }

    public float[] fallback() {
        return (float[])this.fallback.clone();
    }

    public boolean isEmpty() {
        return this.frames.isEmpty();
    }

    public void sample(float time, float[] out) {
        if (this.frames.isEmpty()) {
            System.arraycopy(this.fallback, 0, out, 0, 3);
            return;
        }
        Keyframe first = this.frames.get(0);
        if (time < first.time()) {
            out[0] = first.preX();
            out[1] = first.preY();
            out[2] = first.preZ();
            return;
        }
        if (time == first.time() || this.frames.size() == 1) {
            out[0] = first.x();
            out[1] = first.y();
            out[2] = first.z();
            return;
        }
        Keyframe last = this.frames.get(this.frames.size() - 1);
        if (time >= last.time()) {
            out[0] = last.x();
            out[1] = last.y();
            out[2] = last.z();
            return;
        }
        for (int i = 0; i < this.frames.size() - 1; ++i) {
            float progress;
            Keyframe from = this.frames.get(i);
            Keyframe to = this.frames.get(i + 1);
            if (time < from.time() || time > to.time()) continue;
            float span = to.time() - from.time();
            float f = progress = span <= 0.0f ? 1.0f : (time - from.time()) / span;
            if (from.interpolation() == Interpolation.SMOOTH) {
                Keyframe before = i > 0 ? this.frames.get(i - 1) : null;
                Keyframe after = i + 2 < this.frames.size() ? this.frames.get(i + 2) : null;
                float k = Math.max(0.0f, Math.min(1.0f, progress));
                for (int axis = 0; axis < 3; ++axis) {
                    float p1 = from.component(axis);
                    float p2 = to.preComponent(axis);
                    float p0 = before == null ? p1 : before.component(axis);
                    float p3 = after == null ? p2 : after.preComponent(axis);
                    out[axis] = Interpolation.catmullRom(p0, p1, p2, p3, k);
                }
                return;
            }
            for (int axis = 0; axis < 3; ++axis) {
                out[axis] = from.interpolation().blend(from.component(axis), to.preComponent(axis), progress);
            }
            return;
        }
        System.arraycopy(this.fallback, 0, out, 0, 3);
    }
}

