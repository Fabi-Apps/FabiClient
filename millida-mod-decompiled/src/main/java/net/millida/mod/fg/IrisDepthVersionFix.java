/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 */
package net.millida.mod.fg;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.IrisCompat;
import net.minecraft.class_276;

public final class IrisDepthVersionFix {
    private static boolean resolved;
    private static boolean available;
    private static Field versionField;
    private static Field colorVersionField;
    private static int counter;
    private static WeakReference<class_276> stampedTarget;
    private static int stampedValue;

    private IrisDepthVersionFix() {
    }

    public static void bump(class_276 target) {
        if (target != null && IrisCompat.isIrisLoaded()) {
            if (!resolved) {
                IrisDepthVersionFix.resolve();
            }
            if (available) {
                try {
                    if (stampedTarget != null && stampedTarget.get() == target && versionField.getInt(target) == stampedValue) {
                        return;
                    }
                    stampedValue = ++counter;
                    versionField.setInt(target, stampedValue);
                    if (colorVersionField != null) {
                        colorVersionField.setInt(target, stampedValue);
                    }
                    stampedTarget = new WeakReference<class_276>(target);
                }
                catch (Throwable var2) {
                    available = false;
                    Fg.LOGGER.warn("IrisDepthVersionFix: \u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u0431\u043d\u043e\u0432\u0438\u0442\u044c iris$depthBufferVersion \u2014 \u043e\u043a\u043a\u043b\u044e\u0437\u0438\u044f \u043e\u0431\u043b\u0430\u043a\u043e\u0432/\u0442\u0443\u043c\u0430\u043d\u0430 \u043f\u043e\u0434 \u0448\u0435\u0439\u0434\u0435\u0440\u0430\u043c\u0438 \u043c\u043e\u0436\u0435\u0442 \u0431\u044b\u0442\u044c \u0441\u043b\u043e\u043c\u0430\u043d\u0430", var2);
                }
            }
        }
    }

    private static void resolve() {
        Field f;
        resolved = true;
        try {
            f = class_276.class.getDeclaredField("iris$depthBufferVersion");
            f.setAccessible(true);
            versionField = f;
            available = true;
            Fg.LOGGER.info("IrisDepthVersionFix: \u0430\u043a\u0442\u0438\u0432\u0435\u043d \u2014 \u043f\u0440\u0430\u0432\u043b\u044e \u043a\u044d\u0448 \u0433\u043b\u0443\u0431\u0438\u043d\u044b Iris \u043f\u0440\u0438 \u043f\u043e\u0434\u043c\u0435\u043d\u0435 render target");
        }
        catch (Throwable var2) {
            available = false;
            Fg.LOGGER.info("IrisDepthVersionFix: \u043f\u043e\u043b\u0435 iris$depthBufferVersion \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u043e \u2014 \u0444\u0438\u043a\u0441 \u043d\u0435 \u0430\u043a\u0442\u0438\u0432\u0435\u043d (\u0434\u0440\u0443\u0433\u0430\u044f \u0432\u0435\u0440\u0441\u0438\u044f Iris?); \u043e\u043a\u043a\u043b\u044e\u0437\u0438\u044f \u043e\u0431\u043b\u0430\u043a\u043e\u0432 \u043f\u043e\u0434 \u0448\u0435\u0439\u0434\u0435\u0440\u0430\u043c\u0438 \u043c\u043e\u0436\u0435\u0442 \u0431\u044b\u0442\u044c \u043d\u0430\u0440\u0443\u0448\u0435\u043d\u0430");
        }
        if (available) {
            try {
                f = class_276.class.getDeclaredField("iris$colorBufferVersion");
                f.setAccessible(true);
                colorVersionField = f;
                Fg.LOGGER.info("IrisDepthVersionFix: \u043f\u0440\u0430\u0432\u043b\u044e \u0438 \u0432\u0435\u0440\u0441\u0438\u044e \u0446\u0432\u0435\u0442\u0430 \u2014 \u0444\u0438\u043d\u0430\u043b\u044c\u043d\u044b\u0439 \u043f\u0440\u043e\u0445\u043e\u0434 Iris \u043f\u0435\u0440\u0435\u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u0442\u0441\u044f \u043a \u043d\u043e\u0432\u043e\u0439 \u0446\u0435\u043b\u0438 \u043c\u0438\u0440\u0430");
            }
            catch (Throwable var1) {
                colorVersionField = null;
            }
        }
    }

    static {
        counter = 0x40000000;
    }
}

