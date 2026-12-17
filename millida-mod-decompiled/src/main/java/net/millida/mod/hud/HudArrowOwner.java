/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_8046
 */
package net.millida.mod.hud;

import net.minecraft.class_1297;
import net.minecraft.class_8046;

public final class HudArrowOwner {
    private HudArrowOwner() {
    }

    public static String name(class_1297 entity) {
        if (!(entity instanceof class_8046)) {
            return null;
        }
        class_1297 owner = ((class_8046)entity).method_24921();
        return owner == null ? null : owner.method_5477().getString();
    }
}

