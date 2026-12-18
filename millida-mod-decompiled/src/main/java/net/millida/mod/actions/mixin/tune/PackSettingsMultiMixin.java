/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.molang.PackSettings;
import net.millida.mod.actions.tune.MultiSelect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={PackSettings.class}, remap=false)
public abstract class PackSettingsMultiMixin {
    @Inject(method={"selected"}, at={@At(value="HEAD")}, cancellable=true)
    private static void actions$multi(String var0, String var1, CallbackInfoReturnable<Boolean> var2) {
        if (MultiSelect.isMulti(var0)) {
            var2.setReturnValue((Boolean)((Object)MultiSelect.contains(var0, var1)));
        }
    }

    @Inject(method={"invalidate"}, at={@At(value="HEAD")})
    private static void actions$invalidate(CallbackInfo var0) {
        MultiSelect.invalidate();
    }
}

