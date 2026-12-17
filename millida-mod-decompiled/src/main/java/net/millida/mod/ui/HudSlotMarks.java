/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1661
 *  net.minecraft.class_1735
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import net.millida.core.hud.play.NewItemMarks;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_1661;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class HudSlotMarks {
    private static final ScreenPaint PAINT = new ScreenPaint();

    private HudSlotMarks() {
    }

    public static void draw(Object graphics, class_1735 slot, boolean hovered) {
        class_310 client = class_310.method_1551();
        class_1799 stack = slot.method_7677();
        if (client.field_1724 == null || stack.method_7960()) {
            return;
        }
        class_1661 inventory = client.field_1724.method_31548();
        if (slot.field_7871 != inventory) {
            return;
        }
        int index = HudSlotMarks.index(inventory, stack);
        if (index < 0 || !NewItemMarks.shows(index, hovered)) {
            return;
        }
        NewItemMarks.paint(PAINT.bind((class_332)graphics, client.field_1772), slot.field_7873, slot.field_7872, System.currentTimeMillis());
        PAINT.flush();
    }

    private static int index(class_1661 inventory, class_1799 stack) {
        for (int i = 0; i < 36; ++i) {
            if (inventory.method_5438(i) != stack) continue;
            return i;
        }
        return -1;
    }
}

