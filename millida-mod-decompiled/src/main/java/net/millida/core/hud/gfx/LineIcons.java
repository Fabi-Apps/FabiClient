package net.millida.core.hud.gfx;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.millida.core.hud.HudCanvas;

public final class LineIcons {
   private static final float STROKE = 2.0F;
   private static final int MAX_CACHED = 256;
   private static final Map<String, float[][]> SHAPES = new HashMap<>();
   private static final Map<String, int[]> CACHE = new LinkedHashMap<String, int[]>(64, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, int[]> eldest) {
         return this.size() > 256;
      }
   };

   private LineIcons() {
   }

   public static boolean has(String name) {
      return SHAPES.containsKey(name);
   }

   public static boolean draw(HudCanvas canvas, String name, float x, float y, float size, int argb) {
      float[][] shape = SHAPES.get(name);
      if (shape != null && !(size <= 0.0F)) {
         int scale = Math.max(1, canvas.guiScale());
         int px = Math.max(6, Math.round(size * scale));
         String key = name + ":" + px + ":" + Integer.toHexString(argb);
         int[] pixels;
         synchronized (CACHE) {
            pixels = CACHE.get(key);
            if (pixels == null) {
               pixels = raster(shape, px, argb);
               CACHE.put(key, pixels);
            }
         }

         return Gfx.image(canvas, "line." + key, pixels, px, px, x, y, size, size);
      } else {
         return false;
      }
   }

   static int[] raster(float[][] shape, int px, int argb) {
      int[] out = new int[px * px];
      float unit = 24.0F / px;
      float half = Math.max(1.0F, unit * 0.55F);
      int alpha = argb >>> 24 & 0xFF;
      int rgb = argb & 16777215;

      for (int j = 0; j < px; j++) {
         for (int i = 0; i < px; i++) {
            float u = (i + 0.5F) * unit;
            float v = (j + 0.5F) * unit;
            float best = Float.MAX_VALUE;

            for (float[] s : shape) {
               float d;
               if (s[0] == 0.0F) {
                  d = segment(u, v, s[1], s[2], s[3], s[4]) - half;
               } else if (s[0] == 1.0F) {
                  d = Math.abs(dist(u, v, s[1], s[2]) - s[3]) - half;
               } else if (s[0] == 2.0F) {
                  d = dist(u, v, s[1], s[2]) - s[3];
               } else if (s[0] == 4.0F) {
                  d = polygon(u, v, s);
               } else {
                  d = arc(u, v, s[1], s[2], s[3], s[4], s[5]) - half;
               }

               best = Math.min(best, d);
            }

            float cover = Math.max(0.0F, Math.min(1.0F, 0.5F - best / unit));
            if (cover > 0.0F) {
               out[j * px + i] = Math.round(alpha * cover) << 24 | rgb;
            }
         }
      }

      return out;
   }

   private static float polygon(float u, float v, float[] s) {
      int n = (s.length - 1) / 2;
      boolean inside = false;
      float best = Float.MAX_VALUE;
      int i = 0;

      for (int j = n - 1; i < n; j = i++) {
         float xi = s[1 + i * 2];
         float yi = s[2 + i * 2];
         float xj = s[1 + j * 2];
         float yj = s[2 + j * 2];
         if (yi > v != yj > v && u < (xj - xi) * (v - yi) / (yj - yi) + xi) {
            inside = !inside;
         }

         best = Math.min(best, segment(u, v, xi, yi, xj, yj));
      }

      return inside ? -best : best;
   }

   private static float dist(float x1, float y1, float x2, float y2) {
      float dx = x1 - x2;
      float dy = y1 - y2;
      return (float)Math.sqrt(dx * dx + dy * dy);
   }

   private static float segment(float u, float v, float x1, float y1, float x2, float y2) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float len = dx * dx + dy * dy;
      float t = len == 0.0F ? 0.0F : Math.max(0.0F, Math.min(1.0F, ((u - x1) * dx + (v - y1) * dy) / len));
      return dist(u, v, x1 + dx * t, y1 + dy * t);
   }

   private static float arc(float u, float v, float cx, float cy, float r, float from, float to) {
      double a = Math.toDegrees(Math.atan2(v - cy, u - cx));
      double sweep = to - from;
      double rel = ((a - from) % 360.0 + 360.0) % 360.0;
      if (rel <= sweep) {
         return Math.abs(dist(u, v, cx, cy) - r);
      } else {
         float ax = cx + r * (float)Math.cos(Math.toRadians(from));
         float ay = cy + r * (float)Math.sin(Math.toRadians(from));
         float bx = cx + r * (float)Math.cos(Math.toRadians(to));
         float by = cy + r * (float)Math.sin(Math.toRadians(to));
         return Math.min(dist(u, v, ax, ay), dist(u, v, bx, by));
      }
   }

   static {
      SHAPES.put("search", new float[][]{{1.0F, 11.0F, 11.0F, 7.0F}, {0.0F, 16.2F, 16.2F, 21.0F, 21.0F}});
      SHAPES.put("x", new float[][]{{0.0F, 6.0F, 6.0F, 18.0F, 18.0F}, {0.0F, 18.0F, 6.0F, 6.0F, 18.0F}});
      SHAPES.put("plus", new float[][]{{0.0F, 12.0F, 5.0F, 12.0F, 19.0F}, {0.0F, 5.0F, 12.0F, 19.0F, 12.0F}});
      SHAPES.put("dots", new float[][]{{2.0F, 5.0F, 12.0F, 1.7F}, {2.0F, 12.0F, 12.0F, 1.7F}, {2.0F, 19.0F, 12.0F, 1.7F}});
      SHAPES.put("chev-r", new float[][]{{0.0F, 9.0F, 6.0F, 15.0F, 12.0F}, {0.0F, 15.0F, 12.0F, 9.0F, 18.0F}});
      SHAPES.put("chev-l", new float[][]{{0.0F, 15.0F, 6.0F, 9.0F, 12.0F}, {0.0F, 9.0F, 12.0F, 15.0F, 18.0F}});
      SHAPES.put("chev-d", new float[][]{{0.0F, 6.0F, 9.0F, 12.0F, 15.0F}, {0.0F, 12.0F, 15.0F, 18.0F, 9.0F}});
      SHAPES.put("check", new float[][]{{0.0F, 4.0F, 12.5F, 9.0F, 17.5F}, {0.0F, 9.0F, 17.5F, 20.0F, 6.5F}});
      SHAPES.put("arrow-up", new float[][]{{0.0F, 12.0F, 19.0F, 12.0F, 5.0F}, {0.0F, 5.5F, 11.5F, 12.0F, 5.0F}, {0.0F, 12.0F, 5.0F, 18.5F, 11.5F}});
      SHAPES.put(
         "sliders",
         new float[][]{
            {0.0F, 3.0F, 6.0F, 11.5F, 6.0F},
            {1.0F, 14.0F, 6.0F, 2.5F},
            {0.0F, 16.5F, 6.0F, 21.0F, 6.0F},
            {0.0F, 3.0F, 12.0F, 6.5F, 12.0F},
            {1.0F, 9.0F, 12.0F, 2.5F},
            {0.0F, 11.5F, 12.0F, 21.0F, 12.0F},
            {0.0F, 3.0F, 18.0F, 13.5F, 18.0F},
            {1.0F, 16.0F, 18.0F, 2.5F},
            {0.0F, 18.5F, 18.0F, 21.0F, 18.0F}
         }
      );
      SHAPES.put(
         "grid",
         new float[][]{
            {0.0F, 4.0F, 4.0F, 10.0F, 4.0F},
            {0.0F, 10.0F, 4.0F, 10.0F, 10.0F},
            {0.0F, 10.0F, 10.0F, 4.0F, 10.0F},
            {0.0F, 4.0F, 10.0F, 4.0F, 4.0F},
            {0.0F, 14.0F, 4.0F, 20.0F, 4.0F},
            {0.0F, 20.0F, 4.0F, 20.0F, 10.0F},
            {0.0F, 20.0F, 10.0F, 14.0F, 10.0F},
            {0.0F, 14.0F, 10.0F, 14.0F, 4.0F},
            {0.0F, 4.0F, 14.0F, 10.0F, 14.0F},
            {0.0F, 10.0F, 14.0F, 10.0F, 20.0F},
            {0.0F, 10.0F, 20.0F, 4.0F, 20.0F},
            {0.0F, 4.0F, 20.0F, 4.0F, 14.0F},
            {0.0F, 14.0F, 14.0F, 20.0F, 14.0F},
            {0.0F, 20.0F, 14.0F, 20.0F, 20.0F},
            {0.0F, 20.0F, 20.0F, 14.0F, 20.0F},
            {0.0F, 14.0F, 20.0F, 14.0F, 14.0F}
         }
      );
      SHAPES.put(
         "layers",
         new float[][]{
            {0.0F, 12.0F, 3.0F, 21.0F, 7.5F},
            {0.0F, 21.0F, 7.5F, 12.0F, 12.0F},
            {0.0F, 12.0F, 12.0F, 3.0F, 7.5F},
            {0.0F, 3.0F, 7.5F, 12.0F, 3.0F},
            {0.0F, 3.0F, 12.0F, 12.0F, 16.5F},
            {0.0F, 12.0F, 16.5F, 21.0F, 12.0F},
            {0.0F, 3.0F, 16.5F, 12.0F, 21.0F},
            {0.0F, 12.0F, 21.0F, 21.0F, 16.5F}
         }
      );
      SHAPES.put(
         "swords",
         new float[][]{
            {0.0F, 4.0F, 4.0F, 15.0F, 15.0F},
            {0.0F, 13.0F, 18.0F, 18.0F, 13.0F},
            {0.0F, 16.0F, 16.0F, 20.0F, 20.0F},
            {0.0F, 20.0F, 4.0F, 9.0F, 15.0F},
            {0.0F, 6.0F, 13.0F, 11.0F, 18.0F},
            {0.0F, 8.0F, 16.0F, 4.0F, 20.0F}
         }
      );
      SHAPES.put(
         "sparkle",
         new float[][]{
            {0.0F, 12.0F, 3.0F, 12.0F, 21.0F}, {0.0F, 3.0F, 12.0F, 21.0F, 12.0F}, {0.0F, 7.0F, 7.0F, 17.0F, 17.0F}, {0.0F, 17.0F, 7.0F, 7.0F, 17.0F}
         }
      );
      SHAPES.put(
         "star",
         new float[][]{
            {0.0F, 12.0F, 3.0F, 14.7F, 9.0F},
            {0.0F, 14.7F, 9.0F, 21.0F, 9.6F},
            {0.0F, 21.0F, 9.6F, 16.2F, 13.8F},
            {0.0F, 16.2F, 13.8F, 17.6F, 20.4F},
            {0.0F, 17.6F, 20.4F, 12.0F, 17.0F},
            {0.0F, 12.0F, 17.0F, 6.4F, 20.4F},
            {0.0F, 6.4F, 20.4F, 7.8F, 13.8F},
            {0.0F, 7.8F, 13.8F, 3.0F, 9.6F},
            {0.0F, 3.0F, 9.6F, 9.3F, 9.0F},
            {0.0F, 9.3F, 9.0F, 12.0F, 3.0F}
         }
      );
      SHAPES.put(
         "star-fill",
         new float[][]{
            {4.0F, 12.0F, 3.0F, 14.7F, 9.0F, 21.0F, 9.6F, 16.2F, 13.8F, 17.6F, 20.4F, 12.0F, 17.0F, 6.4F, 20.4F, 7.8F, 13.8F, 3.0F, 9.6F, 9.3F, 9.0F}
         }
      );
      SHAPES.put(
         "snow",
         new float[][]{
            {0.0F, 12.0F, 3.0F, 12.0F, 21.0F},
            {0.0F, 4.2F, 7.5F, 19.8F, 16.5F},
            {0.0F, 4.2F, 16.5F, 19.8F, 7.5F},
            {0.0F, 9.5F, 4.5F, 12.0F, 7.0F},
            {0.0F, 12.0F, 7.0F, 14.5F, 4.5F},
            {0.0F, 9.5F, 19.5F, 12.0F, 17.0F},
            {0.0F, 12.0F, 17.0F, 14.5F, 19.5F}
         }
      );
      SHAPES.put("gauge", new float[][]{{3.0F, 12.0F, 15.0F, 8.5F, 180.0F, 360.0F}, {0.0F, 12.0F, 15.0F, 16.5F, 9.5F}, {2.0F, 12.0F, 15.0F, 1.6F}});
      SHAPES.put(
         "palette",
         new float[][]{{1.0F, 12.0F, 12.0F, 9.0F}, {2.0F, 8.0F, 9.5F, 1.5F}, {2.0F, 12.0F, 7.5F, 1.5F}, {2.0F, 16.0F, 9.5F, 1.5F}, {2.0F, 16.5F, 14.0F, 1.5F}}
      );
      SHAPES.put(
         "shirt",
         new float[][]{
            {0.0F, 8.5F, 3.5F, 3.0F, 7.0F},
            {0.0F, 3.0F, 7.0F, 5.2F, 11.0F},
            {0.0F, 5.2F, 11.0F, 7.0F, 10.0F},
            {0.0F, 7.0F, 10.0F, 7.0F, 20.5F},
            {0.0F, 7.0F, 20.5F, 17.0F, 20.5F},
            {0.0F, 17.0F, 20.5F, 17.0F, 10.0F},
            {0.0F, 17.0F, 10.0F, 18.8F, 11.0F},
            {0.0F, 18.8F, 11.0F, 21.0F, 7.0F},
            {0.0F, 21.0F, 7.0F, 15.5F, 3.5F},
            {3.0F, 12.0F, 3.5F, 3.5F, 0.0F, 180.0F}
         }
      );
      SHAPES.put("replay", new float[][]{{1.0F, 12.0F, 12.0F, 9.0F}, {4.0F, 10.0F, 8.5F, 16.0F, 12.0F, 10.0F, 15.5F}});
      SHAPES.put(
         "users",
         new float[][]{
            {1.0F, 9.0F, 8.5F, 3.3F},
            {3.0F, 9.0F, 21.0F, 6.5F, 200.0F, 340.0F},
            {3.0F, 16.5F, 9.0F, 2.8F, 250.0F, 470.0F},
            {3.0F, 17.5F, 20.5F, 5.0F, 250.0F, 340.0F}
         }
      );
      SHAPES.put(
         "mic",
         new float[][]{
            {0.0F, 9.5F, 6.0F, 9.5F, 11.5F},
            {0.0F, 14.5F, 6.0F, 14.5F, 11.5F},
            {3.0F, 12.0F, 6.0F, 2.5F, 180.0F, 360.0F},
            {3.0F, 12.0F, 11.5F, 2.5F, 0.0F, 180.0F},
            {3.0F, 12.0F, 11.0F, 6.0F, 0.0F, 180.0F},
            {0.0F, 12.0F, 17.0F, 12.0F, 21.0F},
            {0.0F, 8.5F, 21.0F, 15.5F, 21.0F}
         }
      );
      SHAPES.put(
         "music",
         new float[][]{
            {1.0F, 7.0F, 18.0F, 2.6F},
            {1.0F, 17.0F, 16.0F, 2.6F},
            {0.0F, 9.6F, 18.0F, 9.6F, 5.0F},
            {0.0F, 19.6F, 16.0F, 19.6F, 3.0F},
            {0.0F, 9.6F, 5.0F, 19.6F, 3.0F}
         }
      );
      SHAPES.put(
         "zap",
         new float[][]{
            {0.0F, 13.0F, 2.5F, 4.5F, 13.5F},
            {0.0F, 4.5F, 13.5F, 11.5F, 13.5F},
            {0.0F, 11.5F, 13.5F, 10.5F, 21.5F},
            {0.0F, 10.5F, 21.5F, 19.5F, 10.0F},
            {0.0F, 19.5F, 10.0F, 12.5F, 10.0F},
            {0.0F, 12.5F, 10.0F, 13.0F, 2.5F}
         }
      );
      SHAPES.put("play", new float[][]{{4.0F, 7.0F, 4.0F, 20.0F, 12.0F, 7.0F, 20.0F}});
      SHAPES.put(
         "pause", new float[][]{{4.0F, 6.0F, 4.0F, 10.0F, 4.0F, 10.0F, 20.0F, 6.0F, 20.0F}, {4.0F, 14.0F, 4.0F, 18.0F, 4.0F, 18.0F, 20.0F, 14.0F, 20.0F}}
      );
      SHAPES.put("next", new float[][]{{4.0F, 5.0F, 5.0F, 15.0F, 12.0F, 5.0F, 19.0F}, {4.0F, 16.0F, 5.0F, 19.0F, 5.0F, 19.0F, 19.0F, 16.0F, 19.0F}});
      SHAPES.put("prev", new float[][]{{4.0F, 19.0F, 5.0F, 9.0F, 12.0F, 19.0F, 19.0F}, {4.0F, 5.0F, 5.0F, 8.0F, 5.0F, 8.0F, 19.0F, 5.0F, 19.0F}});
      SHAPES.put(
         "move",
         new float[][]{
            {0.0F, 12.0F, 3.0F, 12.0F, 21.0F},
            {0.0F, 3.0F, 12.0F, 21.0F, 12.0F},
            {0.0F, 9.0F, 6.0F, 12.0F, 3.0F},
            {0.0F, 12.0F, 3.0F, 15.0F, 6.0F},
            {0.0F, 9.0F, 18.0F, 12.0F, 21.0F},
            {0.0F, 12.0F, 21.0F, 15.0F, 18.0F},
            {0.0F, 6.0F, 9.0F, 3.0F, 12.0F},
            {0.0F, 3.0F, 12.0F, 6.0F, 15.0F},
            {0.0F, 18.0F, 9.0F, 21.0F, 12.0F},
            {0.0F, 21.0F, 12.0F, 18.0F, 15.0F}
         }
      );
      SHAPES.put(
         "pin",
         new float[][]{
            {3.0F, 12.0F, 10.0F, 6.5F, 150.0F, 390.0F}, {0.0F, 6.4F, 13.2F, 12.0F, 21.5F}, {0.0F, 17.6F, 13.2F, 12.0F, 21.5F}, {1.0F, 12.0F, 10.0F, 2.4F}
         }
      );
      SHAPES.put(
         "gear",
         new float[][]{
            {1.0F, 12.0F, 12.0F, 3.0F},
            {1.0F, 12.0F, 12.0F, 7.0F},
            {0.0F, 12.0F, 2.5F, 12.0F, 5.0F},
            {0.0F, 12.0F, 19.0F, 12.0F, 21.5F},
            {0.0F, 2.5F, 12.0F, 5.0F, 12.0F},
            {0.0F, 19.0F, 12.0F, 21.5F, 12.0F},
            {0.0F, 5.3F, 5.3F, 7.0F, 7.0F},
            {0.0F, 17.0F, 17.0F, 18.7F, 18.7F},
            {0.0F, 5.3F, 18.7F, 7.0F, 17.0F},
            {0.0F, 17.0F, 7.0F, 18.7F, 5.3F}
         }
      );
      SHAPES.put(
         "lock",
         new float[][]{
            {0.0F, 5.0F, 11.0F, 19.0F, 11.0F},
            {0.0F, 19.0F, 11.0F, 19.0F, 21.0F},
            {0.0F, 19.0F, 21.0F, 5.0F, 21.0F},
            {0.0F, 5.0F, 21.0F, 5.0F, 11.0F},
            {3.0F, 12.0F, 8.0F, 4.5F, 180.0F, 360.0F},
            {0.0F, 7.5F, 8.0F, 7.5F, 11.0F},
            {0.0F, 16.5F, 8.0F, 16.5F, 11.0F}
         }
      );
      SHAPES.put("undo", new float[][]{{3.0F, 12.0F, 13.0F, 7.5F, 200.0F, 520.0F}, {0.0F, 5.0F, 10.4F, 4.0F, 5.0F}, {0.0F, 5.0F, 10.4F, 10.0F, 9.4F}});
      SHAPES.put(
         "share",
         new float[][]{
            {1.0F, 18.0F, 5.0F, 2.6F},
            {1.0F, 6.0F, 12.0F, 2.6F},
            {1.0F, 18.0F, 19.0F, 2.6F},
            {0.0F, 8.3F, 10.7F, 15.7F, 6.3F},
            {0.0F, 8.3F, 13.3F, 15.7F, 17.7F}
         }
      );
      SHAPES.put(
         "paste",
         new float[][]{
            {0.0F, 6.0F, 5.0F, 18.0F, 5.0F},
            {0.0F, 18.0F, 5.0F, 18.0F, 21.0F},
            {0.0F, 18.0F, 21.0F, 6.0F, 21.0F},
            {0.0F, 6.0F, 21.0F, 6.0F, 5.0F},
            {0.0F, 9.0F, 3.0F, 15.0F, 3.0F},
            {0.0F, 9.0F, 10.0F, 15.0F, 10.0F},
            {0.0F, 9.0F, 14.0F, 15.0F, 14.0F}
         }
      );
      SHAPES.put(
         "download",
         new float[][]{
            {0.0F, 12.0F, 3.0F, 12.0F, 15.0F},
            {0.0F, 7.0F, 10.0F, 12.0F, 15.0F},
            {0.0F, 12.0F, 15.0F, 17.0F, 10.0F},
            {0.0F, 4.0F, 17.0F, 4.0F, 21.0F},
            {0.0F, 4.0F, 21.0F, 20.0F, 21.0F},
            {0.0F, 20.0F, 21.0F, 20.0F, 17.0F}
         }
      );
      SHAPES.put(
         "edit",
         new float[][]{
            {0.0F, 4.0F, 20.0F, 8.0F, 19.0F},
            {0.0F, 8.0F, 19.0F, 19.0F, 8.0F},
            {0.0F, 19.0F, 8.0F, 16.0F, 5.0F},
            {0.0F, 16.0F, 5.0F, 5.0F, 16.0F},
            {0.0F, 5.0F, 16.0F, 4.0F, 20.0F}
         }
      );
      SHAPES.put("eye", new float[][]{{3.0F, 12.0F, 21.0F, 12.0F, 230.0F, 310.0F}, {3.0F, 12.0F, 3.0F, 12.0F, 50.0F, 130.0F}, {1.0F, 12.0F, 12.0F, 3.0F}});
      SHAPES.put("user", new float[][]{{1.0F, 12.0F, 8.0F, 4.0F}, {3.0F, 12.0F, 21.0F, 7.5F, 180.0F, 360.0F}});
      SHAPES.put(
         "hud",
         new float[][]{
            {0.0F, 3.0F, 5.0F, 21.0F, 5.0F},
            {0.0F, 21.0F, 5.0F, 21.0F, 19.0F},
            {0.0F, 21.0F, 19.0F, 3.0F, 19.0F},
            {0.0F, 3.0F, 19.0F, 3.0F, 5.0F},
            {0.0F, 6.0F, 9.0F, 11.0F, 9.0F},
            {0.0F, 6.0F, 13.0F, 9.0F, 13.0F},
            {0.0F, 15.0F, 15.0F, 18.0F, 15.0F}
         }
      );
      SHAPES.put("wrench", new float[][]{{0.0F, 4.0F, 20.0F, 13.0F, 11.0F}, {3.0F, 16.0F, 8.0F, 5.0F, 210.0F, 520.0F}});
   }
}
