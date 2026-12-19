package net.millida.mod.hud;

import net.millida.core.hud.HealthHints;
import net.minecraft.class_1657;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_8646;
import net.minecraft.class_9013;
import net.minecraft.class_274.class_275;

final class BelowName {
   private BelowName() {
   }

   static String read(class_269 board, class_1657 player) {
      class_266 objective = board.method_1189(class_8646.field_45158);
      if (objective == null) {
         return null;
      } else {
         class_9013 score = board.method_55430(player, objective);
         return score == null
            ? null
            : HealthHints.belowName(score.method_55397(), objective.method_1114().getString(), objective.method_1118() == class_275.field_1471);
      }
   }
}
