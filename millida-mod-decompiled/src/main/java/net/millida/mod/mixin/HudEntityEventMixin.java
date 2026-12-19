package net.millida.mod.mixin;

import net.millida.mod.hud.HudCrystalPvp;
import net.minecraft.class_2663;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_634.class})
public abstract class HudEntityEventMixin {
   @Inject(
      method = {"method_11148"},
      at = {@At("HEAD")},
      require = 0
   )
   private void millida$entityEvent(class_2663 packet, CallbackInfo info) {
      HudCrystalPvp.entityEvent(packet);
   }
}
