/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

import net.millida.core.hud.visual.anim.Tween;

public final class Perspective {
    public static final int FIRST = 0;
    public static final int BACK = 1;
    public static final int FRONT = 2;
    private final Tween distance = new Tween(0.0f, true);
    private final Tween orbit = new Tween(0.0f, true);
    private int view = -1;

    public void update(int next, long now, long duration) {
        if (this.view == -1 || duration <= 0L) {
            this.distance.jump(Perspective.distanceOf(next));
            this.orbit.jump(Perspective.orbitOf(next));
        } else if (next != this.view) {
            this.distance.to(Perspective.distanceOf(next), now, duration);
            this.orbit.to(Perspective.orbitOf(next), now, duration);
        }
        this.view = next;
    }

    public void reset() {
        this.view = -1;
    }

    public boolean moving(long now) {
        return this.view != -1 && (this.distance.running(now) || this.orbit.running(now));
    }

    public boolean detached(long now) {
        return this.moving(now) && this.distance.value(now) > 0.001f;
    }

    public float distance(long now) {
        return this.distance.value(now);
    }

    public float orbit(long now) {
        return this.orbit.value(now);
    }

    public static float distanceOf(int view) {
        return view == 0 ? 0.0f : 1.0f;
    }

    public static float orbitOf(int view) {
        return view == 2 ? 1.0f : 0.0f;
    }

    public static float yaw(float yaw, float orbit) {
        return yaw + 180.0f * orbit;
    }

    public static float pitch(float pitch, float orbit) {
        return pitch * (1.0f - 2.0f * orbit);
    }
}

