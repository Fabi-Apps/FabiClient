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
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.fx.FxAtlas;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.social.graffiti.SprayScene;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudDebrisDraw;
import net.millida.mod.hud.HudKillPropDraw;
import net.millida.mod.hud.HudPrintDraw;
import net.millida.mod.hud.HudRagdollDraw;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class HudFxDraw {
    private static class_2960 atlas;

    private HudFxDraw() {
    }

    public static void submit(class_4587 pose, class_11659 collector) {
        class_4184 camera = class_310.method_1551().method_1561().field_4686;
        HudDebrisDraw.submit(pose, collector, camera);
        HudRagdollDraw.submit(pose, collector, camera);
        HudKillPropDraw.submit(pose, collector, camera);
        HudPrintDraw.submit(pose, collector, camera);
        class_243 at = camera.method_71156();
        FxScene scene = FxScene.client();
        int quads = scene.build(at.field_1352, at.field_1351, at.field_1350, camera.method_19330(), camera.method_19329(), System.currentTimeMillis(), class_310.method_1551().method_61966().method_60637(false));
        int sprays = SprayScene.client().build(at.field_1352, at.field_1351, at.field_1350, System.currentTimeMillis());
        if (sprays > 0) {
            if (atlas == null) {
                atlas = HudTextures.upload(512, 256, FxAtlas.straightPixels());
            }
            float[] painted = SprayScene.client().vertices();
            collector.method_73483(pose, class_12249.method_75967((class_2960)atlas, (float)0.0f, (float)0.0f), (matrices, consumer) -> Compat.drawParticles(painted, sprays, matrices, consumer, 0xF000F0));
        }
        if (quads == 0) {
            return;
        }
        if (atlas == null) {
            atlas = HudTextures.upload(512, 256, FxAtlas.straightPixels());
        }
        float[] vertices = scene.translucentVertices();
        collector.method_73483(pose, class_12249.method_76014((class_2960)atlas), (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 0xF000F0));
    }
}

