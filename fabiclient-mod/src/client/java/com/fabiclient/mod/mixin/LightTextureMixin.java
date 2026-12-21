package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
public final class LightTextureMixin {
    /**
     * Fullbright: gamma override. In 1.21.11 this method reads three options through the same
     * {@code OptionInstance.get()} call (hideLightningFlash - Boolean, darknessEffectScale - Double,
     * gamma - Double). A blanket redirect used to answer 15.0 for all of them, so the Boolean read
     * got a Double and the game crashed with a ClassCastException on join (2026-12-21, 8b8t).
     * Only the gamma read is overridden; every other option passes through untouched.
     */
    @Redirect(
        method = "updateLightTexture",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;")
    )
    private Object fabiclient$fullbrightGamma(OptionInstance<?> instance) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && instance == mc.options.gamma()
                && FabiClientMod.modules() != null && FabiClientMod.modules().isEnabled("fullbright")) {
            return 15.0;
        }
        return instance.get();
    }
}
