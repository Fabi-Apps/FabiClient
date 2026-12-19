package net.millida.core.hud.gfx;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.ToIntFunction;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.platform.Resources;

public final class PxArt {
   private static final String ROOT = "/assets/millida/menu/";
   private static final String MOD_ROOT = "/assets/millida/textures/gui/menu/mods/";
   private static final int OUTLINE = 1777436;
   private static Map<String, PxArt.Sprite> icons;
   private static Map<String, PxArt.Sprite> monoIcons;
   private static Map<String, PxArt.Sprite> volumes;
   private static volatile boolean colourful;
   private static volatile ToIntFunction<String> moduleTints;
   private static final Map<String, String> VOL_OF = new HashMap<>();
   private static Map<String, String[]> modules;
   private static final Map<String, PxArt.Sprite> PICTURES;
   private static final Map<String, PxArt.Sprite> TINTED;

   private PxArt() {
   }

   public static boolean icon(HudCanvas canvas, String name, float x, float y, float size, boolean mono, int tint) {
      if (!mono) {
         PxArt.Sprite volume = volume(name);
         if (volume != null && bigEnough(canvas, volume, size) && draw(canvas, "px3d." + name, volume, false, x, y, size, tint)) {
            return true;
         }
      }

      PxArt.Sprite sprite = sprite(name);
      return sprite != null && draw(canvas, "px." + name + (mono ? ".m" : ".c"), sprite, mono, x, y, size, tint);
   }

   public static boolean item(HudCanvas canvas, String name, float x, float y, float size, int tint) {
      PxArt.Sprite volume = volume(name);
      return volume != null && bigEnough(canvas, volume, size) && draw(canvas, "px3d." + name, volume, false, x, y, size, tint)
         ? true
         : icon(canvas, name, x, y, size, true, tint);
   }

   public static int side(String name) {
      PxArt.Sprite sprite = sprite(name);
      return sprite == null ? 0 : Math.max(sprite.width, sprite.height);
   }

   public static int moduleSide(String moduleId) {
      String[] entry = moduleEntries().get(moduleId);
      return entry != null && "px".equals(entry[0]) ? side(entry[1]) : 0;
   }

   public static boolean colourful() {
      return colourful;
   }

   public static void colourful(boolean value) {
      colourful = value;
   }

   public static void moduleTints(ToIntFunction<String> value) {
      moduleTints = value;
   }

   public static boolean styled(HudCanvas canvas, String name, float x, float y, float size) {
      if (colourful) {
         return icon(canvas, name, x, y, size, false, -1);
      } else {
         PxArt.Sprite line = monoSprite(name);
         if (line != null) {
            return draw(canvas, "pxl." + name, line, false, x, y, size, -1);
         } else {
            PxArt.Sprite sprite = sprite(name);
            return sprite != null && draw(canvas, "px." + name + ".c", sprite, false, x, y, size, -1);
         }
      }
   }

   public static boolean module(HudCanvas canvas, String moduleId, float x, float y, float size) {
      String[] entry = moduleEntries().get(moduleId);
      if (entry == null) {
         return styled(canvas, "book", x, y, size);
      } else if ("px".equals(entry[0])) {
         return colourful && tinted(canvas, moduleId, entry[1], x, y, size) || styled(canvas, entry[1], x, y, size);
      } else {
         PxArt.Sprite picture = picture("/assets/millida/textures/gui/menu/mods/" + entry[1] + ".png");
         return picture != null && draw(canvas, "pxm." + entry[1], picture, false, x, y, size, -1);
      }
   }

   public static boolean moduleMono(HudCanvas canvas, String moduleId, float x, float y, float size, int tint) {
      String[] entry = moduleEntries().get(moduleId);
      return entry != null && "px".equals(entry[0]) ? icon(canvas, entry[1], x, y, size, true, tint) : module(canvas, moduleId, x, y, size);
   }

   private static boolean tinted(HudCanvas canvas, String moduleId, String name, float x, float y, float size) {
      ToIntFunction<String> tints = moduleTints;
      int rgb = tints == null ? 0 : tints.applyAsInt(moduleId);
      PxArt.Sprite sprite = rgb == 0 ? null : sprite(name);
      if (sprite != null && sprite.current != null) {
         String key = "pxt." + name + "." + Integer.toHexString(rgb & 16777215);
         PxArt.Sprite painted;
         synchronized (TINTED) {
            painted = TINTED.get(key);
            if (painted == null) {
               painted = new PxArt.Sprite(sprite.width, sprite.height, sprite.tinted(rgb), sprite.mono);
               TINTED.put(key, painted);
            }
         }

         return draw(canvas, key, painted, false, x, y, size, -1);
      } else {
         return false;
      }
   }

   public static boolean modeIcon(HudCanvas canvas, String code, float x, float y, float size) {
      if (code != null && code.matches("[a-z_]{1,24}")) {
         PxArt.Sprite picture = picture("/assets/millida/menu/modes/" + code + ".png");
         return picture != null && draw(canvas, "mode." + code, picture, false, x, y, size, -1);
      } else {
         return false;
      }
   }

   public static boolean picture(HudCanvas canvas, String file, float x, float y, float width, float height) {
      PxArt.Sprite picture = picture("/assets/millida/textures/gui/menu/" + file);
      return picture != null && Gfx.image(canvas, "pic." + file, picture.colour, picture.width, picture.height, x, y, width, height);
   }

   public static boolean hasPicture(String file) {
      return picture("/assets/millida/textures/gui/menu/" + file) != null;
   }

   public static float aspect(String file) {
      PxArt.Sprite picture = picture("/assets/millida/textures/gui/menu/" + file);
      return picture == null ? 1.0F : (float)picture.width / picture.height;
   }

   private static boolean draw(HudCanvas canvas, String key, PxArt.Sprite sprite, boolean mono, float x, float y, float size, int tint) {
      Object texture = Gfx.texture(canvas, key, sprite.width, sprite.height, new Gfx.Source() {
         @Override
         public int[] pixels() {
            return mono ? sprite.mono : sprite.colour;
         }
      });
      if (texture == null) {
         return false;
      } else {
         int px = Math.max(1, canvas.guiScale());
         int grid = Math.max(sprite.width, sprite.height);
         float cell = Math.max(1.0F, (float)Math.floor(size * px / grid + 0.25F));
         float scale = cell / px;
         float left = (float)Math.round((x + (size - sprite.width * scale) / 2.0F) * px) / px;
         float top = (float)Math.round((y + (size - sprite.height * scale) / 2.0F) * px) / px;
         canvas.push();
         canvas.translate(left, top);
         canvas.scale(scale);
         boolean drawn = canvas.image(texture, 0, 0, sprite.width, sprite.height, Gfx.fade(mono ? tint : -1));
         canvas.pop();
         return drawn;
      }
   }

   static synchronized PxArt.Sprite sprite(String name) {
      if (icons == null) {
         icons = parse("/assets/millida/menu/px.txt");
      }

      return icons.get(name);
   }

   static synchronized PxArt.Sprite monoSprite(String name) {
      if (monoIcons == null) {
         monoIcons = parse("/assets/millida/menu/px_mono.txt");
      }

      return monoIcons.get(name);
   }

   static boolean bigEnough(HudCanvas canvas, PxArt.Sprite volume, float size) {
      return size * Math.max(1, canvas.guiScale()) >= 1.65F * Math.max(volume.width, volume.height);
   }

   static synchronized PxArt.Sprite volume(String name) {
      if (volumes == null) {
         volumes = parse("/assets/millida/menu/px3d.txt");
      }

      String own = VOL_OF.get(name);
      return volumes.get(own != null ? own : name);
   }

   private static synchronized Map<String, String[]> moduleEntries() {
      if (modules == null) {
         modules = new HashMap<>();
         InputStream in = Resources.open("/assets/millida/menu/icons.txt");
         if (in != null) {
            try {
               BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

               String line;
               try {
                  while ((line = reader.readLine()) != null) {
                     String[] parts = line.trim().split(" ");
                     if (parts.length == 3) {
                        modules.put(parts[0], new String[]{parts[1], parts[2]});
                     }
                  }
               } catch (Throwable var5) {
                  try {
                     reader.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }

                  throw var5;
               }

               reader.close();
            } catch (Exception var6) {
               modules.clear();
            }
         }
      }

      return modules;
   }

   static Map<String, PxArt.Sprite> parse(String path) {
      Map<String, PxArt.Sprite> out = new HashMap<>();
      InputStream in = Resources.open(path);
      if (in == null) {
         return out;
      } else {
         try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

            String line;
            try {
               while ((line = reader.readLine()) != null) {
                  if (line.startsWith("icon ")) {
                     String[] head = line.split(" ");
                     int width = Integer.parseInt(head[2]);
                     int height = Integer.parseInt(head[3]);
                     Map<Character, String> palette = new HashMap<>();
                     if (head.length > 4) {
                        for (String pair : head[4].split(",")) {
                           palette.put(pair.charAt(0), pair.substring(2));
                        }
                     }

                     int[] colour = new int[width * height];
                     int[] mono = new int[width * height];
                     boolean[] current = new boolean[width * height];
                     boolean anyCurrent = false;

                     for (int row = 0; row < height; row++) {
                        String cells = reader.readLine();

                        for (int column = 0; column < width && cells != null && column < cells.length(); column++) {
                           String spec = palette.get(cells.charAt(column));
                           if (spec != null) {
                              colour[row * width + column] = colourOf(spec);
                              mono[row * width + column] = monoOf(spec);
                              if (spec.startsWith("cur")) {
                                 current[row * width + column] = true;
                                 anyCurrent = true;
                              }
                           }
                        }
                     }

                     out.put(head[1], new PxArt.Sprite(width, height, colour, mono, anyCurrent ? current : null));
                  }
               }
            } catch (Throwable var18) {
               try {
                  reader.close();
               } catch (Throwable var17) {
                  var18.addSuppressed(var17);
               }

               throw var18;
            }

            reader.close();
         } catch (Exception var19) {
            out.clear();
         }

         return out;
      }
   }

   static int colourOf(String spec) {
      int alpha = alphaOf(spec);
      String body = spec.indexOf(64) < 0 ? spec : spec.substring(0, spec.indexOf(64));
      int rgb = "cur".equals(body) ? 16777215 : Integer.parseInt(body, 16);
      return alpha << 24 | rgb;
   }

   static int monoOf(String spec) {
      String body = spec.indexOf(64) < 0 ? spec : spec.substring(0, spec.indexOf(64));
      if ("cur".equals(body)) {
         return alphaOf(spec) << 24 | 16777215;
      } else {
         int rgb = Integer.parseInt(body, 16);
         if (rgb == 1777436) {
            return 0;
         } else {
            float lum = ((rgb >> 16 & 0xFF) * 0.3F + (rgb >> 8 & 0xFF) * 0.59F + (rgb & 0xFF) * 0.11F) / 255.0F;
            return (lum > 0.6F ? 255 : 140) << 24 | 16777215;
         }
      }
   }

   private static int alphaOf(String spec) {
      int at = spec.indexOf(64);
      return at < 0 ? 255 : Math.round(Integer.parseInt(spec.substring(at + 1)) * 2.55F);
   }

   private static synchronized PxArt.Sprite picture(String path) {
      if (PICTURES.containsKey(path)) {
         return PICTURES.get(path);
      } else {
         PxArt.Sprite made = null;

         try {
            InputStream in = Resources.open(path);

            try {
               BufferedImage image = in == null ? null : ImageIO.read(in);
               if (image != null) {
                  int[] argb = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
                  made = new PxArt.Sprite(image.getWidth(), image.getHeight(), argb, argb);
               }
            } catch (Throwable var6) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (in != null) {
               in.close();
            }
         } catch (Exception var7) {
            made = null;
         }

         PICTURES.put(path, made);
         return made;
      }
   }

   static {
      String[] pairs = new String[]{
         "chest",
         "catalog",
         "server",
         "servers",
         "shirt",
         "skins",
         "gem",
         "rubies",
         "trophy",
         "award",
         "users",
         "friends",
         "msg",
         "chats",
         "crown",
         "plus",
         "user",
         "profile",
         "headset",
         "support",
         "play",
         "game",
         "ws-looks",
         "layers",
         "ws-cases",
         "catalog",
         "ws-shop",
         "shop",
         "ws-skin",
         "skins",
         "ws-cape",
         "cape",
         "ws-head",
         "hat",
         "ws-body",
         "pants",
         "ws-back",
         "backpack",
         "ws-pet",
         "paw",
         "ws-emote",
         "like",
         "plus",
         "-",
         "blocks",
         "-",
         "key",
         "-",
         "clock",
         "-"
      };

      for (int i = 0; i < pairs.length; i += 2) {
         VOL_OF.put(pairs[i], pairs[i + 1]);
      }

      PICTURES = new HashMap<>();
      TINTED = new HashMap<>();
   }

   static final class Sprite {
      final int width;
      final int height;
      final int[] colour;
      final int[] mono;
      final boolean[] current;

      Sprite(int width, int height, int[] colour, int[] mono) {
         this(width, height, colour, mono, null);
      }

      Sprite(int width, int height, int[] colour, int[] mono, boolean[] current) {
         this.width = width;
         this.height = height;
         this.colour = colour;
         this.mono = mono;
         this.current = current;
      }

      int[] tinted(int rgb) {
         int[] out = (int[])this.colour.clone();

         for (int i = 0; i < out.length; i++) {
            if (this.current[i]) {
               out[i] = out[i] & 0xFF000000 | rgb & 16777215;
            }
         }

         return out;
      }
   }
}
