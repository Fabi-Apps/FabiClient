package net.millida.core.hud.view;

import java.util.List;
import java.util.Locale;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.visuals.Audience;
import net.millida.core.hud.visuals.ModuleCost;
import net.millida.core.hud.visuals.VisualPresets;
import net.millida.core.i18n.Lang;

final class VwFilter {
   VwFilter.State state = VwFilter.State.ALL;
   boolean clip;
   Audience audience;
   VwFilter.Load load;

   boolean active() {
      return this.state != VwFilter.State.ALL || this.clip || this.audience != null || this.load != null;
   }

   int count() {
      return (this.state != VwFilter.State.ALL ? 1 : 0) + (this.clip ? 1 : 0) + (this.audience != null ? 1 : 0) + (this.load != null ? 1 : 0);
   }

   void reset() {
      this.state = VwFilter.State.ALL;
      this.clip = false;
      this.audience = null;
      this.load = null;
   }

   boolean passes(VisualsWindow window, HudModule module) {
      String id = module.id();
      switch (this.state) {
         case ON:
            if (!window.enabled(module)) {
               return false;
            }
            break;
         case OFF:
            if (window.enabled(module)) {
               return false;
            }
            break;
         case NEW:
            if (!VisualPresets.builtIn().fresh().contains(id)) {
               return false;
            }
            break;
         case FAVOURITES:
            HudSettings settings = window.hud.settings();
            if (settings == null || !settings.favourite(id)) {
               return false;
            }
            break;
         case RECENT:
            if (!window.recent.contains(id)) {
               return false;
            }
      }

      if (this.clip && !ModuleClips.get().known(id)) {
         return false;
      } else {
         if (this.audience != null) {
            VisualPresets.Preset preset = VisualPresets.builtIn().get(this.audience.id);
            List<String> featured = preset == null ? null : preset.featured();
            if (featured == null || !featured.contains(id)) {
               return false;
            }
         }

         return this.load == null || load(module) == this.load;
      }
   }

   static VwFilter.Load load(HudModule module) {
      if (module.group() == HudGroup.OPTIMIZATION) {
         return VwFilter.Load.FASTER;
      } else {
         ModuleCost cost = ModuleCost.of(module);
         return cost == ModuleCost.LOW ? VwFilter.Load.NONE : (cost == ModuleCost.HIGH ? VwFilter.Load.HEAVY : VwFilter.Load.LIGHT);
      }
   }

   static enum Load {
      NONE,
      LIGHT,
      HEAVY,
      FASTER;

      String title() {
         return Lang.tr("vw.load." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   static enum State {
      ALL,
      ON,
      OFF,
      NEW,
      FAVOURITES,
      RECENT;

      String title() {
         return Lang.tr("vw.filter." + this.name().toLowerCase(Locale.ROOT));
      }
   }
}
