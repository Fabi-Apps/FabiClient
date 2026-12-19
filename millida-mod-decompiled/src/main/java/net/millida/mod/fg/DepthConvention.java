/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4fc
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Fg;
import net.millida.mod.fg.VersionCompat;
import org.joml.Matrix4fc;

public final class DepthConvention {
    private static final float MC_NEAR = 0.05f;
    private static boolean observed;
    private static boolean reversed;
    private static boolean zeroToOne;
    private static boolean logged;
    private static boolean loggedReversed;
    private static boolean loggedZeroToOne;

    private DepthConvention() {
    }

    public static void observe(Matrix4fc projection) {
        if (!(Math.abs(projection.m23() + 1.0f) > 0.001f) && !(Math.abs(projection.m33()) > 0.001f)) {
            boolean rev;
            float m22 = projection.m22();
            float m32 = projection.m32();
            boolean bl = rev = m32 > 0.0f;
            boolean zto = rev ? -m22 > -0.5f : -m22 + m32 / 0.05f > -0.5f;
            reversed = rev;
            zeroToOne = zto;
            observed = true;
            if (!logged || rev != loggedReversed || zto != loggedZeroToOne) {
                logged = true;
                loggedReversed = rev;
                loggedZeroToOne = zto;
                boolean versionRev = VersionCompat.isReversedDepth();
                Fg.LOGGER.info("FabiClient FG: \u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u043c\u0438\u0440\u0430 \u2014 {}, \u043a\u043b\u0438\u043f-z {}{}", new Object[]{rev ? "\u043e\u0431\u0440\u0430\u0449\u0451\u043d\u043d\u0430\u044f (\u0431\u043b\u0438\u0436\u043d\u0435\u0435 = 1)" : "\u043f\u0440\u044f\u043c\u0430\u044f (\u0431\u043b\u0438\u0436\u043d\u0435\u0435 = 0)", zto ? "0..1" : "-1..1", rev != versionRev ? " (\u043d\u0435 \u043a\u0430\u043a \u0443 \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u0438\u0433\u0440\u044b \u2014 \u0435\u0451 \u043f\u043e\u043c\u0435\u043d\u044f\u043b \u0434\u0440\u0443\u0433\u043e\u0439 \u043c\u043e\u0434, \u0432\u0435\u0440\u043e\u044f\u0442\u043d\u043e Iris)" : ""});
            }
        }
    }

    public static boolean reversed() {
        return observed ? reversed : VersionCompat.isReversedDepth();
    }

    public static boolean zeroToOne() {
        return observed ? zeroToOne : VersionCompat.isZeroToOneDepth();
    }
}

