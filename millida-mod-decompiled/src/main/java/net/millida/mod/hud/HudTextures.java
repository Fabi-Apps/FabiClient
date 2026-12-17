/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class HudTextures {
    private static final AtomicInteger NEXT = new AtomicInteger();
    private static final Map<class_2960, class_1043> UPLOADED = new ConcurrentHashMap<class_2960, class_1043>();

    private HudTextures() {
    }

    public static class_2960 upload(int width, int height, int[] argb) {
        HudTextures.checkPixels(width, height, argb);
        class_1011 image = new class_1011(width, height, false);
        try {
            HudTextures.fillPixels(image, width, height, argb);
            class_2960 id = class_2960.method_60655((String)"millida", (String)("ui/" + NEXT.incrementAndGet()));
            class_1043 texture = new class_1043(() -> ((class_2960)id).toString(), image);
            class_310.method_1551().method_1531().method_4616(id, (class_1044)texture);
            UPLOADED.put(id, texture);
            return id;
        }
        catch (RuntimeException failed) {
            image.close();
            throw failed;
        }
    }

    public static boolean update(Object id, int width, int height, int[] argb) {
        class_1011 image;
        HudTextures.checkPixels(width, height, argb);
        class_1043 texture = id instanceof class_2960 ? UPLOADED.get(id) : null;
        class_1011 class_10112 = image = texture == null ? null : texture.method_4525();
        if (image == null || image.method_4307() != width || image.method_4323() != height) {
            return false;
        }
        HudTextures.fillPixels(image, width, height, argb);
        texture.method_4524();
        return true;
    }

    static class_1043 texture(class_2960 id) {
        return UPLOADED.get(id);
    }

    static void forget(class_2960 id) {
        UPLOADED.remove(id);
        class_310.method_1551().method_1531().method_4615(id);
    }

    private static void checkPixels(int width, int height, int[] argb) {
        if (width <= 0 || height <= 0 || argb == null || argb.length < width * height) {
            throw new IllegalArgumentException("HUD texture " + width + "x" + height + " has too few pixels");
        }
    }

    private static void fillPixels(class_1011 image, int width, int height, int[] argb) {
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                image.method_61941(x, y, argb[y * width + x]);
            }
        }
    }
}

