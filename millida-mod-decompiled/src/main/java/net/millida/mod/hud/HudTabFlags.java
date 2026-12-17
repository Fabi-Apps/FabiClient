/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2535
 */
package net.millida.mod.hud;

import net.minecraft.class_2535;

public final class HudTabFlags {
    private HudTabFlags() {
    }

    public static boolean encrypted(class_2535 connection) {
        return connection.method_10771();
    }

    public static boolean online(Object listener) {
        return false;
    }
}

