/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  org.lwjgl.opengl.GL
 */
package net.millida.mod.fg;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.i18n.Lang;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.VersionCompat;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL;

public final class FailSafe {
    private static final Pattern INTEL_MODEL = Pattern.compile("(?:hd|iris(?: pro| plus)?|uhd) graphics (\\d{3,4})");
    private static volatile boolean tripped;
    private static boolean notified;
    private static Boolean oldIntel;

    private FailSafe() {
    }

    public static boolean isTripped() {
        return tripped;
    }

    public static boolean guard(String where, Runnable body) {
        if (tripped) {
            return false;
        }
        try {
            body.run();
            return true;
        }
        catch (Throwable var3) {
            FailSafe.trip(where, var3);
            return false;
        }
    }

    public static void trip(String where, Throwable cause) {
        if (!tripped) {
            tripped = true;
            Fg.LOGGER.error("FabiClient FG: \u0441\u0431\u043e\u0439 \u043d\u0430 \u043f\u0443\u0442\u0438 \u043a\u0430\u0434\u0440\u0430 ({}) \u2014 \u0430\u043f\u0441\u043a\u0435\u0439\u043b \u0438 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432 \u0412\u042b\u041a\u041b\u042e\u0427\u0415\u041d\u042b \u0434\u043e \u043a\u043e\u043d\u0446\u0430 \u0441\u0435\u0441\u0441\u0438\u0438, \u0438\u0433\u0440\u0430 \u043f\u0440\u043e\u0434\u043e\u043b\u0436\u0438\u0442 \u0440\u0438\u0441\u043e\u0432\u0430\u0442\u044c \u043a\u0430\u043a \u043e\u0431\u044b\u0447\u043d\u043e. \u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u0432 \u0444\u0430\u0439\u043b\u0435 \u043d\u0435 \u0438\u0437\u043c\u0435\u043d\u0435\u043d\u044b", (Object)where, (Object)cause);
        }
    }

    public static boolean noGlContext() {
        boolean current;
        if (tripped) {
            return true;
        }
        try {
            current = GL.getCapabilities() != null;
        }
        catch (Throwable var2) {
            current = false;
        }
        if (!current) {
            FailSafe.trip("\u043d\u0435\u0442 \u043a\u043e\u043d\u0442\u0435\u043a\u0441\u0442\u0430 OpenGL (\u0440\u0435\u043d\u0434\u0435\u0440 Vulkan)", new IllegalStateException("no current OpenGL context"));
        }
        return !current;
    }

    public static boolean oldIntelDriver() {
        if (oldIntel == null) {
            String renderer;
            try {
                renderer = GpuCompat.rendererName();
            }
            catch (Throwable absent) {
                renderer = null;
            }
            oldIntel = FailSafe.isOldIntel(renderer);
        }
        if (oldIntel.booleanValue() && !tripped) {
            FailSafe.trip("\u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0430 Intel \u0441\u0442\u0430\u0440\u043e\u0433\u043e \u043f\u043e\u043a\u043e\u043b\u0435\u043d\u0438\u044f: \u0434\u0440\u0430\u0439\u0432\u0435\u0440 \u043f\u0430\u0434\u0430\u0435\u0442 \u0432 glBlitFramebuffer", new IllegalStateException(oldIntel.toString()));
        }
        return oldIntel;
    }

    static boolean isOldIntel(String renderer) {
        if (renderer == null) {
            return false;
        }
        String name = renderer.toLowerCase(Locale.ROOT);
        if (!name.contains("intel") || name.contains("arc") || name.contains("xe")) {
            return false;
        }
        Matcher model = INTEL_MODEL.matcher(name);
        if (!model.find()) {
            return false;
        }
        int number = Integer.parseInt(model.group(1));
        return number >= 1000 ? number <= 6000 : number < 500;
    }

    public static void notifyPlayerIfNeeded() {
        class_310 mc;
        if (tripped && !notified && (mc = class_310.method_1551()) != null && mc.field_1724 != null) {
            notified = true;
            try {
                VersionCompat.sendText(mc.field_1724, Lang.or("fg.fail_safe", "FabiClient: \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0430 \u043d\u0435 \u0441\u043f\u0440\u0430\u0432\u0438\u043b\u0430\u0441\u044c \u0441 \u0430\u043f\u0441\u043a\u0435\u0439\u043b\u043e\u043c \u0438\u043b\u0438 \u0433\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u0435\u0439 \u043a\u0430\u0434\u0440\u043e\u0432, \u043e\u043d\u0438 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u044b \u0434\u043e \u043f\u0435\u0440\u0435\u0437\u0430\u043f\u0443\u0441\u043a\u0430 \u043c\u043e\u0434\u0443\u043b\u044f. \u0418\u0433\u0440\u0430 \u0440\u0438\u0441\u0443\u0435\u0442 \u043a\u0430\u043a \u043e\u0431\u044b\u0447\u043d\u043e, \u043f\u043e\u0434\u0440\u043e\u0431\u043d\u043e\u0441\u0442\u0438 \u0432 latest.log"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    public static void rearm() {
        tripped = false;
        notified = false;
    }
}

