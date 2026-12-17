/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class FreeLookCamera {
    static final double DEGREES_PER_UNIT = 0.15;
    static final float PITCH_LIMIT = 90.0f;
    static final long RETURN_MILLIS = 120L;
    private boolean looking;
    private boolean returning;
    private float yaw;
    private float pitch;
    private float fromYaw;
    private float fromPitch;
    private long releasedAt;

    public boolean turn(boolean active, double yawUnits, double pitchUnits, boolean invertPitch, float playerYaw, float playerPitch, long now) {
        if (!this.sync(active, playerYaw, playerPitch, now)) {
            return false;
        }
        this.yaw += (float)(yawUnits * 0.15);
        this.pitch = FreeLookCamera.clampPitch(this.pitch + (invertPitch ? -1.0f : 1.0f) * (float)(pitchUnits * 0.15));
        return true;
    }

    public float[] camera(boolean active, float playerYaw, float playerPitch, long now) {
        if (this.sync(active, playerYaw, playerPitch, now)) {
            return new float[]{this.yaw, this.pitch};
        }
        if (!this.returning) {
            return null;
        }
        float progress = (float)(now - this.releasedAt) / 120.0f;
        if (progress >= 1.0f || progress < 0.0f) {
            this.returning = false;
            return null;
        }
        float eased = 1.0f - (1.0f - progress) * (1.0f - progress) * (1.0f - progress);
        return new float[]{this.fromYaw + FreeLookCamera.wrap(playerYaw - this.fromYaw) * eased, this.fromPitch + (playerPitch - this.fromPitch) * eased};
    }

    public boolean sync(boolean active, float playerYaw, float playerPitch, long now) {
        if (active) {
            if (!this.looking) {
                float[] shown = this.returning ? this.camera(false, playerYaw, playerPitch, now) : null;
                this.yaw = shown == null ? playerYaw : shown[0];
                this.pitch = FreeLookCamera.clampPitch(shown == null ? playerPitch : shown[1]);
                this.looking = true;
                this.returning = false;
            }
            return true;
        }
        if (this.looking) {
            this.looking = false;
            this.returning = true;
            this.releasedAt = now;
            this.fromYaw = this.yaw;
            this.fromPitch = this.pitch;
        } else if (this.returning && now - this.releasedAt >= 120L) {
            this.returning = false;
        }
        return false;
    }

    public boolean looking() {
        return this.looking;
    }

    public boolean engaged() {
        return this.looking || this.returning;
    }

    static float clampPitch(float value) {
        return Math.max(-90.0f, Math.min(90.0f, value));
    }

    static float wrap(float degrees) {
        float value = degrees % 360.0f;
        if (value >= 180.0f) {
            value -= 360.0f;
        }
        if (value < -180.0f) {
            value += 360.0f;
        }
        return value;
    }
}

