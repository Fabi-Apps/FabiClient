/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_4588
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudGlowPass;
import net.minecraft.class_1921;
import net.minecraft.class_4588;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/minecraft/class_4618"})
public abstract class HudGlowBufferMixin {
    @Shadow
    private int field_61740;

    @Inject(method={"method_73477"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$glow(class_1921 type, CallbackInfoReturnable<class_4588> info) {
        Object glow;
        if (this.field_61740 == 0x1FFFFFF && (glow = HudGlowPass.buffer(type)) != null) {
            info.setReturnValue((class_4588)((Object)((class_4588)glow)));
        }
    }

    @Inject(method={"method_23285"}, at={@At(value="HEAD")}, require=0)
    private void millida$flush(CallbackInfo info) {
        HudGlowPass.flush();
    }
}

