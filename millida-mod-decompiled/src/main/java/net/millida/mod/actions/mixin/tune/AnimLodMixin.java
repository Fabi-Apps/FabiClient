/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@Mixin(value={EntityRuntime.class}, remap=false)
public abstract class AnimLodMixin {
    @Unique
    private static final boolean ANS_LOD = !"false".equalsIgnoreCase(System.getProperty("ans.lod", "true"));
    @Unique
    private static final double D1 = 576.0;
    @Unique
    private static final double D2 = 2304.0;
    @Unique
    private static final double D3 = 6400.0;
    @Shadow
    private boolean firstPerson;
    @Shadow
    private boolean ui;
    @Unique
    private FrameResult ansLod$last;
    @Unique
    private class_1297 ansLod$entity;
    @Unique
    private int ansLod$skipped;

    @Inject(method={"tick"}, at={@At(value="HEAD")}, cancellable=true)
    private void ansLod$maybeSkip(class_1297 var1, float var2, GeoRenderState var3, CallbackInfoReturnable<FrameResult> var4) {
        class_1297 var5;
        if (ANS_LOD && !this.firstPerson && !this.ui && !(var1 instanceof class_1657) && this.ansLod$last != null && this.ansLod$entity == var1 && (var5 = class_310.method_1551().method_1560()) != null) {
            int var8;
            double var6 = var1.method_5858(var5);
            int n = var6 < 576.0 ? 1 : (var6 < 2304.0 ? 2 : (var8 = var6 < 6400.0 ? 3 : 4));
            if (++this.ansLod$skipped < var8) {
                var4.setReturnValue((FrameResult)((Object)this.ansLod$last));
            } else {
                this.ansLod$skipped = 0;
            }
        }
    }

    @Inject(method={"tick"}, at={@At(value="RETURN")})
    private void ansLod$remember(class_1297 var1, float var2, GeoRenderState var3, CallbackInfoReturnable<FrameResult> var4) {
        if (this.ansLod$last != var4.getReturnValue()) {
            this.ansLod$last = (FrameResult)var4.getReturnValue();
            this.ansLod$entity = var1;
            this.ansLod$skipped = 0;
        }
    }
}

