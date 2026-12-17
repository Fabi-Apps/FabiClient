/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  org.joml.Matrix3f
 *  org.joml.Quaternionf
 *  org.joml.Vector3d
 *  org.joml.Vector3f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.particle.RuntimeEffects;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={RuntimeEffects.class}, remap=false)
public abstract class FpParticleScaleMixin {
    @Unique
    private static final float ANS_SCALE = FpParticleScaleMixin.actions$scale();
    @Shadow
    private boolean attachable;
    @Unique
    private static final float[] ANS_OFF = FpParticleScaleMixin.actions$off();

    @Unique
    private static float[] actions$off() {
        String var0 = System.getProperty("ans.fpParticleOffset", "-0.18,0.07,0");
        try {
            String[] var1 = var0.split(",");
            return new float[]{Float.parseFloat(var1[0].trim()), Float.parseFloat(var1[1].trim()), Float.parseFloat(var1[2].trim())};
        }
        catch (RuntimeException var2) {
            return new float[]{-0.18f, 0.07f, 0.0f};
        }
    }

    @Unique
    private static float actions$scale() {
        try {
            return Float.parseFloat(System.getProperty("ans.fpParticleScale", "0.5"));
        }
        catch (NumberFormatException var1) {
            return 0.5f;
        }
    }

    @Inject(method={"resolve(Lnet/minecraft/class_1297;Ljava/lang/String;FLorg/joml/Vector3d;Lorg/joml/Matrix3f;Z)I"}, at={@At(value="RETURN")}, require=0)
    private void actions$fpScale(class_1297 var1, String var2, float var3, Vector3d var4, Matrix3f var5, boolean var6, CallbackInfoReturnable<Integer> var7) {
        if (this.attachable && var7.getReturnValueI() == 0) {
            class_310 var8 = class_310.method_1551();
            if (var1 == var8.field_1724 && var8.field_1690.method_31044().method_31034()) {
                if (ANS_SCALE != 1.0f) {
                    var5.scale(ANS_SCALE);
                }
                Quaternionf var9 = Client.camera(var8).method_23767();
                Vector3f var10 = var9.transform(new Vector3f(1.0f, 0.0f, 0.0f));
                Vector3f var11 = var9.transform(new Vector3f(0.0f, 1.0f, 0.0f));
                Vector3f var12 = var9.transform(new Vector3f(0.0f, 0.0f, -1.0f));
                var4.add((double)(var10.x * ANS_OFF[0] + var11.x * ANS_OFF[1] + var12.x * ANS_OFF[2]), (double)(var10.y * ANS_OFF[0] + var11.y * ANS_OFF[1] + var12.y * ANS_OFF[2]), (double)(var10.z * ANS_OFF[0] + var11.z * ANS_OFF[1] + var12.z * ANS_OFF[2]));
            }
        }
    }
}

