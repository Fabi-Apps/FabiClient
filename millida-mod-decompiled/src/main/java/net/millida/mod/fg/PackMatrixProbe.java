/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package net.millida.mod.fg;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.IrisCompat;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class PackMatrixProbe {
    private static final long LOG_PERIOD_NANOS = 10000000000L;
    private static boolean resolved;
    private static Object state;
    private static Method getModelView;
    private static Method getProjection;
    private static long lastLogNanos;
    private static final Matrix4f scratch;
    private static final Vector4f point;
    private static final Vector4f view;

    private PackMatrixProbe() {
    }

    private static void resolve() {
        if (!resolved) {
            resolved = true;
            try {
                Class<?> c = Class.forName("net.irisshaders.iris.uniforms.CapturedRenderingState");
                Field instance = c.getField("INSTANCE");
                state = instance.get(null);
                getModelView = c.getMethod("getGbufferModelView", new Class[0]);
                getProjection = c.getMethod("getGbufferProjection", new Class[0]);
            }
            catch (Throwable var2) {
                state = null;
                Fg.LOGGER.info("FabiClient FG: \u043c\u0430\u0442\u0440\u0438\u0446\u044b \u043f\u0430\u043a\u0430 \u043d\u0435 \u0447\u0438\u0442\u0430\u044e\u0442\u0441\u044f (CapturedRenderingState \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d: {}) -- \u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430 \u0434\u0436\u0438\u0442\u0442\u0435\u0440\u0430 \u043f\u0430\u043a\u0430 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u0430", (Object)var2.toString());
            }
        }
    }

    public static void probe(Matrix4fc projCurr, Matrix4fc viewCurr, float jitterX, float jitterY, boolean stripped, boolean rotated) {
        long now = System.nanoTime();
        if (now - lastLogNanos >= 10000000000L && (jitterX != 0.0f || jitterY != 0.0f) && IrisCompat.isShaderPackInUse()) {
            PackMatrixProbe.resolve();
            if (state != null) {
                lastLogNanos = now;
                try {
                    Matrix4fc packView = (Matrix4fc)getModelView.invoke(state, new Object[0]);
                    Matrix4fc packProj = (Matrix4fc)getProjection.invoke(state, new Object[0]);
                    if (packView == null || packProj == null) {
                        return;
                    }
                    scratch.set(projCurr).mul(viewCurr).invert();
                    scratch.transform(point.set(0.0f, 0.0f, 0.5f, 1.0f));
                    point.div(PackMatrixProbe.point.w);
                    PackMatrixProbe.point.w = 1.0f;
                    packView.transform(view.set((Vector4fc)point));
                    float fw = packProj.m03() * PackMatrixProbe.view.x + packProj.m13() * PackMatrixProbe.view.y + packProj.m23() * PackMatrixProbe.view.z + packProj.m33();
                    float fullX = (packProj.m00() * PackMatrixProbe.view.x + packProj.m10() * PackMatrixProbe.view.y + packProj.m20() * PackMatrixProbe.view.z + packProj.m30()) / fw;
                    float fullY = (packProj.m01() * PackMatrixProbe.view.x + packProj.m11() * PackMatrixProbe.view.y + packProj.m21() * PackMatrixProbe.view.z + packProj.m31()) / fw;
                    float dw = packProj.m23() * PackMatrixProbe.view.z + packProj.m33();
                    float diagX = (packProj.m00() * PackMatrixProbe.view.x + packProj.m30()) / dw;
                    float diagY = (packProj.m11() * PackMatrixProbe.view.y + packProj.m31()) / dw;
                    String full = PackMatrixProbe.ratio(-fullX, -fullY, jitterX, jitterY);
                    String diag = PackMatrixProbe.ratio(-diagX, -diagY, jitterX, jitterY);
                    float tol = 0.02f * (float)Math.hypot(jitterX, jitterY) + 1.0E-7f;
                    boolean fullOk = Math.hypot(fullX + jitterX, fullY + jitterY) < (double)tol;
                    boolean diagOk = Math.hypot(diagX + jitterX, diagY + jitterY) < (double)tol;
                    boolean vertOk = stripped ? diagOk : fullOk;
                    Fg.LOGGER.info("FabiClient FG: \u0434\u0436\u0438\u0442\u0442\u0435\u0440 \u043f\u0430\u043a\u0430 (Iris, \u0446\u0435\u043d\u0442\u0440 \u044d\u043a\u0440\u0430\u043d\u0430) -- {}; \u043f\u0440\u043e\u0435\u043a\u0446\u0438\u0435\u0439 \u0446\u0435\u043b\u0438\u043a\u043e\u043c {}, \u0443\u0440\u0435\u0437\u0430\u043d\u043d\u043e\u0439 {}; \u0432\u0435\u0440\u0448\u0438\u043d\u044b \u043f\u0430\u043a\u0430 {}, \u0432\u043e\u0441\u0441\u0442\u0430\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 \u043f\u043e \u044d\u043a\u0440\u0430\u043d\u0443 {}", new Object[]{rotated ? "\u043f\u043e\u0432\u043e\u0440\u043e\u0442\u043e\u043c \u0432\u0438\u0434\u0430, \u043f\u043e\u043a\u0430\u0447\u0438\u0432\u0430\u043d\u0438\u0435 \u0432 \u0432\u0438\u0434\u0435" : (stripped ? "\u0441\u0434\u0432\u0438\u0433\u043e\u043c \u0432\u0438\u0434\u0430" : "\u0432 \u043f\u0440\u043e\u0435\u043a\u0446\u0438\u0438"), full, diag, vertOk ? "\u0441\u0445\u043e\u0434\u044f\u0442\u0441\u044f" : "\u041d\u0415 \u0421\u0425\u041e\u0414\u042f\u0422\u0421\u042f", fullOk ? "\u0441\u0445\u043e\u0434\u0438\u0442\u0441\u044f" : "\u041d\u0415 \u0421\u0425\u041e\u0414\u0418\u0422\u0421\u042f"});
                    PackMatrixProbe.logScreenError(projCurr, viewCurr, packProj, packView, jitterX, jitterY);
                }
                catch (Throwable var22) {
                    state = null;
                    Fg.LOGGER.info("FabiClient FG: \u043c\u0430\u0442\u0440\u0438\u0446\u044b \u043f\u0430\u043a\u0430 \u043d\u0435 \u0447\u0438\u0442\u0430\u044e\u0442\u0441\u044f ({}) -- \u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430 \u0434\u0436\u0438\u0442\u0442\u0435\u0440\u0430 \u043f\u0430\u043a\u0430 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u0430", (Object)var22.toString());
                }
            }
        }
    }

    private static void logScreenError(Matrix4fc projCurr, Matrix4fc viewCurr, Matrix4fc packProj, Matrix4fc packView, float jx, float jy) {
        Matrix4f ours = new Matrix4f(projCurr);
        ours.m20(ours.m20() + jx).m21(ours.m21() + jy);
        ours.mul(viewCurr);
        Matrix4f pack = new Matrix4f(packProj).mul(packView);
        Matrix4f invView = new Matrix4f(viewCurr).invert();
        StringBuilder sb = new StringBuilder();
        for (float dist : new float[]{4.0f, 16.0f, 64.0f}) {
            float worst = 0.0f;
            for (float sx : new float[]{0.0f, 0.8f}) {
                Vector4f p = new Vector4f(sx * dist, 0.3f * dist, -dist, 1.0f).mul((Matrix4fc)invView);
                Vector4f a = new Vector4f((Vector4fc)p).mul((Matrix4fc)ours);
                Vector4f b = new Vector4f((Vector4fc)p).mul((Matrix4fc)pack);
                float dx = (a.x / a.w - b.x / b.w) * 0.5f * 2560.0f;
                float dy = (a.y / a.w - b.y / b.w) * 0.5f * 1440.0f;
                worst = Math.max(worst, (float)Math.hypot(dx, dy));
            }
            sb.append(String.format(Locale.ROOT, " %.0f \u0431\u043b -- %.2f px;", Float.valueOf(dist), Float.valueOf(worst)));
        }
        Matrix4f r = new Matrix4f(packView).mul((Matrix4fc)invView);
        double tr = Math.max(-1.0, Math.min(3.0, (double)(r.m00() + r.m11() + r.m22())));
        double angle = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, (tr - 1.0) / 2.0))));
        float projDiff = 0.0f;
        for (int c = 0; c < 4; ++c) {
            projDiff = Math.max(projDiff, Math.abs(packProj.get(c, 0) - projCurr.get(c, 0) - (c == 2 ? jx : 0.0f)));
            projDiff = Math.max(projDiff, Math.abs(packProj.get(c, 1) - projCurr.get(c, 1) - (c == 2 ? jy : 0.0f)));
            projDiff = Math.max(projDiff, Math.abs(packProj.get(c, 3) - projCurr.get(c, 3)));
        }
        Fg.LOGGER.info("FabiClient FG: \u043c\u0430\u0442\u0440\u0438\u0446\u044b \u043f\u0430\u043a\u0430 \u043f\u0440\u043e\u0442\u0438\u0432 \u043d\u0430\u0448\u0438\u0445, \u0432 \u0432\u044b\u0445\u043e\u0434\u043d\u044b\u0445 px:{} \u0443\u0433\u043e\u043b \u0432\u0438\u0434\u043e\u0432 {} \u0433\u0440\u0430\u0434, \u043f\u0440\u043e\u0435\u043a\u0446\u0438\u0438 x/y/w \u0434\u043e {}; \u0441\u0434\u0432\u0438\u0433 \u0432\u0438\u0434\u0430 \u043f\u0430\u043a\u0430 {} \u0431\u043b", new Object[]{sb, String.format(Locale.ROOT, "%.4f", angle), String.format(Locale.ROOT, "%.5f", Float.valueOf(projDiff)), String.format(Locale.ROOT, "%.4f", Math.sqrt(r.m30() * r.m30() + r.m31() * r.m31() + r.m32() * r.m32()))});
    }

    private static String ratio(float x, float y, float jx, float jy) {
        double len2 = (double)jx * (double)jx + (double)jy * (double)jy;
        double r = len2 > 0.0 ? (double)(x * jx + y * jy) / len2 : 0.0;
        return String.format(Locale.ROOT, "x%.2f", r);
    }

    static {
        scratch = new Matrix4f();
        point = new Vector4f();
        view = new Vector4f();
    }
}

