/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.molang.MolangContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net/millida/mod/actions/bedrock/EntityRuntime"}, remap=false)
public abstract class FpParticlesOnMixin {
    @Shadow
    @Final
    private EntityBundle bundle;
    @Shadow
    @Final
    private MolangContext ctx;
    @Shadow
    private boolean ui;

    @Inject(method={"particlesOn"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void actions$fp(CallbackInfoReturnable<Boolean> var1) {
        if (!(var1.getReturnValueZ() || "false".equals(System.getProperty("ans.fpParticles", "true")) || this.ui || this.ctx.attachable == null || !this.ctx.attachable.firstPerson() || this.bundle.particles.isEmpty())) {
            var1.setReturnValue((Boolean)((Object)true));
        }
    }
}

