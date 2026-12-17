/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

final class ScenePose {
    final float x;
    final float y;
    final float z;
    final float yaw;
    final float pitch;
    final float fov;

    ScenePose(float x, float y, float z, float yaw, float pitch, float fov) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.fov = fov;
    }

    static ScenePose looking(float[] eye, float[] target, float fov) {
        float dx = target[0] - eye[0];
        float dy = target[1] - eye[1];
        float dz = target[2] - eye[2];
        float flat = (float)Math.sqrt(dx * dx + dz * dz);
        return new ScenePose(eye[0], eye[1], eye[2], (float)Math.atan2(dx, dz), (float)Math.atan2(dy, flat), fov);
    }
}

