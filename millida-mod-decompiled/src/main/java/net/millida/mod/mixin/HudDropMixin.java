/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudAssist;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_746.class})
public abstract class HudDropMixin {
    @Inject(method={"method_7290(Z)Z"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$lockedSlot(boolean wholeStack, CallbackInfoReturnable<Boolean> info) {
        if (HudAssist.dropLocked(this)) {
            info.setReturnValue((Boolean)((Object)false));
        }
    }
}

