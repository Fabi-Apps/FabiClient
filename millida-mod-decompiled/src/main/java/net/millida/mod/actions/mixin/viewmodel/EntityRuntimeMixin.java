/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.sugar.Local
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.cache.animation.Animation
 */
package net.millida.mod.actions.mixin.viewmodel;

import com.llamalad7.mixinextras.sugar.Local;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.viewmodel.config.ConfigManager;
import net.millida.mod.actions.viewmodel.config.ViewmodelConfig;
import net.millida.mod.actions.viewmodel.render.ArmPoseDelta;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.cache.animation.Animation;

@Mixin(value={EntityRuntime.class}, remap=false)
public abstract class EntityRuntimeMixin {
    @Shadow
    @Final
    private String mobId;
    @Shadow
    @Final
    private MolangContext ctx;
    @Shadow
    private MobPose pose;
    @Shadow
    private boolean firstPerson;
    @Shadow
    private boolean ui;
    @Unique
    private static boolean ansViewmodel$hookLogged;
    @Unique
    private static boolean ansViewmodel$missingArmLogged;

    @Unique
    private boolean ansViewmodel$isLocalFirstPerson() {
        return this.firstPerson && !this.ui && this.ctx.attachable == null && "player".equals(this.mobId);
    }

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void ansViewmodel$beginFrame(CallbackInfoReturnable<FrameResult> cir) {
        if (this.ansViewmodel$isLocalFirstPerson()) {
            ArmPoseDelta.beginFrame();
        }
    }

    @Inject(method={"sample"}, at={@At(value="TAIL")})
    private void ansViewmodel$afterSample(CallbackInfo ci, @Local(argsOnly=true) float weight, @Local(ordinal=0) Animation animation) {
        if (this.ansViewmodel$isLocalFirstPerson() && animation != null && "animation.player.first_person_empty_hand".equals(animation.name())) {
            ViewmodelConfig config;
            if (!ansViewmodel$hookLogged) {
                ansViewmodel$hookLogged = true;
                ActionsCommon.LOGGER.info("[ans_viewmodel] First-person base pose hook active ({} sampled, weight {})", (Object)animation.name(), (Object)Float.valueOf(weight));
            }
            if ((config = ConfigManager.get()).active() && weight != 0.0f && Float.isFinite(weight)) {
                for (int arm = 0; arm < ArmPoseDelta.ARM_BONES.length; ++arm) {
                    float[] values = this.pose.get(ArmPoseDelta.ARM_BONES[arm]);
                    if (values == null) {
                        if (ansViewmodel$missingArmLogged) continue;
                        ansViewmodel$missingArmLogged = true;
                        ActionsCommon.LOGGER.warn("[ans_viewmodel] '{}' was not posed by {}; that arm cannot be adjusted", (Object)ArmPoseDelta.ARM_BONES[arm], (Object)animation.name());
                        continue;
                    }
                    ArmPoseDelta.apply(config, arm, values, weight);
                }
            }
        }
    }
}

