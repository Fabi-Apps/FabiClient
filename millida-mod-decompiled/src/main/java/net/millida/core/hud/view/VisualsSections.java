package net.millida.core.hud.view;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.platform.Resources;

final class VisualsSections {
   static final String RESOURCE = "/assets/millida/menu/visuals-sections.json";
   static final String ALL = "all";
   private static volatile VisualsSections loaded;
   private final Map<String, String> sectionOf = new HashMap<>();
   private final Map<String, String> tabOf = new HashMap<>();
   private final Map<String, List<String>> tabs = new LinkedHashMap<>();
   private final Map<String, Integer> order = new HashMap<>();

   static VisualsSections get() {
      VisualsSections read = loaded;
      if (read == null) {
         read = load();
         loaded = read;
      }

      return read;
   }

   static VisualsSections parse(String json) {
      VisualsSections out = new VisualsSections();

      JsonValue root;
      try {
         root = Json.parse(json);
      } catch (RuntimeException var13) {
         return out;
      }

      JsonValue sections = root.get("sections");
      if (!sections.isObject()) {
         return out;
      } else {
         for (String section : sections.keys()) {
            List<String> ids = new ArrayList<>();

            for (JsonValue tab : sections.get(section).get("tabs").items()) {
               String id = tab.get("id").asString(null);
               if (id != null) {
                  if (!"all".equals(id)) {
                     ids.add(id);
                  }

                  for (JsonValue module : tab.get("modules").items()) {
                     String moduleId = module.asString(null);
                     if (moduleId != null) {
                        out.sectionOf.put(moduleId, section);
                        out.tabOf.put(moduleId, id);
                        if (!out.order.containsKey(moduleId)) {
                           out.order.put(moduleId, out.order.size());
                        }
                     }
                  }
               }
            }

            out.tabs.put(section, Collections.unmodifiableList(ids));
         }

         return out;
      }
   }

   private static VisualsSections load() {
      InputStream in = Resources.open("/assets/millida/menu/visuals-sections.json");
      if (in == null) {
         return new VisualsSections();
      } else {
         VisualsSections buffer;
         try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] bufferx = new byte[8192];

            int read;
            while ((read = in.read(bufferx)) != -1) {
               bytes.write(bufferx, 0, read);
            }

            return parse(new String(bytes.toByteArray(), "UTF-8"));
         } catch (Exception var14) {
            buffer = new VisualsSections();
         } finally {
            try {
               in.close();
            } catch (Exception var13) {
            }
         }

         return buffer;
      }
   }

   String section(String moduleId) {
      return this.sectionOf.get(moduleId);
   }

   int order(String moduleId) {
      Integer at = this.order.get(moduleId);
      return at == null ? 1073741823 : at;
   }

   String tab(String moduleId) {
      return this.tabOf.get(moduleId);
   }

   List<String> tabs(String section) {
      List<String> out = this.tabs.get(section);
      return out == null ? Collections.emptyList() : out;
   }
}
