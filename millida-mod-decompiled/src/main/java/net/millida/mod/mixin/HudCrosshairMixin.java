/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_329
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.FreeLook;
import net.minecraft.class_329;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class})
public abstract class HudCrosshairMixin {
    @Inject(method={"method_1736", "extractCrosshair"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$crosshair(CallbackInfo info) {
        if (HudHooks.active("crosshair") || FreeLook.on()) {
            info.cancel();
        }
    }
}

