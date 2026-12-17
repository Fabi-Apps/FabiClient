/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class LoaderMods {
    private static volatile Set<String> cached;

    private LoaderMods() {
    }

    public static Set<String> ids() {
        Set<String> found = cached;
        if (found == null) {
            cached = found = Collections.unmodifiableSet(LoaderMods.look());
        }
        return found;
    }

    public static boolean loaded(String id) {
        return id != null && LoaderMods.ids().contains(id.toLowerCase(Locale.ROOT));
    }

    private static Set<String> look() {
        HashSet<String> out = new HashSet<String>();
        try {
            Object loader = LoaderMods.call(Class.forName("net.fabricmc.loader.api.FabricLoader"), null, "getInstance");
            for (Object mod : (Collection)LoaderMods.call(loader.getClass(), loader, "getAllMods")) {
                Object meta = LoaderMods.call(mod.getClass(), mod, "getMetadata");
                LoaderMods.add(out, LoaderMods.call(meta.getClass(), meta, "getId"));
            }
            return out;
        }
        catch (LinkageError | ReflectiveOperationException | RuntimeException absent) {
            out.clear();
            for (String list : new String[]{"net.neoforged.fml.ModList", "net.minecraftforge.fml.ModList"}) {
                try {
                    Object mods = LoaderMods.call(Class.forName(list), null, "get");
                    for (Object info : (Collection)LoaderMods.call(mods.getClass(), mods, "getMods")) {
                        LoaderMods.add(out, LoaderMods.call(info.getClass(), info, "getModId"));
                    }
                    return out;
                }
                catch (LinkageError | ReflectiveOperationException | RuntimeException absent2) {
                    out.clear();
                }
            }
            for (String loader : new String[]{"net.minecraftforge.fml.common.Loader", "cpw.mods.fml.common.Loader"}) {
                try {
                    Object instance = LoaderMods.call(Class.forName(loader), null, "instance");
                    for (Object mod : (Collection)LoaderMods.call(instance.getClass(), instance, "getModList")) {
                        LoaderMods.add(out, LoaderMods.call(mod.getClass(), mod, "getModId"));
                    }
                    return out;
                }
                catch (LinkageError | ReflectiveOperationException | RuntimeException absent3) {
                    out.clear();
                }
            }
            return out;
        }
    }

    private static Object call(Class<?> owner, Object target, String name) throws ReflectiveOperationException {
        Method method = LoaderMods.publicMethod(owner, name);
        if (method == null) {
            throw new NoSuchMethodException(owner.getName() + "." + name);
        }
        return method.invoke(target, new Object[0]);
    }

    private static Method publicMethod(Class<?> type, String name) {
        if (type == null) {
            return null;
        }
        if (Modifier.isPublic(type.getModifiers())) {
            try {
                return type.getMethod(name, new Class[0]);
            }
            catch (NoSuchMethodException absent) {
                return null;
            }
        }
        for (Class<?> face : type.getInterfaces()) {
            Method found = LoaderMods.publicMethod(face, name);
            if (found == null) continue;
            return found;
        }
        return LoaderMods.publicMethod(type.getSuperclass(), name);
    }

    private static void add(Set<String> out, Object id) {
        if (id instanceof String && !((String)id).isEmpty()) {
            out.add(((String)id).toLowerCase(Locale.ROOT));
        }
    }

    static void resetForTest() {
        cached = null;
    }
}

