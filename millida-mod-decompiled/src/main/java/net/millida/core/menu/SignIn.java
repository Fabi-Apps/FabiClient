package net.millida.core.menu;

public final class SignIn {
   private static volatile SignIn.Opener opener;

   private SignIn() {
   }

   public static void opener(SignIn.Opener value) {
      opener = value;
   }

   public static boolean open(Runnable after) {
      SignIn.Opener each = opener;
      if (each == null) {
         return false;
      } else {
         each.open(after);
         return true;
      }
   }

   public interface Opener {
      void open(Runnable var1);
   }
}
