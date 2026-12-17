/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Locale;

public enum CubeFace {
    NORTH(0.0f, 0.0f, -1.0f),
    EAST(1.0f, 0.0f, 0.0f),
    SOUTH(0.0f, 0.0f, 1.0f),
    WEST(-1.0f, 0.0f, 0.0f),
    UP(0.0f, 1.0f, 0.0f),
    DOWN(0.0f, -1.0f, 0.0f);

    private final float normalX;
    private final float normalY;
    private final float normalZ;

    private CubeFace(float normalX, float normalY, float normalZ) {
        this.normalX = normalX;
        this.normalY = normalY;
        this.normalZ = normalZ;
    }

    public static CubeFace byKey(String key) {
        if (key == null) {
            return null;
        }
        for (CubeFace face : CubeFace.values()) {
            if (!face.key().equals(key.toLowerCase(Locale.ROOT))) continue;
            return face;
        }
        return null;
    }

    public String key() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public String fileKey() {
        if (this == EAST) {
            return WEST.key();
        }
        if (this == WEST) {
            return EAST.key();
        }
        return this.key();
    }

    public float normalX() {
        return this.normalX;
    }

    public float normalY() {
        return this.normalY;
    }

    public float normalZ() {
        return this.normalZ;
    }
}

