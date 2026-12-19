package net.millida.core.hud;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.QaClock;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ModuleState {
   public static final float MIN_SCALE = 0.5F;
   public static final float MAX_SCALE = 3.0F;
   public static final float SCALE_STEP = 0.1F;
   public static final int SCALE_SNAPS_PER_UNIT = 20;
   private final HudModule module;
   private boolean enabled;
   private boolean chosen;
   private Placement placement;
   private float scale = 1.0F;
   private String toggleKey = "";
   private boolean holdKey;
   private ModuleState.When when = ModuleState.When.ALWAYS;
   private final Set<String> chroma = new LinkedHashSet<>();
   private final Map<String, Object> values = new LinkedHashMap<>();
   private ModuleStyle style;
   private HudGlue.Link glue;
   private volatile Map<String, HudOption.Choice> paid;

   ModuleState(HudModule module) {
      this.module = module;
      this.reset();
   }

   public HudModule module() {
      return this.module;
   }

   public void reset() {
      this.enabled = this.module.defaultEnabled();
      this.chosen = false;
      this.placement = this.module.defaultPlacement();
      this.scale = 1.0F;
      this.toggleKey = this.module.defaultKey();
      this.holdKey = this.module.defaultHold();
      this.when = ModuleState.When.ALWAYS;
      this.chroma.clear();
      this.style = null;
      this.glue = null;
      this.values.clear();

      for (HudOption option : this.allOptions()) {
         this.values.put(option.id, option.defaultValue());
      }
   }

   public void resetPlacement() {
      this.placement = this.module.defaultPlacement();
      this.scale = 1.0F;
      this.glue = null;
   }

   List<HudOption> allOptions() {
      return this.module.allOptions();
   }

   public boolean enabled() {
      return this.enabled;
   }

   public void enabled(boolean value) {
      this.enabled = value;
   }

   public boolean chosen() {
      return this.chosen;
   }

   public void toggleByPlayer() {
      this.enabled = !this.enabled;
      this.chosen = true;
   }

   public Placement placement() {
      return this.placement;
   }

   public void placement(Placement value) {
      if (value != null) {
         this.placement = value;
      }
   }

   public HudGlue.Link glue() {
      return this.glue;
   }

   public void glue(HudGlue.Link value) {
      this.glue = value != null && !this.module.id().equals(value.to) ? value : null;
   }

   public float scale() {
      return this.scale;
   }

   public void scale(float value) {
      this.scale = clampScale(value);
   }

   public static float clampScale(float value) {
      if (!Float.isNaN(value) && !Float.isInfinite(value)) {
         float rounded = Math.round(value * 20.0F) / 20.0F;
         return Math.max(0.5F, Math.min(3.0F, rounded));
      } else {
         return 1.0F;
      }
   }

   public String toggleKey() {
      return this.toggleKey;
   }

   public void toggleKey(String value) {
      this.toggleKey = KeyBinding.valid(value) ? value : "";
   }

   public boolean holdKey() {
      return this.holdKey;
   }

   public void holdKey(boolean value) {
      this.holdKey = value;
   }

   public ModuleState.When when() {
      return this.when;
   }

   public void when(ModuleState.When value) {
      this.when = value == null ? ModuleState.When.ALWAYS : value;
   }

   public Object get(String id) {
      Object value = this.values.get(id);
      return value instanceof Integer && !this.chroma.isEmpty() && this.chroma.contains(id)
         ? Chroma.at((Integer)value, QaClock.millis())
         : this.unlocked(id, value);
   }

   public Object stored(String id) {
      return this.values.get(id);
   }

   public boolean chroma(String id) {
      return this.chroma.contains(id);
   }

   public void chroma(String id, boolean on) {
      if (!on) {
         this.chroma.remove(id);
      } else if (this.module.option(id) instanceof HudOption.Color) {
         this.chroma.add(id);
      }
   }

   private Object unlocked(String id, Object value) {
      if (!(value instanceof String)) {
         return value;
      } else {
         HudOption.Choice choice = this.paidChoices().get(id);
         return choice != null && choice.plus(value) ? choice.unlocked(value, HudHooks.plusFor(this.module)) : value;
      }
   }

   private Map<String, HudOption.Choice> paidChoices() {
      Map<String, HudOption.Choice> read = this.paid;
      if (read == null) {
         read = new HashMap<>();

         for (HudOption option : this.allOptions()) {
            if (option instanceof HudOption.Choice && ((HudOption.Choice)option).hasPlus()) {
               read.put(option.id, (HudOption.Choice)option);
            }
         }

         this.paid = read;
      }

      return read;
   }

   public boolean bool(String id) {
      Object value = this.values.get(id);
      return value instanceof Boolean && (Boolean)value;
   }

   public int integer(String id) {
      Object value = this.values.get(id);
      if (!(value instanceof Integer)) {
         return 0;
      } else {
         int read = (Integer)value;
         return !this.chroma.isEmpty() && this.chroma.contains(id) ? Chroma.at(read, QaClock.millis()) : read;
      }
   }

   public String text(String id) {
      Object value = this.values.get(id);
      return value instanceof String ? (String)this.unlocked(id, value) : "";
   }

   public EntryList entries(String id) {
      Object value = this.values.get(id);
      return value instanceof EntryList ? (EntryList)value : EntryList.empty(0);
   }

   public void set(String id, Object value) {
      HudOption option = this.module.option(id);
      if (option != null) {
         this.values.put(id, option.validate(value));
         this.style = null;
      }
   }

   public ModuleStyle style() {
      ModuleStyle read = this.style;
      if (read == null) {
         read = new ModuleStyle(this);
         this.style = read;
      }

      return read;
   }

   String toJson() {
      StringBuilder out = new StringBuilder("{");
      out.append("\"enabled\":").append(this.enabled);
      if (this.chosen) {
         out.append(",\"chosen\":true");
      }

      out.append(",\"anchor\":\"").append(this.placement.anchor.id()).append('"');
      out.append(",\"x\":").append(this.placement.dx);
      out.append(",\"y\":").append(this.placement.dy);
      out.append(",\"scale\":").append(Math.round(this.scale * 100.0F) / 100.0);
      if (this.glue != null) {
         out.append(",\"glue\":").append(this.glue.toJson());
      }

      if (!this.toggleKey.isEmpty() || !this.module.defaultKey().isEmpty()) {
         out.append(",\"key\":\"").append(Json.escape(this.toggleKey)).append('"');
         if (this.holdKey || this.module.defaultHold()) {
            out.append(",\"keyMode\":\"").append(this.holdKey ? "hold" : "toggle").append('"');
         }
      }

      if (!this.chroma.isEmpty()) {
         out.append(",\"chroma\":[");
         boolean firstChroma = true;

         for (String id : this.chroma) {
            out.append(firstChroma ? "" : ",").append('"').append(Json.escape(id)).append('"');
            firstChroma = false;
         }

         out.append(']');
      }

      if (this.when != ModuleState.When.ALWAYS) {
         out.append(",\"when\":\"").append(this.when.name().toLowerCase(Locale.ROOT)).append('"');
      }

      out.append(",\"options\":{");
      boolean first = true;

      for (HudOption option : this.allOptions()) {
         if (!first) {
            out.append(',');
         }

         first = false;
         out.append('"').append(Json.escape(option.id)).append("\":").append(option.toJson(this.values.get(option.id)));
      }

      return out.append("}}").toString();
   }

   void read(JsonValue raw) {
      this.reset();
      if (raw.isObject()) {
         this.enabled = raw.get("enabled").asBoolean(this.module.defaultEnabled());
         this.chosen = raw.get("chosen").asBoolean(false);
         Placement fallback = this.module.defaultPlacement();
         if (raw.has("anchor") || raw.has("x") || raw.has("y")) {
            Anchor anchor = Anchor.parse(raw.get("anchor").asString(null), fallback.anchor);
            this.placement = new Placement(anchor, raw.get("x").asInt(fallback.dx), raw.get("y").asInt(fallback.dy));
         }

         float stored = raw.get("scale").asFloat(1.0F);
         this.scale = stored >= 0.5F && stored <= 3.0F ? clampScale(stored) : 1.0F;
         this.glue(HudGlue.Link.read(raw.get("glue")));
         if (raw.has("key")) {
            this.toggleKey(raw.get("key").asString(""));
         }

         if (raw.has("keyMode")) {
            this.holdKey = "hold".equals(raw.get("keyMode").asString(""));
         } else if (raw.has("key")) {
            this.holdKey = false;
         }

         this.when = ModuleState.When.parse(raw.get("when").asString(""));
         JsonValue rainbow = raw.get("chroma");
         if (rainbow.isArray()) {
            for (JsonValue item : rainbow.items()) {
               this.chroma(item.asString(""), true);
            }
         }

         JsonValue options = raw.get("options");

         for (HudOption option : this.allOptions()) {
            if (options.has(option.id)) {
               this.values.put(option.id, option.read(options.get(option.id)));
            } else {
               Object migrated = option.migrate(options);
               if (migrated != null) {
                  this.values.put(option.id, option.validate(migrated));
               }
            }
         }

         this.style = null;
      }
   }

   ModuleState copy() {
      ModuleState copy = new ModuleState(this.module);
      copy.enabled = this.enabled;
      copy.placement = this.placement;
      copy.scale = this.scale;
      copy.glue = this.glue;
      copy.toggleKey = this.toggleKey;
      copy.holdKey = this.holdKey;
      copy.when = this.when;
      copy.chroma.addAll(this.chroma);
      copy.values.putAll(this.values);
      return copy;
   }

   public static enum When {
      ALWAYS,
      FIGHT,
      PVP;

      static ModuleState.When parse(String raw) {
         for (ModuleState.When each : values()) {
            if (each.name().equalsIgnoreCase(raw)) {
               return each;
            }
         }

         return ALWAYS;
      }
   }
}
