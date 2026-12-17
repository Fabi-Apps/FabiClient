/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_3620
 *  net.minecraft.class_638
 */
package net.millida.mod.hud;

import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3620;
import net.minecraft.class_638;

final class HudFoliage {
    private HudFoliage() {
    }

    static int own(class_2680 state, class_638 level, class_2338 at) {
        class_3620 map = state.method_26205((class_1922)level, at);
        return map == class_3620.field_16004 ? 0 : map.field_16011;
    }

    static String biome(class_638 level, class_2338 at) {
        return level.method_23753(at).method_55840();
    }
}

