/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.IrisCompat;

public final class IrisTerrainSamplers {
    private static boolean initialized;
    private static Field terrain;
    private static Field terrainS;
    private static Method glId;

    private IrisTerrainSamplers() {
    }

    private static void init() {
        if (!initialized) {
            initialized = true;
            if (IrisCompat.isIrisLoaded()) {
                try {
                    ClassLoader loader = IrisTerrainSamplers.class.getClassLoader();
                    Class<?> samplers = Class.forName("net.irisshaders.iris.samplers.IrisSamplers", false, loader);
                    terrain = IrisTerrainSamplers.field(samplers, "terrain");
                    terrainS = IrisTerrainSamplers.field(samplers, "terrainS");
                    if (terrainS != null) {
                        glId = Class.forName("net.irisshaders.iris.gl.sampler.GlSampler", false, loader).getMethod("getId", new Class[0]);
                    }
                }
                catch (Throwable var1) {
                    terrain = null;
                    terrainS = null;
                    glId = null;
                }
                Fg.LOGGER.info("FabiClient FG: \u0441\u044d\u043c\u043f\u043b\u0435\u0440\u044b \u043b\u0430\u043d\u0434\u0448\u0430\u0444\u0442\u0430 Iris {} -- mip-bias {}", (Object)(terrain == null && terrainS == null ? "\u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u044b" : "\u043d\u0430\u0439\u0434\u0435\u043d\u044b"), (Object)(terrain == null && terrainS == null ? "\u0442\u043e\u043b\u044c\u043a\u043e \u0441\u044d\u043c\u043f\u043b\u0435\u0440\u0430\u043c Minecraft" : "\u0441\u0442\u0430\u0432\u0438\u0442\u0441\u044f \u0438 \u0438\u043c"));
            }
        }
    }

    private static Field field(Class<?> owner, String name) {
        try {
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f.getType().isArray() ? f : null;
        }
        catch (Throwable var3) {
            return null;
        }
    }

    public static List<Object> gpuSamplers() {
        IrisTerrainSamplers.init();
        return IrisTerrainSamplers.entries(terrain);
    }

    public static List<Integer> irisGlIds() {
        IrisTerrainSamplers.init();
        ArrayList<Integer> ids = new ArrayList<Integer>();
        if (glId == null) {
            return ids;
        }
        for (Object s : IrisTerrainSamplers.entries(terrainS)) {
            try {
                int id = (Integer)glId.invoke(s, new Object[0]);
                if (id <= 0) continue;
                ids.add(id);
            }
            catch (Throwable throwable) {}
        }
        return ids;
    }

    public static long signature() {
        IrisTerrainSamplers.init();
        long sig = 0L;
        for (Object s : IrisTerrainSamplers.entries(terrain)) {
            sig = sig * 31L + (long)System.identityHashCode(s);
        }
        for (Object s : IrisTerrainSamplers.entries(terrainS)) {
            sig = sig * 31L + (long)System.identityHashCode(s);
        }
        return sig;
    }

    private static List<Object> entries(Field f) {
        ArrayList<Object> out = new ArrayList<Object>();
        if (f == null) {
            return out;
        }
        try {
            Object arr = f.get(null);
            if (arr == null) {
                return out;
            }
            int n = Array.getLength(arr);
            for (int i = 0; i < n; ++i) {
                Object s = Array.get(arr, i);
                if (s == null) continue;
                out.add(s);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return out;
    }
}

