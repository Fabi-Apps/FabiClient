package net.millida.core.hud.gfx;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.platform.Resources;

public final class Remix {
   static final String MAP = "/assets/millida/menu/remix.txt";
   private static volatile Map<String, Integer> codes;
   static final String MODULES = "/assets/millida/menu/module-icons.txt";
   private static volatile Map<String, String> modules;

   private Remix() {
   }

   public static int code(String name) {
      Integer code = codes().get(name);
      return code == null ? 0 : code;
   }

   public static boolean has(String name) {
      return code(name) != 0;
   }

   public static void draw(HudCanvas canvas, String name, float x, float y, float box, int argb) {
      int code = code(name);
      if (code != 0) {
         Type.icon(canvas, Type.Face.REMIX, code, x, y, box, argb);
      }
   }

   static Map<String, Integer> codes() {
      Map<String, Integer> read = codes;
      if (read == null) {
         read = load();
         codes = read;
      }

      return read;
   }

   static Map<String, Integer> parse(BufferedReader reader) throws IOException {
      Map<String, Integer> out = new HashMap<>();

      String line;
      while ((line = reader.readLine()) != null) {
         line = line.trim();
         if (!line.isEmpty() && !line.startsWith("#")) {
            String[] parts = line.split(" ");
            if (parts.length == 2) {
               try {
                  out.put(parts[0], Integer.parseInt(parts[1], 16));
               } catch (NumberFormatException var5) {
               }
            }
         }
      }

      return out;
   }

   private static Map<String, Integer> load() {
      InputStream in = Resources.open("/assets/millida/menu/remix.txt");
      if (in == null) {
         return Collections.emptyMap();
      } else {
         try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

            Map var2;
            try {
               var2 = Collections.unmodifiableMap(parse(reader));
            } catch (Throwable var5) {
               try {
                  reader.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }

               throw var5;
            }

            reader.close();
            return var2;
         } catch (Exception var6) {
            return Collections.emptyMap();
         }
      }
   }

   public static String module(String moduleId) {
      Map<String, String> read = modules;
      if (read == null) {
         Map<String, String> out = new HashMap<>();
         InputStream in = Resources.open("/assets/millida/menu/module-icons.txt");
         if (in != null) {
            try {
               BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

               String line;
               try {
                  while ((line = reader.readLine()) != null) {
                     line = line.trim();
                     if (!line.isEmpty() && !line.startsWith("#")) {
                        String[] parts = line.split("\\s+");
                        if (parts.length >= 2) {
                           out.put(parts[0], parts[1]);
                        }
                     }
                  }
               } catch (Throwable var8) {
                  try {
                     reader.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }

                  throw var8;
               }

               reader.close();
            } catch (Exception var9) {
               out.clear();
            }
         }

         read = Collections.unmodifiableMap(out);
         modules = read;
      }

      return read.get(moduleId);
   }
}
