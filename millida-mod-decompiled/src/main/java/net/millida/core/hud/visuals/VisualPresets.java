package net.millida.core.hud.visuals;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.AnarchyProfile;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class VisualPresets {
   public static final String RESOURCE = "/assets/millida/menu/visual-presets.json";
   private static volatile VisualPresets builtIn;
   private final Map<String, VisualPresets.Preset> byId;
   private final List<String> fresh;

   private VisualPresets(Map<String, VisualPresets.Preset> byId, List<String> fresh) {
      this.byId = byId;
      this.fresh = fresh;
   }

   public List<String> fresh() {
      return this.fresh;
   }

   public static VisualPresets builtIn() {
      VisualPresets read = builtIn;
      if (read == null) {
         String text = null;
         InputStream in = VisualPresets.class.getResourceAsStream("/assets/millida/menu/visual-presets.json");
         if (in != null) {
            try {
               ByteArrayOutputStream out = new ByteArrayOutputStream();
               byte[] buffer = new byte[8192];

               int n;
               while ((n = in.read(buffer)) > 0) {
                  out.write(buffer, 0, n);
               }

               text = new String(out.toByteArray(), "UTF-8");
            } catch (Exception var14) {
               text = null;
            } finally {
               try {
                  in.close();
               } catch (Exception var13) {
               }
            }
         }

         read = text == null ? new VisualPresets(Collections.emptyMap(), Collections.emptyList()) : parse(text);
         builtIn = read;
      }

      return read;
   }

   public static VisualPresets parse(String json) {
      Map<String, VisualPresets.Preset> sets = new LinkedHashMap<>();

      JsonValue root;
      try {
         root = Json.parse(json);
      } catch (RuntimeException var12) {
         return new VisualPresets(sets, Collections.emptyList());
      }

      List<String> fresh = new ArrayList<>();

      for (JsonValue id : root.get("new").items()) {
         String name = id.asString(null);
         if (name != null) {
            fresh.add(name);
         }
      }

      for (JsonValue item : root.get("presets").items()) {
         String idx = item.get("id").asString(null);
         if (idx != null && !idx.isEmpty()) {
            List<String> chips = new ArrayList<>();

            for (JsonValue chip : item.get("chips").items()) {
               String name = chip.asString(null);
               if (name != null) {
                  chips.add(name);
               }
            }

            List<VisualPresets.Raw> steps = new ArrayList<>();

            for (JsonValue step : item.get("steps").items()) {
               if (step.isArray() && step.size() >= 2) {
                  String module = step.get(0).asString(null);
                  if (module != null) {
                     if (step.size() == 2) {
                        steps.add(new VisualPresets.Raw(module, null, step.get(1)));
                     } else {
                        steps.add(new VisualPresets.Raw(module, step.get(1).asString(null), step.get(2)));
                     }
                  }
               }
            }

            sets.put(idx, new VisualPresets.Preset(idx, item.get("audience").asBoolean(false), chips, steps));
         }
      }

      return new VisualPresets(Collections.unmodifiableMap(sets), Collections.unmodifiableList(fresh));
   }

   public VisualPresets.Preset get(String id) {
      return id == null ? null : this.byId.get(id);
   }

   public List<VisualPresets.Preset> all() {
      return new ArrayList<>(this.byId.values());
   }

   public static List<AssemblyStep> plan(Hud hud, VisualPresets.Preset preset) {
      List<AssemblyStep> out = new ArrayList<>();
      if (preset == null) {
         return out;
      } else {
         Set<String> withheld = new HashSet<>(AnarchyProfile.MODULES);
         Set<String> dropped = new HashSet<>();

         for (VisualPresets.Raw step : preset.steps) {
            HudModule module = hud.registry().get(step.module);
            if (module != null && !dropped.contains(step.module)) {
               if (step.option == null) {
                  boolean on = step.value.asBoolean(false);
                  if (!on || !withheld.contains(module.id()) && usable(hud, module)) {
                     out.add(AssemblyStep.turn(module.id(), on));
                  } else {
                     dropped.add(step.module);
                  }
               } else {
                  HudOption option = module.option(step.option);
                  if (option != null && usable(hud, module) && !withheld.contains(module.id())) {
                     Object value = option.read(step.value);
                     out.add(AssemblyStep.set(module.id(), option.id, value));
                  }
               }
            }
         }

         return out;
      }
   }

   static boolean usable(Hud hud, HudModule module) {
      return hud.listed(module) && !hud.blockedByServer(module) && !hud.locked(module);
   }

   public static final class Preset {
      public final String id;
      public final boolean audience;
      public final List<String> chips;
      final List<VisualPresets.Raw> steps;

      Preset(String id, boolean audience, List<String> chips, List<VisualPresets.Raw> steps) {
         this.id = id;
         this.audience = audience;
         this.chips = Collections.unmodifiableList(chips);
         this.steps = Collections.unmodifiableList(steps);
      }

      public List<String> featured() {
         List<String> out = new ArrayList<>();

         for (VisualPresets.Raw step : this.steps) {
            boolean off = step.option == null && !step.value.asBoolean(true);
            if (!off && !out.contains(step.module)) {
               out.add(step.module);
            }
         }

         return out;
      }

      public List<String> modules() {
         List<String> out = new ArrayList<>();

         for (VisualPresets.Raw step : this.steps) {
            if (!out.contains(step.module)) {
               out.add(step.module);
            }
         }

         return out;
      }
   }

   static final class Raw {
      final String module;
      final String option;
      final JsonValue value;

      Raw(String module, String option, JsonValue value) {
         this.module = module;
         this.option = option;
         this.value = value;
      }
   }
}
