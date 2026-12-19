package net.millida.core.hud;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class ChunkBorderMark {
   static final String FILE = "config/millida-chunk-borders.txt";
   static final String HEALED = "config/millida-chunk-borders.healed";
   private static final int MAX = 64;

   private ChunkBorderMark() {
   }

   public static String read(File gameDir) {
      File file = new File(gameDir, "config/millida-chunk-borders.txt");
      if (file.isFile() && file.length() <= 64L) {
         try {
            String value = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim();
            return value.isEmpty() ? null : value;
         } catch (IOException var3) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void write(File gameDir, String before) {
      File file = new File(gameDir, "config/millida-chunk-borders.txt");

      try {
         File parent = file.getParentFile();
         if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            return;
         }

         Files.write(file.toPath(), (before == null ? "" : before).getBytes(StandardCharsets.UTF_8));
      } catch (IOException var4) {
      }
   }

   public static boolean healDue(File gameDir) {
      return !new File(gameDir, "config/millida-chunk-borders.healed").isFile();
   }

   public static void healed(File gameDir) {
      File file = new File(gameDir, "config/millida-chunk-borders.healed");

      try {
         File parent = file.getParentFile();
         if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            return;
         }

         Files.write(file.toPath(), "1".getBytes(StandardCharsets.UTF_8));
      } catch (IOException var3) {
      }
   }

   public static void clear(File gameDir) {
      File file = new File(gameDir, "config/millida-chunk-borders.txt");
      if (file.isFile() && !file.delete()) {
         file.deleteOnExit();
      }
   }
}
