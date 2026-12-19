package net.millida.mod.mixin;

import net.millida.mod.hud.HudShieldTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
   targets = {"net/minecraft/class_759", "net/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer"}
)
public abstract class HudShieldHandMixin {
   @Inject(
      method = {"method_22976", "submitHandsWithItems"},
      at = {@At("HEAD")},
      require = 0
   )
   private void millida$ownHands(CallbackInfo info) {
      HudShieldTint.firstPerson(true);
   }

   @Inject(
      method = {"method_22976", "submitHandsWithItems"},
      at = {@At("RETURN")},
      require = 0
   )
   private void millida$ownHandsDone(CallbackInfo info) {
      HudShieldTint.firstPerson(false);
   }
}
