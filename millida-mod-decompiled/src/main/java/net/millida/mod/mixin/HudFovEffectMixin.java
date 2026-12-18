/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_742
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.zoom.Zoom;
import net.minecraft.class_742;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_742.class})
public abstract class HudFovEffectMixin {
    @Inject(method={"method_3118"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$fovEffect(CallbackInfoReturnable<Float> info) {
        float vanilla = info.getReturnValueF();
        float kept = Zoom.client().fovEffect(vanilla);
        if (kept != vanilla) {
            info.setReturnValue((Float)((Object)Float.valueOf(kept)));
        }
    }
}

