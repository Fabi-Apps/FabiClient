/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 */
package net.millida.mod.actions.molang;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;

public final class PackSettings {
    public static final class_2960 DEFAULTS = ActionsCommon.id("entity/_settings.json");
    private static final Map<String, String> VALUES = new ConcurrentHashMap<String, String>();
    private static volatile boolean loaded;

    private PackSettings() {
    }

    public static void invalidate() {
        loaded = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static void ensureLoaded() {
        if (loaded) return;
        Class<PackSettings> clazz = PackSettings.class;
        synchronized (PackSettings.class) {
            ConcurrentHashMap<String, String> readable;
            block13: {
                if (loaded) return;
                VALUES.clear();
                readable = new ConcurrentHashMap<String, String>();
                try {
                    Optional res = class_310.method_1551().method_1478().method_14486(DEFAULTS);
                    if (!res.isPresent()) break block13;
                    try (BufferedReader reader = ((class_3298)res.get()).method_43039();){
                        JsonObject obj = JsonParser.parseReader((Reader)reader).getAsJsonObject();
                        for (Map.Entry e : obj.entrySet()) {
                            if (!((JsonElement)e.getValue()).isJsonObject()) continue;
                            JsonObject s = ((JsonElement)e.getValue()).getAsJsonObject();
                            JsonElement def = s.get("default");
                            VALUES.put((String)e.getKey(), def != null && !def.isJsonNull() ? def.getAsString() : "");
                            if (!s.has("readable")) continue;
                            readable.put(s.get("readable").getAsString(), (String)e.getKey());
                        }
                    }
                }
                catch (Exception var15) {
                    ActionsCommon.LOGGER.warn("[ans] Could not read pack settings {}: {}", (Object)DEFAULTS, (Object)var15.toString());
                }
            }
            for (Map.Entry<String, String> chosen : ActionsSwitch.values().entrySet()) {
                VALUES.put(readable.getOrDefault(chosen.getKey(), chosen.getKey()), chosen.getValue());
            }
            loaded = true;
            // ** MonitorExit[var0] (shouldn't be in output)
            return;
        }
    }

    public static String value(String id) {
        PackSettings.ensureLoaded();
        return VALUES.getOrDefault(id, "");
    }

    public static boolean selected(String id, String option) {
        return PackSettings.value(id).equals(option);
    }

    public static boolean enabled(String id) {
        String v = PackSettings.value(id);
        return !v.isEmpty() && !v.equals("false") && !v.equals("disabled") && !v.equals("off") && !v.equals("0");
    }

    public static void set(String id, String value) {
        PackSettings.ensureLoaded();
        VALUES.put(id, value);
    }
}

