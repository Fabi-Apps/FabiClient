package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.ClientLevelData.class)
public final class ClientLevelDataMixin {
    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void fabiclient$overrideDayTime(CallbackInfoReturnable<Long> cir) {
        if (FabiClientMod.modules() == null) return;
        FabiModule mod = FabiClientMod.modules().get("time_changer");
        if (mod != null && mod.isEnabled()) {
            cir.setReturnValue(Math.round(mod.numOpt("hour", 6000)));
        }
    }
}
