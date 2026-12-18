/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_268
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudStreamerText;
import net.minecraft.class_2561;
import net.minecraft.class_268;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_268.class})
public abstract class HudStreamerTeamMixin {
    @Inject(method={"method_1142"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private static void millida$streamerLine(CallbackInfoReturnable<class_2561> cir) {
        class_2561 line = (class_2561)cir.getReturnValue();
        class_2561 masked = HudStreamerText.sidebarLine(line);
        if (masked != line) {
            cir.setReturnValue((class_2561)((Object)masked));
        }
    }
}

