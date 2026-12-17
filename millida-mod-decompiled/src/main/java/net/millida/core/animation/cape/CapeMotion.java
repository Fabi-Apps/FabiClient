/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation.cape;

public final class CapeMotion {
    public static final long NO_TICK = -1L;
    static final long TICK_NANOS = 50000000L;
    static final float LEAN_SCALE = 100.0f;
    float flap;
    float lean;
    boolean crouching;
    boolean swimming;
    float pitch;
    long tick = -1L;
    float partial;
    float dx;
    float dy;
    float dz;
    float yaw;
    boolean underwater;

    public void pose(float flap, float lean, boolean crouching, boolean swimming, float pitch) {
        this.flap = CapeMotion.finite(flap);
        this.lean = CapeMotion.finite(lean);
        this.crouching = crouching;
        this.swimming = swimming;
        this.pitch = CapeMotion.finite(pitch);
    }

    public void moved(long tick, float partial, double dx, double dy, double dz, float yaw, boolean underwater) {
        this.tick = tick < 0L ? -1L : tick;
        this.partial = partial;
        this.dx = CapeMotion.finite((float)dx);
        this.dy = CapeMotion.finite((float)dy);
        this.dz = CapeMotion.finite((float)dz);
        this.yaw = CapeMotion.finite(yaw);
        this.underwater = underwater;
    }

    public void unmoved(boolean underwater) {
        this.moved(-1L, 0.0f, 0.0, 0.0, 0.0, 0.0f, underwater);
    }

    public float flap() {
        return this.flap;
    }

    public float lean() {
        return this.lean;
    }

    public boolean underwater() {
        return this.underwater;
    }

    float forward() {
        return this.lean / 100.0f;
    }

    float rise() {
        return this.dy;
    }

    float strafe() {
        double radians = Math.toRadians(-this.yaw);
        return (float)(Math.cos(radians) * (double)this.dx - Math.sin(radians) * (double)this.dz);
    }

    long tickAt(long nanos) {
        return this.tick != -1L ? this.tick : Math.floorDiv(nanos, 50000000L);
    }

    float partialAt(long nanos) {
        if (this.tick == -1L) {
            return (float)Math.floorMod(nanos, 50000000L) / 5.0E7f;
        }
        if (!(this.partial >= 0.0f)) {
            return 0.0f;
        }
        return Math.min(this.partial, 1.0f);
    }

    static float finite(float value) {
        return Float.isNaN(value) || Float.isInfinite(value) ? 0.0f : value;
    }
}

