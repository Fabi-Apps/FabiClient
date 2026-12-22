package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.FabiSettingsScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds direct access to {@link FabiSettingsScreen} from Minecraft's OptionsScreen
 * (both from the title screen and while paused in-game).
 */
@Mixin(OptionsScreen.class)
public abstract class FabiOptionsScreenMixin extends Screen {

    @Unique
    private Button fabiclient$settingsButton;

    protected FabiOptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void fabiclient$addSettingsButton(CallbackInfo ci) {
        int btnW = 92;
        int btnH = 20;
        int x = Math.max(6, this.width - btnW - 8);
        int y = 6;
        fabiclient$settingsButton = this.addRenderableWidget(
            Button.builder(Component.literal("FabiClient..."), btn -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new FabiSettingsScreen(this));
                }
            }).bounds(x, y, btnW, btnH).build()
        );
    }

    @Inject(method = "repositionElements", at = @At("RETURN"), require = 0)
    private void fabiclient$repositionSettingsButton(CallbackInfo ci) {
        if (fabiclient$settingsButton != null) {
            fabiclient$settingsButton.setPosition(
                Math.max(6, this.width - fabiclient$settingsButton.getWidth() - 8),
                6
            );
        }
    }
}
