/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4597$class_4598
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.Glow;
import net.millida.core.hud.visual.sky.SkyAtlas;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;

public final class HudSkyPass {
    public static final boolean SUPPORTED = true;
    private static class_2960 atlas;

    private HudSkyPass() {
    }

    public static void draw(float[] vertices, int quads) {
        if (atlas == null) {
            atlas = HudTextures.upload(64, 32, Glow.straight(SkyAtlas.pixels()));
        }
        class_1921 type = class_12249.method_76014((class_2960)atlas);
        class_4597.class_4598 buffers = class_310.method_1551().method_22940().method_23000();
        Compat.drawParticles(vertices, quads, new class_4587().method_23760(), buffers.method_73477(type), 0xF000F0);
        buffers.method_22994(type);
    }
}

