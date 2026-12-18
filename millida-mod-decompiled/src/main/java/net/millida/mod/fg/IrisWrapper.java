/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.nio.file.Path;
import net.millida.mod.fg.Fg;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class IrisWrapper {
    private static boolean initialized;
    private static boolean available;
    private static Object irisApiInstance;
    private static Method isShaderPackInUseMethod;
    private static boolean packInfoAvailable;
    private static Method getCurrentPackNameMethod;
    private static Method getShaderpacksDirectoryMethod;
    private static Method reloadMethod;

    private IrisWrapper() {
    }

    private static synchronized void init() {
        if (!initialized) {
            initialized = true;
            try {
                Class<?> irisApi = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisApiInstance = irisApi.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                isShaderPackInUseMethod = irisApi.getMethod("isShaderPackInUse", new Class[0]);
                available = irisApiInstance != null;
            }
            catch (Throwable var2) {
                Fg.LOGGER.warn("Iris \u043e\u0431\u043d\u0430\u0440\u0443\u0436\u0435\u043d, \u043d\u043e IrisApi v0 \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d \u2014 \u0438\u043d\u0442\u0435\u0433\u0440\u0430\u0446\u0438\u044f \u043e\u0442\u043a\u043b\u044e\u0447\u0435\u043d\u0430", var2);
                available = false;
            }
            try {
                Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
                getCurrentPackNameMethod = iris.getMethod("getCurrentPackName", new Class[0]);
                getShaderpacksDirectoryMethod = iris.getMethod("getShaderpacksDirectory", new Class[0]);
                reloadMethod = iris.getMethod("reload", new Class[0]);
                packInfoAvailable = true;
            }
            catch (Throwable var1) {
                Fg.LOGGER.warn("Iris \u043e\u0431\u043d\u0430\u0440\u0443\u0436\u0435\u043d, \u043d\u043e \u0432\u043d\u0443\u0442\u0440\u0435\u043d\u043d\u0438\u0435 \u043c\u0435\u0442\u043e\u0434\u044b \u0440\u0430\u0431\u043e\u0442\u044b \u0441 \u0448\u0435\u0439\u0434\u0435\u0440\u043f\u0430\u043a\u0430\u043c\u0438 \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u043d\u044b \u2014 \u0441\u0438\u043d\u0445\u0440\u043e\u043d\u0438\u0437\u0430\u0446\u0438\u044f \u043f\u0440\u0435\u0441\u0435\u0442\u043e\u0432 \u043e\u0442\u043a\u043b\u044e\u0447\u0435\u043d\u0430", var1);
                packInfoAvailable = false;
            }
        }
    }

    static boolean isShaderPackInUse() {
        IrisWrapper.init();
        if (!available) {
            return false;
        }
        try {
            return (Boolean)isShaderPackInUseMethod.invoke(irisApiInstance, new Object[0]);
        }
        catch (Throwable var1) {
            Fg.LOGGER.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0432\u044b\u0437\u0432\u0430\u0442\u044c IrisApi#isShaderPackInUse", var1);
            return false;
        }
    }

    static String getCurrentPackName() {
        IrisWrapper.init();
        if (!packInfoAvailable) {
            return null;
        }
        try {
            return (String)getCurrentPackNameMethod.invoke(null, new Object[0]);
        }
        catch (Throwable var1) {
            Fg.LOGGER.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0432\u044b\u0437\u0432\u0430\u0442\u044c Iris#getCurrentPackName", var1);
            return null;
        }
    }

    static Path getShaderpacksDirectory() {
        IrisWrapper.init();
        if (!packInfoAvailable) {
            return null;
        }
        try {
            return (Path)getShaderpacksDirectoryMethod.invoke(null, new Object[0]);
        }
        catch (Throwable var1) {
            Fg.LOGGER.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0432\u044b\u0437\u0432\u0430\u0442\u044c Iris#getShaderpacksDirectory", var1);
            return null;
        }
    }

    static void reload() {
        IrisWrapper.init();
        if (packInfoAvailable) {
            try {
                reloadMethod.invoke(null, new Object[0]);
            }
            catch (Throwable var1) {
                Fg.LOGGER.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u0435\u0440\u0435\u0437\u0430\u0433\u0440\u0443\u0437\u0438\u0442\u044c \u0448\u0435\u0439\u0434\u0435\u0440\u043f\u0430\u043a (Iris#reload)", var1);
            }
        }
    }

    static boolean areShadowsBeingRendered() {
        MethodHandle handle = ShadowState.HANDLE;
        if (handle == null) {
            return false;
        }
        try {
            return (Boolean)handle.invokeExact();
        }
        catch (Throwable var2) {
            Fg.LOGGER.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0441\u043f\u0440\u043e\u0441\u0438\u0442\u044c Iris \u043e \u043f\u0440\u043e\u0445\u043e\u0434\u0435 \u0442\u0435\u043d\u0435\u0439 \u2014 \u043f\u043e\u043a\u0430\u0437 \u0432 \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u0435 \u043a\u0430\u0434\u0440\u0430 \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0431\u0443\u0434\u0435\u0442 \u0435\u0433\u043e \u043e\u0431\u0445\u043e\u0434\u0438\u0442\u044c", var2);
            ShadowState.HANDLE = null;
            return false;
        }
    }

    private static final class ShadowState {
        static MethodHandle HANDLE = ShadowState.lookup();

        private ShadowState() {
        }

        private static MethodHandle lookup() {
            try {
                Class<?> state = Class.forName("net.irisshaders.iris.shadows.ShadowRenderingState");
                return MethodHandles.publicLookup().findStatic(state, "areShadowsCurrentlyBeingRendered", MethodType.methodType(Boolean.TYPE));
            }
            catch (Throwable var1) {
                Fg.LOGGER.warn("Iris \u043e\u0431\u043d\u0430\u0440\u0443\u0436\u0435\u043d, \u043d\u043e ShadowRenderingState#areShadowsCurrentlyBeingRendered \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d \u2014 \u043f\u043e\u043a\u0430\u0437 \u0432 \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u0435 \u043a\u0430\u0434\u0440\u0430 \u043d\u0435 \u0441\u043c\u043e\u0436\u0435\u0442 \u043e\u0431\u043e\u0439\u0442\u0438 \u043f\u0440\u043e\u0445\u043e\u0434 \u0442\u0435\u043d\u0435\u0439", var1);
                return null;
            }
        }
    }
}

