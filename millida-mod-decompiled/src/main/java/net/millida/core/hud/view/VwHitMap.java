package net.millida.core.hud.view;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.millida.core.json.Json;

final class VwHitMap {
   private static final String PATH = System.getProperty("millida.selftest.hitmap", "");
   private static final long EVERY_MS = 150L;
   private static final long BEAT_MS = 500L;
   private static String last = "";
   private static long lastAt;
   private static long writtenAt;

   private VwHitMap() {
   }

   static boolean on() {
      return !PATH.isEmpty();
   }

   static void write(Hits hits, int guiScale, long now) {
      if (!PATH.isEmpty() && now - lastAt >= 150L) {
         lastAt = now;
         String json = json(hits.all(), Math.max(1, guiScale));
         if (!json.equals(last) || now - writtenAt >= 500L) {
            last = json;
            writtenAt = now;
            File target = new File(PATH);
            File temp = new File(PATH + ".tmp");

            try {
               Writer out = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8);

               try {
                  out.write(json);
               } catch (Throwable var11) {
                  try {
                     out.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }

                  throw var11;
               }

               out.close();
            } catch (Exception var12) {
               return;
            }

            if (!temp.renameTo(target)) {
               target.delete();
               temp.renameTo(target);
            }
         }
      }
   }

   static String json(List<Object[]> named, int scale) {
      StringBuilder out = new StringBuilder(named.size() * 64 + 32);
      out.append("{\"scale\":").append(scale).append(",\"hits\":[");
      boolean first = true;

      for (Object[] hit : named) {
         if (!first) {
            out.append(',');
         }

         first = false;
         out.append("{\"name\":\"")
            .append(Json.escape((String)hit[0]))
            .append('"')
            .append(",\"x\":")
            .append((Integer)hit[1] * scale)
            .append(",\"y\":")
            .append((Integer)hit[2] * scale)
            .append(",\"w\":")
            .append((Integer)hit[3] * scale)
            .append(",\"h\":")
            .append((Integer)hit[4] * scale)
            .append('}');
      }

      return out.append("]}").toString();
   }
}
