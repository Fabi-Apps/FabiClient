package net.millida.mod.hud;

import net.millida.core.hud.visual.fx.totem.PopGhosts;
import net.millida.mod.compat.Compat;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_742;

public final class HudPopGhostDraw {
   private HudPopGhostDraw() {
   }

   public static Object skin(class_1657 player) {
      return player instanceof class_742 ? ((class_742)player).method_52814().comp_1626().comp_3627() : null;
   }

   public static void submit(class_4587 pose, class_11659 collector, class_4184 camera) {
      PopGhosts ghosts = PopGhosts.client();
      long now = System.currentTimeMillis();
      boolean firstPerson = !HudVersion.thirdPerson(class_310.method_1551());
      class_243 at = camera.method_71156();

      for (int slot = 0; slot < 6; slot++) {
         if (ghosts.live(slot, now)) {
            Object skin = ghosts.skin(slot);
            if (!(skin instanceof class_2960)) {
               ghosts.drop(slot);
            } else {
               try {
                  int parts = ghosts.build(slot, at.field_1352, at.field_1351, at.field_1350, now, firstPerson);
                  if (parts != 0) {
                     float[] vertices = ghosts.vertices(slot);
                     int quads = parts * 6;
                     collector.method_73483(
                        pose,
                        class_12249.method_76000((class_2960)skin),
                        (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 15728880)
                     );
                  }
               } catch (RuntimeException var13) {
                  ghosts.drop(slot);
               }
            }
         }
      }
   }
}
