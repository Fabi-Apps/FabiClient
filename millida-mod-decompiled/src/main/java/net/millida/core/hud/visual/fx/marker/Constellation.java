/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Constellation
extends MarkerMode {
    static final int MOST = 16;
    private final double[] sx = new double[16];
    private final double[] sy = new double[16];
    private final double[] sz = new double[16];

    Constellation() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        float shown;
        int stars = Math.max(6, Math.min(16, look.count / 2 + 4));
        double turn = pose.phase * 0.35;
        for (int i = 0; i < stars; ++i) {
            double a = (double)i * 2.399963229728653 + turn;
            double rr = (double)pose.radius * (0.95 + 0.4 * (double)Constellation.hash(i, 1));
            this.sx[i] = pose.x + Math.cos(a) * rr;
            this.sy[i] = pose.y + (double)pose.height * (0.12 + 0.85 * (double)Constellation.hash(i, 2)) + Math.sin(pose.phase + (double)i) * 0.04;
            this.sz[i] = pose.z + Math.sin(a) * rr;
        }
        float thin = 0.014f * pose.grow;
        float reveal = Math.min(1.0f, pose.appear * 1.4f);
        int i = 0;
        while (i + 1 < stars && !mesh.full() && !((shown = Math.max(0.0f, Math.min(1.0f, reveal * (float)stars - (float)i))) <= 0.0f)) {
            int from = Constellation.tone(look, pose, (float)i / (float)stars);
            int to = Constellation.tone(look, pose, (float)(i + 1) / (float)stars);
            Constellation.stroke(mesh, ribbon, this.sx[i], this.sy[i], this.sz[i], this.sx[i] + (this.sx[i + 1] - this.sx[i]) * (double)shown, this.sy[i] + (this.sy[i + 1] - this.sy[i]) * (double)shown, this.sz[i] + (this.sz[i + 1] - this.sz[i]) * (double)shown, thin, from, to, pose.alpha * 0.55f);
            if (i % 3 == 0 && i + 3 < stars) {
                Constellation.stroke(mesh, ribbon, this.sx[i], this.sy[i], this.sz[i], this.sx[i + 3], this.sy[i + 3], this.sz[i + 3], thin * 0.8f, from, Constellation.tone(look, pose, (float)(i + 3) / (float)stars), pose.alpha * 0.3f * shown);
            }
            ++i;
        }
        for (i = 0; i < stars && !mesh.full(); ++i) {
            int color = Constellation.tone(look, pose, (float)i / (float)stars);
            float twinkle = 0.6f + 0.4f * (float)Math.sin(pose.phase * (2.5 + (double)Constellation.hash(i, 4) * 3.0) + (double)i * 1.7);
            float half = (0.04f + 0.035f * Constellation.hash(i, 6)) * pose.grow * twinkle;
            if (pose.halos && look.glow > 0.0f) {
                Constellation.sprite(mesh, this.sx[i], this.sy[i], this.sz[i], half * 3.2f, 0.0f, 0, color, pose.alpha * look.glow * 0.45f);
            }
            Constellation.sprite(mesh, this.sx[i], this.sy[i], this.sz[i], half, (float)(pose.phase * 0.7 + (double)i), 2, color, pose.alpha);
        }
    }
}

