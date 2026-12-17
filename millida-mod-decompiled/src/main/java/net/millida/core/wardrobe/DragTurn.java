/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

public final class DragTurn {
    public static final float DEGREES_PER_UNIT = (float)Math.toDegrees(0.012);
    public static final float MAX_PITCH = 30.0f;

    private DragTurn() {
    }

    public static float yaw(float yaw, float dragUnits) {
        return DragTurn.wrap(yaw + dragUnits * DEGREES_PER_UNIT);
    }

    public static float pitch(float pitch, float dragUnits) {
        float next = pitch - dragUnits * DEGREES_PER_UNIT;
        return next < -30.0f ? -30.0f : (next > 30.0f ? 30.0f : next);
    }

    public static float limit(float yaw, float most) {
        if (most <= 0.0f || most >= 180.0f) {
            return yaw;
        }
        return yaw < -most ? -most : (yaw > most ? most : yaw);
    }

    public static float wrap(float degrees) {
        float turned = degrees % 360.0f;
        return turned < -180.0f ? turned + 360.0f : (turned > 180.0f ? turned - 360.0f : turned);
    }
}

