/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudColorGrade;
import net.millida.mod.hud.HudMenuBlurPass;
import net.millida.mod.hud.HudPostFx;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_757.class}, priority=1100)
public abstract class HudWorldPostMixin {
    @Inject(method={"method_3188"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/renderer/LevelRenderer;renderLevel", shift=At.Shift.AFTER), @At(value="INVOKE", target="Lnet/minecraft/client/renderer/LevelRenderer;render", shift=At.Shift.AFTER)}, require=0)
    private void millida$worldDrawn(CallbackInfo info) {
        HudPostFx.worldDrawn();
    }

    @Inject(method={"method_3188"}, at={@At(value="RETURN")}, require=0)
    private void millida$worldPost(CallbackInfo info) {
        HudPostFx.frame();
        HudColorGrade.frame();
        HudMenuBlurPass.frame();
    }
}

