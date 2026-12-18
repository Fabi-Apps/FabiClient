/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.photo.PhotoCamera;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_757.class})
public abstract class PhotoFovMixin {
    @Inject(method={"method_3196"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$photoFov(class_4184 camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> info) {
        float fov;
        if (useFovSetting && (fov = PhotoCamera.fov(((Float)info.getReturnValue()).floatValue())) != ((Float)info.getReturnValue()).floatValue()) {
            info.setReturnValue((Float)((Object)Float.valueOf(fov)));
        }
    }
}

