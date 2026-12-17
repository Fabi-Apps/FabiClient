/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

public final class WheelLayout {
    public static final float RADIUS = 190.0f;
    public static final float TILE = 108.0f;
    public static final float ART = 68.0f;
    public static final float MARGIN = 24.0f;
    public static final float FOOTER = 48.0f;
    public static final float LEAST = 0.45f;
    public final float radius;
    public final float tile;
    public final float art;
    public final float centreX;
    public final float centreY;
    public final float scale;

    private WheelLayout(float radius, float tile, float art, float centreX, float centreY, float scale) {
        this.radius = radius;
        this.tile = tile;
        this.art = art;
        this.centreX = centreX;
        this.centreY = centreY;
        this.scale = scale;
    }

    public static WheelLayout of(float width, float height) {
        float full = 488.0f;
        float roomY = height - 48.0f - 48.0f;
        float roomX = width - 48.0f;
        float scale = Math.max(0.45f, Math.min(1.0f, Math.min(roomX, roomY) / full));
        float centreY = 24.0f + Math.max(roomY, full * scale) / 2.0f;
        return new WheelLayout(190.0f * scale, 108.0f * scale, 68.0f * scale, width / 2.0f, centreY, scale);
    }

    public float reach() {
        return this.radius + this.tile / 2.0f;
    }
}

