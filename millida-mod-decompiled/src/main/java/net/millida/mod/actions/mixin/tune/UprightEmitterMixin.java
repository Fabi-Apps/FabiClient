/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  org.joml.Matrix3f
 *  org.joml.Vector3d
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.particle.RuntimeEffects;
import net.minecraft.class_1297;
import org.joml.Matrix3f;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={RuntimeEffects.class}, remap=false)
public abstract class UprightEmitterMixin {
    @Shadow
    private boolean attachable;

    @Inject(method={"resolve(Lnet/minecraft/class_1297;Ljava/lang/String;FLorg/joml/Vector3d;Lorg/joml/Matrix3f;Z)I"}, at={@At(value="RETURN")}, require=0)
    private void actions$upright(class_1297 var1, String var2, float var3, Vector3d var4, Matrix3f var5, boolean var6, CallbackInfoReturnable<Integer> var7) {
        if (!(var2 != null || this.attachable || var7.getReturnValueI() != 0 || "false".equals(System.getProperty("ans.uprightEmitters")) || Math.abs(var5.m11()) > 0.99f || var5.determinant() < 0.0f)) {
            float var9;
            float var8 = var5.m20();
            if (var8 * var8 + (var9 = var5.m22()) * var9 < 1.0E-6f) {
                var8 = var5.m10();
                var9 = var5.m12();
            }
            var5.rotationY((float)Math.atan2(var8, var9));
        }
    }
}

