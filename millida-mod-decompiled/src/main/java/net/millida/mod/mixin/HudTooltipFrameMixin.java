/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_8002
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudTooltips;
import net.minecraft.class_8002;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_8002.class})
public abstract class HudTooltipFrameMixin {
    @Inject(method={"method_47946", "extractTooltipBackground"}, at={@At(value="TAIL")}, require=0)
    private static void millida$frame(@Coerce Object graphics, int x, int y, int width, int height, @Coerce Object style, CallbackInfo info) {
        HudTooltips.frame(graphics, x, y, width, height);
    }
}

