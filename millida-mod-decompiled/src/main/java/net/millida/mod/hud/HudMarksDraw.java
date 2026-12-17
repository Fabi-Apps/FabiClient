/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.overlay.MarkAtlas;
import net.millida.core.hud.overlay.WorldMarks;
import net.millida.core.hud.visual.Glow;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudEntityBoxes;
import net.millida.mod.hud.HudLightProbe;
import net.millida.mod.hud.HudTextures;
import net.millida.mod.hud.HudVersion;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_746;

public final class HudMarksDraw {
    private static final HudEntityBoxes BOXES = new HudEntityBoxes();
    private static final HudLightProbe LIGHT = new HudLightProbe();
    private static class_2960 atlas;

    private HudMarksDraw() {
    }

    public static void submit(class_4587 pose, class_11659 collector) {
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        if (player == null) {
            return;
        }
        class_4184 camera = client.method_1561().field_4686;
        class_243 at = camera.method_71156();
        int quads = WorldMarks.build(at.field_1352, at.field_1351, at.field_1350, camera.method_19330(), player.method_23317(), player.method_23318(), player.method_23321(), HudVersion.thirdPerson(client), client.method_1555(), client.method_61966().method_60637(false), System.currentTimeMillis(), BOXES.at(at.field_1352, at.field_1351, at.field_1350), LIGHT);
        if (quads == 0) {
            return;
        }
        if (atlas == null) {
            atlas = HudTextures.upload(256, 128, Glow.straight(MarkAtlas.pixels()));
        }
        float[] vertices = WorldMarks.vertices();
        collector.method_73483(pose, class_12249.method_76014((class_2960)atlas), (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 0xF000F0));
    }
}

