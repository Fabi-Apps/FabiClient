package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.visuals.AssemblyStep;
import net.millida.core.hud.visuals.nlu.Nlu;
import net.millida.core.hud.visuals.nlu.NluContext;
import net.millida.core.hud.visuals.nlu.NluResult;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class VwBrain implements MilliPanel.Brain {
   private final VisualsWindow w;

   VwBrain(VisualsWindow window) {
      this.w = window;
   }

   @Override
   public boolean active() {
      return this.w.menu.modsWindowActive();
   }

   @Override
   public boolean ask(String text, long now) {
      NluResult result = Nlu.get().parse(text, this.context());
      if (!result.understood()) {
         this.w.milli.answer(result.say, result.suggestions, now);
         UiSounds.notice();
         return true;
      } else {
         String said = result.say;
         List<NluResult.Action> actions = result.actions.isEmpty() && result.action != null ? Collections.singletonList(result.action) : result.actions;
         boolean played = false;

         for (NluResult.Action action : actions) {
            played |= this.run(action, now);
         }

         if (!played) {
            this.w.milli.answer(said.isEmpty() ? Lang.tr("vw.milli.done") : said, result.suggestions, now);
         }

         return true;
      }
   }

   private boolean run(NluResult.Action action, long now) {
      if ("steps".equals(action.type)) {
         List<AssemblyStep> steps = this.steps(action.steps);
         return steps.isEmpty() ? false : this.w.milli.playSteps(action.title == null ? Lang.tr("vw.milli.title") : action.title, steps, now);
      } else if ("preset".equals(action.type)) {
         VwPresets.Preset preset = VwPresets.book().get(action.id);
         if (preset != null) {
            this.w.section(VisualsWindow.Section.PRESETS);
            this.w.presets.apply(preset);
            return true;
         } else {
            return false;
         }
      } else if ("undo".equals(action.type) || "reset".equals(action.type)) {
         this.w.milli.backSet(now);
         return false;
      } else if (!"status".equals(action.type)) {
         if ("open".equals(action.type)) {
            this.open(action.section);
            return false;
         } else if ("find".equals(action.type) && action.query != null) {
            this.w.menu.searchBar().open(action.query);
            return false;
         } else {
            return false;
         }
      } else {
         if (this.w.section == null || this.w.section == VisualsWindow.Section.PRESETS) {
            this.w.section(VisualsWindow.Section.VISUALS);
         }

         this.w.filter.reset();
         this.w.filter.state = VwFilter.State.ON;
         return false;
      }
   }

   private void open(String section) {
      if (section != null) {
         switch (section) {
            case "visuals":
            case "all":
               this.w.section(VisualsWindow.Section.VISUALS);
               return;
            case "hud":
               this.w.section(VisualsWindow.Section.HUD);
               return;
            case "utilities":
               this.w.section(VisualsWindow.Section.UTILITIES);
               return;
            case "optimization":
               this.w.section(VisualsWindow.Section.OPTIMIZATION);
               return;
            case "favourites":
               this.w.section(VisualsWindow.Section.VISUALS);
               this.w.filter.reset();
               this.w.filter.state = VwFilter.State.FAVOURITES;
               return;
            case "music":
               this.w.music();
               return;
            case "hud-editor":
               this.w.menu.host().showEditor();
               return;
            default:
               for (HudMenu.Page page : HudMenu.Page.values()) {
                  if (page.name().equalsIgnoreCase(section) && this.w.menu.pages().contains(page)) {
                     this.w.page(page);
                     return;
                  }
               }
         }
      }
   }

   List<AssemblyStep> steps(List<Object[]> raw) {
      List<AssemblyStep> out = new ArrayList<>();

      for (Object[] step : raw) {
         String id = (String)step[0];
         String key = (String)step[1];
         HudModule module = this.w.hud.registry().get(id);
         if (module != null && this.w.hud.listed(module) && this.w.hud.available(module) && !this.w.hud.locked(module)) {
            ModuleState state = this.w.hud.state(id);
            if ("on".equals(key)) {
               boolean on = Boolean.TRUE.equals(step[2]);
               if (state.enabled() != on) {
                  out.add(AssemblyStep.turn(id, on));
               }
            } else {
               HudOption option = module.option(key);
               Object value = value(module, option, step[2]);
               if (value != null && !value.equals(state.get(key))) {
                  if (!state.enabled()) {
                     out.add(AssemblyStep.turn(id, true));
                  }

                  out.add(AssemblyStep.set(id, key, value));
               }
            }
         }
      }

      return out;
   }

   private static Object value(HudModule module, HudOption option, Object raw) {
      if (option instanceof HudOption.Range && raw instanceof Number) {
         HudOption.Range range = (HudOption.Range)option;
         int step = Math.max(1, range.step);
         int v = (int)Math.round(((Number)raw).doubleValue() / step) * step;
         return Math.max(range.min, Math.min(range.max, v));
      } else if (option instanceof HudOption.Toggle && raw instanceof Boolean) {
         return raw;
      } else if (option instanceof HudOption.Choice && raw instanceof String) {
         HudOption.Choice choice = (HudOption.Choice)option;

         for (int i = 0; i < choice.values.size(); i++) {
            if (ModuleText.choice(module, choice, i).equalsIgnoreCase((String)raw) || choice.values.get(i).equalsIgnoreCase((String)raw)) {
               return choice.values.get(i);
            }
         }

         return null;
      } else {
         if (option instanceof HudOption.Color && raw instanceof Map) {
            Object hex = ((Map)raw).get("hex");
            if (hex instanceof String && ((String)hex).matches("#[0-9a-fA-F]{6}")) {
               return 0xFF000000 | Integer.parseInt(((String)hex).substring(1), 16);
            }
         }

         return null;
      }
   }

   NluContext context() {
      List<NluContext.Mod> mods = new ArrayList<>();

      for (HudModule module : this.w.hud.registry().modules()) {
         if (this.w.hud.listed(module)) {
            ModuleState state = this.w.hud.state(module.id());
            List<NluContext.Setting> settings = new ArrayList<>();

            for (HudOption option : module.allOptions()) {
               if (option.visible()) {
                  String label = ModuleText.option(module, option);
                  if (option instanceof HudOption.Range) {
                     HudOption.Range range = (HudOption.Range)option;
                     settings.add(
                        new NluContext.Setting(
                           option.id,
                           "slider",
                           label,
                           null,
                           (double)range.min,
                           (double)range.max,
                           (double)Math.max(1, range.step),
                           (double)state.integer(option.id)
                        )
                     );
                  } else if (!(option instanceof HudOption.Choice)) {
                     if (option instanceof HudOption.Toggle) {
                        settings.add(new NluContext.Setting(option.id, "toggle", label, null, null, null, null, state.bool(option.id)));
                     } else if (option instanceof HudOption.Color) {
                        settings.add(new NluContext.Setting(option.id, "color", label, null, null, null, null, null));
                     }
                  } else {
                     HudOption.Choice choice = (HudOption.Choice)option;
                     List<String> labels = new ArrayList<>();

                     for (int i = 0; i < choice.values.size(); i++) {
                        labels.add(ModuleText.choice(module, choice, i));
                     }

                     int at = choice.values.indexOf(state.text(option.id));
                     settings.add(new NluContext.Setting(option.id, "select", label, labels, null, null, null, at >= 0 ? labels.get(at) : null));
                  }
               }
            }

            mods.add(new NluContext.Mod(module.id(), ModuleText.name(module), this.w.enabled(module), settings));
         }
      }

      HudSettings settings = this.w.hud.settings();
      return new NluContext(mods, settings == null ? null : settings.activePreset());
   }
}
