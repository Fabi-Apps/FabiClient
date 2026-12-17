/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11785
 *  net.minecraft.class_1921
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.render.BedrockTextures;
import net.millida.mod.actions.render.LayerSubmitter;
import net.minecraft.class_11785;
import net.minecraft.class_1921;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@Mixin(value={LayerSubmitter.class}, remap=false)
public abstract class GlintCutoutMixin {
    @Unique
    private static final boolean ANS_ON = !"false".equals(System.getProperty("ans.glintCutout", "false"));

    @Redirect(method={"submitGlint"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_12249;patternedShieldGlint()Lnet/minecraft/class_1921;"), require=0)
    private static class_1921 actions$glint(RenderPassInfo<?> var0, class_11785 var1, FrameResult var2, RenderLayer var3, BakedGeoModel var4, int var5, LayerSubmitter.ModelDrawer var6) {
        return ANS_ON && var3.changeColor() >>> 24 == 0 ? Gfx.armorGlint(BedrockTextures.resolve(var3.texture())) : Gfx.shieldGlint();
    }
}

