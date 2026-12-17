/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1058
 *  net.minecraft.class_1920
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import net.minecraft.class_1058;
import net.minecraft.class_1920;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;

public final class HudBlockLook {
    static final int NO_TINT = 0xFFFFFF;

    private HudBlockLook() {
    }

    public static boolean sprite(class_2680 state, float[] uv) {
        class_1058 sprite = class_310.method_1551().method_1541().method_3351().method_3339(state);
        if (sprite == null) {
            return false;
        }
        uv[0] = sprite.method_4594();
        uv[1] = sprite.method_4593();
        uv[2] = sprite.method_4577();
        uv[3] = sprite.method_4575();
        return true;
    }

    public static int tint(class_2680 state, class_1937 level, class_2338 pos) {
        if (state.method_26204() == class_2246.field_10219) {
            return 0xFFFFFF;
        }
        int color = class_310.method_1551().method_1505().method_1697(state, (class_1920)level, pos, 0);
        return color == -1 ? 0xFFFFFF : color & 0xFFFFFF;
    }
}

