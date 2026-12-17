/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.MomentCapture;
import net.millida.mod.rewind.RewindCapture;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_310.class})
public abstract class RewindFrameMixin {
    @Inject(method={"method_1523"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_757;method_3192(Lnet/minecraft/class_9779;Z)V", shift=At.Shift.AFTER)})
    private void millida$rewindFrame(CallbackInfo info) {
        RewindCapture.frame();
        MomentCapture.frame();
    }
}

