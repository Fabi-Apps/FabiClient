/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.FreeLook;
import net.millida.mod.hud.HudStreamerText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"net/minecraft/class_329", "net/minecraft/client/gui/Hud"})
public abstract class HudGui26Mixin {
    @Inject(method={"extractCrosshair"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$crosshair(CallbackInfo info) {
        if (HudHooks.active("crosshair") || FreeLook.on()) {
            info.cancel();
        }
    }

    @Inject(method={"extractScoreboardSidebar"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$scoreboard(CallbackInfo info) {
        if (HudHooks.active("scoreboard")) {
            info.cancel();
            return;
        }
        HudStreamerText.sidebar(true);
    }

    @Inject(method={"extractScoreboardSidebar"}, at={@At(value="RETURN")}, require=0)
    private void millida$sidebarBuilt(CallbackInfo info) {
        HudStreamerText.sidebar(false);
    }
}

