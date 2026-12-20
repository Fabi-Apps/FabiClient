package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public final class ClientLevelWeatherMixin {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void fabiclient$overrideRain(float delta, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof ClientLevel) || FabiClientMod.modules() == null) return;
        FabiModule mod = FabiClientMod.modules().get("weather_local");
        if (mod == null || !mod.isEnabled()) return;
        String mode = mod.strOpt("mode", "CLEAR");
        if ("CLEAR".equalsIgnoreCase(mode)) cir.setReturnValue(0.0f);
        else if ("RAIN".equalsIgnoreCase(mode) || "THUNDER".equalsIgnoreCase(mode)) cir.setReturnValue(1.0f);
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void fabiclient$overrideThunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof ClientLevel) || FabiClientMod.modules() == null) return;
        FabiModule mod = FabiClientMod.modules().get("weather_local");
        if (mod == null || !mod.isEnabled()) return;
        String mode = mod.strOpt("mode", "CLEAR");
        if ("THUNDER".equalsIgnoreCase(mode)) cir.setReturnValue(1.0f);
        else cir.setReturnValue(0.0f);
    }
}
