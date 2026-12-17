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

final class BlackHole
extends MarkerMode {
    static final int RING_STEPS = 36;
    static final double TILT = 0.38;
    static final float INNER = 0.38f;
    static final float OUTER = 1.25f;
    private final double[] spot = new double[3];

    BlackHole() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        BlackHole.front(mesh, pose, pose.y + (double)pose.height * 0.55, this.spot);
        double centerX = this.spot[0];
        double middle = this.spot[1];
        double centerZ = this.spot[2];
        float r = pose.radius * 1.2f;
        double tiltSin = Math.sin(0.38);
        double tiltCos = Math.cos(0.38);
        int rim = FxColor.hot(BlackHole.tone(look, pose, 0.0f), 0.45f);
        ribbon.begin();
        for (int i = 0; i <= 36; ++i) {
            double a = pose.phase * 2.0 + Math.PI * 2 * (double)i / 36.0;
            double cx = Math.cos(a) * (double)r * (double)0.38f;
            double cz = Math.sin(a) * (double)r * (double)0.38f;
            float t = (float)i / 36.0f;
            ribbon.add(mesh, centerX + cx, middle + cz * tiltSin, centerZ + cz * tiltCos, 0.045f * pose.grow, rim, pose.alpha * (0.6f + 0.4f * (float)Math.cos(Math.PI * 2 * (double)t - pose.phase)));
        }
        BlackHole.band(mesh, ribbon, look, pose, 3.6f);
        BlackHole.sprite(mesh, centerX, middle, centerZ, r * 0.38f * 1.08f, (float)pose.phase, 1, BlackHole.tone(look, pose, 0.2f), pose.alpha * 0.7f);
        int motes = pose.scaled(Math.max(24, Math.min(90, look.count * 4)), 16);
        for (int m = 0; m < motes && !mesh.full(); ++m) {
            double fall = BlackHole.fraction((double)BlackHole.hash(m, 1) - pose.phase * 0.07);
            double rr = (double)0.38f + (double)0.87f * fall;
            double a = (double)BlackHole.hash(m, 2) * (Math.PI * 2) + pose.phase * 1.6 / Math.pow(rr, 1.5);
            double cx = Math.cos(a) * (double)r * rr;
            double cz = Math.sin(a) * (double)r * rr;
            float heat = (float)(1.0 - fall);
            int color = FxColor.hot(BlackHole.tone(look, pose, (float)fall), heat * 0.5f);
            float alpha = pose.alpha * Math.min(1.0f, (float)fall * 6.0f) * (0.35f + 0.65f * heat);
            BlackHole.sprite(mesh, centerX + cx, middle + cz * tiltSin + ((double)BlackHole.hash(m, 3) - 0.5) * 0.04, centerZ + cz * tiltCos, (0.03f + 0.03f * heat) * pose.grow, 0.0f, 0, color, alpha);
        }
        if (pose.halos && look.glow > 0.0f) {
            BlackHole.sprite(mesh, centerX, middle, centerZ, r * 0.9f, 0.0f, 0, BlackHole.tone(look, pose, 1.0f), pose.alpha * look.glow * 0.18f);
        }
    }
}

