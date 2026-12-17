/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.molang.MolangVars;
import net.millida.mod.actions.tune.SwingTracker;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@Mixin(value={EntityRuntime.class}, remap=false)
public abstract class SwingTimeMixin {
    @Unique
    private static int actions$slot = -1;
    @Shadow
    @Final
    private MolangScope vars;

    @Inject(method={"tick"}, at={@At(value="INVOKE", target="Lcom/ans/client/molang/EngineVariables;apply(Lnet/minecraft/class_1297;FLcom/ans/client/molang/MolangScope;)V", shift=At.Shift.AFTER)})
    private void actions$swingTime(class_1297 var1, float var2, GeoRenderState var3, CallbackInfoReturnable<FrameResult> var4) {
        class_1309 var5;
        class_1299 var6;
        if (var1 instanceof class_1309 && (var6 = (var5 = (class_1309)var1).method_5864()) != EntityTypes.HOGLIN && var6 != EntityTypes.ZOGLIN && var6 != EntityTypes.CREAKING && var6 != EntityTypes.WARDEN) {
            double var7;
            if (actions$slot < 0) {
                actions$slot = MolangVars.id("attack_time");
            }
            if ((var7 = SwingTracker.attackTime(var5, var2)) >= 0.0) {
                this.vars.set(actions$slot, var7);
            } else if (this.vars.getNum(actions$slot) >= 0.9999) {
                this.vars.set(actions$slot, 0.0);
            }
        }
    }
}

