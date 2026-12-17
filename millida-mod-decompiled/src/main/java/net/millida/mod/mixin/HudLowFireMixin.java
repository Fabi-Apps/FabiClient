/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587
 *  net.minecraft.class_4603
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.HudHooks;
import net.minecraft.class_4587;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_4603.class})
public abstract class HudLowFireMixin {
    private static final float MILLIDA_FULL_DROP = 0.4f;
    private static class_4587 millida$lowered;

    @ModifyVariable(method={"method_23070", "submitFire"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private static class_4587 millida$lower(class_4587 pose) {
        millida$lowered = null;
        if (HudHooks.active("low_fire")) {
            pose.method_22903();
            pose.method_46416(0.0f, -0.4f * (float)HudHooks.integer("low_fire", "height", 50) / 100.0f, 0.0f);
            millida$lowered = pose;
        }
        return pose;
    }

    @Inject(method={"method_23070", "submitFire"}, at={@At(value="TAIL")}, require=0)
    private static void millida$restore(CallbackInfo info) {
        if (millida$lowered != null) {
            millida$lowered.method_22909();
            millida$lowered = null;
        }
    }
}

