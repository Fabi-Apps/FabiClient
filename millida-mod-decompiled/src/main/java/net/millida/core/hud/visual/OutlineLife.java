package net.millida.core.hud.visual;

import net.millida.core.hud.ModuleState;

public final class OutlineLife {
   public static final String STILL = "still";
   public static final String RAINBOW = "rainbow";
   public static final String PULSE = "pulse";
   public static final String STARS = "stars";
   public static final String WAVE = "wave";
   static final float LOOP_MS = 3000.0F;
   static final int STAR_STEP_MS = 140;
   static final int LIVE_ALPHA = 230;
   static final int ACCENT = -10566067;
   static final int DARK = 40;
   static final float STAR_SHARE = 0.7F;
   static final float TWO_PI = (float) (Math.PI * 2);

   private OutlineLife() {
   }

   public static String mode(ModuleState state) {
      String mode = state.text("mode");
      return mode != null && !mode.isEmpty() ? mode : "still";
   }

   public static boolean still(ModuleState state) {
      return "still".equals(mode(state));
   }

   static float phase(int speed, long now) {
      float rate = 0.3F + Math.max(1, Math.min(10, speed)) * 0.14F;
      float loops = (float)now * rate / 3000.0F;
      return loops - (float)Math.floor(loops);
   }

   public static int outline(int base, String mode, int speed, long now) {
      return at(base, mode, speed, now, 0.5, 0.5, 0.5, false);
   }

   public static int fill(int base, String mode, int speed, long now, double x, double y, double z) {
      return at(base, mode, speed, now, x, y, z, true);
   }

   static int at(int base, String mode, int speed, long now, double x, double y, double z, boolean fill) {
      if (!"still".equals(mode) && mode != null) {
         float phase = phase(speed, now);
         int color = fill ? base : visible(base);
         int alpha = color >>> 24 & 0xFF;
         if ("rainbow".equals(mode)) {
            float hue = phase + (fill ? (float)(x + y + z) * 0.22F : 0.0F);
            return alpha << 24 | Palette.hsv(hue, 0.72F, 1.0F) & 16777215;
         } else if ("pulse".equals(mode)) {
            float beat = 0.5F + 0.5F * (float)Math.sin(phase * (float) (Math.PI * 2));
            return fill
               ? withAlpha(lighten(color, 0.45F * beat), Math.round(alpha * (0.4F + 1.6F * beat)))
               : withAlpha(lighten(color, 0.55F * beat), Math.round(alpha * (0.55F + 0.45F * beat)));
         } else if ("stars".equals(mode)) {
            float sparkle = noise(fill ? cell(x, y, z) : 0, now / 140L);
            float shine = sparkle > 0.7F ? (sparkle - 0.7F) / 0.3F : 0.0F;
            return fill ? withAlpha(lighten(color, shine), Math.round(alpha * (1.0F + 3.0F * shine))) : withAlpha(lighten(color, 0.8F * shine), alpha);
         } else if ("wave".equals(mode)) {
            float height = fill ? (float)y : 0.5F;
            float distance = Math.abs(height * 0.5F - phase);
            distance = Math.min(distance, 1.0F - distance);
            float band = Math.max(0.0F, 1.0F - distance * 5.0F);
            return fill ? withAlpha(lighten(color, 0.7F * band), Math.round(alpha * (0.5F + 2.5F * band))) : withAlpha(lighten(color, 0.7F * band), alpha);
         } else {
            return base;
         }
      } else {
         return base;
      }
   }

   static int visible(int base) {
      int r = base >> 16 & 0xFF;
      int g = base >> 8 & 0xFF;
      int b = base & 0xFF;
      int rgb = (r * 3 + g * 6 + b) / 10 < 40 ? 6211149 : base & 16777215;
      return Math.max(base >>> 24 & 0xFF, 230) << 24 | rgb;
   }

   static int cell(double x, double y, double z) {
      int qx = (int)Math.floor(x * 4.0 + 0.5);
      int qy = (int)Math.floor(y * 4.0 + 0.5);
      int qz = (int)Math.floor(z * 4.0 + 0.5);
      return qx * 73856093 ^ qy * 19349663 ^ qz * 83492791;
   }

   static float noise(int seed, long step) {
      long h = seed * -7046029254386353131L + step * -4417276706812531889L;
      h ^= h >>> 33;
      h *= -49064778989728563L;
      h ^= h >>> 33;
      return (float)(h >>> 40) / 1.6777216E7F;
   }

   static int lighten(int color, float amount) {
      float k = Math.max(0.0F, Math.min(1.0F, amount));
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      r = Math.round(r + (255 - r) * k);
      g = Math.round(g + (255 - g) * k);
      b = Math.round(b + (255 - b) * k);
      return color & 0xFF000000 | r << 16 | g << 8 | b;
   }

   static int withAlpha(int color, int alpha) {
      return Math.max(0, Math.min(255, alpha)) << 24 | color & 16777215;
   }
}
