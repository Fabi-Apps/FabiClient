/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.air.AirEffects;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class HudPrintDraw {
    private static class_2960 atlas;

    private HudPrintDraw() {
    }

    public static void submit(class_4587 pose, class_11659 collector, class_4184 camera) {
        AirEffects air = AirEffects.client();
        class_243 at = camera.method_71156();
        long now = System.currentTimeMillis();
        int shade = air.buildShadows(at.field_1352, at.field_1351, at.field_1350, now);
        int quads = air.buildPrints(at.field_1352, at.field_1351, at.field_1350, now);
        if (quads == 0 && shade == 0) {
            return;
        }
        if (atlas == null) {
            atlas = HudTextures.upload(64, 32, AirEffects.atlas());
        }
        if (shade > 0) {
            float[] shadows = air.shadowVertices();
            collector.method_73483(pose, class_12249.method_76010((class_2960)atlas), (matrices, consumer) -> Compat.drawParticles(shadows, shade, matrices, consumer, 0xF000F0));
        }
        if (quads == 0) {
            return;
        }
        float[] vertices = air.printVertices();
        collector.method_73483(pose, class_12249.method_76014((class_2960)atlas), (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 0xF000F0));
    }
}

