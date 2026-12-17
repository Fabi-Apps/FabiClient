/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.ArmorTint;
import net.minecraft.class_10055;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class HudArmorColor {
    private static int tint;

    private HudArmorColor() {
    }

    public static void begin(Object state, class_1304 slot, class_1799 stack) {
        tint = 0;
        if (!(state instanceof class_10055) || slot == null) {
            return;
        }
        class_746 player = class_310.method_1551().field_1724;
        boolean self = player != null && ((class_10055)state).field_53528 == player.method_5628();
        tint = ArmorTint.color(self, HudArmorColor.index(slot), HudArmorColor.left(stack), System.currentTimeMillis());
    }

    public static float left(class_1799 stack) {
        return stack == null || !stack.method_7963() ? -1.0f : ArmorTint.left(stack.method_7936(), stack.method_7919());
    }

    public static void end() {
        tint = 0;
    }

    public static int apply(int color) {
        return tint == 0 || color == 0 ? color : tint;
    }

    private static int index(class_1304 slot) {
        switch (slot) {
            case field_6169: {
                return 0;
            }
            case field_6174: {
                return 1;
            }
            case field_6172: {
                return 2;
            }
        }
        return 3;
    }
}

