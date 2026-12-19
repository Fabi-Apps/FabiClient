package net.millida.core.hud.visual.glass;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModFlags;
import net.millida.core.hud.ModuleState;

public final class GlassLook {
   public static final String BLUR = "blur";
   public static final String TINT = "tint";
   public static final String REFRACTION = "refraction";
   public static final String HIGHLIGHT = "highlight";
   public static final int MIN_BLUR = 2;
   public static final int MAX_BLUR = 24;
   public static final int DEFAULT_BLUR = 10;
   public static final int DEFAULT_TINT = 70;
   public static final int VALUES = 3;

   private GlassLook() {
   }

   public static boolean active() {
      if (!HudHooks.active("liquid_glass")) {
         return false;
      } else if (!ModFlags.off("liquid_glass")) {
         return true;
      } else {
         ModuleState state = HudHooks.state("liquid_glass");
         return state != null && state.chosen();
      }
   }

   public static boolean drawn() {
      Hud hud = HudHooks.hud();
      return hud != null && hud.provided("visual.glass") && active();
   }

   public static boolean plate(HudCanvas canvas, float x, float y, float width, float height, float corner, boolean round, int square) {
      return active() && width > 0.0F && height > 0.0F && canvas.glass(x, y, x + width, y + height, corner, round, square);
   }

   public static int tint(int argb) {
      int percent = HudHooks.integer("liquid_glass", "tint", 70);
      return tint(argb, percent);
   }

   static int tint(int argb, int percent) {
      int clamped = Math.max(0, Math.min(100, percent));
      int alpha = Math.round(255.0F * clamped / 100.0F);
      return alpha << 24 | argb & 16777215;
   }

   public static float lens() {
      return HudHooks.bool("liquid_glass", "refraction") ? 1.06F : 1.0F;
   }

   public static boolean shine() {
      return HudHooks.bool("liquid_glass", "highlight");
   }

   public static void values(float[] out) {
      int blur = HudHooks.integer("liquid_glass", "blur", 10);
      out[0] = Math.max(2, Math.min(24, blur));
      out[1] = HudHooks.bool("liquid_glass", "refraction") ? 1.0F : 0.0F;
      out[2] = HudHooks.bool("liquid_glass", "highlight") ? 1.0F : 0.0F;
   }
}
