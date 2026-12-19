package net.millida.mod.hud;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.glass.GlassLook;
import net.millida.mod.mixin.HudResourcePoolAccessor;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_9909;
import net.minecraft.class_9925;
import net.minecraft.class_279.class_9961;

public final class HudGlass {
   static final class_2960 MAIN = class_2960.method_60656("main");
   static final class_2960 BLUR = class_2960.method_60655("millida", "glass_blur");
   static final Set<class_2960> TARGETS = new HashSet<>(Arrays.asList(MAIN, BLUR));
   static final class_2960 CHAIN = class_2960.method_60655("millida", "hud_glass");
   static final class_2960 DATA = class_2960.method_60655("millida", "textures/effect/hud_glass_data.png");
   static final class_2960 VIEW = class_2960.method_60655("millida", "hud_glass_view");
   static final int WIDTH = 480;
   static final int HEIGHT = 270;
   static final int TEXELS = 8;
   private static final float[] LOOK = new float[3];
   private static boolean canvas;
   private static boolean tried;
   private static boolean broken;
   private static boolean fresh;
   private static class_1043 data;
   private static class_276 small;
   private static class_1044 view;

   private HudGlass() {
   }

   public static void canvas() {
      canvas = true;
   }

   public static Object texture() {
      return fresh && !broken ? VIEW : null;
   }

   public static void frame() {
      fresh = false;
      class_310 client = class_310.method_1551();
      if (!broken && canvas && client.field_1687 != null && HudHooks.started()) {
         if (!tried) {
            tried = true;
            if (!prepare(client)) {
               broken = true;
               release(client);
               return;
            }

            HudHooks.provide("visual.glass");
         }

         if (GlassLook.active()) {
            class_276 main = HudPostAccess.mainTarget(client);
            class_279 chain = chain(client);
            if (main != null && main.field_1482 > 0 && main.field_1481 > 0 && chain != null && upload()) {
               class_9909 frame = new class_9909();
               HudGlass.Targets targets = new HudGlass.Targets(frame.method_61914("main", main), frame.method_61914("millida_glass_blur", small));
               chain.method_62234(frame, main.field_1482, main.field_1481, targets);
               Object renderer = client.field_1773;
               frame.method_61909(((HudResourcePoolAccessor)renderer).millida$resourcePool());
               fresh = true;
            }
         }
      }
   }

   private static boolean prepare(class_310 client) {
      class_1011 image = new class_1011(8, 1, false);

      try {
         data = new class_1043(DATA::toString, image);
         small = HudPostAccess.glassTarget(HudPostAccess.mainTarget(client), "millida glass", 480, 270);
         view = small == null ? null : HudPostAccess.glassView(small);
         if (small == null || view == null) {
            image.close();
            if (small != null) {
               small.method_1238();
               small = null;
            }

            return false;
         }
      } catch (RuntimeException var3) {
         image.close();
         HudHooks.logger().warn("Glass buffers could not be made: " + var3);
         return false;
      }

      client.method_1531().method_4616(DATA, data);
      client.method_1531().method_4616(VIEW, view);
      return chain(client) != null && HudPostAccess.mainTarget(client) != null;
   }

   private static class_279 chain(class_310 client) {
      return HudPostAccess.shaders(client).method_62941(CHAIN, TARGETS);
   }

   private static boolean upload() {
      class_1011 image = data == null ? null : data.method_4525();
      if (image == null) {
         return false;
      } else {
         GlassLook.values(LOOK);
         image.method_61941(0, 0, Float.floatToRawIntBits(1.0F));
         image.method_61941(1, 0, Float.floatToRawIntBits(LOOK[0]));

         for (int x = 2; x < 8; x++) {
            image.method_61941(x, 0, 0);
         }

         data.method_4524();
         return true;
      }
   }

   private static void release(class_310 client) {
      if (data != null) {
         client.method_1531().method_4615(DATA);
         data = null;
      }

      if (small != null) {
         small.method_1238();
         small = null;
      }
   }

   static final class Targets implements class_9961 {
      private class_9925<class_276> main;
      private class_9925<class_276> blur;

      Targets(class_9925<class_276> main, class_9925<class_276> blur) {
         this.main = main;
         this.blur = blur;
      }

      public void method_62225(class_2960 id, class_9925<class_276> handle) {
         if (HudGlass.MAIN.equals(id)) {
            this.main = handle;
         } else if (HudGlass.BLUR.equals(id)) {
            this.blur = handle;
         }
      }

      public class_9925<class_276> method_62224(class_2960 id) {
         return HudGlass.MAIN.equals(id) ? this.main : (HudGlass.BLUR.equals(id) ? this.blur : null);
      }
   }
}
