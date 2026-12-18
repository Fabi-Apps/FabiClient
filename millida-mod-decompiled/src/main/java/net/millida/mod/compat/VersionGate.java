/*
 * FabiClient — gating de mixins por versión del juego.
 *
 * Lee assets/millida/compat-map.json (generado por make_compat_map.py, que compara
 * los IDs intermediary que cada mixin referencia con los que existen en cada
 * versión analizada) y decide si un mixin se aplica:
 *   - pre-1.14: nada se aplica (no hay intermediary).
 *   - versión analizada: se saltan los mixins con IDs ausentes en esa versión.
 *   - versión no analizada: se aplica todo; "defaultRequire": 0 de los configs
 *     convierte cualquier fallo puntual en un aviso, no en un crash.
 */
package net.millida.mod.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class VersionGate {
    private static final String MAP_RESOURCE = "assets/millida/compat-map.json";
    private static volatile Map<String, List<String>> skipByVersion;

    private VersionGate() {
    }

    private static Map<String, List<String>> map() {
        Map<String, List<String>> local = skipByVersion;
        if (local == null) {
            local = new HashMap<String, List<String>>();
            try (InputStream stream = VersionGate.class.getClassLoader().getResourceAsStream(MAP_RESOURCE)) {
                if (stream != null) {
                    JsonObject root = JsonParser.parseString(new String(VersionGate.readAll(stream), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                    if (root.has("skip")) {
                        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("skip").entrySet()) {
                            ArrayList<String> names = new ArrayList<String>();
                            for (JsonElement each : entry.getValue().getAsJsonArray()) {
                                names.add(each.getAsString());
                            }
                            local.put(entry.getKey(), names);
                        }
                    }
                }
            }
            catch (Throwable unreadable) {
                // sin mapa, se aplica todo (defaultRequire 0 aguanta los fallos)
            }
            skipByVersion = local;
        }
        return local;
    }

    /**
     * ¿Aplicar este mixin en la versión actual? Se engancha al inicio de
     * shouldApplyMixin de los plugins de config de mixins.
     */
    public static boolean apply(String mixinClassName) {
        if (GameVersion.isPreIntermediary()) {
            return false;
        }
        String simple = mixinClassName.substring(mixinClassName.lastIndexOf(46) + 1);
        Map<String, List<String>> skip = map();
        String raw = GameVersion.raw();
        List<String> exact = skip.get(raw);
        if (exact != null && exact.contains(simple)) {
            return false;
        }
        // prefijo: "26.4.1" hereda el análisis de "26.4"; "1.21.11" de "1.21" si existiera
        for (Map.Entry<String, List<String>> entry : skip.entrySet()) {
            String key = entry.getKey();
            if (raw.startsWith(key) && raw.length() > key.length() && raw.charAt(key.length()) == '.' && entry.getValue().contains(simple)) {
                return false;
            }
        }
        return true;
    }

    private static byte[] readAll(InputStream stream) throws java.io.IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = stream.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }
}
