/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Sakura
extends MarkerMode {
    Sakura() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int petals = pose.scaled(Math.max(10, Math.min(48, look.count * 3 / 2 + 6)), 6);
        float span = pose.height * 1.15f;
        for (int i = 0; i < petals && !mesh.full(); ++i) {
            float seed = Sakura.hash(i, 7);
            double fall = Sakura.fraction((double)seed - pose.phase * (0.09 + 0.05 * (double)Sakura.hash(i, 3)));
            double around = (double)i * 2.399963229728653 + pose.phase * (0.5 + 0.4 * (double)seed);
            double swing = Math.sin(pose.phase * 1.8 + (double)i) * 0.18;
            double rr = (double)pose.radius * (0.85 + 0.35 * (double)Sakura.hash(i, 11)) + swing * 0.3;
            double px = pose.x + Math.cos(around) * rr;
            double py = pose.y + (double)span * fall;
            double pz = pose.z + Math.sin(around) * rr;
            float edge = (float)Math.min(1.0, Math.min(fall * 5.0, (1.0 - fall) * 4.0));
            int color = Sakura.tone(look, pose, seed);
            float half = (0.045f + 0.03f * Sakura.hash(i, 5)) * pose.grow;
            float spin = (float)(pose.phase * (1.5 + (double)seed * 2.0) + (double)seed * (Math.PI * 2));
            if (pose.halos && look.glow > 0.0f && (i & 3) == 0) {
                Sakura.sprite(mesh, px, py, pz, half * 2.6f, 0.0f, 0, color, pose.alpha * edge * look.glow * 0.35f);
            }
            Sakura.sprite(mesh, px, py, pz, half, spin, 7, color, pose.alpha * edge);
        }
        int blossoms = 3;
        for (int b = 0; b < blossoms; ++b) {
            double a = -pose.phase * 0.8 + Math.PI * 2 * (double)b / (double)blossoms;
            double py = pose.y + (double)pose.height * (0.95 + 0.05 * Math.sin(pose.phase * 1.4 + (double)b));
            int color = Sakura.tone(look, pose, (float)b / (float)blossoms);
            for (int p = 0; p < 5; ++p) {
                float angle = (float)(pose.phase * 1.2 + Math.PI * 2 * (double)p / 5.0);
                double bx = pose.x + Math.cos(a) * (double)pose.radius * 0.9 + Math.cos(angle) * 0.05 * (double)pose.grow;
                double bz = pose.z + Math.sin(a) * (double)pose.radius * 0.9 + Math.sin(angle) * 0.05 * (double)pose.grow;
                Sakura.sprite(mesh, bx, py + Math.sin(angle) * 0.05 * (double)pose.grow, bz, 0.05f * pose.grow, angle, 7, color, pose.alpha);
            }
            Sakura.glow(mesh, look, pose, pose.x + Math.cos(a) * (double)pose.radius * 0.9, py, pose.z + Math.sin(a) * (double)pose.radius * 0.9, 0.035f * pose.grow, -1, pose.alpha * 0.8f);
        }
    }
}

