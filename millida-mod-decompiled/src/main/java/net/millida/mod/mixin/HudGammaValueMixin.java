/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudGamma;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/minecraft/class_7172"})
public abstract class HudGammaValueMixin {
    @Inject(method={"method_41753"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$fullbright(CallbackInfoReturnable<Object> info) {
        Double level = HudGamma.override(this);
        if (level != null) {
            info.setReturnValue((Object)level);
        }
    }
}

