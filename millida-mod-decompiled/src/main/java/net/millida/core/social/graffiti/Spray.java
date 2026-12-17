/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social.graffiti;

import java.util.UUID;

public final class Spray {
    public static final double SIZE_BLOCKS = 1.0;
    public static final double SURFACE_GAP = 0.012;
    public static final double SNAP = 0.15;
    public static final float FLOOR_PITCH = 50.0f;
    public final UUID owner;
    public final String art;
    public final String dimension;
    public final double x;
    public final double y;
    public final double z;
    public final float rightX;
    public final float rightY;
    public final float rightZ;
    public final float upX;
    public final float upY;
    public final float upZ;
    public final long placedAt;

    public Spray(UUID owner, String art, String dimension, double x, double y, double z, float rightX, float rightY, float rightZ, float upX, float upY, float upZ, long placedAt) {
        this.owner = owner;
        this.art = art;
        this.dimension = dimension == null ? "" : dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.rightX = rightX;
        this.rightY = rightY;
        this.rightZ = rightZ;
        this.upX = upX;
        this.upY = upY;
        this.upZ = upZ;
        this.placedAt = placedAt;
    }

    public static Spray aimed(UUID owner, String art, String dimension, double eyeX, double eyeY, double eyeZ, float yawDegrees, float pitchDegrees, double reach, long now) {
        double flatZ;
        if (!(reach > 0.0) || Double.isInfinite(reach)) {
            return null;
        }
        double yaw = Math.toRadians(yawDegrees);
        double pitch = Math.toRadians(pitchDegrees);
        double lookX = -Math.sin(yaw) * Math.cos(pitch);
        double lookY = -Math.sin(pitch);
        double lookZ = Math.cos(yaw) * Math.cos(pitch);
        double hitX = eyeX + lookX * reach;
        double hitY = eyeY + lookY * reach;
        double hitZ = eyeZ + lookZ * reach;
        double flatLength = Math.sqrt(lookX * lookX + lookZ * lookZ);
        double flatX = flatLength < 1.0E-6 ? -Math.sin(yaw) : lookX / flatLength;
        double d = flatZ = flatLength < 1.0E-6 ? Math.cos(yaw) : lookZ / flatLength;
        if (pitchDegrees >= 50.0f || pitchDegrees <= -50.0f) {
            boolean floor = pitchDegrees > 0.0f;
            double plane = Spray.snap(hitY);
            double y = plane + (floor ? 0.012 : -0.012);
            float upX = (float)flatX;
            float upZ = (float)flatZ;
            float rightX = -upZ;
            float rightZ = upX;
            return new Spray(owner, art, dimension, hitX, y, hitZ, rightX, 0.0f, rightZ, upX, 0.0f, upZ, now);
        }
        if (Math.abs(lookX) >= Math.abs(lookZ)) {
            double normal = lookX > 0.0 ? -1.0 : 1.0;
            double x = Spray.snap(hitX) + normal * 0.012;
            float rightZ = (float)(-normal);
            return new Spray(owner, art, dimension, x, hitY, hitZ, 0.0f, 0.0f, rightZ, 0.0f, 1.0f, 0.0f, now);
        }
        double normal = lookZ > 0.0 ? -1.0 : 1.0;
        double z = Spray.snap(hitZ) + normal * 0.012;
        float rightX = (float)normal;
        return new Spray(owner, art, dimension, hitX, hitY, z, rightX, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, now);
    }

    public static Spray onFace(UUID owner, String art, String dimension, double hitX, double hitY, double hitZ, int normalX, int normalY, int normalZ, float yawDegrees, long now) {
        double z;
        if (Math.abs(normalX) + Math.abs(normalY) + Math.abs(normalZ) != 1 || Double.isNaN(hitX) || Double.isNaN(hitY) || Double.isNaN(hitZ)) {
            return null;
        }
        double x = normalX != 0 ? hitX + (double)normalX * 0.012 : Spray.faceCenter(hitX);
        double y = normalY != 0 ? hitY + (double)normalY * 0.012 : Spray.faceCenter(hitY);
        double d = z = normalZ != 0 ? hitZ + (double)normalZ * 0.012 : Spray.faceCenter(hitZ);
        if (normalY != 0) {
            double yaw = Math.toRadians(yawDegrees);
            double lookX = -Math.sin(yaw);
            double lookZ = Math.cos(yaw);
            float upX = Math.abs(lookX) >= Math.abs(lookZ) ? Math.signum((float)lookX) : 0.0f;
            float upZ = upX == 0.0f ? Math.signum((float)lookZ) : 0.0f;
            float rightX = normalY > 0 ? -upZ : upZ;
            float rightZ = normalY > 0 ? upX : -upX;
            return new Spray(owner, art, dimension, x, y, z, rightX, 0.0f, rightZ, upX, 0.0f, upZ, now);
        }
        return new Spray(owner, art, dimension, x, y, z, normalZ, 0.0f, -normalX, 0.0f, 1.0f, 0.0f, now);
    }

    static double faceCenter(double value) {
        return Math.floor(value) + 0.5;
    }

    static double snap(double value) {
        double nearest = Math.rint(value);
        return Math.abs(nearest - value) <= 0.15 ? nearest : value;
    }

    public double distanceSq(double px, double py, double pz) {
        double dx = this.x - px;
        double dy = this.y - py;
        double dz = this.z - pz;
        return dx * dx + dy * dy + dz * dz;
    }
}

