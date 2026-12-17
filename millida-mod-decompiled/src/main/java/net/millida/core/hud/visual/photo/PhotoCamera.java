/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.photo;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.photo.PhotoLook;
import net.millida.core.hud.visual.photo.PhotoSession;

public final class PhotoCamera {
    public static final String ORBIT = "orbit";
    public static final String FREE = "free";
    public static final String ISO = "iso";
    public static final String[] MODES = new String[]{"orbit", "free", "iso"};
    public static final int KEY_W = 87;
    public static final int KEY_S = 83;
    public static final int KEY_A = 65;
    public static final int KEY_D = 68;
    public static final int KEY_SPACE = 32;
    public static final int KEY_SHIFT = 340;
    public static final int KEY_CONTROL = 341;
    static final double ISO_DISTANCE = 48.0;
    static final float ISO_FOV = 9.0f;
    static final float ISO_MIN_PITCH = 15.0f;
    static final double START_BACK = 4.0;
    static final double FREE_SPEED = 5.0;
    static final double FAST = 3.0;
    static final double MAX_RANGE = 96.0;
    static final double MAX_STEP_SECONDS = 0.1;
    private static volatile String chosen = "orbit";
    private static volatile boolean solo;
    private static volatile boolean hooked;
    private static volatile double eyeX;
    private static volatile double eyeY;
    private static volatile double eyeZ;
    private static volatile boolean eyeKnown;
    private static boolean freeStarted;
    private static double freeX;
    private static double freeY;
    private static double freeZ;
    private static long movedAt;
    private static final double[] POSITION;

    private PhotoCamera() {
    }

    public static void hooked() {
        if (!hooked && HudHooks.started()) {
            hooked = true;
            HudHooks.provide("visual.photo_camera");
        }
    }

    static void solo(boolean value) {
        solo = value;
    }

    public static String mode() {
        if (!(PhotoSession.orbiting() && solo && hooked && eyeKnown)) {
            return ORBIT;
        }
        return chosen;
    }

    static String chosen() {
        return chosen;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void reset() {
        chosen = ORBIT;
        Class<PhotoCamera> clazz = PhotoCamera.class;
        synchronized (PhotoCamera.class) {
            freeStarted = false;
            movedAt = Long.MIN_VALUE;
            // ** MonitorExit[var0] (shouldn't be in output)
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static String cycle() {
        if (!solo || !hooked) {
            chosen = ORBIT;
            return null;
        }
        String next = PhotoLook.next(MODES, chosen, 1);
        Class<PhotoCamera> clazz = PhotoCamera.class;
        synchronized (PhotoCamera.class) {
            freeStarted = false;
            movedAt = Long.MIN_VALUE;
            // ** MonitorExit[var1_1] (shouldn't be in output)
            chosen = next;
            return next;
        }
    }

    public static void eye(double x, double y, double z) {
        eyeX = x;
        eyeY = y;
        eyeZ = z;
        eyeKnown = true;
    }

    public static boolean holdsPlayer() {
        return FREE.equals(PhotoCamera.mode());
    }

    public static float fov(float current) {
        return ISO.equals(PhotoCamera.mode()) ? 9.0f : current;
    }

    public static double fov(double current) {
        return ISO.equals(PhotoCamera.mode()) ? 9.0 : current;
    }

    public static synchronized double[] position(long nanos) {
        String mode = PhotoCamera.mode();
        if (ORBIT.equals(mode)) {
            freeStarted = false;
            movedAt = Long.MIN_VALUE;
            return null;
        }
        float[] look = PhotoSession.camera();
        if (look == null) {
            return null;
        }
        double yaw = Math.toRadians(look[0]);
        double pitch = Math.toRadians(ISO.equals(mode) ? (double)Math.max(15.0f, look[1]) : (double)look[1]);
        double fx = -Math.sin(yaw) * Math.cos(pitch);
        double fy = -Math.sin(pitch);
        double fz = Math.cos(yaw) * Math.cos(pitch);
        if (ISO.equals(mode)) {
            PhotoCamera.POSITION[0] = eyeX - fx * 48.0;
            PhotoCamera.POSITION[1] = eyeY - fy * 48.0;
            PhotoCamera.POSITION[2] = eyeZ - fz * 48.0;
            return POSITION;
        }
        if (!freeStarted) {
            freeStarted = true;
            freeX = eyeX - fx * 4.0;
            freeY = eyeY - fy * 4.0;
            freeZ = eyeZ - fz * 4.0;
            movedAt = nanos;
        }
        double seconds = movedAt == Long.MIN_VALUE ? 0.0 : Math.max(0.0, Math.min(0.1, (double)(nanos - movedAt) / 1.0E9));
        movedAt = nanos;
        Hud hud = HudHooks.hud();
        if (hud != null && seconds > 0.0) {
            double dz;
            double dy;
            double forward = PhotoCamera.axis(hud, 87, 83);
            double right = PhotoCamera.axis(hud, 68, 65);
            double up = PhotoCamera.axis(hud, 32, 340);
            double speed = 5.0 * (hud.glfwDown(341) ? 3.0 : 1.0) * seconds;
            double flatX = -Math.sin(yaw);
            double flatZ = Math.cos(yaw);
            double dx = (freeX += (flatX * forward - Math.cos(yaw) * right) * speed) - eyeX;
            double range = Math.sqrt(dx * dx + (dy = (freeY += up * speed) - eyeY) * dy + (dz = (freeZ += (flatZ * forward - Math.sin(yaw) * right) * speed) - eyeZ) * dz);
            if (range > 96.0) {
                double keep = 96.0 / range;
                freeX = eyeX + dx * keep;
                freeY = eyeY + dy * keep;
                freeZ = eyeZ + dz * keep;
            }
        }
        PhotoCamera.POSITION[0] = freeX;
        PhotoCamera.POSITION[1] = freeY;
        PhotoCamera.POSITION[2] = freeZ;
        return POSITION;
    }

    static double axis(Hud hud, int plus, int minus) {
        return (hud.glfwDown(plus) ? 1.0 : 0.0) - (hud.glfwDown(minus) ? 1.0 : 0.0);
    }

    static {
        movedAt = Long.MIN_VALUE;
        POSITION = new double[3];
    }
}

