package net.millida.core.hud.visuals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSettings;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class VisualsLaunch {
   public static final String PROPERTY = "millida.visuals.preset";
   public static final String FILE = "millida-preset.json";
   private static volatile String pending;
   private static volatile String token;
   private static volatile VisualsLaunch.Applied notice;

   private VisualsLaunch() {
   }

   public static void read(Path configDir) {
      if (configDir != null) {
         Path file = configDir.resolve("millida-preset.json");
         if (Files.isRegularFile(file)) {
            try {
               JsonValue root = Json.parse(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
               String preset = root.get("preset").asString(null);
               if (preset != null) {
                  offer(preset, "file:" + preset + ":" + System.currentTimeMillis());
               }
            } catch (Exception var12) {
            } finally {
               try {
                  Files.deleteIfExists(file);
               } catch (Exception var11) {
               }
            }

            if (pending != null) {
               return;
            }
         }
      }

      String property = System.getProperty("millida.visuals.preset");
      if (property != null && !property.trim().isEmpty()) {
         String value = property.trim();
         int colon = value.indexOf(58);
         offer(colon < 0 ? value : value.substring(0, colon), "property:" + value);
      }
   }

   static void offer(String preset, String handOver) {
      if (Audience.of(preset) != null || VisualPresets.builtIn().get(preset) != null) {
         pending = preset;
         token = handOver;
      }
   }

   public static boolean waiting() {
      return pending != null;
   }

   public static boolean applyPending(Hud hud) {
      String preset = pending;
      if (preset != null && hud != null && ready(hud)) {
         pending = null;
         HudSettings settings = hud.settings();
         String handOver = token;
         if (settings != null && handOver != null && handOver.equals(settings.launchSet())) {
            return false;
         } else {
            HudTarget target = new HudTarget(hud, false);
            List<AssemblyStep> written = new ArrayList<>();

            for (AssemblyStep step : VisualPresets.plan(hud, VisualPresets.builtIn().get(preset))) {
               AssemblyStep read = step.from(target.read(step.module, step.option));
               if (!read.idle()) {
                  target.write(read.module, read.option, read.to);
                  written.add(read);
               }
            }

            if (settings != null) {
               if (Audience.of(preset) != null) {
                  settings.audience(preset);
               }

               settings.launchSet(handOver);
            }

            hud.save();
            notice = new VisualsLaunch.Applied(preset, written);
            return true;
         }
      } else {
         return false;
      }
   }

   public static VisualsLaunch.Applied takeNotice() {
      VisualsLaunch.Applied taken = notice;
      notice = null;
      return taken;
   }

   static boolean ready(Hud hud) {
      for (HudModule module : hud.registry().modules()) {
         if (module.capability() != null && hud.available(module)) {
            return true;
         }
      }

      return false;
   }

   static void reset() {
      pending = null;
      token = null;
      notice = null;
   }

   public static final class Applied {
      public final String preset;
      public final List<AssemblyStep> steps;

      Applied(String preset, List<AssemblyStep> steps) {
         this.preset = preset;
         this.steps = Collections.unmodifiableList(steps);
      }
   }
}
