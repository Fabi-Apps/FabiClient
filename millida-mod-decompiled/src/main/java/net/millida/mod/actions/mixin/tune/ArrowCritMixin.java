/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1665
 *  net.minecraft.class_1937
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.ActionsSwitch;
import net.minecraft.class_1665;
import net.minecraft.class_1937;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_1665.class})
public abstract class ArrowCritMixin {
    @Redirect(method={"method_5773"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1937;method_8406(Lnet/minecraft/class_2394;DDDDDD)V"), require=0)
    private void actions$noCrit(class_1937 var1, class_2394 var2, double var3, double var5, double var7, double var9, double var11, double var13) {
        if (!ActionsSwitch.live() || var2 != class_2398.field_11205 || "true".equals(System.getProperty("ans.arrowCrit"))) {
            var1.method_8406(var2, var3, var5, var7, var9, var11, var13);
        }
    }
}

