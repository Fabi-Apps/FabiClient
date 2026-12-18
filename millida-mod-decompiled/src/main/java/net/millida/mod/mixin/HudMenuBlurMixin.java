/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudMenuBlur;
import net.minecraft.class_310;
import net.minecraft.class_315;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_315.class})
public abstract class HudMenuBlurMixin {
    @Inject(method={"method_57703"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$menuBlur(CallbackInfoReturnable<Integer> info) {
        if (HudMenuBlur.active()) {
            info.setReturnValue((Integer)((Object)Math.round(HudMenuBlur.radius(class_310.method_1551()))));
        }
    }
}

