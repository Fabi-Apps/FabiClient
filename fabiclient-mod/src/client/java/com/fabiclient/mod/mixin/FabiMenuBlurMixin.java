package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.EmoteWheelOverlay;
import com.fabiclient.mod.ui.HudEditorScreen;
import com.fabiclient.mod.ui.QuickPanelOverlay;
import com.fabiclient.mod.ui.fabi.FabiSettingsScreen;
import com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen;
import com.fabiclient.mod.ui.fabi.glass.GlassPrefs;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import com.fabiclient.mod.ui.fabi.store.WardrobeScreen;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import com.fabiclient.mod.ui.fabi.window.FabiWindow;
import com.fabiclient.mod.waypoints.QuickWaypointScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Options.class)
public abstract class FabiMenuBlurMixin {

    @Inject(method = "getMenuBackgroundBlurriness", at = @At("RETURN"), cancellable = true, require = 0)
    private void fabiclient$menuBlur(CallbackInfoReturnable<Integer> cir) {
        if (FabiClientMod.config() != null && !FabiClientMod.config().menuBlur()) {
            cir.setReturnValue(0);
            return;
        }
        if (FabiClientMod.modules() != null && !FabiClientMod.modules().isEnabled("menu_blur")) {
            cir.setReturnValue(0);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Screen screen = mc.screen;
        if (screen instanceof HudEditorScreen
                || screen instanceof QuickPanelOverlay
                || screen instanceof EmoteWheelOverlay
                || screen instanceof QuickWaypointScreen
                || screen instanceof FabiSettingsScreen
                || screen instanceof WardrobeScreen) {
            cir.setReturnValue(0);
            return;
        }
        if (screen instanceof FabiDrawerScreen drawer) {
            cir.setReturnValue(drawer.blurRadius());
            return;
        }
        if (screen instanceof FabiWindow) {
            cir.setReturnValue(FabiStyle.classic() ? 0 : GlassPrefs.blurRadius(12));
            return;
        }
        if (screen instanceof PauseScreen && com.fabiclient.mod.ui.fabi.FabiScreens.pause()) {
            cir.setReturnValue(FabiStyle.classic() ? 0 : GlassPrefs.blurRadius(10));
            return;
        }
        if (mc.level == null && SceneBackdrop.sceneEnabled()) {
            if (screen != null && !screen.getClass().getName().startsWith("com.fabiclient.mod.")) {
                cir.setReturnValue(0);
            }
        }
    }
}
