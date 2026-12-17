/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package net.millida.mod.hud;

import net.minecraft.class_310;
import net.minecraft.class_638;

final class HudLightSections {
    private HudLightSections() {
    }

    static void dirty(class_310 client, class_638 level, int x, int y, int z) {
        level.method_62146(x, y, z, x, y, z);
    }
}

