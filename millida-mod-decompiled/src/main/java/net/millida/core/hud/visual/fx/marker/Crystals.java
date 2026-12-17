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

final class Crystals
extends MarkerMode {
    static final float LONG = 1.0f;
    static final float WIDE = 0.5f;
    static final float LIGHT = 1.3f;
    static final float DARK = 0.6f;
    private final double[] rim = new double[12];

    Crystals() {
    }

    static int count(int points, float detail) {
        return Math.max(6, Math.round((float)Math.max(8, Math.min(30, points + 4)) * detail));
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int count = Crystals.count(look.count, pose.detail);
        float scale = 0.15f * pose.grow;
        for (int c = 0; c < count && !mesh.full(); ++c) {
            float seed1 = (float)Math.sin((float)c * 1.7f + 0.3f) * 0.5f + 0.5f;
            float seed2 = (float)Math.cos((float)c * 2.3f + 0.7f) * 0.5f + 0.5f;
            float seed3 = (float)Math.sin((float)c * 3.1f + 1.1f) * 0.5f + 0.5f;
            double around = pose.phase * 0.95 + Math.PI * 2 * (double)c / (double)count + (double)seed1 * 0.2;
            double r = (double)pose.width * 0.5 + (0.25 + (double)seed3 * 0.15) * (double)pose.radius / (double)Math.max(0.45f, pose.width * 0.85f);
            double cx = pose.x + Math.cos(around) * r;
            double cy = pose.y + (double)(seed2 * pose.height) * 1.05 + Math.sin(pose.phase * 1.3 + (double)c) * 0.03;
            double cz = pose.z + Math.sin(around) * r;
            int color = Crystals.tone(look, pose, seed2);
            if (pose.halos && look.glow > 0.0f) {
                Crystals.sprite(mesh, cx, cy, cz, scale * 1.6f, 0.0f, 0, color, pose.alpha * look.glow * 0.45f);
            }
            double tx = -Math.sin(around);
            double tz = Math.cos(around);
            double ox = Math.cos(around);
            double oz = Math.sin(around);
            double tipX = tx * 1.0 * (double)scale;
            double tipZ = tz * 1.0 * (double)scale;
            for (int k = 0; k < 4; ++k) {
                double a = 1.5707963267948966 * (double)k + pose.phase * 1.8 + (double)c;
                double side = Math.cos(a) * 0.5 * (double)scale;
                double lift = Math.sin(a) * 0.5 * (double)scale;
                this.rim[k * 3] = cx + ox * side;
                this.rim[k * 3 + 1] = cy + lift;
                this.rim[k * 3 + 2] = cz + oz * side;
            }
            int light = Crystals.shade(color, 1.3f);
            int dark = Crystals.shade(color, 0.6f);
            for (int k = 0; k < 4; ++k) {
                int n = (k + 1) % 4;
                boolean upper = this.rim[k * 3 + 1] + this.rim[n * 3 + 1] > cy * 2.0;
                Crystals.triangle(mesh, cx + tipX, cy, cz + tipZ, this.rim[k * 3], this.rim[k * 3 + 1], this.rim[k * 3 + 2], this.rim[n * 3], this.rim[n * 3 + 1], this.rim[n * 3 + 2], upper ? light : color, pose.alpha * 0.8f);
                Crystals.triangle(mesh, cx - tipX, cy, cz - tipZ, this.rim[k * 3], this.rim[k * 3 + 1], this.rim[k * 3 + 2], this.rim[n * 3], this.rim[n * 3 + 1], this.rim[n * 3 + 2], upper ? color : dark, pose.alpha * 0.8f);
            }
            Crystals.stroke(mesh, ribbon, cx - tipX, cy, cz - tipZ, cx + tipX, cy, cz + tipZ, 0.006f * pose.grow, FxColor.hot(color, 0.6f), FxColor.hot(color, 0.6f), pose.alpha * 0.7f);
        }
    }

    static int shade(int argb, float k) {
        int r = Math.min(255, Math.round((float)(argb >> 16 & 0xFF) * k));
        int g = Math.min(255, Math.round((float)(argb >> 8 & 0xFF) * k));
        int b = Math.min(255, Math.round((float)(argb & 0xFF) * k));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}

