package net.millida.mod.mixin;

import net.millida.mod.hud.HudShieldTint;
import net.minecraft.class_10509;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({class_10509.class})
public abstract class HudShieldTintMixin {
   @ModifyConstant(
      method = {"method_65707"},
      constant = {@Constant(
         intValue = -1
      )},
      require = 0
   )
   private int millida$tint(int white) {
      return HudShieldTint.color(white);
   }
}
