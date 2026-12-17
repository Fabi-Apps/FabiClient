/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  net.minecraft.class_761
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBodyView;
import net.minecraft.class_4184;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_761.class})
public abstract class HudBodyLevelMixin {
    @Redirect(method={"method_72917"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4184;method_19333()Z"), require=0)
    private boolean millida$admit(class_4184 camera) {
        return HudBodyView.admit(camera.method_19333());
    }

    @Inject(method={"method_72916"}, at={@At(value="HEAD")}, require=0)
    private void millida$enter(CallbackInfo info) {
        HudBodyView.level(true);
    }

    @Inject(method={"method_72916"}, at={@At(value="RETURN")}, require=0)
    private void millida$leave(CallbackInfo info) {
        HudBodyView.level(false);
    }
}

