/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_332
 *  net.minecraft.class_5498
 */
package net.millida.mod.hud;

import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_332;
import net.minecraft.class_5498;

public final class HudMotion {
    private HudMotion() {
    }

    public static int view() {
        class_5498 type = class_310.method_1551().field_1690.method_31044();
        return type.method_31034() ? 0 : (type.method_31035() ? 2 : 1);
    }

    public static float chatLine() {
        class_315 options = class_310.method_1551().field_1690;
        int line = (int)(9.0 * ((Double)options.method_42546().method_41753() + 1.0));
        return (float)((double)line * (Double)options.method_42554().method_41753());
    }

    public static boolean shift(class_332 graphics, float dx, float dy) {
        if (Math.abs(dx) < 0.01f && Math.abs(dy) < 0.01f) {
            return false;
        }
        graphics.method_51448().pushMatrix();
        graphics.method_51448().translate(dx, dy);
        return true;
    }

    public static boolean pose(class_332 graphics, float pivotX, float pivotY, float[] pose) {
        if (pose == null) {
            return false;
        }
        graphics.method_51448().pushMatrix();
        graphics.method_51448().translate(pivotX, pivotY + pose[1]);
        graphics.method_51448().scale(pose[0], pose[0]);
        graphics.method_51448().translate(-pivotX, -pivotY);
        return true;
    }

    public static void pop(class_332 graphics, boolean pushed) {
        if (pushed) {
            graphics.method_51448().popMatrix();
        }
    }
}

