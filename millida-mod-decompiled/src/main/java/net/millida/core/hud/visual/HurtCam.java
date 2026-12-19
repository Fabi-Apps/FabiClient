package net.millida.core.hud.visual;

import net.millida.core.hud.HudHooks;

public final class HurtCam {
   static final float TILT_DEGREES = 14.0F;

   private HurtCam() {
   }

   public static float strength() {
      return !HudHooks.active("no_hurt_cam") ? 1.0F : Math.max(0, Math.min(200, HudHooks.integer("no_hurt_cam", "strength", 0))) / 100.0F;
   }

   public static boolean none() {
      return HudHooks.active("no_hurt_cam") && strength() <= 0.0F;
   }

   public static float shake(float vanilla) {
      return vanilla * strength();
   }

   public static float direction(float vanilla) {
      return HudHooks.active("no_hurt_cam") && HudHooks.bool("no_hurt_cam", "classic") ? 0.0F : vanilla;
   }

   public static float legacyRoll(int hurtTime, int maxHurtTime, float partialTicks) {
      return HudHooks.active("no_hurt_cam") && maxHurtTime > 0 ? correction(hurtTime, maxHurtTime, partialTicks, strength()) : 0.0F;
   }

   static float correction(int hurtTime, int maxHurtTime, float partialTicks, float strength) {
      float time = hurtTime - partialTicks;
      if (!(time < 0.0F) && maxHurtTime > 0) {
         time /= maxHurtTime;
         float curve = (float)Math.sin(time * time * time * time * Math.PI);
         return curve * 14.0F * (1.0F - strength);
      } else {
         return 0.0F;
      }
   }
}
