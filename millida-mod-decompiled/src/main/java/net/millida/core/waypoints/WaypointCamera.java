/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

public final class WaypointCamera {
    public static final int FIRST_PERSON = 0;
    public static final int BEHIND = 1;
    public static final int IN_FRONT = 2;
    static final double THIRD_PERSON_DISTANCE = 4.0;
    public final double x;
    public final double y;
    public final double z;
    public final float yaw;
    public final float pitch;

    public WaypointCamera(double x, double y, double z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public static WaypointCamera around(double eyeX, double eyeY, double eyeZ, float yaw, float pitch, int view) {
        if (view == 0) {
            return new WaypointCamera(eyeX, eyeY, eyeZ, yaw, pitch);
        }
        double yawRadians = Math.toRadians(yaw);
        double pitchRadians = Math.toRadians(pitch);
        double forwardX = -Math.sin(yawRadians) * Math.cos(pitchRadians);
        double forwardY = -Math.sin(pitchRadians);
        double forwardZ = Math.cos(yawRadians) * Math.cos(pitchRadians);
        double toward = view == 2 ? 4.0 : -4.0;
        return new WaypointCamera(eyeX + forwardX * toward, eyeY + forwardY * toward, eyeZ + forwardZ * toward, view == 2 ? yaw + 180.0f : yaw, view == 2 ? -pitch : pitch);
    }
}

