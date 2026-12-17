/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.telemetry;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.rewind.replay.Replays;

public final class SessionFacts {
    static final String[][] OPTIONS = new String[][]{{"renderDistance", "view"}, {"simulationDistance", "sim"}, {"maxFps", "max_fps"}, {"enableVsync", "vsync"}, {"graphicsMode", "graphics"}, {"fancyGraphics", "graphics"}};
    private static final int GL_RENDERER = 7937;
    private static final long MB = 0x100000L;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static volatile boolean gpuTried;
    private static volatile String gpu;
    private static volatile String mods;
    private static volatile String modsHash;

    private SessionFacts() {
    }

    static void gpuOnRenderThread() {
        if (gpuTried) {
            return;
        }
        gpuTried = true;
        try {
            Class<?> gl = Class.forName("org.lwjgl.opengl.GL", false, SessionFacts.class.getClassLoader());
            gl.getMethod("getCapabilities", new Class[0]).invoke(null, new Object[0]);
            Method getString = Class.forName("org.lwjgl.opengl.GL11", false, SessionFacts.class.getClassLoader()).getMethod("glGetString", Integer.TYPE);
            Object renderer = getString.invoke(null, 7937);
            gpu = renderer == null ? "" : renderer.toString().trim();
        }
        catch (Throwable unavailable) {
            gpu = "";
        }
    }

    static Map<String, String> collect(Path gameDir, String loaderName) {
        String launcher;
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        Runtime runtime = Runtime.getRuntime();
        out.put("heap_mb", String.valueOf(runtime.maxMemory() / 0x100000L));
        out.put("cpus", String.valueOf(runtime.availableProcessors()));
        if (!gpu.isEmpty()) {
            out.put("gpu", gpu);
        }
        if (gameDir != null) {
            out.putAll(SessionFacts.options(gameDir.resolve("options.txt")));
        }
        SessionFacts.modList(loaderName);
        if (mods != null) {
            out.put("mods", mods);
            out.put("mods_hash", modsHash);
        }
        if (Replays.supported()) {
            out.put("replay", Replays.enabled() ? "on" : "off");
        }
        if ((launcher = System.getProperty("millida.launcherVersion")) != null && launcher.matches("[0-9A-Za-z.+_-]{1,40}")) {
            out.put("launcher_v", launcher);
        }
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Map<String, String> options(Path file) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        if (!Files.isRegularFile(file, new LinkOption[0])) {
            return out;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(Files.newInputStream(file, new OpenOption[0]), UTF8));){
            String line;
            while ((line = reader.readLine()) != null) {
                int colon = line.indexOf(58);
                if (colon <= 0) continue;
                String key = line.substring(0, colon);
                for (String[] option : OPTIONS) {
                    String value;
                    if (!option[0].equals(key) || out.containsKey(option[1]) || !(value = line.substring(colon + 1).trim().replace("\"", "")).matches("[0-9A-Za-z._-]{1,16}")) continue;
                    out.put(option[1], value);
                }
            }
        }
        catch (Exception unreadable) {
            return out;
        }
        return out;
    }

    static String hash(List<String> entries) {
        ArrayList<String> sorted = new ArrayList<String>(entries);
        Collections.sort(sorted);
        StringBuilder joined = new StringBuilder();
        for (String entry : sorted) {
            joined.append(entry).append('\n');
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(joined.toString().getBytes(UTF8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 6; ++i) {
                hex.append(String.format(Locale.ROOT, "%02x", digest[i]));
            }
            return hex.toString();
        }
        catch (Exception noDigest) {
            return "";
        }
    }

    private static void modList(String loaderName) {
        List<String> entries;
        if (mods != null) {
            return;
        }
        String loader = loaderName == null ? "" : loaderName.toLowerCase(Locale.ROOT);
        List<String> list = entries = loader.contains("forge") ? SessionFacts.forgeMods(loader.contains("neoforge")) : SessionFacts.fabricMods();
        if (entries == null || entries.isEmpty()) {
            return;
        }
        modsHash = SessionFacts.hash(entries);
        mods = String.valueOf(entries.size());
    }

    private static List<String> fabricMods() {
        try {
            Class<?> loader = Class.forName("net.fabricmc.loader.api.FabricLoader", false, SessionFacts.class.getClassLoader());
            Object instance = loader.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Collection all = (Collection)loader.getMethod("getAllMods", new Class[0]).invoke(instance, new Object[0]);
            ArrayList<String> out = new ArrayList<String>();
            for (Object container : all) {
                Object meta = SessionFacts.call(container, "getMetadata");
                Object version = SessionFacts.call(meta, "getVersion");
                out.add(SessionFacts.call(meta, "getId") + "@" + SessionFacts.call(version, "getFriendlyString"));
            }
            return out;
        }
        catch (Throwable absent) {
            return null;
        }
    }

    private static List<String> forgeMods(boolean neo) {
        try {
            Class<?> type = Class.forName(neo ? "net.neoforged.fml.ModList" : "net.minecraftforge.fml.ModList", false, SessionFacts.class.getClassLoader());
            Object list = type.getMethod("get", new Class[0]).invoke(null, new Object[0]);
            Collection all = (Collection)type.getMethod("getMods", new Class[0]).invoke(list, new Object[0]);
            ArrayList<String> out = new ArrayList<String>();
            for (Object info : all) {
                out.add(SessionFacts.call(info, "getModId") + "@" + SessionFacts.call(info, "getVersion"));
            }
            return out;
        }
        catch (Throwable absent) {
            return null;
        }
    }

    private static Object call(Object target, String name) throws Exception {
        Method method = SessionFacts.publicMethod(target.getClass(), name);
        if (method == null) {
            throw new NoSuchMethodException(name);
        }
        return method.invoke(target, new Object[0]);
    }

    private static Method publicMethod(Class<?> type, String name) {
        for (Class<?> at = type; at != null; at = at.getSuperclass()) {
            if (Modifier.isPublic(at.getModifiers())) {
                try {
                    return at.getMethod(name, new Class[0]);
                }
                catch (NoSuchMethodException next) {
                    return null;
                }
            }
            for (Class<?> face : at.getInterfaces()) {
                Method found = SessionFacts.publicMethod(face, name);
                if (found == null) continue;
                return found;
            }
        }
        return null;
    }

    static {
        gpu = "";
    }
}

