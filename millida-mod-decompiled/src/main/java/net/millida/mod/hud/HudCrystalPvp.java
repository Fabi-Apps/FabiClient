package net.millida.mod.hud;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.fight.CrystalRate;
import net.millida.core.hud.fight.EntityEvents;
import net.millida.core.hud.fight.ShieldWatch;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_2663;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudCrystalPvp {
   static final double SHIELD_RANGE = 64.0;
   static final String SHIELD_BREAK_SOUND = "minecraft:item.shield.break";
   static final double SOUND_REACH = 1.0;
   private static boolean offered;

   private HudCrystalPvp() {
   }

   public static void entityEvent(class_2663 packet) {
      class_310 client = class_310.method_1551();
      if (packet != null && client.method_18854() && HudHooks.started() && client.field_1687 != null) {
         int event = packet.method_11470();
         if (EntityEvents.wanted(event)) {
            try {
               class_1297 entity = packet.method_11469(client.field_1687);
               if (!(entity instanceof class_1309)) {
                  return;
               }

               class_746 self = client.field_1724;
               boolean own = self != null && entity.method_5628() == self.method_5628();
               boolean player = entity instanceof class_1657;
               double distance = self == null ? Double.NaN : (own ? 0.0 : Math.sqrt(self.method_5858(entity)));
               Object skin = player && event == 35 ? HudPopGhostDraw.skin((class_1657)entity) : null;
               EntityEvents.report(
                  event,
                  entity.method_5628(),
                  entity.method_5667().toString(),
                  entity.method_5477().getString(),
                  player,
                  own,
                  entity.method_23317(),
                  entity.method_23318(),
                  entity.method_23321(),
                  distance,
                  ((class_1309)entity).field_6283,
                  entity.method_17682(),
                  skin,
                  System.currentTimeMillis()
               );
            } catch (RuntimeException var10) {
            }
         }
      }
   }

   public static void shieldSound(String sound, double x, double y, double z) {
      if ("minecraft:item.shield.break".equals(sound)) {
         class_310 client = class_310.method_1551();
         if (client.method_18854() && HudHooks.started() && client.field_1687 != null) {
            try {
               class_1309 holder = null;
               double best = 1.0;

               for (class_1297 entity : client.field_1687.method_18112()) {
                  if (entity instanceof class_1309) {
                     double dx = entity.method_23317() - x;
                     double dy = entity.method_23318() - y;
                     double dz = entity.method_23321() - z;
                     double distance = dx * dx + dy * dy + dz * dz;
                     if (distance <= best) {
                        best = distance;
                        holder = (class_1309)entity;
                     }
                  }
               }

               if (holder == null) {
                  return;
               }

               class_746 self = client.field_1724;
               boolean own = self != null && holder.method_5628() == self.method_5628();
               EntityEvents.report(
                  30,
                  holder.method_5628(),
                  holder.method_5667().toString(),
                  holder.method_5477().getString(),
                  holder instanceof class_1657,
                  own,
                  holder.method_23317(),
                  holder.method_23318(),
                  holder.method_23321(),
                  self == null ? Double.NaN : (own ? 0.0 : Math.sqrt(self.method_5858(holder))),
                  holder.field_6283,
                  holder.method_17682(),
                  null,
                  System.currentTimeMillis()
               );
            } catch (RuntimeException var21) {
            }
         }
      }
   }

   public static void tick(class_638 level, class_746 player, long now) {
      if (!offered) {
         HudHooks.provide("entity.events", "crystal.scan", "visual.pop_ghost");
         offered = true;
      }

      boolean crystals = HudHooks.active("crystal_rate");
      boolean shields = HudHooks.active("shield_status") || HudHooks.active("shield_hud");
      if (shields) {
         ShieldWatch.client().self(player.method_5628(), player.method_6039(), ownCooldown(), now);
      }

      if (crystals || shields) {
         CrystalRate rate = CrystalRate.client();
         if (crystals) {
            rate.begin(player.method_23317(), player.method_23318(), player.method_23321());
         }

         double shieldReach = 4096.0;
         double crystalReach = 1024.0;

         for (class_1297 entity : level.method_18112()) {
            if (crystals && entity instanceof class_1511) {
               double distance = player.method_5858(entity);
               if (distance <= crystalReach && entity.method_5805()) {
                  rate.seen(entity.method_5628(), Math.sqrt(distance));
               }
            } else if (shields && entity instanceof class_1657 && entity != player && player.method_5858(entity) <= shieldReach) {
               ShieldWatch.client().observe(entity.method_5628(), ((class_1657)entity).method_6039(), now);
            }
         }

         if (crystals) {
            rate.end(now);
         }

         if (shields) {
            ShieldWatch.client().forget(now);
         }
      }
   }

   private static float ownCooldown() {
      Hud hud = HudHooks.hud();
      if (hud == null) {
         return 0.0F;
      } else {
         for (HudSnapshot.Cooldown cooldown : hud.game().cooldowns) {
            if ("shield".equals(cooldown.id)) {
               return cooldown.fraction;
            }
         }

         return 0.0F;
      }
   }
}
