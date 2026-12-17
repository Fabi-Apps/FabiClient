/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_10538
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.client;

import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.mob.player.ExpressionSkins;
import net.minecraft.class_1011;
import net.minecraft.class_10538;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_10538.class})
public abstract class SkinTextureDownloaderMixin {
    @Inject(method={"method_65863"}, at={@At(value="HEAD")})
    private static void actions$captureExpressionTexels(class_1011 image, String url, CallbackInfoReturnable<class_1011> cir) {
        if (!ActionsSwitch.live()) {
            return;
        }
        ExpressionSkins.captureOriginal(image, url);
    }

    @Inject(method={"method_65863"}, at={@At(value="RETURN")})
    private static void actions$restoreExpressionTexels(class_1011 image, String url, CallbackInfoReturnable<class_1011> cir) {
        if (!ActionsSwitch.live()) {
            return;
        }
        ExpressionSkins.restore((class_1011)cir.getReturnValue(), url);
    }
}

