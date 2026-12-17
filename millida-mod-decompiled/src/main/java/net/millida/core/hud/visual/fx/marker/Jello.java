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

final class Jello
extends MarkerMode {
    static final int STEPS = 40;
    static final double LAG = 1.0;
    static final double SPEED = 1.6;
    static final float CURTAIN = 0.85f;

    Jello() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        float wave;
        double a;
        int i;
        double t = pose.phase * 1.6;
        double ringY = Jello.level(pose, t);
        double tailY = Jello.level(pose, t - 1.0);
        float r = pose.radius * 0.85f;
        float lastX = 0.0f;
        float lastZ = 0.0f;
        int lastColor = 0;
        for (i = 0; i <= 40 && !mesh.full(); ++i) {
            a = Math.PI * 2 * (double)i / 40.0;
            wave = (float)i / 40.0f;
            float x = Jello.relX(mesh, pose.x + Math.cos(a) * (double)r);
            float z = Jello.relZ(mesh, pose.z + Math.sin(a) * (double)r);
            int color = Jello.tone(look, pose, wave < 0.5f ? wave * 2.0f : (1.0f - wave) * 2.0f);
            if (i > 0) {
                mesh.wall(lastX, lastZ, Jello.relY(mesh, tailY), Jello.relY(mesh, ringY), lastColor, 0.0f, lastColor, pose.alpha * 0.85f, x, z, Jello.relY(mesh, tailY), Jello.relY(mesh, ringY), color, 0.0f, color, pose.alpha * 0.85f);
            }
            lastX = x;
            lastZ = z;
            lastColor = color;
        }
        ribbon.begin();
        for (i = 0; i <= 40; ++i) {
            a = Math.PI * 2 * (double)i / 40.0;
            wave = (float)i / 40.0f;
            int color = FxColor.hot(Jello.tone(look, pose, wave < 0.5f ? wave * 2.0f : (1.0f - wave) * 2.0f), 0.3f);
            ribbon.add(mesh, pose.x + Math.cos(a) * (double)r, ringY, pose.z + Math.sin(a) * (double)r, 0.045f * pose.grow, color, pose.alpha);
        }
        Jello.band(mesh, ribbon, look, pose, 3.4f);
    }

    private static double level(MarkerPose pose, double t) {
        double y = (double)pose.height / 1.7 + (double)pose.height / 2.0 * Math.cos(t);
        return pose.y + Math.max(0.05, Math.min((double)pose.height, y));
    }
}

