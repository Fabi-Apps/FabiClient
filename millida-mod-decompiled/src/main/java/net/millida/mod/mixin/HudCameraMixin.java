/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.HudHooks;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_757.class})
public abstract class HudCameraMixin {
    @Inject(method={"method_3198"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$hurtCam(CallbackInfo info) {
        if (HudHooks.active("no_hurt_cam")) {
            info.cancel();
        }
    }

    @Inject(method={"method_3186"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$bobbing(CallbackInfo info) {
        if (HudHooks.active("no_bobbing")) {
            info.cancel();
        }
    }
}

