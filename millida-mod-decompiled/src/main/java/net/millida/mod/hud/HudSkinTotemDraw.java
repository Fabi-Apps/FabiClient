/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1044
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_746
 *  net.minecraft.class_7920
 *  net.minecraft.class_8685
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.TotemSkin;
import net.millida.core.model.TotemMesh;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudSkinLayers;
import net.millida.mod.hud.HudSkinTotem;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_1044;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_7920;
import net.minecraft.class_8685;

public final class HudSkinTotemDraw {
    private static class_2960 sprite;
    private static TotemSkin.Look painted;
    private static class_2960 heldSkin;
    private static class_1044 held;
    private static Picture picture;
    private static boolean pictureSlim;

    private HudSkinTotemDraw() {
    }

    public static Picture choose() {
        try {
            TotemMesh.Shape shape;
            class_8685 skin;
            class_310 client = class_310.method_1551();
            class_746 player = client.field_1724;
            class_8685 class_86852 = skin = player == null ? null : player.method_52814();
            if (skin == null) {
                return null;
            }
            class_2960 texture = skin.comp_1626().comp_3627();
            boolean slim = skin.comp_1629() == class_7920.field_41122;
            boolean solid = HudSkinTotem.solid();
            class_1044 now = client.method_1531().method_4619(texture);
            boolean sameSkin = texture.equals((Object)heldSkin);
            if (sameSkin && now == held && picture != null && HudSkinTotemDraw.picture.solid == solid && pictureSlim == slim) {
                return picture;
            }
            boolean repainted = sameSkin && now != held;
            heldSkin = texture;
            held = now;
            picture = null;
            TotemSkin.Look look = HudSkinTotem.look(texture.toString(), slim, repainted, size -> {
                int[] argb = HudSkinLayers.pixels(texture);
                size[0] = HudSkinLayers.SIZE[0];
                size[1] = HudSkinLayers.SIZE[1];
                return argb;
            });
            TotemMesh.Shape shape2 = look == null ? null : (shape = solid ? look.figure : look.flat);
            if (shape == null) {
                return null;
            }
            picture = new Picture(solid, shape, class_12249.method_76000((class_2960)(solid ? texture : HudSkinTotemDraw.sprite(look))));
            pictureSlim = slim;
            return picture;
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
            return null;
        }
    }

    public static void submit(Picture drawn, class_4587 matrices, class_11659 queue, int light, int overlay) {
        if (drawn == null) {
            return;
        }
        try {
            float[] vertices = drawn.shape.vertices;
            int quads = drawn.shape.quads;
            queue.method_73483(matrices, drawn.type, (at, consumer) -> Compat.drawMesh(vertices, quads, at, consumer, light, overlay));
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
    }

    private static class_2960 sprite(TotemSkin.Look look) {
        if (painted == look && sprite != null) {
            return sprite;
        }
        int size = 16;
        if (sprite == null || !HudTextures.update(sprite, size, size, look.sprite)) {
            if (sprite != null) {
                HudTextures.forget(sprite);
            }
            sprite = HudTextures.upload(size, size, look.sprite);
        }
        painted = look;
        return sprite;
    }

    public static final class Picture {
        public final boolean solid;
        final TotemMesh.Shape shape;
        final class_1921 type;

        Picture(boolean solid, TotemMesh.Shape shape, class_1921 type) {
            this.solid = solid;
            this.shape = shape;
            this.type = type;
        }
    }
}

