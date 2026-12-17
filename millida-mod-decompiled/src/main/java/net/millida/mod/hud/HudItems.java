/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1541
 *  net.minecraft.class_1799
 *  net.minecraft.class_4174
 *  net.minecraft.class_640
 *  net.minecraft.class_746
 *  net.minecraft.class_8685
 *  net.minecraft.class_9334
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudSnapshot;
import net.minecraft.class_1541;
import net.minecraft.class_1799;
import net.minecraft.class_4174;
import net.minecraft.class_640;
import net.minecraft.class_746;
import net.minecraft.class_8685;
import net.minecraft.class_9334;

public final class HudItems {
    private HudItems() {
    }

    public static float cooldown(class_746 player, class_1799 stack) {
        return player.method_7357().method_7905(stack, 0.0f);
    }

    public static int fuse(class_1541 tnt) {
        return tnt.method_6969();
    }

    public static class_8685 skin(class_640 info) {
        return info.method_52810();
    }

    public static HudSnapshot.Food food(class_1799 stack) {
        class_4174 food = (class_4174)stack.method_58694(class_9334.field_50075);
        return food == null ? null : new HudSnapshot.Food(food.comp_2491(), food.comp_2492());
    }

    public static float hurtDir(class_746 player) {
        return player.method_48157();
    }
}

