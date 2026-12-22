package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.scene.WorldMemory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class FabiDisconnectMixin {

    @Inject(method = "clearClientLevel", at = @At("HEAD"), require = 0)
    private void fabiclient$onClearLevel(Screen screen, CallbackInfo ci) {
        WorldMemory.leaving();
    }

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("HEAD"), require = 0)
    private void fabiclient$onDisconnect(Screen screen, boolean transfer, boolean save, CallbackInfo ci) {
        WorldMemory.leaving();
    }
}
