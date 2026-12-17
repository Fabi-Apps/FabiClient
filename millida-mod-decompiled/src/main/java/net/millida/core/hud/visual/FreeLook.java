/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.FreeLookCamera;
import net.millida.core.hud.visual.photo.PhotoSession;

public final class FreeLook {
    private static final FreeLookCamera CAMERA = new FreeLookCamera();

    private FreeLook() {
    }

    private static boolean active() {
        return HudHooks.active("freelook");
    }

    private static long now() {
        return System.nanoTime() / 1000000L;
    }

    public static synchronized boolean turn(double yawUnits, double pitchUnits, float playerYaw, float playerPitch) {
        if (PhotoSession.turn(yawUnits, pitchUnits, HudHooks.bool("freelook", "invertPitch"))) {
            return true;
        }
        return CAMERA.turn(FreeLook.active(), yawUnits, pitchUnits, HudHooks.bool("freelook", "invertPitch"), playerYaw, playerPitch, FreeLook.now());
    }

    public static synchronized float[] camera(float playerYaw, float playerPitch) {
        float[] photo = PhotoSession.camera();
        if (photo != null) {
            return photo;
        }
        return CAMERA.camera(FreeLook.active(), playerYaw, playerPitch, FreeLook.now());
    }

    public static synchronized void tick(float playerYaw, float playerPitch) {
        CAMERA.sync(FreeLook.active(), playerYaw, playerPitch, FreeLook.now());
    }

    public static synchronized boolean looking() {
        return PhotoSession.orbiting() || CAMERA.looking();
    }

    public static synchronized boolean on() {
        return PhotoSession.orbiting() || CAMERA.engaged();
    }

    public static boolean thirdPerson() {
        return PhotoSession.orbiting() || HudHooks.bool("freelook", "thirdPerson");
    }

    static float clampPitch(float value) {
        return FreeLookCamera.clampPitch(value);
    }
}

