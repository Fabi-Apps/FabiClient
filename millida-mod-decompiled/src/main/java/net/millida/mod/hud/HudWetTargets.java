/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_4588
 *  net.minecraft.class_6367
 */
package net.millida.mod.hud;

import net.minecraft.class_1921;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_4588;
import net.minecraft.class_6367;

public final class HudWetTargets {
    public static final boolean SUPPORTED = true;

    private HudWetTargets() {
    }

    public static class_276 translucent(class_310 client) {
        return client.field_1769.method_29360();
    }

    public static class_276 depth(String name, int width, int height) {
        return new class_6367(name, width, height, true);
    }

    public static class_4588 buffer(class_310 client, class_1921 type) {
        return client.method_22940().method_23000().method_73477(type);
    }
}

