/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.cinema;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.cinema.CinemaLook;
import net.millida.core.hud.visual.cinema.CinemaTimeline;
import net.millida.core.hud.visual.cinema.TiltMotion;
import net.millida.core.hud.visual.photo.PhotoSession;

public final class Cinema {
    private static final CinemaTimeline TIMELINE = new CinemaTimeline();
    private static final CinemaTimeline.Settings SETTINGS = new CinemaTimeline.Settings();
    private static final TiltMotion TILT = new TiltMotion();

    private Cinema() {
    }

    public static CinemaTimeline timeline() {
        return TIMELINE;
    }

    public static CinemaTimeline.Settings settings() {
        return SETTINGS;
    }

    public static TiltMotion tilt() {
        return TILT;
    }

    public static float desaturation(long now) {
        float transitions = HudHooks.active("cinematic_transitions") ? TIMELINE.desaturation(now) : 0.0f;
        return Math.max(transitions, Math.max(CinemaLook.desaturation(), PhotoSession.desaturation()));
    }

    public static float zoom(long now) {
        return EffectBudget.cameraAllowed("cinematic_transitions") ? TIMELINE.zoom(now) : 0.0f;
    }

    public static float tiltRoll(long nanos) {
        if (!EffectBudget.cameraAllowed("camera_tilt")) {
            TILT.reset();
            return 0.0f;
        }
        return TILT.roll(nanos);
    }

    public static float tiltPitch(long now) {
        return EffectBudget.cameraAllowed("camera_tilt") ? TILT.pitch(now) : 0.0f;
    }

    public static boolean hidesHud() {
        return CinemaLook.hidesHud() || PhotoSession.orbiting();
    }
}

