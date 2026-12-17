/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.NameTagLook;
import net.minecraft.class_4587;

public final class HudNameStyle {
    private static boolean styled;
    private static boolean upper;
    private static double distance;
    private static int lines;
    private static boolean block;

    private HudNameStyle() {
    }

    public static void player(double distanceSq) {
        block = true;
        distance = distanceSq;
        lines = 0;
    }

    public static void playerDone() {
        block = false;
        styled = false;
    }

    public static void line() {
        HudNameStyle.line(block, distance);
    }

    public static void line(boolean ofPlayer, double distanceSq) {
        HudNameStyle.line(ofPlayer, distanceSq, block && ++lines == 2);
    }

    public static void line(boolean ofPlayer, double distanceSq, boolean upperLine) {
        styled = ofPlayer && NameTagLook.active();
        distance = distanceSq;
        upper = upperLine;
    }

    public static boolean styled() {
        return styled;
    }

    public static void scale(class_4587 pose) {
        if (!styled) {
            return;
        }
        float scale = NameTagLook.scale(distance);
        if (scale == 1.0f) {
            return;
        }
        pose.method_22905(scale, scale, scale);
        pose.method_22904(0.0, (double)NameTagLook.shift(scale, upper), 0.0);
    }

    public static float opacity(float vanilla) {
        return styled ? NameTagLook.opacity(vanilla) : vanilla;
    }

    public static int plate(int vanilla) {
        return styled ? (int)(NameTagLook.opacity(0.0f) * 255.0f) << 24 : vanilla;
    }

    public static boolean shadow(boolean vanilla) {
        return styled ? NameTagLook.shadow() : vanilla;
    }
}

