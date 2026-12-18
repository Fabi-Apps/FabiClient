/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_355
 *  net.minecraft.class_640
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudStreamerText;
import net.minecraft.class_2561;
import net.minecraft.class_355;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_355.class})
public abstract class HudStreamerTabMixin {
    @Inject(method={"method_1918"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$streamerName(class_640 info, CallbackInfoReturnable<class_2561> cir) {
        class_2561 name = (class_2561)cir.getReturnValue();
        class_2561 masked = HudStreamerText.tab(name);
        if (masked != name) {
            cir.setReturnValue((class_2561)((Object)masked));
        }
    }

    @ModifyVariable(method={"method_1925"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_2561 millida$streamerHeader(class_2561 header) {
        return HudStreamerText.tab(header);
    }

    @ModifyVariable(method={"method_1924"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_2561 millida$streamerFooter(class_2561 footer) {
        return HudStreamerText.tab(footer);
    }
}

