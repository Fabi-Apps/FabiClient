package net.millida.core.hud;

public final class Chroma {
   public static final long PERIOD_MILLIS = 4000L;

   private Chroma() {
   }

   public static int at(int argb, long now) {
      int r = argb >> 16 & 0xFF;
      int g = argb >> 8 & 0xFF;
      int b = argb & 0xFF;
      int max = Math.max(r, Math.max(g, b));
      int min = Math.min(r, Math.min(g, b));
      float value = max / 255.0F;
      float saturation = max == 0 ? 0.0F : (max - min < 24 ? 0.8F : (float)(max - min) / max);
      if (max < 40) {
         value = 1.0F;
      }

      float hue = (float)(now % 4000L) / 4000.0F;
      return argb & 0xFF000000 | hsv(hue, saturation, value);
   }

   static int hsv(float hue, float saturation, float value) {
      float h = (hue - (float)Math.floor(hue)) * 6.0F;
      int sector = (int)h;
      float f = h - sector;
      float p = value * (1.0F - saturation);
      float q = value * (1.0F - saturation * f);
      float t = value * (1.0F - saturation * (1.0F - f));
      float r;
      float g;
      float b;
      switch (sector) {
         case 0:
            r = value;
            g = t;
            b = p;
            break;
         case 1:
            r = q;
            g = value;
            b = p;
            break;
         case 2:
            r = p;
            g = value;
            b = t;
            break;
         case 3:
            r = p;
            g = q;
            b = value;
            break;
         case 4:
            r = t;
            g = p;
            b = value;
            break;
         default:
            r = value;
            g = p;
            b = q;
      }

      return Math.round(r * 255.0F) << 16 | Math.round(g * 255.0F) << 8 | Math.round(b * 255.0F);
   }
}
