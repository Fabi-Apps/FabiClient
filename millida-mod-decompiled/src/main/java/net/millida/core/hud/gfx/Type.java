package net.millida.core.hud.gfx;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.millida.core.font.GlyphRaster;
import net.millida.core.hud.HudCanvas;

public final class Type {
   private static volatile Type.Family family = Type.Family.GEIST;
   private static final int MAX_PIXELS = 96;
   private static final Type.GlyphTable GLYPHS = new Type.GlyphTable();
   private static final Map<String, Float> MIDDLES = new HashMap<>();
   private static boolean broken;
   static final float FIT_SLACK = 0.01F;

   public static void family(Type.Family value) {
      if (value != null) {
         family = value;
      }
   }

   public static Type.Family family() {
      return family;
   }

   private Type() {
   }

   private static synchronized Font font(Type.Face face) {
      String file = family.file(face);
      if (!broken && file != null) {
         try {
            return GlyphRaster.load(file);
         } catch (Throwable var3) {
            broken = true;
            return null;
         }
      } else {
         return null;
      }
   }

   static int pixels(HudCanvas canvas, float size) {
      return Math.max(4, Math.min(96, Math.round(size * Math.max(1, canvas.guiScale()))));
   }

   private static synchronized Type.Glyph glyph(HudCanvas canvas, Type.Face face, int pixels, int codePoint) {
      Type.Family current = family;
      long id = (long)current.ordinal() << 48 | (long)face.ordinal() << 40 | (long)pixels << 24 | codePoint & 16777215L;
      Type.Glyph known = GLYPHS.get(id);
      if (known == null) {
         String key = "g" + current.file(face) + "." + pixels + "." + codePoint;
         Type.Glyph made = rasterise(canvas, face, pixels, codePoint, key);
         GLYPHS.put(id, made == null ? new Type.Glyph(null, 0, 0, -1.0F, 0) : made);
         return made;
      } else {
         return known.texture == null && known.slot == null && known.advance < 0.0F ? null : known;
      }
   }

   private static Type.Glyph rasterise(HudCanvas canvas, Type.Face face, int pixels, int codePoint, String key) {
      Font base = font(face);
      if (base == null) {
         return null;
      } else if (!Character.isWhitespace(codePoint) && !base.canDisplay(codePoint)) {
         return null;
      } else {
         try {
            Font sized = base.deriveFont((float)pixels);
            BufferedImage probe = new BufferedImage(1, 1, 2);
            Graphics2D measure = probe.createGraphics();
            hints(measure);
            measure.setFont(sized);
            FontMetrics metrics = measure.getFontMetrics();
            String text = new String(Character.toChars(codePoint));
            float advance = (float)sized.getStringBounds(text, measure.getFontRenderContext()).getWidth();
            int ascent = metrics.getAscent();
            int height = ascent + metrics.getDescent();
            measure.dispose();
            int pad = Math.max(1, pixels / 8);
            int width = (int)Math.ceil(advance) + pad * 2;
            if (width <= 0 || height <= 0) {
               return null;
            } else if (Character.isWhitespace(codePoint)) {
               return new Type.Glyph(null, width, height, advance, pad);
            } else {
               BufferedImage image = new BufferedImage(width, height, 2);
               Graphics2D g = image.createGraphics();
               hints(g);
               g.setFont(sized);
               g.setColor(Color.WHITE);
               g.drawString(text, (float)pad, (float)ascent);
               g.dispose();
               final int[] argb = image.getRGB(0, 0, width, height, null, 0, width);
               if (Atlas.supported(canvas)) {
                  Atlas.Slot slot = Atlas.place(canvas, family.file(face) + "." + pixels, width, height, argb);
                  if (slot != null) {
                     Type.Glyph packed = new Type.Glyph(null, width, height, advance, pad);
                     packed.slot = slot;
                     return packed;
                  }
               }

               Object texture = Gfx.texture(canvas, key, width, height, new Gfx.Source() {
                  @Override
                  public int[] pixels() {
                     return argb;
                  }
               });
               return texture == null ? null : new Type.Glyph(texture, width, height, advance, pad);
            }
         } catch (Throwable var23) {
            synchronized (Type.class) {
               broken = true;
               return null;
            }
         }
      }
   }

   private static void hints(Graphics2D g) {
      GlyphRaster.hints(g);
   }

   public static boolean smooth(HudCanvas canvas) {
      return glyph(canvas, Type.Face.REGULAR, pixels(canvas, 8.0F), 65) != null;
   }

   public static float width(HudCanvas canvas, String text, Type.Face face, float size) {
      if (text != null && !text.isEmpty()) {
         int scale = Math.max(1, canvas.guiScale());
         int px = pixels(canvas, size);
         float total = 0.0F;
         int i = 0;

         while (i < text.length()) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            Type.Glyph glyph = glyph(canvas, face, px, cp);
            if (glyph == null) {
               return fallbackWidth(canvas, text, size);
            }

            total += glyph.advance;
         }

         return total / scale;
      } else {
         return 0.0F;
      }
   }

   static float fallbackWidth(HudCanvas canvas, String text, float size) {
      return canvas.textWidth(text) * fallbackScale(size);
   }

   static float fallbackScale(float size) {
      return size / 8.0F;
   }

   public static float draw(HudCanvas canvas, String text, float x, float y, Type.Face face, float size, int argb) {
      argb = Gfx.fade(argb);
      if (text != null && !text.isEmpty() && argb >>> 24 != 0) {
         int scale = Math.max(1, canvas.guiScale());
         int px = pixels(canvas, size);
         int i = 0;

         while (i < text.length()) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (glyph(canvas, face, px, cp) == null && !Character.isWhitespace(cp)) {
               return fallback(canvas, text, x, y, size, argb);
            }
         }

         Atlas.flush(canvas);
         canvas.push();
         canvas.translate(x, y);
         canvas.scale(1.0F / scale);
         float pen = 0.0F;
         int ix = 0;

         while (ix < text.length()) {
            int cp = text.codePointAt(ix);
            ix += Character.charCount(cp);
            Type.Glyph glyph = glyph(canvas, face, px, cp);
            if (glyph != null) {
               paint(canvas, glyph, Math.round(pen) - glyph.originX, 0, argb);
               pen += glyph.advance;
            }
         }

         canvas.pop();
         return pen / scale;
      } else {
         return 0.0F;
      }
   }

   private static float fallback(HudCanvas canvas, String text, float x, float y, float size, int argb) {
      float factor = fallbackScale(size);
      canvas.push();
      canvas.translate(x, y + size * 0.1F);
      canvas.scale(factor);
      canvas.text(text, 0, 0, argb);
      canvas.pop();
      return canvas.textWidth(text) * factor;
   }

   private static void paint(HudCanvas canvas, Type.Glyph glyph, int x, int y, int argb) {
      if (glyph.slot != null) {
         canvas.imageRegion(glyph.slot.page.handle, x, y, glyph.width, glyph.height, 512, 512, glyph.slot.u, glyph.slot.v, glyph.width, glyph.height, argb);
      } else if (glyph.texture != null) {
         canvas.image(glyph.texture, x, y, glyph.width, glyph.height, argb);
      }
   }

   public static void icon(HudCanvas canvas, int codePoint, float x, float y, float size, int argb) {
      icon(canvas, Type.Face.ICON, codePoint, x, y, size, argb);
   }

   public static void icon(HudCanvas canvas, Type.Face face, int codePoint, float x, float y, float size, int argb) {
      argb = Gfx.fade(argb);
      int scale = Math.max(1, canvas.guiScale());
      int px = pixels(canvas, size);
      Type.Glyph glyph = glyph(canvas, face, px, codePoint);
      if (glyph != null && (glyph.texture != null || glyph.slot != null)) {
         Atlas.flush(canvas);
         canvas.push();
         canvas.translate(x, y);
         canvas.scale(1.0F / scale);
         int box = Math.round(size * scale);
         int gx = Math.round((box - glyph.advance) / 2.0F) - glyph.originX;
         int gy = Math.round((box - glyph.height) / 2.0F);
         paint(canvas, glyph, gx, gy, argb);
         canvas.pop();
      }
   }

   public static String fit(HudCanvas canvas, String text, Type.Face face, float size, float width) {
      if (text == null) {
         return "";
      } else if (width(canvas, text, face, size) <= width + 0.01F) {
         return text;
      } else {
         String cut = text;

         while (!cut.isEmpty() && width(canvas, cut + "…", face, size) > width) {
            cut = cut.substring(0, cut.length() - 1);
         }

         return cut + "…";
      }
   }

   public static synchronized float figureMiddle(HudCanvas canvas, Type.Face face, float size) {
      int px = pixels(canvas, size);
      Font base = glyph(canvas, face, px, 48) == null ? null : font(face);
      if (base == null) {
         return size * 0.1F + 3.5F * fallbackScale(size);
      } else {
         String key = base.getFontName() + "." + px + "." + canvas.guiScale();
         Float known = MIDDLES.get(key);
         if (known != null) {
            return known;
         } else {
            try {
               Font sized = base.deriveFont((float)px);
               BufferedImage probe = new BufferedImage(1, 1, 2);
               Graphics2D measure = probe.createGraphics();
               hints(measure);
               measure.setFont(sized);
               int ascent = measure.getFontMetrics().getAscent();
               Rectangle2D figure = sized.createGlyphVector(measure.getFontRenderContext(), "0").getVisualBounds();
               measure.dispose();
               float middle = (float)(ascent + figure.getCenterY()) / Math.max(1, canvas.guiScale());
               MIDDLES.put(key, middle);
               return middle;
            } catch (Throwable var13) {
               return size * 0.1F + 3.5F * fallbackScale(size);
            }
         }
      }
   }

   public static synchronized void forget() {
      GLYPHS.clear();
      Atlas.forget();
   }

   public static enum Face {
      REGULAR,
      BOLD,
      ICON,
      BRAND,
      REMIX;
   }

   public static enum Family {
      GEIST("geist", "Geist, как в лаунчере", "ui-geist-medium.ttf.bin", "ui-geist-semibold.ttf.bin"),
      INTER("inter", "Inter", "ui-medium.ttf.bin", "ui-semibold.ttf.bin"),
      MINECRAFT("minecraft", "Шрифт Minecraft", null, null);

      public final String id;
      public final String label;
      final String regular;
      final String bold;

      private Family(String id, String label, String regular, String bold) {
         this.id = id;
         this.label = label;
         this.regular = regular;
         this.bold = bold;
      }

      public static Type.Family of(String id) {
         for (Type.Family each : values()) {
            if (each.id.equals(id)) {
               return each;
            }
         }

         return GEIST;
      }

      String file(Type.Face face) {
         if (face == Type.Face.ICON) {
            return "ui-icons.ttf.bin";
         } else if (face == Type.Face.BRAND) {
            return "ui-unbounded-medium.ttf.bin";
         } else if (face == Type.Face.REMIX) {
            return "ui-remix.ttf.bin";
         } else {
            return face == Type.Face.BOLD ? this.bold : this.regular;
         }
      }
   }

   static final class Glyph {
      final Object texture;
      final int width;
      final int height;
      final float advance;
      final int originX;
      Atlas.Slot slot;

      Glyph(Object texture, int width, int height, float advance, int originX) {
         this.texture = texture;
         this.width = width;
         this.height = height;
         this.advance = advance;
         this.originX = originX;
      }
   }

   private static final class GlyphTable {
      private long[] keys = new long[512];
      private Type.Glyph[] values = new Type.Glyph[512];
      private int size;

      private GlyphTable() {
      }

      Type.Glyph get(long key) {
         int mask = this.keys.length - 1;

         for (int at = slot(key, mask); this.keys[at] != 0L; at = at + 1 & mask) {
            if (this.keys[at] == key) {
               return this.values[at];
            }
         }

         return null;
      }

      void put(long key, Type.Glyph value) {
         if ((this.size + 1) * 2 > this.keys.length) {
            this.grow();
         }

         int mask = this.keys.length - 1;
         int at = slot(key, mask);

         while (this.keys[at] != 0L && this.keys[at] != key) {
            at = at + 1 & mask;
         }

         if (this.keys[at] == 0L) {
            this.size++;
         }

         this.keys[at] = key;
         this.values[at] = value;
      }

      void clear() {
         Arrays.fill(this.keys, 0L);
         Arrays.fill(this.values, null);
         this.size = 0;
      }

      private void grow() {
         long[] oldKeys = this.keys;
         Type.Glyph[] oldValues = this.values;
         this.keys = new long[oldKeys.length * 2];
         this.values = new Type.Glyph[oldKeys.length * 2];
         this.size = 0;

         for (int i = 0; i < oldKeys.length; i++) {
            if (oldKeys[i] != 0L) {
               this.put(oldKeys[i], oldValues[i]);
            }
         }
      }

      private static int slot(long key, int mask) {
         long mixed = key * -7046029254386353131L;
         return (int)(mixed ^ mixed >>> 32) & mask;
      }
   }
}
