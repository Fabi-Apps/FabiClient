/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import net.millida.core.animation.Interpolation;

public final class Keyframe {
    private final float time;
    private final float x;
    private final float y;
    private final float z;
    private final float preX;
    private final float preY;
    private final float preZ;
    private final Interpolation interpolation;

    public Keyframe(float time, float x, float y, float z, Interpolation interpolation) {
        this(time, x, y, z, x, y, z, interpolation);
    }

    public Keyframe(float time, float preX, float preY, float preZ, float x, float y, float z, Interpolation interpolation) {
        this.time = time;
        this.preX = preX;
        this.preY = preY;
        this.preZ = preZ;
        this.x = x;
        this.y = y;
        this.z = z;
        this.interpolation = interpolation == null ? Interpolation.LINEAR : interpolation;
    }

    public float time() {
        return this.time;
    }

    public float x() {
        return this.x;
    }

    public float y() {
        return this.y;
    }

    public float z() {
        return this.z;
    }

    public Interpolation interpolation() {
        return this.interpolation;
    }

    public float preX() {
        return this.preX;
    }

    public float preY() {
        return this.preY;
    }

    public float preZ() {
        return this.preZ;
    }

    public float preComponent(int index) {
        if (index == 0) {
            return this.preX;
        }
        return index == 1 ? this.preY : this.preZ;
    }

    public float component(int index) {
        if (index == 0) {
            return this.x;
        }
        return index == 1 ? this.y : this.z;
    }
}

