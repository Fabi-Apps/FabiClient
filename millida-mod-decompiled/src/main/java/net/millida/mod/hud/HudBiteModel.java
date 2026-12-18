/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10515
 *  net.minecraft.class_11659
 *  net.minecraft.class_1799
 *  net.minecraft.class_4587
 *  net.minecraft.class_811
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package net.millida.mod.hud;

import java.util.function.Consumer;
import net.millida.mod.hud.HudBiteDraw;
import net.minecraft.class_10515;
import net.minecraft.class_11659;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_811;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudBiteModel
implements class_10515<HudBiteDraw.Picture> {
    public static final HudBiteModel INSTANCE = new HudBiteModel();

    private HudBiteModel() {
    }

    @Override
    public void method_65694(HudBiteDraw.Picture picture, class_811 context, class_4587 matrices, class_11659 queue, int light, int overlay, boolean foil, int outline) {
        HudBiteDraw.submit(picture, matrices, queue, light, overlay);
    }

    public void submit(HudBiteDraw.Picture picture, class_811 context, class_4587 matrices, class_11659 queue, int light, int overlay, boolean foil, int outline) {
        HudBiteDraw.submit(picture, matrices, queue, light, overlay);
    }

    public void submit(HudBiteDraw.Picture picture, class_4587 matrices, class_11659 queue, int light, int overlay, boolean foil, int outline) {
        HudBiteDraw.submit(picture, matrices, queue, light, overlay);
    }

    public void method_72175(Consumer<Vector3fc> corners) {
        corners.accept((Vector3fc)new Vector3f(0.0f, 0.0f, 0.0f));
        corners.accept((Vector3fc)new Vector3f(1.0f, 1.0f, 1.0f));
    }

    public HudBiteDraw.Picture extractArgument(class_1799 stack) {
        return null;
    }

    @Override
    public HudBiteDraw.Picture method_65695(class_1799 stack) {
        return null;
    }

}

