package net.millida.core.hud.fight;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.fx.totem.PopGhosts;
import net.millida.core.hud.visual.impact.ImpactFrames;

public final class EntityEvents {
   public static final int DEATH = 3;
   public static final int SHIELD_BREAK = 30;
   public static final int TOTEM = 35;
   public static final double FIGHT_RANGE = 8.0;
   public static final double GHOST_RANGE = 64.0;

   private EntityEvents() {
   }

   public static boolean wanted(int event) {
      return event == 35 || event == 3 || event == 30;
   }

   public static void report(
      int event,
      int entity,
      String uuid,
      String name,
      boolean player,
      boolean self,
      double x,
      double y,
      double z,
      double distance,
      float bodyYaw,
      float height,
      Object skin,
      long now
   ) {
      if (event == 35) {
         if (!player) {
            return;
         }

         TotemPops.client().pop(entity, uuid, name, self, self ? 0.0 : distance, now);
         ghost(self, x, y, z, distance, bodyYaw, height, skin, now);
         if (!self && distance <= 8.0) {
            impact(2, "pops", now);
         }
      } else if (event == 3) {
         if (player) {
            TotemPops.client().died(entity, uuid, now);
         }
      } else if (event == 30) {
         ShieldWatch.client().broken(entity, now);
         if (self || distance <= 8.0) {
            impact(1, "shields", now);
         }
      }
   }

   public static void leave() {
      TotemPops.client().leave();
      ShieldWatch.client().reset();
      CrystalRate.client().reset();
      PopGhosts.client().reset();
      ImpactFrames.client().reset();
   }

   static void ghost(boolean self, double x, double y, double z, double distance, float bodyYaw, float height, Object skin, long now) {
      ModuleState state = on("pop_ghost");
      if (state != null && skin != null && (!self || state.bool("self")) && (self || !(distance > 64.0))) {
         PopGhosts.client()
            .spawn(
               self,
               x,
               y,
               z,
               bodyYaw,
               height,
               skin,
               state.integer("color"),
               state.integer("opacity") / 100.0F,
               state.integer("duration"),
               state.bool("disperse"),
               now
            );
      }
   }

   public static boolean impact(int kind, String option, long now) {
      ModuleState state = on("impact_frames");
      return state != null && state.bool(option)
         ? ImpactFrames.client().trigger(kind, now, state.integer("duration"), state.integer("strength") / 100.0F, state.integer("punch") / 100.0F)
         : false;
   }

   private static ModuleState on(String id) {
      return HudHooks.active(id) ? HudHooks.state(id) : null;
   }

   public static String nameTag(String uuid, long now) {
      ModuleState state = on("totem_pops");
      if (state != null && state.bool("nametag")) {
         int count = TotemPops.client().count(uuid, now);
         return count <= 0 ? "" : " §6-" + count + "§r";
      } else {
         return "";
      }
   }
}
