/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 */
package net.millida.mod.hud;

import net.minecraft.class_310;
import net.minecraft.class_315;

public final class GameLanguage {
    private GameLanguage() {
    }

    public static String code() {
        class_310 client = class_310.method_1551();
        if (client == null) {
            return "";
        }
        class_315 settings = client.field_1690;
        return settings == null || settings.field_1883 == null ? "" : settings.field_1883;
    }
}

