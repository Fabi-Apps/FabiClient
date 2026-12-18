/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudPhotoCamera;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_4184.class})
public abstract class PhotoCameraMixin {
    @Inject(method={"method_71156()Lnet/minecraft/class_243;"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$photoPosition(CallbackInfoReturnable<class_243> info) {
        class_243 at = HudPhotoCamera.position();
        if (at != null) {
            info.setReturnValue((class_243)((Object)at));
        }
    }
}

