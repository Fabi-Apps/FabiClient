package net.millida.core.hud.visual.photo;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;

public final class PhotoCamera {
   public static final String ORBIT = "orbit";
   public static final String FREE = "free";
   public static final String ISO = "iso";
   public static final String[] MODES = new String[]{"orbit", "free", "iso"};
   public static final int KEY_W = 87;
   public static final int KEY_S = 83;
   public static final int KEY_A = 65;
   public static final int KEY_D = 68;
   public static final int KEY_SPACE = 32;
   public static final int KEY_SHIFT = 340;
   public static final int KEY_CONTROL = 341;
   static final double ISO_DISTANCE = 48.0;
   static final float ISO_FOV = 9.0F;
   static final float ISO_MIN_PITCH = 15.0F;
   static final double START_BACK = 4.0;
   static final double FREE_SPEED = 5.0;
   static final double FAST = 3.0;
   static final double MAX_RANGE = 96.0;
   static final double MAX_STEP_SECONDS = 0.1;
   private static volatile String chosen = "orbit";
   private static volatile boolean solo;
   private static volatile boolean hooked;
   private static volatile double eyeX;
   private static volatile double eyeY;
   private static volatile double eyeZ;
   private static volatile boolean eyeKnown;
   private static boolean freeStarted;
   private static double freeX;
   private static double freeY;
   private static double freeZ;
   private static long movedAt = Long.MIN_VALUE;
   private static final double[] POSITION = new double[3];

   private PhotoCamera() {
   }

   public static void hooked() {
      if (!hooked && HudHooks.started()) {
         hooked = true;
         HudHooks.provide("visual.photo_camera");
      }
   }

   static void solo(boolean value) {
      solo = value;
   }

   public static String mode() {
      return PhotoSession.orbiting() && solo && hooked && eyeKnown ? chosen : "orbit";
   }

   static String chosen() {
      return chosen;
   }

   static void free() {
      chosen = "free";
   }

   static void reset() {
      chosen = "orbit";
      synchronized (PhotoCamera.class) {
         freeStarted = false;
         movedAt = Long.MIN_VALUE;
      }
   }

   static String cycle() {
      if (solo && hooked) {
         String next = PhotoLook.next(MODES, chosen, 1);
         synchronized (PhotoCamera.class) {
            freeStarted = false;
            movedAt = Long.MIN_VALUE;
         }

         chosen = next;
         return next;
      } else {
         chosen = "orbit";
         return null;
      }
   }

   public static void eye(double x, double y, double z) {
      eyeX = x;
      eyeY = y;
      eyeZ = z;
      eyeKnown = true;
   }

   public static boolean holdsPlayer() {
      return "free".equals(mode());
   }

   public static float fov(float current) {
      return "iso".equals(mode()) ? 9.0F : current;
   }

   public static double fov(double current) {
      return "iso".equals(mode()) ? 9.0 : current;
   }

   public static synchronized double[] position(long nanos) {
      String mode = mode();
      if ("orbit".equals(mode)) {
         freeStarted = false;
         movedAt = Long.MIN_VALUE;
         return null;
      } else {
         float[] look = PhotoSession.camera();
         if (look == null) {
            return null;
         } else {
            double yaw = Math.toRadians(look[0]);
            double pitch = Math.toRadians("iso".equals(mode) ? Math.max(15.0F, look[1]) : look[1]);
            double fx = -Math.sin(yaw) * Math.cos(pitch);
            double fy = -Math.sin(pitch);
            double fz = Math.cos(yaw) * Math.cos(pitch);
            if ("iso".equals(mode)) {
               POSITION[0] = eyeX - fx * 48.0;
               POSITION[1] = eyeY - fy * 48.0;
               POSITION[2] = eyeZ - fz * 48.0;
               return POSITION;
            } else {
               if (!freeStarted) {
                  freeStarted = true;
                  freeX = eyeX - fx * 4.0;
                  freeY = eyeY - fy * 4.0;
                  freeZ = eyeZ - fz * 4.0;
                  movedAt = nanos;
               }

               double seconds = movedAt == Long.MIN_VALUE ? 0.0 : Math.max(0.0, Math.min(0.1, (nanos - movedAt) / 1.0E9));
               movedAt = nanos;
               Hud hud = HudHooks.hud();
               if (hud != null && seconds > 0.0) {
                  double forward = axis(hud, 87, 83);
                  double right = axis(hud, 68, 65);
                  double up = axis(hud, 32, 340);
                  double speed = 5.0 * (hud.glfwDown(341) ? 3.0 : 1.0) * seconds;
                  double flatX = -Math.sin(yaw);
                  double flatZ = Math.cos(yaw);
                  freeX = freeX + (flatX * forward - Math.cos(yaw) * right) * speed;
                  freeZ = freeZ + (flatZ * forward - Math.sin(yaw) * right) * speed;
                  freeY += up * speed;
                  double dx = freeX - eyeX;
                  double dy = freeY - eyeY;
                  double dz = freeZ - eyeZ;
                  double range = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  if (range > 96.0) {
                     double keep = 96.0 / range;
                     freeX = eyeX + dx * keep;
                     freeY = eyeY + dy * keep;
                     freeZ = eyeZ + dz * keep;
                  }
               }

               POSITION[0] = freeX;
               POSITION[1] = freeY;
               POSITION[2] = freeZ;
               return POSITION;
            }
         }
      }
   }

   static double axis(Hud hud, int plus, int minus) {
      return (hud.glfwDown(plus) ? 1.0 : 0.0) - (hud.glfwDown(minus) ? 1.0 : 0.0);
   }
}
