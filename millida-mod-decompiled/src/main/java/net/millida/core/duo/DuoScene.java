/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.duo;

import net.millida.core.duo.DuoEmote;
import net.millida.core.duo.DuoRole;

public final class DuoScene {
    public static final double MAX_REACH = 3.0;
    public static final double ARRIVED = 0.08;
    public static final double STEP = 0.2;
    private static final double SAME_SPOT = 0.05;
    public final double x;
    public final double z;
    public final float yaw;

    private DuoScene(double x, double z, float yaw) {
        this.x = x;
        this.z = z;
        this.yaw = yaw;
    }

    public static boolean reachable(double ax, double az, double bx, double bz) {
        double dx = bx - ax;
        double dz = bz - az;
        return dx * dx + dz * dz <= 9.0;
    }

    public static DuoScene place(DuoEmote emote, DuoRole role, double ax, double az, float aYaw, double bx, double bz) {
        double uz;
        double ux;
        double dx = bx - ax;
        double dz = bz - az;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.05) {
            double radians = Math.toRadians(aYaw);
            ux = -Math.sin(radians);
            uz = Math.cos(radians);
        } else {
            ux = dx / length;
            uz = dz / length;
        }
        if (role == DuoRole.A) {
            return new DuoScene(ax, az, DuoScene.wrap(DuoScene.yawAlong(ux, uz) + emote.turnA));
        }
        double tx = ax + ux * emote.distance;
        double tz = az + uz * emote.distance;
        return new DuoScene(tx, tz, DuoScene.wrap(DuoScene.yawAlong(-ux, -uz) + emote.turnB));
    }

    public static float yawAlong(double ux, double uz) {
        return (float)Math.toDegrees(Math.atan2(-ux, uz));
    }

    public static float wrap(float degrees) {
        float value = degrees % 360.0f;
        if (value >= 180.0f) {
            value -= 360.0f;
        }
        if (value < -180.0f) {
            value += 360.0f;
        }
        return value;
    }

    public double[] stepFrom(double fromX, double fromZ) {
        double dx = this.x - fromX;
        double dz = this.z - fromZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length <= 0.08) {
            return new double[]{0.0, 0.0};
        }
        double scale = Math.min(0.2, length) / length;
        return new double[]{dx * scale, dz * scale};
    }

    public boolean arrived(double fromX, double fromZ) {
        double dx = this.x - fromX;
        double dz = this.z - fromZ;
        return dx * dx + dz * dz <= 0.0064;
    }
}

