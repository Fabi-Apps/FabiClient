/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import net.millida.mod.compat.Compat;
import net.minecraft.class_10799;
import net.minecraft.class_332;

final class HudEffectSprite {
    private HudEffectSprite() {
    }

    static boolean draw(class_332 graphics, String effectId, int x, int y, int size) {
        graphics.method_52706(class_10799.field_56883, Compat.id("minecraft", "mob_effect/" + effectId), x, y, size, size);
        return true;
    }
}

