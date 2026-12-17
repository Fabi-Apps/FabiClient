/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;
import net.millida.core.hud.visual.fx.marker.PixelArt;

final class Icons
extends MarkerMode {
    static final String SKULL = "skull";
    static final String CAT = "cat";
    static final String PIGS = "pigs";
    private final String kind;
    private final float[] axes = new float[6];

    Icons(String kind) {
        this.kind = kind;
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        mesh.screenAxes(this.axes);
        if (PIGS.equals(this.kind)) {
            this.pigs(mesh, look, pose);
        } else if (CAT.equals(this.kind)) {
            this.cat(mesh, look, pose);
        } else {
            this.skull(mesh, look, pose);
        }
    }

    private void skull(FxMesh mesh, FxLook look, MarkerPose pose) {
        float breathe = 1.0f + 0.05f * (float)Math.sin(pose.phase * 2.0);
        float pixel = 0.12f * pose.grow * (0.45f + 0.55f * pose.appear) * breathe;
        double shake = (double)pose.flash * 0.08;
        double cx = pose.x + Math.sin((double)pose.now * 0.091) * shake;
        double cy = pose.middle() + Math.sin((double)pose.now * 0.077) * shake + Math.sin(pose.phase * 1.4) * 0.04;
        double cz = pose.z + Math.cos((double)pose.now * 0.083) * shake;
        int color = Icons.tone(look, pose, 0.5f);
        if (pose.halos && look.glow > 0.0f) {
            Icons.sprite(mesh, cx, cy, cz, pixel * 9.0f, 0.0f, 0, color, pose.alpha * look.glow * 0.45f);
        }
        PixelArt.billboard(mesh, this.axes, PixelArt.SKULL, cx, cy, cz, pixel, 0.0f, color, pose.alpha * 0.9f);
    }

    private void cat(FxMesh mesh, FxLook look, MarkerPose pose) {
        float pixel = 0.06f * pose.grow * (0.45f + 0.55f * pose.appear);
        double cx = pose.x;
        double cy = pose.y + (double)pose.height + 0.42 + Math.sin(pose.phase * 2.2) * 0.06;
        double cz = pose.z;
        float tilt = (float)Math.sin(pose.phase * 1.6) * 0.18f + pose.flash * 0.5f;
        int color = Icons.tone(look, pose, 0.3f);
        if (pose.halos && look.glow > 0.0f) {
            Icons.sprite(mesh, cx, cy, cz, pixel * 7.0f, 0.0f, 0, color, pose.alpha * look.glow * 0.4f);
        }
        PixelArt.billboard(mesh, this.axes, PixelArt.CAT, cx, cy, cz, pixel, tilt, color, pose.alpha * 0.95f);
        for (int h = 0; h < 3; ++h) {
            float rise = (float)Icons.fraction(pose.phase * 0.4 + (double)h / 3.0);
            double a = pose.phase * 0.8 + Math.PI * 2 * (double)h / 3.0;
            int heart = Icons.tone(look, pose, (float)h / 3.0f);
            double reach = 0.35 * (double)pose.grow;
            Icons.sprite(mesh, cx + Math.cos(a) * reach, cy - 0.25 + (double)rise * 0.6, cz + Math.sin(a) * reach, 0.06f * pose.grow * (1.0f - rise * 0.5f), 0.0f, 3, heart, pose.alpha * (1.0f - rise));
        }
    }

    private void pigs(FxMesh mesh, FxLook look, MarkerPose pose) {
        int pigs = pose.scaled(Math.max(3, Math.min(9, look.count / 3)), 3);
        float pixel = 0.034f * pose.grow * (0.45f + 0.55f * pose.appear);
        for (int i = 0; i < pigs && !mesh.full(); ++i) {
            double a = pose.phase * 1.1 + Math.PI * 2 * (double)i / (double)pigs;
            double r = (double)pose.radius * 1.15;
            double cx = pose.x + Math.cos(a) * r;
            double cy = pose.y + (double)pose.height * (0.5 + 0.3 * Math.sin(pose.phase * 1.5 + (double)i * 1.7));
            double cz = pose.z + Math.sin(a) * r;
            float tumble = (float)(Math.sin(pose.phase * 1.5 + (double)i) * 1.2 + (double)pose.flash * (Math.PI * 2));
            if (pose.halos && look.glow > 0.0f) {
                Icons.sprite(mesh, cx, cy, cz, pixel * 7.0f, 0.0f, 0, Icons.tone(look, pose, (float)i / (float)pigs), pose.alpha * look.glow * 0.35f);
            }
            PixelArt.billboard(mesh, this.axes, PixelArt.PIG, cx, cy, cz, pixel, tumble, 0, pose.alpha * 0.9f);
        }
    }
}

