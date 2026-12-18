/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_4587
 *  org.joml.Matrix3x2fStack
 */
package net.millida.mod.ui;

import java.util.List;
import net.millida.core.hud.tooltip.ContainerGrid;
import net.millida.core.hud.tooltip.TooltipFrame;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_1799;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import org.joml.Matrix3x2fStack;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudTooltipPanel {
    private static final ScreenPaint PAINT = new ScreenPaint();
    private static final float ABOVE_SLOTS = 350.0f;

    private HudTooltipPanel() {
    }

    public static void frame(Object target, class_327 font, int x, int y, int width, int height) {
        if (!(target instanceof class_332)) {
            return;
        }
        TooltipFrame.paint(PAINT.bind((class_332)target, font), x, y, width, height, System.currentTimeMillis());
        PAINT.flush();
    }

    public static void render(Object target, class_327 font, List<class_1799> items, ContainerGrid.Layout layout) {
        if (!(target instanceof class_332)) {
            return;
        }
        class_332 graphics = (class_332)target;
        Object pose = graphics.method_51448();
        if (pose instanceof class_4587) {
            ((class_4587)pose).method_22903();
            ((class_4587)pose).method_46416(0.0f, 0.0f, 350.0f);
        }
        ContainerGrid.frame(PAINT.bind(graphics, font), layout);
        PAINT.flush();
        int slots = Math.min(layout.slots(), items.size());
        for (int slot = 0; slot < slots; ++slot) {
            class_1799 stack = items.get(slot);
            if (stack.method_7960()) continue;
            graphics.method_51427(stack, layout.slotX(slot), layout.slotY(slot));
            graphics.method_51431(font, stack, layout.slotX(slot), layout.slotY(slot));
        }
        if (pose instanceof class_4587) {
            ((class_4587)pose).method_22909();
        }
    }
}

