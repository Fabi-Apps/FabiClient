/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;
import net.millida.core.hud.visual.fx.marker.PixelArt;

final class Texture
extends MarkerMode {
    static final String STAR = "star";
    static final String HEART = "heart";
    static final String RING = "ring";
    static final String SQUARE = "square";
    static final String PETAL = "petal";
    static final String BUBBLE = "bubble";
    static final String SKULL = "skull";
    static final String PIG = "pig";
    static final String CAT = "cat";
    private final float[] axes = new float[6];
    private final double[] spot = new double[3];

    Texture() {
    }

    static String[] choices() {
        return new String[]{STAR, "\u0417\u0432\u0435\u0437\u0434\u0430", HEART, "\u0421\u0435\u0440\u0434\u0446\u0435", RING, "\u041a\u043e\u043b\u044c\u0446\u043e", SQUARE, "\u041a\u0432\u0430\u0434\u0440\u0430\u0442", PETAL, "\u041b\u0435\u043f\u0435\u0441\u0442\u043e\u043a", BUBBLE, "\u041f\u0443\u0437\u044b\u0440\u044c", SKULL, "\u0427\u0435\u0440\u0435\u043f", PIG, "\u0421\u0432\u0438\u043d\u043a\u0430", CAT, "\u041a\u043e\u0442"};
    }

    static int cell(String texture) {
        if (HEART.equals(texture)) {
            return 3;
        }
        if (RING.equals(texture)) {
            return 1;
        }
        if (SQUARE.equals(texture)) {
            return 6;
        }
        if (PETAL.equals(texture)) {
            return 7;
        }
        if (BUBBLE.equals(texture)) {
            return 4;
        }
        return 2;
    }

    static String[] art(String texture) {
        if (SKULL.equals(texture)) {
            return PixelArt.SKULL;
        }
        if (PIG.equals(texture)) {
            return PixelArt.PIG;
        }
        if (CAT.equals(texture)) {
            return PixelArt.CAT;
        }
        return null;
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        String[] art;
        Texture.front(mesh, pose, pose.middle(), this.spot);
        double cx = this.spot[0];
        double cy = this.spot[1];
        double cz = this.spot[2];
        float pulse = 1.0f + 0.08f * (float)Math.sin(pose.phase * 2.5) + pose.flash * 0.25f;
        float half = 0.45f * pose.grow * pulse * (0.45f + 0.55f * pose.appear);
        float turn = (float)(pose.phase * 1.2);
        int color = Texture.tone(look, pose, (float)(Math.sin(pose.phase) * 0.5 + 0.5));
        if (pose.halos && look.glow > 0.0f) {
            Texture.sprite(mesh, cx, cy, cz, half * 2.0f, 0.0f, 0, color, pose.alpha * look.glow * 0.35f);
        }
        if ((art = Texture.art(look.texture)) != null) {
            mesh.screenAxes(this.axes);
            PixelArt.billboard(mesh, this.axes, art, cx, cy, cz, half * 2.0f / (float)art.length, (float)Math.sin(pose.phase) * 0.3f, color, pose.alpha * 0.9f);
            return;
        }
        int cell = Texture.cell(look.texture);
        Texture.sprite(mesh, cx, cy, cz, half, turn, cell, color, pose.alpha);
        Texture.sprite(mesh, cx, cy, cz, half * 0.7f, -turn * 1.3f, cell, FxColor.hot(Texture.tone(look, pose, 1.0f), 0.2f), pose.alpha * 0.5f);
    }
}

