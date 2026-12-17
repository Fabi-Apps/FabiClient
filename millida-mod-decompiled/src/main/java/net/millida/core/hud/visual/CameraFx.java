/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.visual.blast.BlastEffects;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.cinema.Cinema;
import net.millida.core.hud.visual.flight.GlideFlight;
import net.millida.core.hud.visual.impact.HitStop;

public final class CameraFx {
    public static final int ROLL = 0;
    public static final int YAW = 1;
    public static final int PITCH = 2;
    public static final int ZOOM = 3;
    static final float STILL = 1.0E-4f;
    private static final float[] VIEW = new float[4];

    private CameraFx() {
    }

    public static float[] view(long nanos) {
        return CameraFx.view(nanos, System.currentTimeMillis());
    }

    public static float[] view(long nanos, long now) {
        float roll = GlideFlight.client().roll(nanos) + Cinema.tiltRoll(nanos);
        float[] shake = BlastEffects.shake(now);
        float yaw = shake == null ? 0.0f : shake[0];
        float pitch = (shake == null ? 0.0f : shake[1]) + Cinema.tiltPitch(now);
        float zoom = Cinema.zoom(now);
        HitStop stop = HitStop.client();
        if (stop.active(now) && EffectBudget.cameraAllowed("hit_stop")) {
            yaw += stop.yaw(now);
            pitch += stop.pitch(now);
            zoom += stop.zoom(now);
        }
        if (Math.abs(roll) < 1.0E-4f && Math.abs(yaw) < 1.0E-4f && Math.abs(pitch) < 1.0E-4f && zoom < 1.0E-4f) {
            return null;
        }
        CameraFx.VIEW[0] = roll;
        CameraFx.VIEW[1] = yaw;
        CameraFx.VIEW[2] = pitch;
        CameraFx.VIEW[3] = 1.0f + zoom;
        return VIEW;
    }
}

