/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.particle.ActionsSplash;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_1297.class})
public abstract class WaterSplashMixin {
    @Inject(method={"method_5746"}, at={@At(value="HEAD")}, require=0)
    private void actions$splash(CallbackInfo var1) {
        if (ActionsSwitch.live()) {
            ActionsSplash.splash((class_1297)(Object)this);
        }
    }

    @Redirect(method={"method_5746"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1937;method_8406(Lnet/minecraft/class_2394;DDDDDD)V"), require=0)
    private void actions$noJavaSplash(class_1937 var1, class_2394 var2, double var3, double var5, double var7, double var9, double var11, double var13) {
        if (!(ActionsSplash.ON && ActionsSwitch.live() && var2 == class_2398.field_11202 && var1.method_8608())) {
            var1.method_8406(var2, var3, var5, var7, var9, var11, var13);
        }
    }
}

