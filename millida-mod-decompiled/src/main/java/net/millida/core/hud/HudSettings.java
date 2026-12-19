package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Themes;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class HudSettings {
   public static final int VERSION = 1;
   public static final String DEFAULT_PROFILE = "Основной";
   public static final int MAX_PROFILES = 16;
   public static final int MAX_PROFILE_NAME = 24;
   private final HudRegistry registry;
   private boolean enabled = true;
   private String theme = Themes.known("modern") ? "modern" : Themes.fallbackId();
   static final String MODERN = "modern";
   private boolean themePicked;
   private String font = Type.Family.GEIST.id;
   private boolean lowQuality;
   private boolean hideInDebug = true;
   private boolean grid = true;
   private boolean glue = true;
   private int magnet = 6;
   private boolean jelly = true;
   private boolean colourIcons;
   private boolean roundCorners;
   private boolean inertia;
   private int inertiaStrength = 50;
   private String language = "";
   private int menuScale = 100;
   private int accent = 0;
   private int corners = 100;
   private boolean guided;
   private String audience = "";
   private String launchSet = "";
   private String visualsView = "";
   private String visualsSection = "";
   private String visualsPreview = "";
   private String activePreset = "";
   private String presetBase = "";
   private final Map<String, Map<String, Object>> held = new LinkedHashMap<>();
   private HudSettings.Profile heldIn;
   private Runnable heldGuard;
   private boolean marksOff = true;
   private boolean milliHidden;
   private boolean milliQuiet;
   private float milliAt = 0.2F;
   private int milliPeeks;
   public static final float MILLI_AT_DEFAULT = 0.2F;
   private String active = "Основной";
   private final Map<String, HudSettings.Profile> profiles = new LinkedHashMap<>();
   private final Map<String, String> icons = new LinkedHashMap<>();
   public static final String[] PROFILE_ICONS = new String[]{
      "sec-world",
      "sec-fight",
      "mode-bedwars",
      "mode-skywars",
      "mode-anarchy",
      "pf-apple",
      "pf-diamond",
      "pf-heart",
      "pf-crown",
      "pf-fire",
      "pf-star",
      "pf-pearl",
      "pf-potion",
      "pf-bow",
      "pf-totem",
      "sec-game",
      "sec-player",
      "sec-speed"
   };
   private final Map<String, String> menu = new LinkedHashMap<>();
   private final Set<String> favourites = new LinkedHashSet<>();
   public static final int FAVOURITES_MAX = 64;
   public static final int MENU_ENTRIES = 32;
   public static final int MENU_VALUE = 200;
   public static final int MENU_SCALE_MIN = 80;
   public static final int MENU_SCALE_MAX = 120;
   public static final int MENU_SCALE_STEP = 5;
   public static final int MENU_SCALE_DEFAULT = 100;
   public static final int INERTIA_MIN = 10;
   public static final int INERTIA_MAX = 100;
   public static final int INERTIA_STEP = 10;
   public static final int INERTIA_DEFAULT = 50;

   public HudSettings(HudRegistry registry) {
      this.registry = registry;
      this.profiles.put("Основной", new HudSettings.Profile(registry));
   }

   public HudRegistry registry() {
      return this.registry;
   }

   public boolean enabled() {
      return this.enabled;
   }

   public void enabled(boolean value) {
      this.enabled = value;
   }

   public String theme() {
      return this.theme;
   }

   public boolean lowQuality() {
      return this.lowQuality;
   }

   public void lowQuality(boolean value) {
      this.lowQuality = value;
      FxScene.lowQuality(value);
   }

   public String font() {
      return this.font;
   }

   public void font(String value) {
      this.font = Type.Family.of(value).id;
   }

   public void theme(String value) {
      this.theme = Themes.known(value) ? value : Themes.fallbackId();
   }

   public void pickTheme(String value) {
      this.theme(value);
      this.themePicked = true;
   }

   public boolean hideInDebug() {
      return this.hideInDebug;
   }

   public void hideInDebug(boolean value) {
      this.hideInDebug = value;
   }

   public boolean grid() {
      return this.grid;
   }

   public void grid(boolean value) {
      this.grid = value;
   }

   public boolean glue() {
      return this.glue;
   }

   public void glue(boolean value) {
      this.glue = value;
   }

   public int magnet() {
      return this.magnet;
   }

   public void magnet(int value) {
      this.magnet = Math.max(2, Math.min(16, value));
   }

   public boolean colourIcons() {
      return this.colourIcons;
   }

   public void colourIcons(boolean value) {
      this.colourIcons = value;
   }

   public boolean roundCorners() {
      return this.roundCorners;
   }

   public void roundCorners(boolean value) {
      this.roundCorners = value;
   }

   public boolean jelly() {
      return this.jelly;
   }

   public void jelly(boolean value) {
      this.jelly = value;
   }

   public boolean inertia() {
      return this.inertia;
   }

   public void inertia(boolean value) {
      this.inertia = value;
   }

   public int inertiaStrength() {
      return this.inertiaStrength;
   }

   public void inertiaStrength(int percent) {
      int stepped = Math.round(percent / 10.0F) * 10;
      this.inertiaStrength = Math.max(10, Math.min(100, stepped));
   }

   public String language() {
      return this.language;
   }

   public void language(String value) {
      this.language = value == null || !"ru_ru".equals(value) && !"en_us".equals(value) && Lang.table(value).isEmpty() ? "" : value;
      Lang.override(this.language);
   }

   public int menuScale() {
      return this.menuScale;
   }

   public void menuScale(int percent) {
      int stepped = Math.round(percent / 5.0F) * 5;
      this.menuScale = Math.max(80, Math.min(120, stepped));
   }

   public int accent() {
      return this.accent;
   }

   public void accent(int argb) {
      this.accent = Themes.accent(argb);
   }

   public int corners() {
      return this.corners;
   }

   public void corners(int percent) {
      this.corners = Themes.corners(percent);
   }

   public boolean guided() {
      return this.guided;
   }

   public void guided(boolean value) {
      this.guided = value;
   }

   public String audience() {
      return this.audience;
   }

   public void audience(String value) {
      this.audience = value == null ? "" : value;
   }

   public void hold(String module, String option, Object original, Runnable guard) {
      synchronized (this.held) {
         if (this.held.isEmpty()) {
            this.heldIn = this.profile();
         }

         this.heldGuard = guard;
         Map<String, Object> values = this.held.get(module);
         if (values == null) {
            values = new LinkedHashMap<>();
            this.held.put(module, values);
         }

         String key = option == null ? "" : option;
         if (!values.containsKey(key)) {
            values.put(key, original);
         }
      }
   }

   public void release() {
      synchronized (this.held) {
         this.held.clear();
         this.heldIn = null;
         this.heldGuard = null;
      }
   }

   private void beforeSwitch() {
      Runnable guard;
      synchronized (this.held) {
         guard = this.held.isEmpty() ? null : this.heldGuard;
      }

      if (guard != null) {
         guard.run();
      }

      this.release();
   }

   public boolean holding() {
      synchronized (this.held) {
         return !this.held.isEmpty();
      }
   }

   private ModuleState persisted(HudSettings.Profile profile, String id, ModuleState live) {
      Map<String, Object> values;
      synchronized (this.held) {
         Map<String, Object> found = profile == this.heldIn ? this.held.get(id) : null;
         values = found == null ? null : new LinkedHashMap<>(found);
      }

      if (values != null && live != null) {
         ModuleState copy = live.copy();

         for (Entry<String, Object> each : values.entrySet()) {
            if (each.getKey().isEmpty()) {
               copy.enabled(Boolean.TRUE.equals(each.getValue()));
            } else if ("#key".equals(each.getKey())) {
               copy.toggleKey(each.getValue() == null ? "" : String.valueOf(each.getValue()));
            } else if ("#place".equals(each.getKey())) {
               Placement at = Placement.parse(each.getValue() == null ? null : String.valueOf(each.getValue()));
               if (at != null) {
                  copy.placement(at);
               }
            } else {
               copy.set(each.getKey(), each.getValue());
            }
         }

         return copy;
      } else {
         return live;
      }
   }

   public String visualsView() {
      return this.visualsView;
   }

   public void visualsView(String value) {
      this.visualsView = value != null && value.length() <= 16 ? value : "";
   }

   public String visualsSection() {
      return this.visualsSection;
   }

   public void visualsSection(String value) {
      this.visualsSection = value != null && value.length() <= 24 ? value : "";
   }

   public String visualsPreview() {
      return this.visualsPreview;
   }

   public void visualsPreview(String value) {
      this.visualsPreview = value != null && value.length() <= 48 ? value : "";
   }

   public String activePreset() {
      return this.activePreset;
   }

   public String presetBase() {
      return this.presetBase;
   }

   public void presetBase(String value) {
      this.presetBase = value != null && value.length() <= 524288 ? value : "";
   }

   public void activePreset(String value) {
      this.activePreset = value != null && value.length() <= 40 ? value : "";
   }

   public String launchSet() {
      return this.launchSet;
   }

   public void launchSet(String value) {
      this.launchSet = value == null ? "" : value;
   }

   public boolean milliHidden() {
      return this.milliHidden;
   }

   public void milliHidden(boolean value) {
      this.milliHidden = value;
   }

   public boolean milliQuiet() {
      return this.milliQuiet;
   }

   public void milliQuiet(boolean value) {
      this.milliQuiet = value;
   }

   public float milliAt() {
      return this.milliAt;
   }

   public void milliAt(float value) {
      this.milliAt = Float.isNaN(value) ? 0.2F : Math.max(0.0F, Math.min(1.0F, value));
   }

   public int milliPeeks() {
      return this.milliPeeks;
   }

   public void milliPeeks(int value) {
      this.milliPeeks = Math.max(0, Math.min(99, value));
   }

   public String activeProfile() {
      return this.active;
   }

   public List<String> profileNames() {
      return Collections.unmodifiableList(new ArrayList<>(this.profiles.keySet()));
   }

   public HudSettings.Profile profile() {
      return this.profiles.get(this.active);
   }

   public ModuleState state(String moduleId) {
      return this.profile().state(moduleId);
   }

   public boolean selectProfile(String name) {
      if (!this.profiles.containsKey(name)) {
         return false;
      } else {
         if (!name.equals(this.active)) {
            this.beforeSwitch();
         }

         this.active = name;
         return true;
      }
   }

   public static String shown(String profile) {
      return "Основной".equals(profile) ? Lang.tr("profile.default") : profile;
   }

   public String profileIcon(String name) {
      String chosen = this.icons.get(name);
      if (chosen != null) {
         return chosen;
      } else {
         int at = new ArrayList<>(this.profiles.keySet()).indexOf(name);
         return PROFILE_ICONS[Math.max(0, at) % PROFILE_ICONS.length];
      }
   }

   public void profileIcon(String name, String icon) {
      if (this.profiles.containsKey(name) && icon != null && icon.matches("[a-z0-9-]{1,32}")) {
         this.icons.put(name, icon);
      }
   }

   public boolean renameProfile(String from, String to) {
      String clean = profileName(to);
      if (clean != null && from != null && this.profiles.containsKey(from) && !clean.equals(from) && !this.profiles.containsKey(clean)) {
         Map<String, HudSettings.Profile> renamed = new LinkedHashMap<>();

         for (Entry<String, HudSettings.Profile> entry : this.profiles.entrySet()) {
            renamed.put(entry.getKey().equals(from) ? clean : entry.getKey(), entry.getValue());
         }

         this.profiles.clear();
         this.profiles.putAll(renamed);
         String icon = this.icons.remove(from);
         if (icon != null) {
            this.icons.put(clean, icon);
         }

         if (from.equals(this.active)) {
            this.active = clean;
         }

         return true;
      } else {
         return false;
      }
   }

   public String addProfile() {
      if (this.profiles.size() >= 16) {
         return null;
      } else {
         this.beforeSwitch();
         int number = this.profiles.size() + 1;
         String name = Lang.tr("profile.numbered", number);

         while (this.profiles.containsKey(name)) {
            name = Lang.tr("profile.numbered", ++number);
         }

         this.profiles.put(name, this.profile().copy(this.registry));
         this.active = name;
         return name;
      }
   }

   public int enabledCount(String name) {
      HudSettings.Profile profile = name == null ? null : this.profiles.get(name);
      if (profile == null) {
         return 0;
      } else {
         int count = 0;

         for (ModuleState state : profile.states.values()) {
            if (state.enabled()) {
               count++;
            }
         }

         return count;
      }
   }

   public boolean removeProfile(String name) {
      if (this.profiles.size() > 1 && name != null && this.profiles.containsKey(name)) {
         this.beforeSwitch();
         this.profiles.remove(name);
         if (name.equals(this.active)) {
            this.active = this.profiles.keySet().iterator().next();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean removeActiveProfile() {
      if (this.profiles.size() <= 1) {
         return false;
      } else {
         this.beforeSwitch();
         this.profiles.remove(this.active);
         this.active = this.profiles.keySet().iterator().next();
         return true;
      }
   }

   public boolean favourite(String moduleId) {
      return moduleId != null && this.favourites.contains(moduleId);
   }

   public void favourite(String moduleId, boolean on) {
      if (moduleId != null) {
         if (!on) {
            this.favourites.remove(moduleId);
         } else if (this.registry.get(moduleId) != null && this.favourites.size() < 64) {
            this.favourites.add(moduleId);
         }
      }
   }

   public List<String> favourites() {
      return Collections.unmodifiableList(new ArrayList<>(this.favourites));
   }

   public Map<String, String> menuMemory() {
      return Collections.unmodifiableMap(this.menu);
   }

   public void menuMemory(Map<String, String> values) {
      this.menu.clear();
      if (values != null) {
         for (Entry<String, String> entry : values.entrySet()) {
            if (this.menu.size() >= 32) {
               break;
            }

            String key = entry.getKey();
            String value = entry.getValue();
            if (key != null && value != null && key.length() <= 64 && value.length() <= 200) {
               this.menu.put(key, value);
            }
         }
      }
   }

   public String toJson() {
      StringBuilder out = new StringBuilder("{");
      out.append("\"version\":").append(1);
      out.append(",\"enabled\":").append(this.enabled);
      out.append(",\"theme\":\"").append(Json.escape(this.theme)).append('"');
      out.append(",\"themePicked\":").append(this.themePicked);
      out.append(",\"font\":\"").append(Json.escape(this.font)).append('"');
      out.append(",\"lowQuality\":").append(this.lowQuality);
      out.append(",\"hideInDebug\":").append(this.hideInDebug);
      out.append(",\"grid\":").append(this.grid);
      out.append(",\"glue\":").append(this.glue);
      out.append(",\"magnet\":").append(this.magnet);
      out.append(",\"jelly\":").append(this.jelly);
      out.append(",\"colourIcons\":").append(this.colourIcons);
      out.append(",\"inertia\":").append(this.inertia);
      out.append(",\"inertiaStrength\":").append(this.inertiaStrength);
      if (!this.language.isEmpty()) {
         out.append(",\"language\":\"").append(Json.escape(this.language)).append('"');
      }

      out.append(",\"menuScale\":").append(this.menuScale);
      out.append(",\"accent\":").append(this.accent);
      out.append(",\"corners\":").append(this.corners);
      out.append(",\"roundCorners\":").append(this.roundCorners);
      out.append(",\"guided\":").append(this.guided);
      if (!this.audience.isEmpty()) {
         out.append(",\"audience\":\"").append(Json.escape(this.audience)).append('"');
      }

      if (!this.launchSet.isEmpty()) {
         out.append(",\"launchSet\":\"").append(Json.escape(this.launchSet)).append('"');
      }

      if (!this.visualsView.isEmpty()) {
         out.append(",\"visualsView\":\"").append(Json.escape(this.visualsView)).append('"');
      }

      if (!this.visualsSection.isEmpty()) {
         out.append(",\"visualsSection\":\"").append(Json.escape(this.visualsSection)).append('"');
      }

      if (!this.visualsPreview.isEmpty()) {
         out.append(",\"visualsPreview\":\"").append(Json.escape(this.visualsPreview)).append('"');
      }

      if (!this.activePreset.isEmpty()) {
         out.append(",\"activePreset\":\"").append(Json.escape(this.activePreset)).append('"');
      }

      if (!this.presetBase.isEmpty()) {
         out.append(",\"presetBase\":\"").append(Json.escape(this.presetBase)).append('"');
      }

      if (!this.favourites.isEmpty()) {
         out.append(",\"favourites\":[");
         boolean first = true;

         for (String id : this.favourites) {
            out.append(first ? "" : ",").append('"').append(Json.escape(id)).append('"');
            first = false;
         }

         out.append(']');
      }

      out.append(",\"marksOff\":").append(this.marksOff);
      out.append(",\"milli\":{\"hidden\":")
         .append(this.milliHidden)
         .append(",\"quiet\":")
         .append(this.milliQuiet)
         .append(",\"at\":")
         .append(this.milliAt)
         .append(",\"peeks\":")
         .append(this.milliPeeks)
         .append('}');
      out.append(",\"profile\":\"").append(Json.escape(this.active)).append('"');
      if (!this.menu.isEmpty()) {
         out.append(",\"menu\":{");
         boolean firstEntry = true;

         for (Entry<String, String> entry : this.menu.entrySet()) {
            if (!firstEntry) {
               out.append(',');
            }

            firstEntry = false;
            out.append('"').append(Json.escape(entry.getKey())).append("\":\"").append(Json.escape(entry.getValue())).append('"');
         }

         out.append('}');
      }

      if (!this.icons.isEmpty()) {
         out.append(",\"profileIcons\":{");
         boolean firstIcon = true;

         for (Entry<String, String> entry : this.icons.entrySet()) {
            if (this.profiles.containsKey(entry.getKey())) {
               if (!firstIcon) {
                  out.append(',');
               }

               firstIcon = false;
               out.append('"').append(Json.escape(entry.getKey())).append("\":\"").append(Json.escape(entry.getValue())).append('"');
            }
         }

         out.append('}');
      }

      out.append(",\"profiles\":{");
      boolean firstProfile = true;

      for (Entry<String, HudSettings.Profile> entryx : this.profiles.entrySet()) {
         if (!firstProfile) {
            out.append(',');
         }

         firstProfile = false;
         out.append('"').append(Json.escape(entryx.getKey())).append("\":");
         this.appendProfile(out, entryx.getValue());
      }

      return out.append("}}").toString();
   }

   public String profileJson(String name) {
      HudSettings.Profile profile = name == null ? null : this.profiles.get(name);
      if (profile == null) {
         return null;
      } else {
         StringBuilder out = new StringBuilder();
         this.appendProfile(out, profile);
         return out.toString();
      }
   }

   public String importProfile(String name, JsonValue modules) {
      String clean = profileName(name);
      if (clean != null && modules != null && modules.isObject()) {
         if (!this.profiles.containsKey(clean) && this.profiles.size() >= 16) {
            return null;
         } else {
            this.profiles.put(clean, readProfile(modules, this.registry));
            return clean;
         }
      } else {
         return null;
      }
   }

   public String exportChanged(String name) {
      HudSettings.Profile profile = this.profiles.get(name);
      if (profile == null) {
         return null;
      } else {
         HudSettings.Profile fresh = new HudSettings.Profile(this.registry);
         StringBuilder out = new StringBuilder("{");
         boolean first = true;

         for (Entry<String, ModuleState> module : profile.states.entrySet()) {
            String json = this.persisted(profile, module.getKey(), module.getValue()).toJson();
            ModuleState plain = fresh.states.get(module.getKey());
            if (plain == null || !json.equals(plain.toJson())) {
               if (!first) {
                  out.append(',');
               }

               first = false;
               out.append('"').append(Json.escape(module.getKey())).append("\":").append(json);
            }
         }

         return out.append('}').toString();
      }
   }

   public String freeProfileName(String wanted) {
      String base = profileName(wanted);
      if (base == null) {
         base = Lang.tr("profile.numbered", this.profiles.size() + 1);
      }

      if (!this.profiles.containsKey(base)) {
         return base;
      } else {
         for (int i = 2; i < 100; i++) {
            String next = profileName(base + " " + i);
            if (next != null && !this.profiles.containsKey(next)) {
               return next;
            }
         }

         return null;
      }
   }

   private void appendProfile(StringBuilder out, HudSettings.Profile profile) {
      out.append('{');
      boolean first = true;

      for (Entry<String, ModuleState> module : profile.states.entrySet()) {
         if (!first) {
            out.append(',');
         }

         first = false;
         ModuleState state = this.persisted(profile, module.getKey(), module.getValue());
         out.append('"').append(Json.escape(module.getKey())).append("\":").append(state.toJson());
      }

      for (Entry<String, String> kept : profile.unknown.entrySet()) {
         if (!first) {
            out.append(',');
         }

         first = false;
         out.append('"').append(Json.escape(kept.getKey())).append("\":").append(kept.getValue());
      }

      out.append('}');
   }

   public static HudSettings fromJson(JsonValue root, HudRegistry registry) {
      HudSettings settings = new HudSettings(registry);
      if (root != null && root.isObject()) {
         settings.enabled = root.get("enabled").asBoolean(true);
         settings.themePicked = root.get("themePicked").asBoolean(false);
         settings.theme(settings.themePicked ? root.get("theme").asString(null) : (Themes.known("modern") ? "modern" : root.get("theme").asString(null)));
         settings.font(root.get("font").asString(null));
         settings.lowQuality(root.get("lowQuality").asBoolean(false));
         settings.hideInDebug = root.get("hideInDebug").asBoolean(true);
         settings.grid = root.get("grid").asBoolean(true);
         settings.glue = root.get("glue").asBoolean(true);
         settings.magnet(root.get("magnet").asInt(6));
         settings.jelly = root.get("jelly").asBoolean(true);
         settings.colourIcons = root.get("colourIcons").asBoolean(false);
         settings.inertia = root.get("inertia").asBoolean(false);
         settings.inertiaStrength(root.get("inertiaStrength").asInt(50));
         settings.language(root.get("language").asString(""));
         settings.menuScale(root.get("menuScale").asInt(100));
         settings.accent(root.get("accent").asInt(0));
         settings.corners(root.get("corners").asInt(100));
         settings.roundCorners = root.get("roundCorners").asBoolean(false);
         settings.guided = root.get("guided").asBoolean(true);
         settings.audience(root.get("audience").asString(""));
         settings.launchSet(root.get("launchSet").asString(""));
         settings.visualsView(root.get("visualsView").asString(""));
         settings.visualsSection(root.get("visualsSection").asString(""));
         settings.visualsPreview(root.get("visualsPreview").asString(""));
         settings.activePreset(root.get("activePreset").asString(""));
         settings.presetBase(root.get("presetBase").asString(""));
         JsonValue starred = root.get("favourites");
         if (starred.isArray()) {
            for (JsonValue item : starred.items()) {
               settings.favourite(item.asString(null), true);
            }
         }

         JsonValue milli = root.get("milli");
         settings.milliHidden(milli.get("hidden").asBoolean(false));
         settings.milliQuiet(milli.get("quiet").asBoolean(false));
         settings.milliAt(milli.get("at").asFloat(0.2F));
         settings.milliPeeks(milli.get("peeks").asInt(0));
         JsonValue menu = root.get("menu");
         if (menu.isObject()) {
            Map<String, String> remembered = new LinkedHashMap<>();

            for (String key : menu.keys()) {
               String value = menu.get(key).asString(null);
               if (value != null) {
                  remembered.put(key, value);
               }
            }

            settings.menuMemory(remembered);
         }

         JsonValue profiles = root.get("profiles");
         if (profiles.isObject() && profiles.size() > 0) {
            settings.profiles.clear();

            for (String name : profiles.keys()) {
               String clean = profileName(name);
               if (clean != null && !settings.profiles.containsKey(clean) && settings.profiles.size() < 16) {
                  settings.profiles.put(clean, readProfile(profiles.get(name), registry));
               }
            }

            if (settings.profiles.isEmpty()) {
               settings.profiles.put("Основной", new HudSettings.Profile(registry));
            }
         } else if (root.get("modules").isObject()) {
            settings.profiles.put("Основной", readProfile(root.get("modules"), registry));
         }

         if (!root.get("marksOff").asBoolean(false)) {
            for (HudSettings.Profile profile : settings.profiles.values()) {
               ModuleState marks = profile.state("waypoints");
               if (marks != null) {
                  marks.enabled(false);
                  marks.set("deaths", Boolean.FALSE);
                  marks.set("entry", Boolean.FALSE);
               }
            }
         }

         settings.marksOff = true;
         JsonValue pictures = root.get("profileIcons");
         if (pictures.isObject()) {
            for (String namex : pictures.keys()) {
               settings.profileIcon(namex, pictures.get(namex).asString(null));
            }
         }

         String wanted = profileName(root.get("profile").asString(null));
         settings.active = wanted != null && settings.profiles.containsKey(wanted) ? wanted : settings.profiles.keySet().iterator().next();
         return settings;
      } else {
         return settings;
      }
   }

   public static String profileName(String raw) {
      if (raw == null) {
         return null;
      } else {
         String name = raw.trim();
         if (name.isEmpty()) {
            return null;
         } else {
            return name.length() > 24 ? name.substring(0, 24) : name;
         }
      }
   }

   private static HudSettings.Profile readProfile(JsonValue raw, HudRegistry registry) {
      HudSettings.Profile profile = new HudSettings.Profile(registry);
      if (!raw.isObject()) {
         return profile;
      } else {
         for (String id : raw.keys()) {
            ModuleState state = profile.states.get(id);
            if (state != null) {
               state.read(raw.get(id));
            } else if (raw.get(id).isObject()) {
               profile.unknown.put(id, raw.get(id).toJson());
            }
         }

         FormerModules.carry(raw, profile);
         return profile;
      }
   }

   public static final class Profile {
      private final Map<String, ModuleState> states = new LinkedHashMap<>();
      private final Map<String, String> unknown = new LinkedHashMap<>();

      Profile(HudRegistry registry) {
         for (HudModule module : registry.modules()) {
            this.states.put(module.id(), new ModuleState(module));
         }
      }

      public ModuleState state(String id) {
         return this.states.get(id);
      }

      HudSettings.Profile copy(HudRegistry registry) {
         HudSettings.Profile copy = new HudSettings.Profile(registry);

         for (Entry<String, ModuleState> entry : this.states.entrySet()) {
            copy.states.put(entry.getKey(), entry.getValue().copy());
         }

         copy.unknown.putAll(this.unknown);
         return copy;
      }
   }
}
