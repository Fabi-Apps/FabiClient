package net.millida.mod.mixin;

import net.millida.mod.hud.HudShieldTint;
import net.minecraft.class_10055;
import net.minecraft.class_10426;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_989;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_989.class})
public abstract class HudShieldHolderMixin {
   @Inject(
      method = {"method_17162(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10426;FF)V"},
      at = {@At("HEAD")},
      require = 0
   )
   private void millida$holder(class_4587 pose, class_11659 collector, int light, class_10426 state, float yaw, float pitch, CallbackInfo info) {
      if (state instanceof class_10055) {
         HudShieldTint.holder(((class_10055)state).field_53528);
      }
   }

   @Inject(
      method = {"method_17162(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10426;FF)V"},
      at = {@At("RETURN")},
      require = 0
   )
   private void millida$released(class_4587 pose, class_11659 collector, int light, class_10426 state, float yaw, float pitch, CallbackInfo info) {
      HudShieldTint.release();
   }
}
