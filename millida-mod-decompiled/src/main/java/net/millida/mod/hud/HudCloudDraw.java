/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.air.AirEffects;
import net.millida.mod.hud.HudCloudPass;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;

public final class HudCloudDraw {
    private HudCloudDraw() {
    }

    public static void draw() {
        class_4184 camera = class_310.method_1551().method_1561().field_4686;
        if (camera == null) {
            return;
        }
        class_243 at = camera.method_71156();
        AirEffects air = AirEffects.client();
        int quads = air.buildClouds(at.field_1352, at.field_1351, at.field_1350, camera.method_19330(), camera.method_19329(), System.currentTimeMillis());
        if (quads > 0) {
            HudCloudPass.draw(air.cloudVertices(), quads);
        }
    }
}

