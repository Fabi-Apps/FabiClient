/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Vortex
extends MarkerMode {
    static final int STEPS = 22;
    static final double TWIST = 2.6;

    Vortex() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int strands = pose.scaled(Math.max(3, Math.min(8, look.count / 3)), 3);
        double tall = (double)pose.height * 1.15;
        for (int j = 0; j < strands && !mesh.full(); ++j) {
            double start = pose.phase * 3.2 + Math.PI * 2 * (double)j / (double)strands;
            ribbon.begin();
            for (int s = 0; s <= 22; ++s) {
                double u = (double)s / 22.0;
                float k = (float)u;
                float fade = Math.min(1.0f, k * 5.0f) * (0.35f + 0.65f * k);
                double a = start + u * 2.6;
                double rr = Vortex.funnel(pose, u);
                ribbon.add(mesh, pose.x + Math.cos(a) * rr, pose.y + tall * u, pose.z + Math.sin(a) * rr, (0.012f + 0.03f * k) * pose.grow, Vortex.tone(look, pose, k), pose.alpha * fade);
            }
            Vortex.band(mesh, ribbon, look, pose, 3.0f);
        }
        int motes = pose.scaled(Math.max(6, Math.min(24, look.count)), 4);
        for (int m = 0; m < motes && !mesh.full(); ++m) {
            double u = Vortex.fraction((double)Vortex.hash(m, 9) + pose.phase * 0.3);
            double a = pose.phase * 4.0 + (double)m * 2.399963229728653 + u * 2.6;
            double rr = Vortex.funnel(pose, u) * (1.0 + 0.1 * (double)Vortex.hash(m, 2));
            Vortex.sprite(mesh, pose.x + Math.cos(a) * rr, pose.y + tall * u, pose.z + Math.sin(a) * rr, 0.03f * pose.grow, 0.0f, 0, Vortex.tone(look, pose, (float)u), pose.alpha * (float)Math.sin(Math.PI * u));
        }
    }

    private static double funnel(MarkerPose pose, double u) {
        return (double)pose.radius * (0.3 + 0.95 * u * u + 0.15 * u);
    }
}

