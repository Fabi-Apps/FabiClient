/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.post;

public final class FilmLook {
    public static final String STRENGTH = "strength";
    public static final String CHROMA = "chroma";
    public static final String GRAIN = "grain";
    public static final String VIGNETTE = "vignette";
    public static final String FLARE = "flare";
    public static final int DEFAULT_STRENGTH = 60;
    static final float CHROMA_MAX = 0.8f;
    static final float GRAIN_MAX = 0.6f;
    static final float VIGNETTE_MAX = 0.5f;
    static final int RAYS_MIN = 30;
    static final int RAYS_MAX = 90;

    private FilmLook() {
    }

    public static float chroma(int strength) {
        return 0.8f * FilmLook.share(strength);
    }

    public static float grain(int strength) {
        return 0.6f * FilmLook.share(strength);
    }

    public static float vignette(int strength) {
        return 0.5f * FilmLook.share(strength);
    }

    public static int rays(int strength) {
        return Math.round(30.0f + 60.0f * FilmLook.share(strength));
    }

    static float share(int strength) {
        int clamped = Math.max(0, Math.min(100, strength));
        return (float)clamped / 100.0f;
    }
}

