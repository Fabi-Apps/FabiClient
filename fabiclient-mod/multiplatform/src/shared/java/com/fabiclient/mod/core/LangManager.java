package com.fabiclient.mod.core;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class LangManager {
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();

    private final Map<String, String> fallback = new LinkedHashMap<>();
    private final Map<String, String> active = new LinkedHashMap<>();
    private String currentCode = "es_es";

    public LangManager() {
        loadInto("lang", "es_es", fallback);
        loadInto("menu_i18n", "es_es", fallback);
    }

    public void reload(String preferred) {
        active.clear();
        String code = normalize(preferred);
        currentCode = code;
        loadInto("lang", code, active);
        loadInto("menu_i18n", code, active);
    }

    public String currentCode() {
        return currentCode;
    }

    public String tr(String key) {
        if (key == null) return "";
        String v = active.get(key);
        if (v != null && !v.isEmpty()) return v;
        v = fallback.get(key);
        return v != null ? v : key;
    }

    public String trOr(String key, String def) {
        if (key == null) return def;
        String v = active.get(key);
        if (v != null && !v.isEmpty()) return v;
        v = fallback.get(key);
        return (v != null && !v.isEmpty()) ? v : def;
    }

    private static String normalize(String code) {
        if (code == null || code.isBlank() || "auto".equalsIgnoreCase(code)) {
            String lang = Locale.getDefault().getLanguage();
            return "en".equalsIgnoreCase(lang) ? "en_us" : "es_es";
        }
        String c = code.trim().toLowerCase(Locale.ROOT);
        if (c.startsWith("en")) return "en_us";
        if (c.startsWith("es")) return "es_es";
        return c;
    }

    private static void loadInto(String folder, String code, Map<String, String> out) {
        String path = "/assets/fabiclient/" + folder + "/" + code + ".json";
        try (InputStream in = LangManager.class.getResourceAsStream(path)) {
            if (in == null) return;
            Map<String, String> parsed = GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), MAP_TYPE);
            if (parsed != null) {
                for (Map.Entry<String, String> e : parsed.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) {
                        out.put(e.getKey(), e.getValue());
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    public Map<String, String> entries() {
        return Collections.unmodifiableMap(active.isEmpty() ? fallback : active);
    }
}
