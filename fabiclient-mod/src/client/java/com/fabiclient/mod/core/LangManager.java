package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;

public final class LangManager {
    private final Map<String, String> entries = new HashMap<>();
    private String loadedLang = "";

    public void reload(String preferredLang) {
        String lang = resolveLangCode(preferredLang);
        if (lang.equals(loadedLang) && !entries.isEmpty()) {
            return;
        }
        entries.clear();
        // Cargar base en_us y es_es primero como respaldo completo, luego el idioma elegido
        loadBundle("en_us");
        if (!"en_us".equals(lang)) {
            loadBundle("es_es");
        }
        if (!"en_us".equals(lang) && !"es_es".equals(lang)) {
            loadBundle(lang);
        }
        loadedLang = lang;
    }

    private static String resolveLangCode(String preferred) {
        if (preferred != null && !"auto".equalsIgnoreCase(preferred) && !preferred.isBlank()) {
            return preferred.toLowerCase(Locale.ROOT);
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.options != null && mc.options.languageCode != null) {
                return mc.options.languageCode.toLowerCase(Locale.ROOT);
            }
        } catch (Exception ignored) {
        }
        return "es_es";
    }

    private void loadBundle(String code) {
        String[] folders = { "i18n", "menu_i18n", "lang" };
        for (String folder : folders) {
            String path = "/assets/" + FabiClientMod.MOD_ID + "/" + folder + "/" + code + ".json";
            try (InputStream in = LangManager.class.getResourceAsStream(path)) {
                if (in == null) continue;
                JsonElement parsed = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                if (!parsed.isJsonObject()) continue;
                JsonObject obj = parsed.getAsJsonObject();
                for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                    if (e.getValue().isJsonPrimitive()) {
                        entries.put(e.getKey(), e.getValue().getAsString());
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    public String tr(String key, Object... args) {
        if (key == null) return "";
        String raw = entries.get(key);
        if (raw == null && key.startsWith("fabiclient.")) {
            raw = entries.get("millida." + key.substring("fabiclient.".length()));
        }
        if (raw == null && key.startsWith("cosmetic.")) {
            raw = entries.get("millida.cosmetic." + key.substring("cosmetic.".length()));
        }
        if (raw == null) {
            return key;
        }
        if (args == null || args.length == 0) {
            return raw;
        }
        String out = raw;
        for (int i = 0; i < args.length; i++) {
            out = out.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return out;
    }

    public String trOr(String key, String fallback, Object... args) {
        String val = tr(key, args);
        return key.equals(val) ? fallback : val;
    }
}
