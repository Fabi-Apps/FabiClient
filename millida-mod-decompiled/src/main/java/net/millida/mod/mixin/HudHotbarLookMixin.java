/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_327
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.HudSlotLook;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_327;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class})
public abstract class HudHotbarLookMixin {
    private static final String LEVEL = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderExperienceLevel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V";

    @Inject(method={"method_1762"}, at={@At(value="HEAD")}, require=0)
    private void millida$slotBehind(class_332 graphics, int x, int y, class_9779 delta, class_1657 player, class_1799 stack, int seed, CallbackInfo info) {
        HudSlotLook.hotbarBehind(graphics, x, y, stack);
    }

    @Inject(method={"method_1762"}, at={@At(value="RETURN")}, require=0)
    private void millida$slotOver(class_332 graphics, int x, int y, class_9779 delta, class_1657 player, class_1799 stack, int seed, CallbackInfo info) {
        HudSlotLook.hotbarOver(graphics, x, y, seed);
    }

    @Redirect(method={"method_55805"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11223;method_70866(Lnet/minecraft/class_332;Lnet/minecraft/class_327;I)V"), require=0)
    private void millida$level(class_332 graphics, class_327 font, int level) {
        HudSlotLook.xpLevel(graphics, font, level);
    }
}

