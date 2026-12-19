package net.millida.core.hud;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class HudCover {
   private static final Map<String, List<HudCover.By>> COVERED = new HashMap<>();

   private HudCover() {
   }

   private static List<HudCover.By> one(String module, String option) {
      return Collections.unmodifiableList(Arrays.asList(new HudCover.By(module, option)));
   }

   static List<HudCover.By> of(String moduleId) {
      List<HudCover.By> found = COVERED.get(moduleId);
      return found == null ? Collections.emptyList() : found;
   }

   static boolean covered(Hud hud, HudModule module, ModuleState state) {
      List<HudCover.By> by = of(module.id());
      if (!by.isEmpty() && state.placement().equals(module.defaultPlacement())) {
         for (HudCover.By each : by) {
            ModuleState other = hud.state(each.module);
            if (other != null && hud.active(each.module) && other.bool(each.option)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static {
      COVERED.put("fps", one("watermark", "fps"));
      COVERED.put("ping", one("watermark", "ping"));
      COVERED.put("clock", one("watermark", "clock"));
      COVERED.put("server_address", one("watermark", "server"));
      COVERED.put("direction", one("coordinates", "facing"));
      COVERED.put("coordinates", one("minimap", "coordinates"));
   }

   static final class By {
      final String module;
      final String option;

      By(String module, String option) {
         this.module = module;
         this.option = option;
      }
   }
}
