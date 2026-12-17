/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1059
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.fx.FxDebris;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudBlastCapture;
import net.minecraft.class_1059;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class HudDebrisDraw {
    private static final float[] PIECE = new float[216];

    private HudDebrisDraw() {
    }

    public static void submit(class_4587 pose, class_11659 collector, class_4184 camera) {
        HudBlastCapture.frame();
        FxScene scene = FxScene.client();
        FxDebris debris = scene.debris();
        if (debris.size() == 0) {
            return;
        }
        class_243 at = camera.method_71156();
        int shown = debris.build(at.field_1352, at.field_1351, at.field_1350, scene.advance(System.currentTimeMillis()));
        if (shown == 0) {
            return;
        }
        collector.method_73483(pose, class_12249.method_75990((class_2960)class_1059.field_5275), (matrices, consumer) -> {
            for (int piece = 0; piece < shown; ++piece) {
                debris.copy(piece, PIECE);
                Compat.drawParticles(PIECE, 6, matrices, consumer, debris.light(piece));
            }
        });
    }
}

