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

final class Souls
extends MarkerMode {
    static final int TAIL = 12;
    static final double TAIL_STEP = 0.012;
    static final double TURNS = 1.4;

    Souls() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int souls = Math.max(3, Math.min(8, look.count / 3));
        for (int i = 0; i < souls && !mesh.full(); ++i) {
            double u;
            double offset = (double)i / (double)souls;
            double head = Souls.fraction(pose.phase * 0.22 + offset);
            int color = Souls.tone(look, pose, (float)offset);
            ribbon.begin();
            double hx = 0.0;
            double hy = 0.0;
            double hz = 0.0;
            float headAlpha = 0.0f;
            for (int s = 0; s <= 12 && !((u = head - (double)s * 0.012) < 0.0); ++s) {
                double a = u * (Math.PI * 2) * 1.4 + Math.PI * 2 * offset;
                double rr = (double)pose.radius * (1.05 - 0.4 * u);
                double px = pose.x + Math.cos(a) * rr;
                double py = pose.y + (double)pose.height * (u * 1.15 - 0.02);
                double pz = pose.z + Math.sin(a) * rr;
                float life = (float)Math.sin(Math.PI * u);
                float k = (float)s / 12.0f;
                ribbon.add(mesh, px, py, pz, 0.06f * pose.grow * (1.0f - k * 0.85f), color, pose.alpha * life * (1.0f - k) * (1.0f - k));
                if (s != 0) continue;
                hx = px;
                hy = py;
                hz = pz;
                headAlpha = pose.alpha * life;
            }
            ribbon.flush(mesh, 1.3f, 0.8f, false);
            if (!(headAlpha > 0.01f)) continue;
            Souls.glow(mesh, look, pose, hx, hy, hz, 0.11f * pose.grow, color, headAlpha);
            Souls.sprite(mesh, hx, hy, hz, 0.05f * pose.grow, 0.0f, 0, FxColor.hot(color, 0.7f), headAlpha);
        }
    }
}

