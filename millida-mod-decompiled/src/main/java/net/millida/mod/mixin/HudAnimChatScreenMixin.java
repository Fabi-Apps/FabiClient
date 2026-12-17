/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_408
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.HudMotion;
import net.minecraft.class_332;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_408.class})
public abstract class HudAnimChatScreenMixin {
    private static final String FILL = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V";
    private static boolean millida$pushed;

    @Inject(method={"method_25394"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_332;method_25294(IIIII)V", ordinal=0)}, require=0)
    private void millida$start(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        HudAnimChatScreenMixin self = this;
        millida$pushed = HudMotion.shift(graphics, 0.0f, GameMotion.chatOpenOffset(self) + GameMotion.chatOffset());
    }

    @Inject(method={"method_25394"}, at={@At(value="RETURN")}, require=0)
    private void millida$end(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        HudMotion.pop(graphics, millida$pushed);
        millida$pushed = false;
    }
}

