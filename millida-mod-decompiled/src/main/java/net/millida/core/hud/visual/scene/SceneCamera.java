/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.Lobby;
import net.millida.core.hud.visual.scene.ScenePose;
import net.millida.core.hud.visual.scene.SceneShot;

final class SceneCamera {
    static final long MOVE_NANOS = 1600000000L;
    static final long INTRO_NANOS = 3000000000L;
    static final float PARALLAX_YAW = (float)Math.toRadians(2.5);
    static final float PARALLAX_PITCH = (float)Math.toRadians(1.5);
    static final float PARALLAX_SHIFT = 0.7f;
    static final float PITCH_LIMIT = (float)Math.toRadians(70.0);
    static final float HUB_PULL = 0.65f;
    static final float LIFT = 0.12f;
    static final float MAX_LIFT = 2.0f;
    private static final float SETTLED = 0.002f;
    private static final float FOLLOW = 5.0f;
    private static final float TWO_PI = (float)Math.PI * 2;
    private final long origin;
    private Lobby lobby;
    private SceneShot shot;
    private float[] from;
    private long switchAt;
    private long duration;
    private float turn;
    private float aimX;
    private float aimY;
    private float mouseX;
    private float mouseY;
    private long smoothedAt;

    SceneCamera(long origin) {
        this.origin = origin;
    }

    synchronized void use(Lobby next, long now) {
        if (next == null || next == this.lobby) {
            return;
        }
        this.lobby = next;
        this.from = this.shot == null ? null : next.intro();
        this.switchAt = now;
        this.duration = 3000000000L;
        this.settleTurn(now);
    }

    synchronized void aim(SceneShot wanted, long now) {
        if (wanted == null || wanted == this.shot) {
            return;
        }
        if (this.lobby != null && this.lobby.still()) {
            this.shot = wanted;
            this.from = null;
            this.turn = 0.0f;
            return;
        }
        if (this.shot == null) {
            this.shot = wanted;
            this.from = wanted == SceneShot.TITLE && this.lobby != null ? this.lobby.intro() : null;
            this.switchAt = now;
            this.duration = 3000000000L;
            this.settleTurn(now);
            return;
        }
        this.from = this.lobby == null ? null : this.frame(now);
        this.shot = wanted;
        this.switchAt = now;
        this.duration = 1600000000L;
        this.settleTurn(now);
    }

    private void settleTurn(long now) {
        if (this.from == null || this.lobby == null) {
            this.turn = 0.0f;
            return;
        }
        float target = SceneCamera.look((float[])this.shotFrame((SceneShot)(this.shot == null ? SceneShot.TITLE : this.shot), (long)now)).yaw;
        this.turn = SceneCamera.shortest(target - SceneCamera.look((float[])this.from).yaw);
    }

    synchronized SceneShot shot() {
        return this.shot;
    }

    synchronized void mouse(float x, float y, boolean enabled) {
        this.aimX = enabled ? SceneCamera.clamp(x) : 0.0f;
        this.aimY = enabled ? SceneCamera.clamp(y) : 0.0f;
    }

    synchronized boolean moving(long now) {
        return this.transitioning(now) || Math.abs(this.aimX - this.mouseX) > 0.002f || Math.abs(this.aimY - this.mouseY) > 0.002f;
    }

    synchronized ScenePose pose(long now) {
        this.follow(now);
        ScenePose base = SceneCamera.look(this.frame(now));
        float rightX = (float)Math.cos(base.yaw);
        float rightZ = (float)(-Math.sin(base.yaw));
        float shiftX = this.mouseX * 0.7f;
        float shiftY = -this.mouseY * 0.7f * 0.5f;
        float pitch = Math.max(-PITCH_LIMIT, Math.min(PITCH_LIMIT, base.pitch - this.mouseY * PARALLAX_PITCH));
        return new ScenePose(base.x + rightX * shiftX, base.y + shiftY, base.z + rightZ * shiftX, base.yaw + this.mouseX * PARALLAX_YAW, pitch, base.fov);
    }

    private boolean transitioning(long now) {
        return this.from != null && now - this.switchAt < this.duration;
    }

    private void follow(long now) {
        if (this.smoothedAt == 0L) {
            this.smoothedAt = now;
            this.mouseX = this.aimX;
            this.mouseY = this.aimY;
            return;
        }
        float seconds = Math.min(0.25f, Math.max(0.0f, (float)(now - this.smoothedAt) / 1.0E9f));
        this.smoothedAt = now;
        float blend = 1.0f - (float)Math.exp(-seconds * 5.0f);
        this.mouseX += (this.aimX - this.mouseX) * blend;
        this.mouseY += (this.aimY - this.mouseY) * blend;
    }

    float[] frame(long now) {
        float[] to = this.shotFrame(this.shot == null ? SceneShot.TITLE : this.shot, now);
        if (!this.transitioning(now)) {
            return to;
        }
        return SceneCamera.blend(this.from, to, SceneCamera.ease((float)(now - this.switchAt) / (float)this.duration), this.lobby.hub(), this.turn);
    }

    float[] shotFrame(SceneShot wanted, long now) {
        return this.lobby.frame(wanted, (float)(now - this.origin) / 1.0E9f);
    }

    static float[] blend(float[] from, float[] to, float t, float[] hub) {
        return SceneCamera.blend(from, to, t, hub, SceneCamera.shortest(SceneCamera.look((float[])to).yaw - SceneCamera.look((float[])from).yaw));
    }

    static float[] blend(float[] from, float[] to, float t, float[] hub, float turn) {
        float midX = (from[0] + to[0]) * 0.5f;
        float midY = (from[1] + to[1]) * 0.5f;
        float midZ = (from[2] + to[2]) * 0.5f;
        float travel = SceneCamera.distance(from[0], from[1], from[2], to[0], to[1], to[2]);
        float lift = Math.min(2.0f, travel * 0.12f);
        float controlX = midX + (hub[0] - midX) * 0.65f;
        float controlY = midY + (hub[1] - midY) * 0.65f + lift;
        float controlZ = midZ + (hub[2] - midZ) * 0.65f;
        float rest = 1.0f - t;
        float a = rest * rest;
        float b = 2.0f * rest * t;
        float c = t * t;
        float eyeX = from[0] * a + controlX * b + to[0] * c;
        float eyeY = from[1] * a + controlY * b + to[1] * c;
        float eyeZ = from[2] * a + controlZ * b + to[2] * c;
        ScenePose start = SceneCamera.look(from);
        ScenePose end = SceneCamera.look(to);
        float yaw = start.yaw + (turn + SceneCamera.shortest(end.yaw - start.yaw - turn)) * t;
        float pitch = start.pitch + (end.pitch - start.pitch) * t;
        float reach = SceneCamera.distance(from[0], from[1], from[2], from[3], from[4], from[5]) * rest + SceneCamera.distance(to[0], to[1], to[2], to[3], to[4], to[5]) * t;
        float cosPitch = (float)Math.cos(pitch);
        return new float[]{eyeX, eyeY, eyeZ, eyeX + (float)Math.sin(yaw) * cosPitch * reach, eyeY + (float)Math.sin(pitch) * reach, eyeZ + (float)Math.cos(yaw) * cosPitch * reach, from[6] + (to[6] - from[6]) * t};
    }

    static ScenePose look(float[] frame) {
        ScenePose raw = ScenePose.looking(new float[]{frame[0], frame[1], frame[2]}, new float[]{frame[3], frame[4], frame[5]}, frame[6]);
        float pitch = Math.max(-PITCH_LIMIT, Math.min(PITCH_LIMIT, raw.pitch));
        return new ScenePose(raw.x, raw.y, raw.z, raw.yaw, pitch, raw.fov);
    }

    static float shortest(float angle) {
        float wrapped = angle % ((float)Math.PI * 2);
        if ((double)wrapped > Math.PI) {
            wrapped -= (float)Math.PI * 2;
        } else if ((double)wrapped < -Math.PI) {
            wrapped += (float)Math.PI * 2;
        }
        return wrapped;
    }

    static float ease(float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        return clamped < 0.5f ? 4.0f * clamped * clamped * clamped : 1.0f - (float)Math.pow(-2.0f * clamped + 2.0f, 3.0) / 2.0f;
    }

    private static float distance(float ax, float ay, float az, float bx, float by, float bz) {
        float dx = bx - ax;
        float dy = by - ay;
        float dz = bz - az;
        return Math.max(0.5f, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
    }

    private static float clamp(float value) {
        return Math.max(-1.0f, Math.min(1.0f, value));
    }
}

