/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_2561
 *  net.minecraft.class_266
 *  net.minecraft.class_310
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_746
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.HudMotion;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_746;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class})
public abstract class HudAnimGuiMixin {
    private static final String BLIT_SPRITE = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite";
    private static final String PUSH = "Lorg/joml/Matrix3x2fStack;pushMatrix()Lorg/joml/Matrix3x2fStack;";
    private static boolean millida$selection;
    private static boolean millida$slot;
    private static boolean millida$scoreboard;
    private static boolean millida$chat;

    @Inject(method={"method_1759"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiGraphics;blitSprite", ordinal=1)}, require=0)
    private void millida$selectionStart(class_332 graphics, class_9779 delta, CallbackInfo info) {
        class_746 player = class_310.method_1551().field_1724;
        if (player == null) {
            return;
        }
        int selected = player.method_31548().method_67532();
        millida$selection = HudMotion.shift(graphics, (GameMotion.hotbarSlot(selected) - (float)selected) * 20.0f, 0.0f);
    }

    @Inject(method={"method_1759"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiGraphics;blitSprite", ordinal=1, shift=At.Shift.AFTER)}, require=0)
    private void millida$selectionEnd(class_332 graphics, class_9779 delta, CallbackInfo info) {
        HudMotion.pop(graphics, millida$selection);
        millida$selection = false;
    }

    @Inject(method={"method_1762"}, at={@At(value="HEAD")}, require=0)
    private void millida$slotStart(class_332 graphics, int x, int y, class_9779 delta, class_1657 player, class_1799 stack, int seed, CallbackInfo info) {
        millida$slot = HudMotion.shift(graphics, 0.0f, GameMotion.itemLift(seed - 1));
    }

    @Inject(method={"method_1762"}, at={@At(value="RETURN")}, require=0)
    private void millida$slotEnd(class_332 graphics, int x, int y, class_9779 delta, class_1657 player, class_1799 stack, int seed, CallbackInfo info) {
        HudMotion.pop(graphics, millida$slot);
        millida$slot = false;
    }

    @Inject(method={"method_34004"}, at={@At(value="HEAD")}, require=0)
    private void millida$title(class_2561 title, CallbackInfo info) {
        GameMotion.titleShown();
    }

    @Inject(method={"method_55801"}, at={@At(value="INVOKE", target="Lorg/joml/Matrix3x2fStack;pushMatrix()Lorg/joml/Matrix3x2fStack;", ordinal=1)}, require=0)
    private void millida$titleScale(class_332 graphics, class_9779 delta, CallbackInfo info) {
        float scale = GameMotion.titleScale();
        if (scale != 1.0f) {
            graphics.method_51448().scale(scale, scale);
        }
    }

    @Inject(method={"method_1757"}, at={@At(value="HEAD")}, require=0)
    private void millida$scoreboardStart(class_332 graphics, class_266 objective, CallbackInfo info) {
        millida$scoreboard = !HudHooks.active("scoreboard") && HudMotion.shift(graphics, GameMotion.scoreboardOffset(objective), 0.0f);
    }

    @Inject(method={"method_1757"}, at={@At(value="RETURN")}, require=0)
    private void millida$scoreboardEnd(class_332 graphics, class_266 objective, CallbackInfo info) {
        HudMotion.pop(graphics, millida$scoreboard);
        millida$scoreboard = false;
    }

    @Inject(method={"method_55802"}, at={@At(value="HEAD")}, require=0)
    private void millida$chatStart(class_332 graphics, class_9779 delta, CallbackInfo info) {
        millida$chat = HudMotion.shift(graphics, 0.0f, GameMotion.chatOffset());
    }

    @Inject(method={"method_55802"}, at={@At(value="RETURN")}, require=0)
    private void millida$chatEnd(class_332 graphics, class_9779 delta, CallbackInfo info) {
        HudMotion.pop(graphics, millida$chat);
        millida$chat = false;
    }
}

