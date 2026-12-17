/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_156
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import net.minecraft.class_10799;
import net.minecraft.class_156;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class GuiBlit {
    private GuiBlit() {
    }

    public static boolean draw(class_332 graphics, Object texture, int x, int y, int width, int height) {
        if (!(texture instanceof class_2960) || width <= 0 || height <= 0) {
            return false;
        }
        graphics.method_25290(class_10799.field_56883, (class_2960)texture, x, y, 0.0f, 0.0f, width, height, width, height);
        return true;
    }

    public static boolean drawTinted(class_332 graphics, Object texture, int x, int y, int width, int height, int argb) {
        if (!(texture instanceof class_2960) || width <= 0 || height <= 0) {
            return false;
        }
        graphics.method_25291(class_10799.field_56883, (class_2960)texture, x, y, 0.0f, 0.0f, width, height, width, height, argb);
        return true;
    }

    public static boolean drawRegion(class_332 graphics, Object texture, int x, int y, int width, int height, int textureWidth, int textureHeight, int u, int v, int regionWidth, int regionHeight, int argb) {
        if (!(texture instanceof class_2960) || width <= 0 || height <= 0 || regionWidth <= 0 || regionHeight <= 0) {
            return false;
        }
        graphics.method_25293(class_10799.field_56883, (class_2960)texture, x, y, (float)u, (float)v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, argb);
        return true;
    }

    public static void open(String url) {
        class_156.method_668().method_670(url);
    }
}

