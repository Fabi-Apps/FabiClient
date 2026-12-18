/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.fabricmc.loader.api.entrypoint.EntrypointContainer
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 */
package net.millida.mod.mods;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.millida.core.mods.ModConfigs;
import net.millida.mod.mods.ConfigScreens;
import net.millida.mod.mods.GameScreen;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class LoaderModConfigs
implements ModConfigs {
    private static final String ENTRYPOINT = "modmenu";
    private final Map<String, Object> factories = new HashMap<String, Object>();
    private final Map<String, Boolean> creates = new HashMap<String, Boolean>();
    private boolean collected;

    private LoaderModConfigs() {
    }

    public static void install() {
        ModConfigs.install(new LoaderModConfigs());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean has(String modId) {
        Object factory = this.factory(modId);
        if (factory == null) {
            return false;
        }
        LoaderModConfigs loaderModConfigs = this;
        synchronized (loaderModConfigs) {
            Boolean known = this.creates.get(modId);
            if (known != null) {
                return known;
            }
        }
        class_310 client = class_310.method_1551();
        if (!client.method_18854()) {
            return true;
        }
        boolean creating = ConfigScreens.create(modId, screen -> LoaderModConfigs.create(factory, screen), GameScreen.current(client)) != null;
        LoaderModConfigs loaderModConfigs2 = this;
        synchronized (loaderModConfigs2) {
            this.creates.put(modId, creating);
        }
        return creating;
    }

    @Override
    public boolean open(String modId) {
        Object factory = this.factory(modId);
        return factory != null && ConfigScreens.open(modId, parent -> LoaderModConfigs.create(factory, parent));
    }

    private synchronized Object factory(String modId) {
        if (!this.collected) {
            this.collected = true;
            this.collect();
        }
        return this.factories.get(modId);
    }

    private void collect() {
        List containers;
        try {
            containers = FabricLoader.getInstance().getEntrypointContainers(ENTRYPOINT, Object.class);
        }
        catch (LinkageError | RuntimeException failed) {
            ConfigScreens.warnOnce(ENTRYPOINT, "Mod Menu entrypoints could not be read: " + String.valueOf(failed));
            return;
        }
        HashMap provided = new HashMap();
        for (Object entrypointContainerIter : (containers)) {
            EntrypointContainer entrypointContainer = (EntrypointContainer)entrypointContainerIter;
            String owner = entrypointContainer.getProvider().getMetadata().getId();
            try {
                Object others;
                Object api = entrypointContainer.getEntrypoint();
                Object own = LoaderModConfigs.call(api, "getModConfigScreenFactory");
                if (own != null) {
                    this.factories.put(owner, own);
                }
                if (!((others = LoaderModConfigs.call(api, "getProvidedConfigScreenFactories")) instanceof Map)) continue;
                for (Object entryObj : ((Map)others).entrySet()) {
            Map.Entry entry = (Map.Entry)entryObj;
                    if (!(entry.getKey() instanceof String) || entry.getValue() == null) continue;
                    provided.putIfAbsent((String)entry.getKey(), entry.getValue());
                }
            }
            catch (Exception | LinkageError failed) {
                ConfigScreens.warnOnce(owner, "Mod Menu entrypoint of " + owner + " failed: " + String.valueOf(failed));
            }
        }
        for (Object entryObj : provided.entrySet()) {
            Map.Entry entry = (Map.Entry)entryObj;
            this.factories.putIfAbsent((String)entry.getKey(), entry.getValue());
        }
    }

    private static class_437 create(Object factory, class_437 parent) throws ReflectiveOperationException {
        Object screen = LoaderModConfigs.invoke(factory, LoaderModConfigs.method(factory.getClass(), "create", class_437.class), parent);
        return screen instanceof class_437 ? (class_437)screen : null;
    }

    private static Object call(Object target, String name) throws ReflectiveOperationException {
        Method method = LoaderModConfigs.method(target.getClass(), name, new Class[0]);
        return method == null ? null : LoaderModConfigs.invoke(target, method, new Object[0]);
    }

    private static Object invoke(Object target, Method method, Object ... args) throws ReflectiveOperationException {
        if (method == null) {
            return null;
        }
        try {
            return method.invoke(target, args);
        }
        catch (InvocationTargetException thrown) {
            Throwable cause = thrown.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException)cause;
            }
            if (cause instanceof Error) {
                throw (Error)cause;
            }
            throw thrown;
        }
    }

    private static Method method(Class<?> type, String name, Class<?> ... parameters) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Class<?> face : current.getInterfaces()) {
                try {
                    return face.getMethod(name, parameters);
                }
                catch (NoSuchMethodException absent) {
                }
            }
        }
        return null;
    }
}

