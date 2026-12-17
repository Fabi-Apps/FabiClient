/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

public final class SpatialMixer {
    public static final float UNKNOWN_POSITION_GAIN = 0.5f;
    public static final float FAR_EAR = 0.3f;
    public static final Gain SILENT = new Gain(0.0f, 0.0f);
    public static final Gain CENTERED = new Gain(1.0f, 1.0f);
    public static final Gain UNKNOWN = new Gain(0.5f, 0.5f);

    private SpatialMixer() {
    }

    public static Gain gain(double[] listener, float yaw, double[] speaker, double maxDistance) {
        if (listener == null || speaker == null) {
            return UNKNOWN;
        }
        if (maxDistance <= 0.0) {
            return SILENT;
        }
        double dx = speaker[0] - listener[0];
        double dy = speaker[1] - listener[1];
        double dz = speaker[2] - listener[2];
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance >= maxDistance) {
            return SILENT;
        }
        float volume = (float)(1.0 - distance / maxDistance);
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 1.0E-6) {
            return new Gain(volume, volume);
        }
        float pan = (float)SpatialMixer.pan(dx / horizontal, dz / horizontal, yaw) * (float)(horizontal / distance);
        float far = 1.0f - 0.7f * Math.abs(pan);
        float left = pan > 0.0f ? far : 1.0f;
        float right = pan < 0.0f ? far : 1.0f;
        return new Gain(volume * left, volume * right);
    }

    static double pan(double nx, double nz, float yaw) {
        double radians = Math.toRadians(yaw);
        double rightX = -Math.cos(radians);
        double rightZ = -Math.sin(radians);
        return Math.max(-1.0, Math.min(1.0, nx * rightX + nz * rightZ));
    }

    public static final class Gain {
        public final float left;
        public final float right;

        public Gain(float left, float right) {
            this.left = left;
            this.right = right;
        }
    }
}

