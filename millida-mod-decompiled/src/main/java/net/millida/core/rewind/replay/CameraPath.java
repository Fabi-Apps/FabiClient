/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class CameraPath {
    public static final long SAME_MILLIS = 150L;
    private final List<Key> keys = new ArrayList<Key>();

    public synchronized List<Key> keys() {
        return Collections.unmodifiableList(new ArrayList<Key>(this.keys));
    }

    public synchronized int size() {
        return this.keys.size();
    }

    public synchronized boolean active() {
        return this.keys.size() >= 2;
    }

    public synchronized void put(Key key) {
        for (int i = 0; i < this.keys.size(); ++i) {
            if (Math.abs(this.keys.get((int)i).time - key.time) >= 150L) continue;
            this.keys.set(i, key);
            return;
        }
        this.keys.add(key);
        Collections.sort(this.keys, new Comparator<Key>(){

            @Override
            public int compare(Key a, Key b) {
                return Long.compare(a.time, b.time);
            }
        });
    }

    public synchronized boolean removeNear(long time, long reach) {
        int best = -1;
        long bestGap = Long.MAX_VALUE;
        for (int i = 0; i < this.keys.size(); ++i) {
            long gap = Math.abs(this.keys.get((int)i).time - time);
            if (gap > reach || gap >= bestGap) continue;
            best = i;
            bestGap = gap;
        }
        if (best < 0) {
            return false;
        }
        this.keys.remove(best);
        return true;
    }

    public synchronized void clear() {
        this.keys.clear();
    }

    public synchronized Pose at(long time) {
        int i;
        int n = this.keys.size();
        if (n < 2) {
            return null;
        }
        float[] yaws = this.unwrappedYaws();
        if (time <= this.keys.get((int)0).time) {
            Key k = this.keys.get(0);
            return new Pose(k.x, k.y, k.z, yaws[0], k.pitch);
        }
        if (time >= this.keys.get((int)(n - 1)).time) {
            Key k = this.keys.get(n - 1);
            return new Pose(k.x, k.y, k.z, yaws[n - 1], k.pitch);
        }
        for (i = 0; i < n - 2 && this.keys.get((int)(i + 1)).time <= time; ++i) {
        }
        Key k1 = this.keys.get(i);
        Key k2 = this.keys.get(i + 1);
        Key k0 = this.keys.get(Math.max(0, i - 1));
        Key k3 = this.keys.get(Math.min(n - 1, i + 2));
        double t = (double)(time - k1.time) / (double)Math.max(1L, k2.time - k1.time);
        double x = CameraPath.spline(k0.x, k1.x, k2.x, k3.x, t);
        double y = CameraPath.spline(k0.y, k1.y, k2.y, k3.y, t);
        double z = CameraPath.spline(k0.z, k1.z, k2.z, k3.z, t);
        float yaw = (float)CameraPath.spline(yaws[Math.max(0, i - 1)], yaws[i], yaws[i + 1], yaws[Math.min(n - 1, i + 2)], t);
        float pitch = (float)CameraPath.spline(k0.pitch, k1.pitch, k2.pitch, k3.pitch, t);
        return new Pose(x, y, z, yaw, Math.max(-90.0f, Math.min(90.0f, pitch)));
    }

    private float[] unwrappedYaws() {
        float[] out = new float[this.keys.size()];
        for (int i = 0; i < out.length; ++i) {
            float yaw = this.keys.get((int)i).yaw;
            if (i > 0) {
                float previous = out[i - 1];
                while (yaw - previous > 180.0f) {
                    yaw -= 360.0f;
                }
                while (yaw - previous < -180.0f) {
                    yaw += 360.0f;
                }
            }
            out[i] = yaw;
        }
        return out;
    }

    static double spline(double p0, double p1, double p2, double p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        return 0.5 * (2.0 * p1 + (-p0 + p2) * t + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t2 + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * t3);
    }

    public static final class Key {
        public final long time;
        public final double x;
        public final double y;
        public final double z;
        public final float yaw;
        public final float pitch;

        public Key(long time, double x, double y, double z, float yaw, float pitch) {
            this.time = time;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }

    public static final class Pose {
        public final double x;
        public final double y;
        public final double z;
        public final float yaw;
        public final float pitch;

        Pose(double x, double y, double z, float yaw, float pitch) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }
}

