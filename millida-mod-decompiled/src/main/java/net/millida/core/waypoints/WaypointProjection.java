/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

public final class WaypointProjection {
    public static final double EYE_HEIGHT = 1.62;
    static final double NEAR = 0.05;

    private WaypointProjection() {
    }

    public static double[] project(double eyeX, double eyeY, double eyeZ, float yawDegrees, float pitchDegrees, double fovDegrees, int width, int height, double px, double py, double pz) {
        if (width <= 0 || height <= 0) {
            return null;
        }
        double yaw = Math.toRadians(yawDegrees);
        double pitch = Math.toRadians(pitchDegrees);
        double fx = -Math.sin(yaw) * Math.cos(pitch);
        double fy = -Math.sin(pitch);
        double fz = Math.cos(yaw) * Math.cos(pitch);
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);
        double ux = -rz * fy;
        double uy = rz * fx - rx * fz;
        double uz = rx * fy;
        double dx = px - eyeX;
        double dy = py - eyeY;
        double dz = pz - eyeZ;
        double depth = dx * fx + dy * fy + dz * fz;
        if (depth < 0.05) {
            return null;
        }
        double right = dx * rx + dz * rz;
        double up = dx * ux + dy * uy + dz * uz;
        double fov = Math.max(10.0, Math.min(170.0, fovDegrees));
        double tanY = Math.tan(Math.toRadians(fov) / 2.0);
        double tanX = tanY * (double)width / (double)height;
        double sx = (double)width / 2.0 + right / (depth * tanX) * (double)width / 2.0;
        double sy = (double)height / 2.0 - up / (depth * tanY) * (double)height / 2.0;
        return new double[]{sx, sy};
    }
}

