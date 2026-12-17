/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.telemetry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;

public final class LoaderInfo {
    private static final String[][] SOURCES = new String[][]{{"net.fabricmc.loader.impl.FabricLoaderImpl", "VERSION", null}, {"org.quiltmc.loader.impl.QuiltLoaderImpl", "VERSION", null}, {"net.neoforged.neoforge.internal.versions.neoforge.NeoForgeVersion", null, "getVersion"}, {"net.minecraftforge.versions.forge.ForgeVersion", null, "getVersion"}, {"net.minecraftforge.common.ForgeVersion", null, "getVersion"}};
    private static volatile String cached;
    private static final String[] RENDER_MODS;
    private static final String[] OPTIFINE_CLASSES;

    private LoaderInfo() {
    }

    public static String version(String loaderName) {
        String fromList;
        String known = cached;
        if (known != null) {
            return known;
        }
        String found = "";
        String loader = loaderName == null ? "" : loaderName.toLowerCase(Locale.ROOT);
        for (String[] source : SOURCES) {
            String value;
            if (!LoaderInfo.matches(loader, source[0]) || (value = LoaderInfo.read(source[0], source[1], source[2])) == null || value.isEmpty()) continue;
            found = value.length() > 40 ? value.substring(0, 40) : value;
            break;
        }
        if (found.isEmpty() && loader.contains("forge") && (fromList = LoaderInfo.fromModList(loader.contains("neoforge") ? "net.neoforged.fml.ModList" : "net.minecraftforge.fml.ModList", loader.contains("neoforge") ? "neoforge" : "forge")) != null && !fromList.isEmpty()) {
            found = fromList.length() > 40 ? fromList.substring(0, 40) : fromList;
        }
        cached = found;
        return found;
    }

    static String fromModList(String className, String modId) {
        try {
            Class<?> type = Class.forName(className, false, LoaderInfo.class.getClassLoader());
            Object list = type.getMethod("get", new Class[0]).invoke(null, new Object[0]);
            if (list == null) {
                return null;
            }
            Object container = type.getMethod("getModContainerById", String.class).invoke(list, modId);
            if (container instanceof Optional) {
                container = ((Optional)container).orElse(null);
            }
            if (container == null) {
                return null;
            }
            Object info = container.getClass().getMethod("getModInfo", new Class[0]).invoke(container, new Object[0]);
            Object version = info == null ? null : info.getClass().getMethod("getVersion", new Class[0]).invoke(info, new Object[0]);
            return version == null ? null : version.toString();
        }
        catch (Throwable absent) {
            return null;
        }
    }

    private static boolean matches(String loader, String className) {
        if (loader.isEmpty()) {
            return true;
        }
        if (loader.contains("neoforge")) {
            return className.contains("neoforged");
        }
        if (loader.contains("forge")) {
            return className.contains("minecraftforge");
        }
        if (loader.contains("quilt")) {
            return className.contains("quilt") || className.contains("fabricmc");
        }
        if (loader.contains("fabric")) {
            return className.contains("fabricmc") || className.contains("quilt");
        }
        return true;
    }

    private static String read(String className, String field, String method) {
        try {
            Class<?> type = Class.forName(className, false, LoaderInfo.class.getClassLoader());
            if (field != null) {
                Field f = type.getField(field);
                Object value = f.get(null);
                return value == null ? null : value.toString();
            }
            Method m = type.getMethod(method, new Class[0]);
            Object value = m.invoke(null, new Object[0]);
            return value == null ? null : value.toString();
        }
        catch (Throwable absent) {
            return null;
        }
    }

    public static String renderer(String loaderName) {
        for (String name : OPTIFINE_CLASSES) {
            if (!LoaderInfo.present(name)) continue;
            return "optifine";
        }
        String loader = loaderName == null ? "" : loaderName.toLowerCase(Locale.ROOT);
        Boolean any = null;
        for (String id : RENDER_MODS) {
            Boolean loaded = LoaderInfo.modLoaded(loader, id);
            if (loaded == null) continue;
            if (loaded.booleanValue()) {
                return id;
            }
            any = Boolean.FALSE;
        }
        return any == null ? "" : "vanilla";
    }

    private static boolean present(String className) {
        try {
            Class.forName(className, false, LoaderInfo.class.getClassLoader());
            return true;
        }
        catch (Throwable absent) {
            return false;
        }
    }

    public static String firstLoaded(String ... modIds) {
        String[] loaders = new String[]{"fabric", "quilt", "neoforge", "forge"};
        for (String id : modIds) {
            for (String loader : loaders) {
                if (!Boolean.TRUE.equals(LoaderInfo.modLoaded(loader, id))) continue;
                return id;
            }
        }
        return null;
    }

    static Boolean modLoaded(String loader, String modId) {
        try {
            if (loader.contains("forge")) {
                Class<?> type = Class.forName(loader.contains("neoforge") ? "net.neoforged.fml.ModList" : "net.minecraftforge.fml.ModList", false, LoaderInfo.class.getClassLoader());
                Object list = type.getMethod("get", new Class[0]).invoke(null, new Object[0]);
                if (list == null) {
                    return null;
                }
                return (Boolean)type.getMethod("isLoaded", String.class).invoke(list, modId);
            }
            Class<?> type = Class.forName(loader.contains("quilt") ? "org.quiltmc.loader.api.QuiltLoader" : "net.fabricmc.loader.api.FabricLoader", false, LoaderInfo.class.getClassLoader());
            if (loader.contains("quilt")) {
                return (Boolean)type.getMethod("isModLoaded", String.class).invoke(null, modId);
            }
            Object instance = type.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            return (Boolean)type.getMethod("isModLoaded", String.class).invoke(instance, modId);
        }
        catch (Throwable absent) {
            return null;
        }
    }

    public static String os() {
        String name = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (name.contains("win")) {
            return "windows";
        }
        if (name.contains("mac") || name.contains("darwin")) {
            return "macos";
        }
        if (name.contains("linux") || name.contains("nux")) {
            return "linux";
        }
        return "other";
    }

    static {
        RENDER_MODS = new String[]{"sodium", "embeddium", "rubidium", "magnesium", "nothirium", "vintagium"};
        OPTIFINE_CLASSES = new String[]{"net.optifine.Config", "optifine.OptiFineClassTransformer"};
    }
}

