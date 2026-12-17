/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

public final class Hops {
    public static final float HEIGHT = 2.5f;

    private Hops() {
    }

    public static float lift(float progress) {
        if (progress <= 0.0f || progress >= 1.0f) {
            return 0.0f;
        }
        return (float)(-2.5 * Math.sin(Math.PI * (double)progress));
    }
}

