package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.fight.ShieldWatch;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class HudShieldTint {
   static final int NOBODY = Integer.MIN_VALUE;
   static final int VANILLA = -1;
   private static int holder = Integer.MIN_VALUE;
   private static boolean firstPerson;

   private HudShieldTint() {
   }

   public static void holder(int entityId) {
      holder = entityId;
   }

   public static void release() {
      holder = Integer.MIN_VALUE;
   }

   public static void firstPerson(boolean drawing) {
      firstPerson = drawing;
   }

   public static int color(int vanilla) {
      if (vanilla == -1 && (firstPerson || holder != Integer.MIN_VALUE) && HudHooks.active("shield_status")) {
         class_746 player = class_310.method_1551().field_1724;
         int id;
         if (firstPerson) {
            if (player == null) {
               return vanilla;
            }

            id = player.method_5628();
         } else {
            id = holder;
         }

         boolean own = player != null && id == player.method_5628();
         ModuleState state = HudHooks.state("shield_status");
         return state != null && state.bool(own ? "own" : "others")
            ? ShieldWatch.client()
               .tint(id, System.currentTimeMillis(), state.integer("ready"), state.integer("broken"), state.bool("smooth"), state.integer("strength") / 100.0F)
            : vanilla;
      } else {
         return vanilla;
      }
   }
}
