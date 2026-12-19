package net.millida.mod.hud;

import net.millida.core.hud.HudSnapshot;
import net.minecraft.class_1293;
import net.minecraft.class_1799;
import net.minecraft.class_1844;
import net.minecraft.class_9334;

final class PotionEffects {
   private PotionEffects() {
   }

   static void fill(class_1799 stack, HudSnapshot.Item item) {
      if (stack != null && item != null) {
         class_1844 contents = (class_1844)stack.method_58694(class_9334.field_49651);
         if (contents != null) {
            for (class_1293 effect : contents.method_57397()) {
               boolean instant = effect.method_5584() <= 1;
               item.effects
                  .add(new HudSnapshot.Effect(effect.method_5586(), effect.method_5586(), effect.method_5578(), instant ? 0 : effect.method_5584(), false));
            }
         }
      }
   }
}
