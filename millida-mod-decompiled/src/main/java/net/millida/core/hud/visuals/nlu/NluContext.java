package net.millida.core.hud.visuals.nlu;

import java.util.ArrayList;
import java.util.List;

public final class NluContext {
   public static final String SLIDER = "slider";
   public static final String SELECT = "select";
   public static final String TOGGLE = "toggle";
   public static final String COLOR = "color";
   public final List<NluContext.Mod> mods;
   public final String lastPreset;

   public NluContext(List<NluContext.Mod> mods, String lastPreset) {
      this.mods = (List<NluContext.Mod>)(mods == null ? new ArrayList<>() : mods);
      this.lastPreset = lastPreset;
   }

   public static final class Mod {
      public final String id;
      public final String name;
      public final Boolean on;
      public final List<NluContext.Setting> settings;

      public Mod(String id, String name, Boolean on, List<NluContext.Setting> settings) {
         this.id = id;
         this.name = name == null ? id : name;
         this.on = on;
         this.settings = (List<NluContext.Setting>)(settings == null ? new ArrayList<>() : settings);
      }
   }

   public static final class Setting {
      public final String key;
      public final String type;
      public final String label;
      public final List<String> options;
      public final Double min;
      public final Double max;
      public final Double step;
      public final Object value;

      public Setting(String key, String type, String label, List<String> options, Double min, Double max, Double step, Object value) {
         this.key = key;
         this.type = type;
         this.label = label == null ? "" : label;
         this.options = options;
         this.min = min;
         this.max = max;
         this.step = step;
         this.value = value;
      }
   }
}
