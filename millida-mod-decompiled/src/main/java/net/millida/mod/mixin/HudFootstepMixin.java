/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3414
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudFootsteps;
import net.minecraft.class_3414;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_746.class})
public abstract class HudFootstepMixin {
    @Inject(method={"method_5783(Lnet/minecraft/class_3414;FF)V"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$ownStep(class_3414 sound, float volume, float pitch, CallbackInfo info) {
        if (HudFootsteps.silenced(sound)) {
            info.cancel();
        }
    }
}

