/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Chain
extends MarkerMode {
    static final double TURNS = 1.25;

    Chain() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int links = pose.scaled(Math.max(12, Math.min(26, look.count + 4)), 8);
        float r = pose.radius * 1.05f;
        double sweep = 7.853981633974483;
        double rise = (double)pose.height * 0.84;
        double pathLength = Math.sqrt(sweep * (double)r * sweep * (double)r + rise * rise);
        double length = pathLength / (double)links * 0.62;
        double breadth = length * 0.48;
        float half = 0.014f * pose.grow;
        double drift = pose.phase * 0.5;
        for (int i = 0; i < links && !mesh.full(); ++i) {
            double s = Chain.fraction(((double)i + drift) / (double)links);
            double a = pose.phase * 0.6 + s * sweep;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double tx = -sin * (double)r * sweep;
            double ty = rise;
            double tz = cos * (double)r * sweep;
            double norm = Math.sqrt(tx * tx + ty * ty + tz * tz);
            tx /= norm;
            ty /= norm;
            tz /= norm;
            double nx = cos;
            double ny = 0.0;
            double nz = sin;
            if ((i & 1) == 1) {
                nx = ty * sin;
                ny = tz * cos - tx * sin;
                nz = -ty * cos;
                double n = Math.sqrt(nx * nx + ny * ny + nz * nz);
                nx /= n;
                ny /= n;
                nz /= n;
            }
            float edge = (float)Math.min(1.0, Math.min(s, 1.0 - s) * 10.0);
            int color = Chain.tone(look, pose, (float)s);
            Chain.link(mesh, ribbon, look, pose, pose.x + cos * (double)r, pose.y + (double)pose.height * 0.08 + rise * s, pose.z + sin * (double)r, tx, ty, tz, nx, ny, nz, length, breadth, half, color, pose.alpha * edge);
        }
    }
}

