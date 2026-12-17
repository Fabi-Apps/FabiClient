/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1665
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_3486
 *  net.minecraft.class_3610
 *  org.joml.Vector3d
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.particle.ParticleDef;
import net.minecraft.class_1297;
import net.minecraft.class_1665;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net/millida/mod/actions/particle/Emitter"}, remap=false)
public abstract class ProjectileSplashMixin {
    @Shadow
    @Final
    ParticleDef def;
    @Shadow
    @Final
    class_1297 actor;
    @Shadow
    @Final
    String locator;
    @Shadow
    @Final
    Vector3d pos;
    @Shadow
    boolean bound;

    @Inject(method={"place"}, at={@At(value="RETURN")}, require=0)
    private void actions$surface(float var1, CallbackInfoReturnable<Boolean> var2) {
        class_1297 class_12972;
        if (var2.getReturnValueZ() && this.locator == null && (class_12972 = this.actor) instanceof class_1665) {
            class_1937 var18;
            class_1665 var3 = (class_1665)class_12972;
            if (this.def != null && !this.def.id.endsWith(":aynkct") && !"false".equals(System.getProperty("ans.projectileSplash")) && (var18 = var3.method_73183()) != null) {
                class_2338 var5 = class_2338.method_49637((double)var3.method_23317(), (double)(var3.method_23318() + 1.0), (double)var3.method_23321());
                double var6 = Double.NaN;
                for (int var8 = 0; var8 < 5; ++var8) {
                    class_2338 var9 = var5.method_10087(var8);
                    class_3610 var10 = var18.method_8316(var9);
                    if (!var10.method_15767(class_3486.field_15517)) continue;
                    if (var18.method_8316(var9.method_10084()).method_15767(class_3486.field_15517)) break;
                    var6 = (float)var9.method_10264() + var10.method_15763((class_1922)var18, var9);
                    break;
                }
                if (!Double.isNaN(var6)) {
                    double var19 = var3.method_23317();
                    double var20 = var3.method_23321();
                    double var12 = var3.field_6036;
                    double var14 = var3.method_23318();
                    if (var12 > var6 && var14 <= var6 && var12 - var14 > 1.0E-6) {
                        double var16 = (var12 - var6) / (var12 - var14);
                        var19 = var3.field_6014 + (var3.method_23317() - var3.field_6014) * var16;
                        var20 = var3.field_5969 + (var3.method_23321() - var3.field_5969) * var16;
                    }
                    this.pos.set(var19, var6, var20);
                    this.bound = false;
                }
            }
        }
    }
}

