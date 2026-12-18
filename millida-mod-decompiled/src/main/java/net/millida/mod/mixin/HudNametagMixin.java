/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_922
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudAssist;
import net.minecraft.class_1309;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_922.class})
public abstract class HudNametagMixin {
    @Inject(method={"method_4055(Lnet/minecraft/class_1309;D)Z"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$ownName(class_1309 entity, double distance, CallbackInfoReturnable<Boolean> info) {
        boolean shown = HudAssist.nameShown(entity, info.getReturnValueZ());
        if (shown != info.getReturnValueZ()) {
            info.setReturnValue((Boolean)((Object)shown));
        }
    }
}

