package net.millida.mod.hud;

import net.millida.mod.fg.GlassTexture;
import net.minecraft.class_10151;
import net.minecraft.class_1044;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_6367;

final class HudPostAccess {
   private HudPostAccess() {
   }

   static class_10151 shaders(class_310 client) {
      return client.method_62887();
   }

   static class_276 mainTarget(class_310 client) {
      return client.method_1522();
   }

   static class_276 createTarget(class_276 main) {
      return new class_6367("millida motion blur", main.field_1482, main.field_1481, false);
   }

   static class_276 createDepthTarget(class_276 main) {
      return new class_6367("millida world depth", main.field_1482, main.field_1481, true);
   }

   static class_276 glassTarget(class_276 main, String name, int width, int height) {
      try {
         return new class_6367(name, width, height, false);
      } catch (RuntimeException var5) {
         return null;
      }
   }

   static class_1044 glassView(class_276 target) {
      return GlassTexture.of(target);
   }
}
