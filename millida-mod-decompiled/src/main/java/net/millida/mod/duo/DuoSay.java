/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_304
 *  net.minecraft.class_746
 */
package net.millida.mod.duo;

import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_746;

final class DuoSay {
    private DuoSay() {
    }

    static void overlay(class_746 player, class_2561 text) {
        player.method_7353(text, true);
    }

    static float yaw(class_1657 player) {
        return player.method_36454();
    }

    static void face(class_746 player, float yaw) {
        player.method_36456(yaw);
        player.method_5847(yaw);
        player.method_5636(yaw);
    }

    static String keyName(class_304 key) {
        return key.method_16007().getString();
    }
}

