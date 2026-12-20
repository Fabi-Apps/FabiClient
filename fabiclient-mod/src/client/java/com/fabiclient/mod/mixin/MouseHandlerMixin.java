package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.impl.HudWidgets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public final class MouseHandlerMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    @Inject(method = "onButton", at = @At("HEAD"))
    private void fabiclient$onMouseButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (action == GLFW.GLFW_PRESS && minecraft.screen == null && minecraft.player != null) {
            HudWidgets.recordMouseClick(info.button());
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void fabiclient$onMouseScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (FabiClientMod.modules() != null && minecraft.screen == null) {
            if (FabiClientMod.modules().zoom.handleScroll(yOffset)) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void fabiclient$onTurnPlayer(double movementTime, CallbackInfo ci) {
        if (FabiClientMod.modules() != null && FabiClientMod.modules().freelook.isActive()) {
            double sensitivity = minecraft.options.sensitivity().get() * 0.6 + 0.2;
            double scale = sensitivity * sensitivity * sensitivity * 8.0;
            double dx = accumulatedDX * scale;
            double dy = accumulatedDY * scale * (minecraft.options.invertMouseY().get() ? -1.0 : 1.0);
            accumulatedDX = 0.0;
            accumulatedDY = 0.0;
            FabiClientMod.modules().freelook.handleTurn(dx, dy);
            ci.cancel();
        }
    }
}
