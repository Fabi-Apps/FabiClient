package com.fabiclient.mixin;

import com.fabiclient.FabiClientMod;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if <26.1 {
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
public abstract class FovMixin {
    //? if <=1.21.1 {
    /*@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void fabiclient$applyZoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Double> cir) {
        if (FabiClientMod.isZooming()) {
            cir.setReturnValue(cir.getReturnValue() * FabiClientMod.getZoomMultiplier());
        }
    }
    *///?} else {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void fabiclient$applyZoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        if (FabiClientMod.isZooming()) {
            cir.setReturnValue((float) (cir.getReturnValue() * FabiClientMod.getZoomMultiplier()));
        }
    }
    //?}
}
//?} else {
/*@Mixin(Camera.class)
public abstract class FovMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void fabiclient$applyZoom(float fov, CallbackInfoReturnable<Float> cir) {
        if (FabiClientMod.isZooming()) {
            cir.setReturnValue((float) (cir.getReturnValue() * FabiClientMod.getZoomMultiplier()));
        }
    }
}
*///?}
