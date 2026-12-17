/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_266
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.modules.impl.hud.ScoreboardLook;
import net.millida.mod.ui.HudSidebarPaint;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class})
public abstract class HudSidebarLookMixin {
    private static final String FILL = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V";
    private static final String TEXT = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V";
    private static boolean millida$moved;
    private static boolean millida$started;

    @Inject(method={"method_1757"}, at={@At(value="HEAD")}, require=0)
    private void millida$sidebarStart(class_332 graphics, class_266 objective, CallbackInfo info) {
        millida$moved = HudSidebarPaint.start(graphics);
        millida$started = true;
    }

    @Inject(method={"method_1757"}, at={@At(value="RETURN")}, require=0)
    private void millida$sidebarEnd(class_332 graphics, class_266 objective, CallbackInfo info) {
        if (millida$started) {
            HudSidebarPaint.finish(graphics, millida$moved);
        }
        millida$moved = false;
        millida$started = false;
    }

    @ModifyArg(method={"method_1757"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_25294(IIIII)V"), index=4, require=0)
    private int millida$sidebarFill(int left, int top, int right, int bottom, int argb) {
        return ScoreboardLook.fill(left, top, right, bottom, argb);
    }

    @ModifyArg(method={"method_1757"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)V", ordinal=2), index=1, require=0)
    private class_2561 millida$sidebarScore(class_2561 score) {
        return HudSidebarPaint.score(score);
    }

    @ModifyArg(method={"method_1757"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)V"), index=5, require=0)
    private boolean millida$sidebarShadow(boolean shadow) {
        return ScoreboardLook.shadow(shadow);
    }
}

