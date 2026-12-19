package net.millida.mod.mixin;

import net.millida.mod.hud.HudCrystalPvp;
import net.minecraft.class_2767;
import net.minecraft.class_3414;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_634.class})
public abstract class HudShieldSoundMixin {
   @Inject(
      method = {"method_11146"},
      at = {@At("HEAD")},
      require = 0
   )
   private void millida$shieldSound(class_2767 packet, CallbackInfo info) {
      HudCrystalPvp.shieldSound(
         String.valueOf(((class_3414)packet.method_11894().comp_349()).comp_3319()), packet.method_11890(), packet.method_11889(), packet.method_11893()
      );
   }
}
