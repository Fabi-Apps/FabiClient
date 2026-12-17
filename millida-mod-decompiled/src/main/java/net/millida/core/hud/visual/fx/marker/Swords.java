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

final class Swords
extends MarkerMode {
    static final int GHOSTS = 2;
    static final double GHOST_LAG = 0.09;

    Swords() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int swords = Math.max(2, Math.min(6, look.count / 4));
        float r = pose.radius * 1.15f;
        float blade = 0.55f * pose.grow;
        for (int i = 0; i < swords && !mesh.full(); ++i) {
            int color = Swords.tone(look, pose, (float)i / (float)swords);
            for (int g = 2; g >= 0; --g) {
                double a = pose.phase * 1.3 + Math.PI * 2 * (double)i / (double)swords - (double)g * 0.09;
                double bob = Math.sin(pose.phase * 1.5 + (double)i * 2.1 - (double)g * 0.09) * 0.07;
                double cos = Math.cos(a);
                double sin = Math.sin(a);
                double cx = pose.x + cos * (double)r;
                double cy = pose.y + (double)pose.height * 0.62 + bob;
                double cz = pose.z + sin * (double)r;
                double dx = -sin * 0.85;
                double dy = -0.5;
                double dz = cos * 0.85;
                double norm = Math.sqrt(dx * dx + dy * dy + dz * dz);
                dx /= norm;
                dy /= norm;
                dz /= norm;
                if (g > 0) {
                    Swords.stroke(mesh, ribbon, cx, cy, cz, cx + dx * (double)blade, cy + dy * (double)blade, cz + dz * (double)blade, 0.018f * pose.grow, color, color, pose.alpha * (0.3f / (float)g));
                    continue;
                }
                int edge = FxColor.hot(color, 0.55f);
                ribbon.begin();
                ribbon.add(mesh, cx, cy, cz, 0.032f * pose.grow, color, pose.alpha);
                ribbon.add(mesh, cx + dx * (double)blade * 0.7, cy + dy * (double)blade * 0.7, cz + dz * (double)blade * 0.7, 0.026f * pose.grow, edge, pose.alpha);
                ribbon.add(mesh, cx + dx * (double)blade, cy + dy * (double)blade, cz + dz * (double)blade, 0.002f, edge, pose.alpha);
                Swords.band(mesh, ribbon, look, pose, 2.8f);
                float guard = 0.09f * pose.grow;
                Swords.line(mesh, ribbon, look, pose, cx - cos * (double)guard, cy, cz - sin * (double)guard, cx + cos * (double)guard, cy, cz + sin * (double)guard, 0.018f * pose.grow, color, color, pose.alpha, pose.alpha);
                float grip = 0.11f * pose.grow;
                Swords.stroke(mesh, ribbon, cx, cy, cz, cx - dx * (double)grip, cy - dy * (double)grip, cz - dz * (double)grip, 0.014f * pose.grow, color, color, pose.alpha * 0.9f);
                Swords.glow(mesh, look, pose, cx - dx * (double)grip * 1.2, cy - dy * (double)grip * 1.2, cz - dz * (double)grip * 1.2, 0.03f * pose.grow, edge, pose.alpha);
            }
        }
    }
}

