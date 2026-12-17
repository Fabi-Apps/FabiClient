/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.Glow;
import net.millida.core.hud.visual.scan.ScanAtlas;
import net.millida.core.hud.visual.scan.SonarEffects;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudSurface;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;

public final class HudSonarDraw {
    private static final HudSurface SURFACE = new HudSurface();
    private static class_2960 atlas;

    private HudSonarDraw() {
    }

    public static void submit(class_4587 pose, class_11659 collector) {
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        if (player == null) {
            return;
        }
        class_243 at = client.method_1561().field_4686.method_71156();
        int quads = SonarEffects.build(at.field_1352, at.field_1351, at.field_1350, player.method_23317(), player.method_23318(), player.method_23321(), System.currentTimeMillis(), SURFACE);
        if (quads == 0) {
            return;
        }
        if (atlas == null) {
            atlas = HudTextures.upload(64, 32, Glow.straight(ScanAtlas.pixels()));
        }
        float[] vertices = SonarEffects.vertices();
        collector.method_73483(pose, class_12249.method_76014((class_2960)atlas), (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 0xF000F0));
    }
}

