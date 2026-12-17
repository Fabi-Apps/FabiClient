/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  net.minecraft.class_2561
 *  net.minecraft.class_746
 */
package net.millida.mod.fg;

import com.mojang.blaze3d.opengl.GlStateManager;
import net.minecraft.class_2561;
import net.minecraft.class_746;

public final class ApiCompat {
    private ApiCompat() {
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        GlStateManager._colorMask((boolean)red, (boolean)green, (boolean)blue, (boolean)alpha);
    }

    public static void sendChat(class_746 player, class_2561 message) {
        player.method_7353(message, false);
    }
}

