/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1113
 *  net.minecraft.class_1140
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1140.class})
public abstract class HudSoundMixin {
    @Inject(method={"method_4853(Lnet/minecraft/class_1113;)F"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$volume(class_1113 sound, CallbackInfoReturnable<Float> info) {
        float scale = PlayTweaks.soundVolume(sound.method_4774().method_14840());
        if (scale != 1.0f) {
            info.setReturnValue((Float)((Object)Float.valueOf(info.getReturnValueF() * scale)));
        }
    }
}

