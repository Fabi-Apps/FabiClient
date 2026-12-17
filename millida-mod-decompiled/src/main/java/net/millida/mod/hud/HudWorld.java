/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_1959$class_1963
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3532
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.WorldLook;
import net.millida.core.hud.modules.impl.world.Weather;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2902;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudWorld {
    static final int SKY_FLASH_TICKS = 2;
    static final double THUNDER_DISTANCE = 96.0;
    static final float THUNDER_VOLUME = 10000.0f;
    private static final class_2338.class_2339 AT = new class_2338.class_2339();

    private HudWorld() {
    }

    public static boolean dayTime(class_638 level, long time) {
        return false;
    }

    public static class_1959.class_1963 precipitation(class_1937 level, class_1959.class_1963 biome) {
        Weather.Sky sky = WorldLook.sky();
        if (sky == null || !sky.falls() || level.method_27983() != class_1937.field_25179) {
            return biome;
        }
        return sky.snows() ? class_1959.class_1963.field_9383 : class_1959.class_1963.field_9382;
    }

    public static int falls(class_638 level, class_746 player) {
        int z;
        if (level.method_27983() != class_1937.field_25179) {
            return 0;
        }
        int x = class_3532.method_15357((double)player.method_23317());
        class_1959.class_1963 biome = level.method_70745((class_2338)AT.method_10103(x, level.method_8624(class_2902.class_2903.field_13197, x, z = class_3532.method_15357((double)player.method_23321())), z));
        return WorldLook.falls(biome == class_1959.class_1963.field_9383 ? 2 : (biome == class_1959.class_1963.field_9382 ? 1 : 0));
    }

    public static void strike(class_638 level, class_746 player) {
        if (level.method_27983() != class_1937.field_25179) {
            return;
        }
        level.method_8509(2);
        double side = WorldLook.strikeSide();
        level.method_8486(player.method_23317() + Math.cos(side) * 96.0, player.method_23318(), player.method_23321() + Math.sin(side) * 96.0, class_3417.field_14865, class_3419.field_15252, 10000.0f, 0.8f + level.method_8409().method_43057() * 0.2f, false);
    }
}

