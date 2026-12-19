package net.millida.core.hud.visuals;

import java.util.regex.Pattern;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;

public enum ModuleCost {
   LOW(0),
   MID(1),
   HIGH(4);

   private static final Pattern HEAVY = Pattern.compile(
      "blur|bloom|glow|shader|film|sun_rays|atmosphere|motion|aura|weather|sky|reflection|shadow|fog|outline|chams|ambient|light"
   );
   public final int percent;

   private ModuleCost(int percent) {
      this.percent = percent;
   }

   public static ModuleCost of(HudModule module) {
      HudGroup group = module.group();
      if (group != HudGroup.VISUALS) {
         return LOW;
      } else {
         return HEAVY.matcher(module.id()).find() ? HIGH : MID;
      }
   }

   public String label() {
      return this.percent == 0 ? "0" : "-" + this.percent + "%";
   }
}
