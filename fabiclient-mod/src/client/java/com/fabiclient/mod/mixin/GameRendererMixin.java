package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public final class GameRendererMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void fabiclient$modifyFov(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        if (FabiClientMod.modules() == null) return;
        float fov = cir.getReturnValueF();

        if (useFovSetting) {
            FabiModule fovMod = FabiClientMod.modules().get("fov_changer");
            if (fovMod != null && fovMod.isEnabled()) {
                float vanillaBase = Math.max(30f, minecraft.options.fov().get().floatValue());
                float targetBase = (float) fovMod.numOpt("fov", 95.0);
                fov = fov * (targetBase / vanillaBase);
            }
        }

        fov = FabiClientMod.modules().zoom.applyFov(minecraft, fov, partialTick);
        cir.setReturnValue(fov);
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void fabiclient$noHurtCam(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        if (FabiClientMod.modules() != null && FabiClientMod.modules().isEnabled("no_hurt_cam")) {
            ci.cancel();
        }
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void fabiclient$noBobbing(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        if (FabiClientMod.modules() != null && FabiClientMod.modules().isEnabled("no_bobbing")) {
            ci.cancel();
        }
    }

    @Inject(method = "processBlurEffect", at = @At("HEAD"), require = 0)
    private void fabiclient$keepSharpFrame(CallbackInfo ci) {
        com.fabiclient.mod.ui.fabi.glass.SharpFrame.capture();
    }

    @Inject(method = "processBlurEffect", at = @At("TAIL"), require = 0)
    private void fabiclient$keepBlurredFrame(CallbackInfo ci) {
        com.fabiclient.mod.ui.fabi.glass.SharpFrame.captureBlurred();
    }
}
