package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public final class ScreenEffectRendererMixin {
    @Inject(method = "renderFire", at = @At("HEAD"))
    private static void fabiclient$lowFirePre(PoseStack poseStack, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        poseStack.pushPose();
        if (FabiClientMod.modules() != null) {
            FabiModule mod = FabiClientMod.modules().get("low_fire");
            if (mod != null && mod.isEnabled()) {
                float offset = (float) mod.numOpt("offset", 0.42);
                poseStack.translate(0.0f, -offset, 0.0f);
            }
        }
    }

    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void fabiclient$lowFirePost(PoseStack poseStack, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        poseStack.popPose();
    }

    @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
    private static void fabiclient$noFluidOverlay(Minecraft mc, PoseStack poseStack, MultiBufferSource buffers, CallbackInfo ci) {
        if (FabiClientMod.modules() != null && FabiClientMod.modules().isEnabled("no_fluid_overlay")) {
            ci.cancel();
        }
    }
}
