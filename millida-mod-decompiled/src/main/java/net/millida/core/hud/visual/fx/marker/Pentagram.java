/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.ChainRing;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Pentagram
extends MarkerMode {
    static final int CIRCLE_STEPS = 40;
    static final double LIFT = 0.04;
    private final double[] tipX = new double[5];
    private final double[] tipZ = new double[5];

    Pentagram() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int k;
        float r = pose.radius * 1.35f;
        double ground = pose.y + 0.04;
        double turn = pose.phase * 0.45;
        for (int k2 = 0; k2 < 5; ++k2) {
            double a = turn + Math.PI * 2 * (double)k2 / 5.0 - 1.5707963267948966;
            this.tipX[k2] = pose.x + Math.cos(a) * (double)r;
            this.tipZ[k2] = pose.z + Math.sin(a) * (double)r;
        }
        float half = 0.028f * pose.grow;
        for (k = 0; k < 5 && !mesh.full(); ++k) {
            int to = (k + 2) % 5;
            float drawn = FxEase.clamp(pose.appear * 1.6f - (float)k * 0.12f);
            if (drawn <= 0.0f) continue;
            double ex = this.tipX[k] + (this.tipX[to] - this.tipX[k]) * (double)drawn;
            double ez = this.tipZ[k] + (this.tipZ[to] - this.tipZ[k]) * (double)drawn;
            Pentagram.line(mesh, ribbon, look, pose, this.tipX[k], ground, this.tipZ[k], ex, ground, ez, half, Pentagram.tone(look, pose, (float)k / 5.0f), Pentagram.tone(look, pose, (float)to / 5.0f), pose.alpha, pose.alpha);
        }
        for (int ring = 0; ring < 2; ++ring) {
            float rr = ring == 0 ? r * 1.06f : r * 1.18f;
            ribbon.begin();
            for (int i = 0; i <= 40; ++i) {
                double a = -turn * (ring == 0 ? 1.0 : -0.6) + Math.PI * 2 * (double)i / 40.0;
                float t = (float)i / 40.0f;
                ribbon.add(mesh, pose.x + Math.cos(a) * (double)rr, ground, pose.z + Math.sin(a) * (double)rr, (ring == 0 ? 0.022f : 0.012f) * pose.grow, Pentagram.tone(look, pose, ChainRing.wave(t)), pose.alpha * (ring == 0 ? 1.0f : 0.6f));
            }
            Pentagram.band(mesh, ribbon, look, pose, 3.0f);
        }
        for (k = 0; k < 5; ++k) {
            int color = Pentagram.tone(look, pose, (float)k / 5.0f);
            float pulse = 0.75f + 0.25f * (float)Math.sin(pose.phase * 3.0 + (double)k * 1.3);
            Pentagram.glow(mesh, look, pose, this.tipX[k], ground + 0.02, this.tipZ[k], 0.07f * pose.grow * pulse, color, pose.alpha);
            float rise = (float)Pentagram.fraction(pose.phase * 0.35 + (double)k * 0.21);
            Pentagram.sprite(mesh, this.tipX[k], ground + (double)(rise * pose.height) * 0.7, this.tipZ[k], 0.04f * pose.grow * (1.0f - rise), (float)pose.phase, 2, color, pose.alpha * (1.0f - rise));
        }
    }
}

