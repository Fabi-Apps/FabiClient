/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  software.bernie.geckolib.animation.AnimationProcessor
 *  software.bernie.geckolib.animation.object.EasingType
 *  software.bernie.geckolib.animation.state.AnimationPoint
 *  software.bernie.geckolib.animation.state.AnimationPoint$Axis
 *  software.bernie.geckolib.animation.state.AnimationPoint$Transform
 *  software.bernie.geckolib.animation.state.BoneSnapshot
 *  software.bernie.geckolib.animation.state.ControllerState
 *  software.bernie.geckolib.cache.animation.Keyframe
 */
package net.millida.mod.actions.mixin.tune;

import java.lang.reflect.Field;
import java.util.Set;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.bedrock.EntityRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animation.AnimationProcessor;
import software.bernie.geckolib.animation.object.EasingType;
import software.bernie.geckolib.animation.state.AnimationPoint;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.animation.state.ControllerState;
import software.bernie.geckolib.cache.animation.Keyframe;

@Mixin(value={EntityRuntime.class}, remap=false)
public abstract class KeyframeStartMixin {
    @Unique
    private static final Set<String> ANS_SHORT = Set.of(System.getProperty("ans.shortestBlendAnims", "evrjlf,fpsgkf,cslzxk,kedqbe").split(","));
    @Unique
    private static boolean actions$wrap;
    @Unique
    private static Field actions$defField;

    @Inject(method={"sample"}, at={@At(value="HEAD")}, require=0)
    private void actions$sampleHead(@Coerce Object var1, float var2, CallbackInfo var3) {
        actions$wrap = false;
        if (!(var2 >= 0.999f) && var1 != null) {
            try {
                Object object;
                if (actions$defField == null) {
                    actions$defField = var1.getClass().getDeclaredField("def");
                    actions$defField.setAccessible(true);
                }
                if ((object = actions$defField.get(var1)) instanceof EntityBundle.AnimationDef) {
                    EntityBundle.AnimationDef var5 = (EntityBundle.AnimationDef)object;
                    actions$wrap = ANS_SHORT.contains(var5.key());
                }
            }
            catch (ReflectiveOperationException | RuntimeException var6) {
                actions$wrap = false;
            }
        }
    }

    @Unique
    private static float actions$wrapAngle(float var0) {
        double var1 = Math.PI * 2;
        while ((double)var0 > Math.PI) {
            var0 -= (float)var1;
        }
        while ((double)var0 <= -Math.PI) {
            var0 += (float)var1;
        }
        return var0;
    }

    @Redirect(method={"sample"}, at=@At(value="INVOKE", target="Lcom/geckolib/animation/AnimationProcessor;findAnimationPointValue(Lcom/geckolib/animation/state/BoneSnapshot;Lcom/geckolib/animation/state/ControllerState;Lcom/geckolib/animation/state/AnimationPoint;Lcom/geckolib/animation/state/AnimationPoint;ILcom/geckolib/animation/state/AnimationPoint$Transform;Lcom/geckolib/animation/state/AnimationPoint$Axis;Lcom/geckolib/animation/object/EasingType;)F"))
    private float ansFix$holdFirstKeyframe(BoneSnapshot var1, ControllerState var2, AnimationPoint var3, AnimationPoint var4, int var5, AnimationPoint.Transform var6, AnimationPoint.Axis var7, EasingType var8) {
        Keyframe var10;
        int var9;
        if (var2.transitionTime() < 0.0 && (var9 = var3.keyFramePoints()[var5][var6.index][var7.index]) == -1 && (var10 = var3.getCurrentKeyframe(var5, var6, var7)) != null) {
            float var11 = (float)var10.endValue().get(var2);
            return actions$wrap && var6 == AnimationPoint.Transform.ROTATION ? KeyframeStartMixin.actions$wrapAngle(var11) : var11;
        }
        float var12 = AnimationProcessor.findAnimationPointValue((BoneSnapshot)var1, (ControllerState)var2, (AnimationPoint)var3, (AnimationPoint)var4, (int)var5, (AnimationPoint.Transform)var6, (AnimationPoint.Axis)var7, (EasingType)var8);
        return actions$wrap && var6 == AnimationPoint.Transform.ROTATION ? KeyframeStartMixin.actions$wrapAngle(var12) : var12;
    }
}

