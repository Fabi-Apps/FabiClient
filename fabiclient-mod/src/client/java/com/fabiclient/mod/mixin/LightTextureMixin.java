package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
public final class LightTextureMixin {
    @Redirect(
        method = "updateLightTexture",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;")
    )
    private Object fabiclient$fullbrightGamma(OptionInstance<?> instance) {
        if (FabiClientMod.modules() != null && FabiClientMod.modules().isEnabled("fullbright")) {
            return 15.0;
        }
        return instance.get();
    }
}
