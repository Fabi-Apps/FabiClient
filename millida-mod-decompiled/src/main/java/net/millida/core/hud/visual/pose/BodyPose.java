/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.pose;

import java.util.Arrays;

public final class BodyPose {
    public static final int HEAD = 0;
    public static final int BODY = 1;
    public static final int RIGHT_ARM = 2;
    public static final int LEFT_ARM = 3;
    public static final int RIGHT_LEG = 4;
    public static final int LEFT_LEG = 5;
    public static final int JOINTS = 6;
    public static final int AXES = 3;
    public static final int X = 0;
    public static final int Y = 1;
    public static final int Z = 2;
    public final float[] set = new float[18];
    public final float[] weight = new float[6];
    public final float[] add = new float[18];

    public void clear() {
        Arrays.fill(this.set, 0.0f);
        Arrays.fill(this.weight, 0.0f);
        Arrays.fill(this.add, 0.0f);
    }

    public boolean taken(int joint) {
        return this.weight[joint] > 0.0f;
    }

    void set(int joint, float x, float y, float z) {
        this.set[joint * 3 + 0] = x;
        this.set[joint * 3 + 1] = y;
        this.set[joint * 3 + 2] = z;
        this.weight[joint] = 1.0f;
    }

    void add(int joint, float x, float y, float z) {
        int n = joint * 3 + 0;
        this.add[n] = this.add[n] + x;
        int n2 = joint * 3 + 1;
        this.add[n2] = this.add[n2] + y;
        int n3 = joint * 3 + 2;
        this.add[n3] = this.add[n3] + z;
    }

    void arm(boolean right, float x, float inward, float outward) {
        this.set(right ? 2 : 3, x, right ? -inward : inward, right ? outward : -outward);
    }

    void addArm(boolean right, float x, float inward, float outward) {
        this.add(right ? 2 : 3, x, right ? -inward : inward, right ? outward : -outward);
    }

    static int arm(boolean right) {
        return right ? 2 : 3;
    }
}

