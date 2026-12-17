/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.RenderKind;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.render.LayerSubmitter;
import net.millida.mod.actions.tune.PassKind;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={LayerSubmitter.class}, remap=false)
public abstract class TrimLayerMixin {
    @Unique
    private static final boolean ANS_ON = !"false".equals(System.getProperty("ans.trimOnTop", "true"));

    @Redirect(method={"submitPass(Lsoftware/bernie/geckolib/renderer/base/RenderPassInfo;Lnet/minecraft/class_11785;Lnet/millida/mod/actions/bedrock/FrameResult;Lnet/millida/mod/actions/bedrock/RenderLayer;Lsoftware/bernie/geckolib/cache/model/BakedGeoModel;Lnet/millida/mod/actions/render/LayerSubmitter$Pass;Lnet/millida/mod/actions/bedrock/RenderKind;Lnet/minecraft/class_2960;ZIIIZLnet/millida/mod/actions/render/LayerSubmitter$ModelDrawer;)V"}, at=@At(value="INVOKE", target="Lcom/ans/client/bedrock/RenderKind;renderType(Lnet/minecraft/class_2960;FF)Lnet/minecraft/class_1921;"), require=0)
    private static class_1921 actions$trim(RenderKind var0, class_2960 var1, float var2, float var3) {
        PassKind.last = var0;
        return ANS_ON && var1 != null && "ans".equals(var1.method_12836()) && var1.method_12832().startsWith("derived/trim/") ? Mc.cutoutZOffset(var1) : var0.renderType(var1, var2, var3);
    }
}

