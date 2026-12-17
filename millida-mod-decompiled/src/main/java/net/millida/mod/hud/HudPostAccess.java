/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10151
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_6367
 */
package net.millida.mod.hud;

import net.minecraft.class_10151;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_6367;

final class HudPostAccess {
    private HudPostAccess() {
    }

    static class_10151 shaders(class_310 client) {
        return client.method_62887();
    }

    static class_276 mainTarget(class_310 client) {
        return client.method_1522();
    }

    static class_276 createTarget(class_276 main) {
        return new class_6367("millida motion blur", main.field_1482, main.field_1481, false);
    }

    static class_276 createDepthTarget(class_276 main) {
        return new class_6367("millida world depth", main.field_1482, main.field_1481, true);
    }
}

