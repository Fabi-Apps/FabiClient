/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1560
 *  net.minecraft.class_2680
 */
package net.millida.mod.actions.compat;

import net.minecraft.class_1297;
import net.minecraft.class_1560;
import net.minecraft.class_2680;

public final class Mobs {
    private Mobs() {
    }

    public static class_2680 carriedBlock(class_1297 entity) {
        class_2680 class_26802;
        if (entity instanceof class_1560) {
            class_1560 enderman = (class_1560)entity;
            class_26802 = enderman.method_7027();
        } else {
            class_26802 = null;
        }
        return class_26802;
    }
}

