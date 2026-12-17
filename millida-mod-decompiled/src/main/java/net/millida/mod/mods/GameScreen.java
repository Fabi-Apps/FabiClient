/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 */
package net.millida.mod.mods;

import net.minecraft.class_310;
import net.minecraft.class_437;

final class GameScreen {
    private GameScreen() {
    }

    static class_437 current(class_310 client) {
        return client.field_1755;
    }

    static void show(class_310 client, class_437 screen) {
        client.method_1507(screen);
    }
}

