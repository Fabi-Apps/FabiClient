package net.millida.core.selftest;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

public final class FpsProbe {
   private static final String PATH = System.getProperty("millida.selftest.fps", "");
   private static long lastLine;
   private static volatile long menuAt;

   private FpsProbe() {
   }

   public static void menuFrame(long millis) {
      if (!PATH.isEmpty()) {
         menuAt = millis;
      }
   }

   public static void frame(long millis, int fps) {
      if (!PATH.isEmpty() && millis - lastLine >= 1000L) {
         lastLine = millis;
         boolean menu = millis - menuAt < 500L;

         try {
            Writer out = new OutputStreamWriter(new FileOutputStream(PATH, true), StandardCharsets.UTF_8);

            try {
               out.write(millis + " " + fps + " " + (menu ? "menu" : "game") + "\n");
            } catch (Throwable var8) {
               try {
                  out.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }

               throw var8;
            }

            out.close();
         } catch (Exception var9) {
         }
      }
   }
}
