package net.millida.core.hud.gfx;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.platform.Resources;

public final class Brand {
   private static final Map<Brand.Mark, Object> PIXELS = new EnumMap<>(Brand.Mark.class);
   private static final Object MISSING = new Object();
   private static volatile Brand.Mark status = Brand.Mark.MILLIDA;
   private static volatile String paidUntil = "";
   private static final Map<String, int[]> SIZED = new HashMap<>();

   private Brand() {
   }

   public static Brand.Mark of(boolean plus) {
      return plus ? Brand.Mark.PLUS : Brand.Mark.MILLIDA;
   }

   public static Brand.Mark status() {
      return status;
   }

   public static void status(boolean paidPlus, boolean diamond) {
      status = !paidPlus ? Brand.Mark.MILLIDA : (diamond ? Brand.Mark.DIAMOND : Brand.Mark.PLUS);
   }

   public static String paidUntil() {
      return paidUntil;
   }

   public static void paidUntil(String value) {
      paidUntil = value == null ? "" : value;
   }

   private static synchronized BufferedImage source(Brand.Mark mark) {
      Object known = PIXELS.get(mark);
      if (known == null) {
         BufferedImage read;
         try {
            InputStream in = Resources.open(mark.path);

            try {
               read = in == null ? null : ImageIO.read(in);
            } catch (Throwable var7) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (in != null) {
               in.close();
            }
         } catch (Exception var8) {
            read = null;
         }

         known = read == null ? MISSING : read;
         PIXELS.put(mark, known);
      }

      return known == MISSING ? null : (BufferedImage)known;
   }

   private static synchronized int[] sized(Brand.Mark mark, int pixels) {
      String key = mark.name() + "." + pixels;
      int[] known = SIZED.get(key);
      if (known == null) {
         BufferedImage image = source(mark);
         if (image == null) {
            return null;
         }

         BufferedImage scaled = new BufferedImage(pixels, pixels, 2);
         Graphics2D g = scaled.createGraphics();
         g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
         g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
         g.drawImage(image.getScaledInstance(pixels, pixels, 16), 0, 0, null);
         g.dispose();
         known = scaled.getRGB(0, 0, pixels, pixels, null, 0, pixels);
         SIZED.put(key, known);
      }

      return known;
   }

   public static boolean draw(HudCanvas canvas, Brand.Mark mark, float x, float y, float size) {
      int pixels = Math.max(8, Math.min(256, Math.round(size * Math.max(1, canvas.guiScale()))));

      int[] argb;
      try {
         argb = sized(mark, pixels);
      } catch (Throwable var8) {
         return false;
      }

      return argb == null ? false : Gfx.image(canvas, "brand." + mark.name() + "." + pixels, argb, pixels, pixels, x, y, size, size);
   }

   public static enum Mark {
      MILLIDA("/assets/millida/textures/gui/logo.png", -10566067),
      PLUS("/assets/millida/textures/gui/logo_plus.png", -2051510),
      DIAMOND("/assets/millida/textures/gui/logo_diamond.png", -11289857);

      final String path;
      public final int glow;

      private Mark(String path, int glow) {
         this.path = path;
         this.glow = glow;
      }
   }
}
