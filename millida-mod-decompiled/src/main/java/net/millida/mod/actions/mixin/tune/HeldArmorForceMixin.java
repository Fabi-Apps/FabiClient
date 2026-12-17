/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.tune.HeldArmorForce;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@Mixin(value={EntityRuntime.class}, remap=false)
public abstract class HeldArmorForceMixin {
    @Shadow
    @Final
    private String mobId;
    @Shadow
    @Final
    private MolangScope vars;
    @Shadow
    private boolean ui;
    @Shadow
    private boolean firstPerson;

    @Inject(method={"tick"}, at={@At(value="INVOKE", target="Lcom/ans/client/bedrock/EntityRuntime;execScript(Ljava/util/List;Lcom/ans/client/molang/MolangContext;)V", ordinal=1, shift=At.Shift.AFTER)}, require=0)
    private void actions$heldArmor(class_1297 var1, float var2, GeoRenderState var3, CallbackInfoReturnable<FrameResult> var4) {
        if (!this.ui && "player".equals(this.mobId) && var1 instanceof class_1657) {
            class_1657 var5 = (class_1657)var1;
            HeldArmorForce.apply(this.vars, var5.method_6047(), this.firstPerson);
        }
    }
}

