package net.millida.core;

public final class QaClock {
   private static final double SCALE = scale(System.getProperty("millida.qa.timescale"));
   private static final long BASE_MILLIS = System.currentTimeMillis();
   private static final long BASE_NANOS = System.nanoTime();

   private QaClock() {
   }

   static double scale(String text) {
      if (text != null && !text.trim().isEmpty()) {
         try {
            double value = Double.parseDouble(text.trim());
            return value > 0.0 && value <= 1.0 ? Math.max(0.05, value) : 1.0;
         } catch (NumberFormatException var3) {
            return 1.0;
         }
      } else {
         return 1.0;
      }
   }

   public static boolean slowed() {
      return SCALE != 1.0;
   }

   public static long millis() {
      long now = System.currentTimeMillis();
      return SCALE == 1.0 ? now : BASE_MILLIS + (long)((now - BASE_MILLIS) * SCALE);
   }

   public static long nanos() {
      long now = System.nanoTime();
      return SCALE == 1.0 ? now : BASE_NANOS + (long)((now - BASE_NANOS) * SCALE);
   }
}
