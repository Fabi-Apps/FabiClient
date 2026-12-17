/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

public final class WorldMotes {
    public static final String NONE = "none";
    public static final String CALM = "calm";
    public static final String LIGHT = "light";
    public static final String STRONG = "strong";
    static final float LIGHT_SWIRL = 1.0f;
    static final float STRONG_SWIRL = 2.6f;

    private WorldMotes() {
    }

    public static float turbulence(String stored) {
        if (LIGHT.equals(stored)) {
            return 1.0f;
        }
        return STRONG.equals(stored) ? 2.6f : 0.0f;
    }

    public static String blend(String stored) {
        return stored == null || stored.isEmpty() || NONE.equals(stored) ? "" : stored;
    }
}

