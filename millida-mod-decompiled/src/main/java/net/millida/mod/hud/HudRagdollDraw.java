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
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.kill.Ragdolls;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.compat.Compat;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudRagdollDraw {
    private static final class_2960[] SKINS = new class_2960[2];
    private static final long[] SERIALS = new long[2];

    private HudRagdollDraw() {
    }

    public static void submit(class_4587 pose, class_11659 collector, class_4184 camera) {
        long wall = System.currentTimeMillis();
        Ragdolls dolls = Ragdolls.client();
        dolls.frame(wall);
        FxScene scene = FxScene.client();
        long now = scene.advance(wall);
        class_243 at = camera.method_71156();
        for (int slot = 0; slot < 2; ++slot) {
            if (!dolls.active(slot)) continue;
            try {
                class_2960 skin = HudRagdollDraw.skin(dolls, slot);
                if (skin == null) {
                    dolls.build(slot, at.field_1352, at.field_1351, at.field_1350, now);
                    continue;
                }
                int parts = dolls.build(slot, at.field_1352, at.field_1351, at.field_1350, now);
                if (parts == 0) continue;
                float[] vertices = dolls.vertices(slot);
                int quads = parts * 6;
                collector.method_73483(pose, class_12249.method_76000((class_2960)skin), (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 0xF000F0));
                continue;
            }
            catch (RuntimeException broken) {
                dolls.drop(slot);
                ModTelemetry.error("render", broken);
            }
        }
    }

    private static class_2960 skin(Ragdolls dolls, int slot) {
        class_2960 skin;
        class_746 entity;
        if (dolls.claimed(slot) && SERIALS[slot] == dolls.serial(slot)) {
            return SKINS[slot];
        }
        class_310 client = class_310.method_1551();
        Object object;

        if (client.field_1687 == null) {

            object = null;

        } else {

            object = (entity = dolls.entity(slot) == -2 ? client.field_1724 : (class_746)client.field_1687.method_8469(dolls.entity(slot)));

        }
        if (!(entity instanceof class_742)) {
            return null;
        }
        HudRagdollDraw.SKINS[slot] = skin = ((class_742)entity).method_52814().comp_1626().comp_3627();
        HudRagdollDraw.SERIALS[slot] = dolls.serial(slot);
        dolls.claim(slot);
        return skin;
    }
}

