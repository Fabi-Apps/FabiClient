/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Spiral
extends MarkerMode {
    static final int BANDS = 3;
    static final double STEP = Math.toRadians(4.0);
    static final double DROP_PER_RADIAN = 0.13;

    Spiral() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int steps = Math.max(24, Math.min(80, look.count * 3));
        double top = pose.y + (double)pose.height * (0.55 + 0.38 * Math.sin(pose.phase * 0.9));
        double drop = STEP * 0.13 * (double)pose.height;
        for (int j = 0; j < 3 && !mesh.full(); ++j) {
            double head = pose.phase * 2.4 + Math.PI * 2 * (double)j / 3.0;
            ribbon.begin();
            for (int s = 0; s <= steps; ++s) {
                double a = head - (double)s * STEP;
                float k = (float)s / (float)steps;
                double py = Math.max(pose.y + 0.02, top - (double)s * drop);
                ribbon.add(mesh, pose.x + Math.cos(a) * (double)pose.radius, py, pose.z + Math.sin(a) * (double)pose.radius, 0.05f * pose.grow * (1.0f - k * 0.6f), Spiral.tone(look, pose, k), pose.alpha * (1.0f - k));
            }
            Spiral.band(mesh, ribbon, look, pose, 2.6f);
        }
    }
}

