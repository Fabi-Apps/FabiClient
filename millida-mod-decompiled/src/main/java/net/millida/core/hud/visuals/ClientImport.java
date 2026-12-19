package net.millida.core.hud.visuals;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.AnarchyProfile;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.KeyBinding;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ClientImport {
   static final long MAX_BYTES = 1048576L;
   public static final String PLACE = "#place";
   private static final Map<String, String> LUNAR = new LinkedHashMap<>();
   private static final Map<String, String> LUNAR_CHILD = new HashMap<>();
   private static final Map<String, String> LUNAR_KEYS = new HashMap<>();
   private static final Map<String, String> FEATHER = new LinkedHashMap<>();

   private ClientImport() {
   }

   public static List<ClientImport.Found> findAll(Hud hud, ClientImport.Places places) {
      List<ClientImport.Found> out = new ArrayList<>();
      if (places == null) {
         return out;
      } else {
         ClientImport.Found lunar = lunar(hud, places);
         if (lunar != null) {
            out.add(lunar);
         }

         out.addAll(feather(hud, places));
         Collections.sort(out, new Comparator<ClientImport.Found>() {
            public int compare(ClientImport.Found a, ClientImport.Found b) {
               return Long.compare(b.modified, a.modified);
            }
         });
         return out;
      }
   }

   public static ClientImport.Found find(Hud hud, ClientImport.Places places) {
      for (ClientImport.Found found : findAll(hud, places)) {
         if (!found.steps.isEmpty()) {
            return found;
         }
      }

      return null;
   }

   private static ClientImport.Found lunar(Hud hud, ClientImport.Places places) {
      if (places.home == null) {
         return null;
      } else {
         File game = new File(places.home, ".lunarclient/settings/game");
         String profile = null;
         JsonValue manager = readJson(new File(game, "profile_manager.json"));
         if (manager != null && manager.isArray()) {
            for (JsonValue each : manager.items()) {
               String name = safeName(each.get("name").asString(null));
               if (name != null) {
                  if (profile == null || each.get("active").asBoolean(false)) {
                     profile = name;
                  }

                  if (each.get("active").asBoolean(false)) {
                     break;
                  }
               }
            }
         }

         if (profile == null) {
            profile = "default";
         }

         File mods = new File(new File(game, profile), "mods.json");
         JsonValue root = readJson(mods);
         if (root != null && root.isObject()) {
            String shown = profile;
            if (manager != null && manager.isArray()) {
               for (JsonValue eachx : manager.items()) {
                  if (profile.equals(eachx.get("name").asString(null))) {
                     String display = eachx.get("displayName").asString("");
                     shown = display.trim().isEmpty() ? profile : display.trim();
                  }
               }
            }

            return fromLunar(hud, root, shown, mods.lastModified());
         } else {
            return null;
         }
      }
   }

   static ClientImport.Found fromLunar(Hud hud, JsonValue root, String profile, long modified) {
      List<AssemblyStep> steps = new ArrayList<>();
      List<String> skipped = new ArrayList<>();

      for (String id : root.keys()) {
         JsonValue mod = root.get(id);
         if (mod.isObject() && !id.endsWith("_CHILD") && !LUNAR_CHILD.containsValue(id)) {
            String ours = LUNAR.get(id);
            boolean on = mod.get("enabled").asBoolean(false);
            if (ours == null) {
               if (on) {
                  skipped.add(title(id));
               }
            } else {
               HudModule module = hud.registry().get(ours);
               if (module == null) {
                  if (on) {
                     skipped.add(title(id));
                  }
               } else if (on && !allowed(hud, module)) {
                  skipped.add(title(id));
               } else {
                  if (mod.has("enabled") && mod.get("enabled").isBoolean()) {
                     steps.add(AssemblyStep.turn(ours, on));
                  }

                  JsonValue place = mod.has("position") ? mod : null;
                  String child = LUNAR_CHILD.get(id);
                  if (place == null && child != null && root.get(child).isObject() && root.get(child).has("position")) {
                     place = root.get(child);
                  }

                  String placed = place != null && HudGroup.of(module) == HudGroup.HUD ? lunarPlace(place) : null;
                  if (placed != null) {
                     steps.add(AssemblyStep.set(ours, "#place", placed));
                  }

                  String keyOption = LUNAR_KEYS.get(id);
                  if (keyOption != null) {
                     String key = lunarKey(mod, keyOption, hud.keySpace());
                     if (key != null) {
                        steps.add(AssemblyStep.set(ours, "#key", key));
                     }
                  }
               }
            }
         }
      }

      return new ClientImport.Found(ClientImport.Client.LUNAR, profile, modified, steps, skipped);
   }

   static String lunarPlace(JsonValue place) {
      String where = place.get("position").asString("").toLowerCase(Locale.ROOT).replace("_", "");
      int dx = Math.round(place.get("x").asFloat(0.0F));
      int dy = Math.round(place.get("y").asFloat(0.0F));
      Anchor anchor;
      if ("topleft".equals(where)) {
         anchor = Anchor.TOP_LEFT;
      } else if ("topcenter".equals(where)) {
         anchor = Anchor.TOP_CENTER;
      } else if ("topright".equals(where)) {
         anchor = Anchor.TOP_RIGHT;
      } else if ("middleleft".equals(where)) {
         anchor = Anchor.MIDDLE_LEFT;
      } else if ("middle".equals(where) || "center".equals(where) || "middlecenter".equals(where)) {
         anchor = Anchor.CENTER;
      } else if ("middleright".equals(where)) {
         anchor = Anchor.MIDDLE_RIGHT;
      } else if ("bottomleft".equals(where)) {
         anchor = Anchor.BOTTOM_LEFT;
      } else if ("bottomcenter".equals(where)) {
         anchor = Anchor.BOTTOM_CENTER;
      } else if ("bottomcenterleft".equals(where)) {
         anchor = Anchor.BOTTOM_CENTER;
         dx -= 40;
      } else if ("bottomcenterright".equals(where)) {
         anchor = Anchor.BOTTOM_CENTER;
         dx += 40;
      } else {
         if (!"bottomright".equals(where)) {
            return null;
         }

         anchor = Anchor.BOTTOM_RIGHT;
      }

      return place(anchor, dx, dy);
   }

   static String lunarKey(JsonValue mod, String option, String space) {
      JsonValue raw = mod.get("options").get(option);
      if (raw.isNull()) {
         raw = mod.get(option);
      }

      if (raw.isObject()) {
         raw = raw.has("value") ? raw.get("value") : raw.get("key");
      }

      String name = raw.asString(null);
      return name == null ? null : ClientImport.LwjglNames.binding(name, space);
   }

   private static List<ClientImport.Found> feather(Hud hud, ClientImport.Places places) {
      List<ClientImport.Found> out = new ArrayList<>();
      List<File> folders = new ArrayList<>();
      if (places.game != null) {
         folders.add(new File(places.game, "feather/configuration"));
      }

      for (File data : places.appData) {
         File profiles = new File(data, ".dawn/profiles");
         File[] each = profiles.listFiles();
         if (each != null) {
            for (File profile : each) {
               if (profile.isDirectory() && safeName(profile.getName()) != null) {
                  folders.add(new File(profile, ".minecraft/feather/configuration"));
               }
            }
         }
      }

      ClientImport.Found best = null;

      for (File folder : folders) {
         String name = safeName(readText(new File(folder, "current.profile")));
         if (name != null) {
            File file = new File(new File(folder, "profiles"), name + ".json");
            JsonValue root = readJson(file);
            if (root != null && root.isObject()) {
               ClientImport.Found found = fromFeather(hud, root, name, file.lastModified());
               if (best == null || found.modified > best.modified) {
                  best = found;
               }
            }
         }
      }

      if (best != null) {
         out.add(best);
      }

      return out;
   }

   static ClientImport.Found fromFeather(Hud hud, JsonValue root, String profile, long modified) {
      List<AssemblyStep> steps = new ArrayList<>();
      List<String> skipped = new ArrayList<>();

      for (String id : root.keys()) {
         JsonValue mod = root.get(id);
         if (mod.isObject() && mod.has("enabled")) {
            boolean on = mod.get("enabled").asBoolean(false);
            String ours = FEATHER.get(id);
            HudModule module = ours == null ? null : hud.registry().get(ours);
            if (module == null || on && !allowed(hud, module)) {
               if (on) {
                  skipped.add(title(id));
               }
            } else {
               steps.add(AssemblyStep.turn(ours, on));
            }
         }
      }

      return new ClientImport.Found(ClientImport.Client.FEATHER, profile, modified, steps, skipped);
   }

   static boolean allowed(Hud hud, HudModule module) {
      return VisualPresets.usable(hud, module) && !AnarchyProfile.MODULES.contains(module.id());
   }

   static String place(Anchor anchor, int dx, int dy) {
      return anchor.id() + ":" + dx + ":" + dy;
   }

   static String title(String id) {
      String spaced = id.replaceAll("([a-z])([A-Z])", "$1 $2").replace('_', ' ').trim().toLowerCase(Locale.ROOT);
      StringBuilder out = new StringBuilder();
      boolean up = true;

      for (char c : spaced.toCharArray()) {
         out.append(up ? Character.toUpperCase(c) : c);
         up = c == ' ';
      }

      return out.toString();
   }

   static String safeName(String name) {
      if (name == null) {
         return null;
      } else {
         String clean = name.trim();
         return !clean.isEmpty() && clean.length() <= 64 && !clean.contains("/") && !clean.contains("\\") && !clean.contains("..") && clean.indexOf(0) < 0
            ? clean
            : null;
      }
   }

   static JsonValue readJson(File file) {
      String text = readText(file);
      if (text == null) {
         return null;
      } else {
         try {
            return Json.parse(text);
         } catch (RuntimeException var3) {
            return null;
         }
      }
   }

   static String readText(File file) {
      if (file != null && file.isFile() && file.length() <= 1048576L) {
         InputStream in = null;

         Object var5;
         try {
            in = new FileInputStream(file);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];

            do {
               int read;
               if ((read = in.read(buffer)) <= 0) {
                  return new String(out.toByteArray(), "UTF-8");
               }

               out.write(buffer, 0, read);
            } while (out.size() <= 1048576L);

            var5 = null;
         } catch (IOException var16) {
            return null;
         } finally {
            if (in != null) {
               try {
                  in.close();
               } catch (IOException var15) {
               }
            }
         }

         return (String)var5;
      } else {
         return null;
      }
   }

   static {
      String[] lunar = new String[]{
         "FPS",
         "fps",
         "CPS",
         "cps",
         "KEYSTROKES",
         "keystrokes",
         "COORDINATES",
         "coordinates",
         "ARMORSTATUS",
         "armor_status",
         "POTION_EFFECTS",
         "potion_effects",
         "DIRECTION_HUD",
         "direction",
         "TOGGLE_SNEAK",
         "toggle_sprint",
         "POTION_COUNTER",
         "potion_counter",
         "ITEM_COUNTER",
         "item_counter",
         "PING",
         "ping",
         "MEMORY",
         "memory",
         "CLOCK",
         "clock",
         "COMBO",
         "combo",
         "REACH_DISPLAY",
         "reach_display",
         "COOLDOWNS",
         "item_cooldowns",
         "SERVER_ADDRESS",
         "server_address",
         "PACK_DISPLAY",
         "pack_display",
         "MENU_BLUR",
         "menu_blur",
         "FREELOOK",
         "freelook",
         "ZOOM",
         "zoom",
         "FOV",
         "fov_changer",
         "HURT_CAM",
         "no_hurt_cam",
         "CROSSHAIR",
         "crosshair",
         "HITBOX",
         "hitboxes",
         "BLOCK_OUTLINE",
         "block_outline",
         "TIME_CHANGER",
         "time_changer",
         "WEATHER_CHANGER",
         "weather",
         "DAMAGE_TINT",
         "damage_tint",
         "TNT_COUNTDOWN",
         "tnt_timer",
         "MOTION_BLUR",
         "motion_blur",
         "ONE_SEVEN_VISUALS",
         "old_animations",
         "HIT_COLOR",
         "hit_color",
         "GLINT_COLORIZER",
         "custom_glint",
         "DAY_COUNTER",
         "day_counter",
         "PLAYTIME",
         "playtime",
         "MINIMAP",
         "minimap"
      };

      for (int i = 0; i < lunar.length; i += 2) {
         LUNAR.put(lunar[i], lunar[i + 1]);
      }

      LUNAR_CHILD.put("PING", "PING_HUD");
      LUNAR_CHILD.put("TOGGLE_SNEAK", "TOGGLE_SNEAK_HUD_CHILD");
      LUNAR_KEYS.put("ZOOM", "zoomKeybind");
      LUNAR_KEYS.put("FREELOOK", "freelook");
      String[] feather = new String[]{
         "fps",
         "fps",
         "cps",
         "cps",
         "keystrokes",
         "keystrokes",
         "ping",
         "ping",
         "direction",
         "direction",
         "armorStatus",
         "armor_status",
         "potionEffects",
         "potion_effects",
         "coordinates",
         "coordinates",
         "toggleSprint",
         "toggle_sprint",
         "perspective",
         "freelook",
         "crosshair",
         "crosshair",
         "zoom",
         "zoom",
         "itemCounter",
         "item_counter",
         "playtime",
         "playtime",
         "reconnect",
         "auto_reconnect",
         "comboDisplay",
         "combo",
         "time",
         "clock",
         "serverAddress",
         "server_address",
         "blockOverlay",
         "block_outline",
         "fovChanger",
         "fov_changer",
         "glint",
         "custom_glint",
         "motionBlur",
         "motion_blur",
         "animations",
         "old_animations",
         "brightness",
         "fullbright",
         "tnttimer",
         "tnt_timer",
         "timeChanger",
         "time_changer",
         "weatherchanger",
         "weather",
         "reachDisplay",
         "reach_display"
      };

      for (int i = 0; i < feather.length; i += 2) {
         FEATHER.put(feather[i], feather[i + 1]);
      }
   }

   public static enum Client {
      LUNAR("Lunar Client"),
      FEATHER("Feather");

      public final String title;

      private Client(String title) {
         this.title = title;
      }
   }

   public static final class Found {
      public final ClientImport.Client client;
      public final String profile;
      public final long modified;
      public final List<AssemblyStep> steps;
      public final List<String> skipped;

      Found(ClientImport.Client client, String profile, long modified, List<AssemblyStep> steps, List<String> skipped) {
         this.client = client;
         this.profile = profile;
         this.modified = modified;
         this.steps = Collections.unmodifiableList(steps);
         this.skipped = Collections.unmodifiableList(skipped);
      }

      public int modules() {
         Set<String> ids = new HashSet<>();

         for (AssemblyStep step : this.steps) {
            ids.add(step.module);
         }

         return ids.size();
      }
   }

   static final class LwjglNames {
      private static final Map<String, int[]> KEYS = new HashMap<>();

      private LwjglNames() {
      }

      static String binding(String name, String space) {
         int[] codes = KEYS.get(name.trim().toUpperCase(Locale.ROOT));
         if (codes == null) {
            return null;
         } else {
            return "lwjgl".equals(space) ? KeyBinding.of("lwjgl", codes[1]) : KeyBinding.of("glfw", codes[0]);
         }
      }

      static {
         String letters = "QWERTYUIOPASDFGHJKLZXCVBNM";
         int[] lwjgl = new int[]{16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 30, 31, 32, 33, 34, 35, 36, 37, 38, 44, 45, 46, 47, 48, 49, 50};

         for (int i = 0; i < letters.length(); i++) {
            char c = letters.charAt(i);
            KEYS.put("KEY_" + c, new int[]{c, lwjgl[i]});
         }

         for (int d = 1; d <= 9; d++) {
            KEYS.put("KEY_" + d, new int[]{48 + d, 1 + d});
         }

         KEYS.put("KEY_0", new int[]{48, 11});

         for (int f = 1; f <= 10; f++) {
            KEYS.put("KEY_F" + f, new int[]{289 + f, 58 + f});
         }

         KEYS.put("KEY_F11", new int[]{300, 87});
         KEYS.put("KEY_F12", new int[]{301, 88});
         KEYS.put("KEY_LSHIFT", new int[]{340, 42});
         KEYS.put("KEY_RSHIFT", new int[]{344, 54});
         KEYS.put("KEY_LCONTROL", new int[]{341, 29});
         KEYS.put("KEY_RCONTROL", new int[]{345, 157});
         KEYS.put("KEY_LMENU", new int[]{342, 56});
         KEYS.put("KEY_RMENU", new int[]{346, 184});
         KEYS.put("KEY_TAB", new int[]{258, 15});
         KEYS.put("KEY_CAPITAL", new int[]{280, 58});
         KEYS.put("KEY_SPACE", new int[]{32, 57});
         KEYS.put("KEY_GRAVE", new int[]{96, 41});
      }
   }

   public static final class Places {
      final File home;
      final List<File> appData;
      final File game;

      public Places(File home, List<File> appData, File game) {
         this.home = home;
         this.appData = appData == null ? Collections.emptyList() : appData;
         this.game = game;
      }

      public static ClientImport.Places of(File gameDir) {
         String user = System.getProperty("user.home", "");
         File home = user.isEmpty() ? null : new File(user);
         List<File> data = new ArrayList<>();
         String windows = System.getenv("APPDATA");
         if (windows != null && !windows.isEmpty()) {
            data.add(new File(windows));
         }

         if (home != null) {
            data.add(new File(home, "Library/Application Support"));
            data.add(new File(home, ".config"));
            data.add(home);
         }

         return new ClientImport.Places(home, data, gameDir);
      }
   }
}
