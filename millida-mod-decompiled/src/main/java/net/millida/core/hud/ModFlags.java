package net.millida.core.hud;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ModFlags {
   public static final String KEY = "modFlags";
   public static final String OFF = "off";
   private static volatile Map<String, String> flags = Collections.emptyMap();

   private ModFlags() {
   }

   public static void load(String document) {
      if (document != null) {
         JsonValue root;
         try {
            root = Json.parse(document);
         } catch (RuntimeException var7) {
            return;
         }

         if (root != null && root.isObject()) {
            Map<String, String> read = new HashMap<>();
            JsonValue object = root.get("modFlags");
            if (object != null && object.isObject()) {
               for (String key : object.keys()) {
                  String value = object.get(key).asString(null);
                  if (value != null && key.length() <= 64 && value.length() <= 64) {
                     read.put(key, value);
                  }
               }
            }

            flags = Collections.unmodifiableMap(read);
         }
      }
   }

   public static boolean off(String feature) {
      return "off".equals(flags.get(feature));
   }

   static void clear() {
      flags = Collections.emptyMap();
   }
}
