package net.millida.vendor.webp;

public final class Validate {
   private Validate() {
   }

   public static <T> T notNull(T value) {
      if (value == null) {
         throw new NullPointerException();
      } else {
         return value;
      }
   }

   public static <T> T notNull(T value, String name) {
      if (value == null) {
         throw new NullPointerException(name + " may not be null");
      } else {
         return value;
      }
   }

   public static void isTrue(boolean condition, String message) {
      if (!condition) {
         throw new IllegalArgumentException(message);
      }
   }
}
