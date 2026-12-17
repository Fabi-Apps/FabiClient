/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_315
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudGamma;
import net.minecraft.class_315;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_315.class})
public abstract class HudGammaMixin {
    @Inject(method={"method_42473"}, at={@At(value="RETURN")}, require=0)
    private void millida$gammaOption(CallbackInfoReturnable<Object> info) {
        HudGamma.option(info.getReturnValue());
    }

    @Inject(method={"method_1640"}, at={@At(value="HEAD")})
    private void millida$saving(CallbackInfo info) {
        HudGamma.saving(true);
    }

    @Inject(method={"method_1640"}, at={@At(value="RETURN")})
    private void millida$saved(CallbackInfo info) {
        HudGamma.saving(false);
    }
}

