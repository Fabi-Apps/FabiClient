package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.FabiMainMenuScreen;
import com.fabiclient.mod.ui.FabiPauseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
public final class MinecraftScreenMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen fabiclient$replaceMenus(Screen screen) {
        if (FabiClientMod.config() == null || FabiClientMod.modules() == null) return screen;
        if (!FabiClientMod.modules().isEnabled("menu_style")) return screen;

        if (screen instanceof TitleScreen && FabiClientMod.config().customMainMenu()) {
            return new FabiMainMenuScreen();
        }
        if (screen instanceof PauseScreen && FabiClientMod.config().customPauseMenu()) {
            return new FabiPauseScreen();
        }
        return screen;
    }
}
