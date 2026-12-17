/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.Palette;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Garland
extends MarkerMode {
    static final double TURNS = 2.5;
    static final int WIRE_STEPS = 90;
    static final int WIRE = -12826052;

    Garland() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        double spin = pose.phase * 0.6;
        ribbon.begin();
        for (int i = 0; i <= 90; ++i) {
            double u = (double)i / 90.0;
            ribbon.add(mesh, Garland.px(pose, u, spin), Garland.py(pose, u), Garland.pz(pose, u, spin), 0.014f * pose.grow, -12826052, pose.alpha * 0.5f);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
        int bulbs = pose.scaled(Math.max(10, Math.min(40, look.count + 8)), 8);
        boolean solid = "solid".equals(look.colorMode);
        for (int b = 0; b < bulbs && !mesh.full(); ++b) {
            double u = ((double)b + 0.5) / (double)bulbs;
            int color = solid ? Palette.hsv((float)(b % 4) * 0.25f + 0.02f, 0.8f, 1.0f) : look.pick((float)b / (float)bulbs, pose.now);
            color = FxColor.hot(color, pose.hot);
            float chase = 0.5f + 0.5f * (float)Math.sin(pose.phase * 5.0 - (double)b * 0.9);
            float lit = 0.45f + 0.55f * chase * chase;
            Garland.glow(mesh, look, pose, Garland.px(pose, u, spin), Garland.py(pose, u), Garland.pz(pose, u, spin), 0.07f * pose.grow * (0.8f + 0.3f * lit), color, pose.alpha * lit);
        }
    }

    private static double radius(MarkerPose pose, double u) {
        return (double)pose.radius * (1.15 - 0.55 * u);
    }

    private static double px(MarkerPose pose, double u, double spin) {
        return pose.x + Math.cos(u * (Math.PI * 2) * 2.5 + spin) * Garland.radius(pose, u);
    }

    private static double py(MarkerPose pose, double u) {
        return pose.y + (double)pose.height * (0.05 + 0.95 * u);
    }

    private static double pz(MarkerPose pose, double u, double spin) {
        return pose.z + Math.sin(u * (Math.PI * 2) * 2.5 + spin) * Garland.radius(pose, u);
    }
}

