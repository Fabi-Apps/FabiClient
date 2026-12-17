/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class ChainRing
extends MarkerMode {
    ChainRing() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int links = pose.scaled(Math.max(10, Math.min(24, look.count)), 8);
        if ((links & 1) == 1) {
            ++links;
        }
        float r = pose.radius * 1.05f;
        double spacing = Math.PI * 2 * (double)r / (double)links;
        double length = spacing * 0.62;
        double breadth = length * 0.48;
        float half = 0.014f * pose.grow;
        double middle = pose.y + (double)pose.height * (0.5 + 0.06 * Math.sin(pose.phase * 0.9));
        double tilt = 0.18 * Math.sin(pose.phase * 0.6);
        for (int i = 0; i < links && !mesh.full(); ++i) {
            double a = pose.phase * 0.7 + Math.PI * 2 * (double)i / (double)links;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double cy = middle + sin * (double)r * tilt;
            double tx = -sin;
            double ty = cos * tilt;
            double tz = cos;
            double norm = Math.sqrt(tx * tx + ty * ty + tz * tz);
            tx /= norm;
            ty /= norm;
            tz /= norm;
            int color = ChainRing.tone(look, pose, ChainRing.wave((float)i / (float)links));
            if ((i & 1) == 0) {
                ChainRing.link(mesh, ribbon, look, pose, pose.x + cos * (double)r, cy, pose.z + sin * (double)r, tx, ty, tz, 0.0, 1.0, 0.0, length, breadth, half, color, pose.alpha);
                continue;
            }
            ChainRing.link(mesh, ribbon, look, pose, pose.x + cos * (double)r, cy, pose.z + sin * (double)r, tx, ty, tz, cos, 0.0, sin, length, breadth, half, color, pose.alpha);
        }
    }

    static float wave(float t) {
        return t < 0.5f ? t * 2.0f : (1.0f - t) * 2.0f;
    }
}

