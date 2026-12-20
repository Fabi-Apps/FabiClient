package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public final class AbstractClientPlayerMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
    private void fabiclient$stableFov(boolean isFirstPerson, float fovEffectScale, CallbackInfoReturnable<Float> cir) {
        if (FabiClientMod.modules() != null && FabiClientMod.modules().isEnabled("stable_fov")) {
            cir.setReturnValue(1.0f);
        }
    }
}
