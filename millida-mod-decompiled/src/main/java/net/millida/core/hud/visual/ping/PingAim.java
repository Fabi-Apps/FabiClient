/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.ping;

import java.util.function.Supplier;
import net.millida.core.hud.HudSnapshot;

public final class PingAim {
    public static final double EYE_HEIGHT = 1.62;
    public static final double LONG_RANGE = 256.0;
    private static volatile Supplier<double[]> longRay;

    private PingAim() {
    }

    public static double[] point(HudSnapshot game) {
        double[] dArray;
        boolean surface;
        boolean far = game.farDistance >= 0.0 && !Double.isNaN(game.farX);
        boolean bl = surface = game.surfaceDistance >= 0.0 && !Double.isNaN(game.surfaceX);
        if (far) {
            double[] dArray2 = new double[3];
            dArray2[0] = game.farX;
            dArray2[1] = game.farY;
            dArray = dArray2;
            dArray2[2] = game.farZ;
        } else if (surface) {
            double[] dArray3 = new double[3];
            dArray3[0] = game.surfaceX;
            dArray3[1] = game.surfaceY;
            dArray = dArray3;
            dArray3[2] = game.surfaceZ;
        } else {
            dArray = null;
        }
        double[] block = dArray;
        double blockDistance = far ? game.farDistance : game.surfaceDistance;
        double entity = game.aimDistance;
        if (entity >= 0.0 && (block == null || entity <= blockDistance + 0.05)) {
            return PingAim.along(game, entity);
        }
        return block;
    }

    public static void longRay(Supplier<double[]> value) {
        longRay = value;
    }

    public static double[] far(HudSnapshot game) {
        Supplier<double[]> ray = longRay;
        return ray == null ? PingAim.point(game) : ray.get();
    }

    static double[] eye(HudSnapshot game) {
        double yaw = Math.toRadians(game.yaw);
        double pitch = Math.toRadians(game.pitch);
        double cos = Math.cos(pitch);
        return new double[]{game.x, game.y + 1.62, game.z, -Math.sin(yaw) * cos, -Math.sin(pitch), Math.cos(yaw) * cos};
    }

    private static double[] along(HudSnapshot game, double distance) {
        double[] eye = PingAim.eye(game);
        return new double[]{eye[0] + eye[3] * distance, eye[1] + eye[4] * distance, eye[2] + eye[5] * distance};
    }
}

