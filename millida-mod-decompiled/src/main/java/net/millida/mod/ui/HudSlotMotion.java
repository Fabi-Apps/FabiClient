/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1661
 *  net.minecraft.class_1703
 *  net.minecraft.class_1735
 *  net.minecraft.class_1799
 *  net.minecraft.class_332
 *  net.minecraft.class_465
 *  net.minecraft.class_481
 */
package net.millida.mod.ui;

import net.millida.core.hud.inventory.SlotMotion;
import net.millida.mod.ui.PoseScale;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_465;
import net.minecraft.class_481;

public final class HudSlotMotion {
    private static Object pushedOn;

    private HudSlotMotion() {
    }

    public static void frame(Object screen, int leftPos, int topPos, int mouseX, int mouseY) {
        long now = System.currentTimeMillis();
        if (!(screen instanceof class_465) || !SlotMotion.wanted(now)) {
            SlotMotion.client().reset();
            return;
        }
        class_1703 menu = ((class_465)screen).method_17577();
        int count = menu.field_7761.size();
        SlotMotion.Frame frame = SlotMotion.buffer(count);
        for (int i = 0; i < count; ++i) {
            class_1735 slot = (class_1735)menu.field_7761.get(i);
            class_1799 stack = slot.method_7677();
            frame.slot(i, slot, slot.field_7873, slot.field_7872, stack.method_7960() ? null : stack.method_7909(), stack.method_7947(), slot.field_7871 instanceof class_1661);
        }
        class_1799 carried = menu.method_34255();
        frame.cursor(carried.method_7960() ? null : carried.method_7909(), carried.method_7947(), mouseX - leftPos, mouseY - topPos);
        frame.flights(!(screen instanceof class_481));
        SlotMotion.observe(screen, frame, now);
    }

    public static void begin(Object graphics, class_1735 slot) {
        float[] pose;
        if (pushedOn != null) {
            if (pushedOn == graphics) {
                PoseScale.pop((class_332)graphics);
            }
            pushedOn = null;
        }
        if ((pose = SlotMotion.client().pose(slot, slot.field_7874, System.currentTimeMillis())) == null) {
            return;
        }
        class_332 drawing = (class_332)graphics;
        float pivotX = SlotMotion.pivot(slot.field_7873);
        float pivotY = SlotMotion.pivot(slot.field_7872);
        PoseScale.push(drawing);
        PoseScale.translate(drawing, pivotX + pose[0], pivotY + pose[1]);
        PoseScale.scale(drawing, pose[2]);
        PoseScale.translate(drawing, -pivotX, -pivotY);
        pushedOn = graphics;
    }

    public static void end(Object graphics) {
        if (pushedOn == graphics) {
            PoseScale.pop((class_332)graphics);
        }
        pushedOn = null;
    }
}

