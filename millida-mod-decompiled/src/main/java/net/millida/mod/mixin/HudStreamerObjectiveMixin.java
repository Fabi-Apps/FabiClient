/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_266
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudStreamerText;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_266.class})
public abstract class HudStreamerObjectiveMixin {
    @Inject(method={"method_1114"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$streamerTitle(CallbackInfoReturnable<class_2561> cir) {
        class_2561 title = (class_2561)cir.getReturnValue();
        class_2561 masked = HudStreamerText.sidebarLine(title);
        if (masked != title) {
            cir.setReturnValue((class_2561)((Object)masked));
        }
    }
}

