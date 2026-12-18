/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11909
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.HudSlotLook;
import net.minecraft.class_11909;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_465.class})
public abstract class HudSearchClickMixin {
    @Inject(method={"method_25402"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$click(class_11909 event, boolean doubleClick, CallbackInfoReturnable<Boolean> info) {
        if (HudSlotLook.click(event.comp_4798(), event.comp_4799(), event.method_74245())) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }
}

