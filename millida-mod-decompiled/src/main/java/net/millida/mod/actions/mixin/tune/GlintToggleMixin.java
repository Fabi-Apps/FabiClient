/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.render.LayerSubmitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LayerSubmitter.class}, remap=false)
public abstract class GlintToggleMixin {
    @Unique
    private static final boolean ANS_VANILLA_GLINT = !"false".equalsIgnoreCase(System.getProperty("ans.vanillaGlint", "true"));

    @Inject(method={"submitGlint"}, at={@At(value="HEAD")}, cancellable=true)
    private static void actions$glintToggle(CallbackInfo var0) {
        if (!ANS_VANILLA_GLINT) {
            var0.cancel();
        }
    }
}

