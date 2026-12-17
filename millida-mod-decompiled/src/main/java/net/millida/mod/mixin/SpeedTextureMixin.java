/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1059
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_1059;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1059.class})
abstract class SpeedTextureMixin {
    SpeedTextureMixin() {
    }

    @Inject(method={"method_4612"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$still(CallbackInfo info) {
        if (PlayTweaks.texturesStill()) {
            info.cancel();
        }
    }
}

