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
import net.millida.core.hud.visual.fx.marker.PixelArt;

final class Cards
extends MarkerMode {
    static final float HALF_WIDE = 0.2f;
    static final float HALF_TALL = 0.29f;

    Cards() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int cards = Math.max(3, Math.min(6, look.count / 4));
        float wide = 0.2f * pose.grow * (0.5f + 0.5f * pose.appear);
        float tall = 0.29f * pose.grow * (0.5f + 0.5f * pose.appear);
        double r = (double)pose.radius * 1.25;
        for (int i = 0; i < cards && !mesh.full(); ++i) {
            double a = pose.phase * 0.9 + Math.PI * 2 * (double)i / (double)cards;
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            double tx = -oz;
            double tz = ox;
            double cx = pose.x + ox * r;
            double cy = pose.y + (double)pose.height * (0.55 + 0.1 * Math.sin(pose.phase * 1.3 + (double)i * 2.0));
            double cz = pose.z + oz * r;
            double flip = Math.sin(pose.phase * 0.8 + (double)i) * 0.6;
            double rx = tx * Math.cos(flip) + ox * Math.sin(flip);
            double rz = tz * Math.cos(flip) + oz * Math.sin(flip);
            double nx = ox * Math.cos(flip) - tx * Math.sin(flip);
            double nz = oz * Math.cos(flip) - tz * Math.sin(flip);
            double roll = (double)pose.flash * (Math.PI * 2);
            double ux = nx * Math.sin(roll);
            double uy = Math.cos(roll);
            double uz = nz * Math.sin(roll);
            int color = Cards.tone(look, pose, (float)i / (float)cards);
            int border = FxColor.hot(color, 0.55f);
            if (pose.halos && look.glow > 0.0f) {
                Cards.sprite(mesh, cx, cy, cz, tall * 1.8f, 0.0f, 0, color, pose.alpha * look.glow * 0.3f);
            }
            Cards.panel(mesh, cx, cy, cz, rx * (double)wide, 0.0, rz * (double)wide, ux * (double)tall, uy * (double)tall, uz * (double)tall, color, pose.alpha * 0.22f);
            double x0 = cx - rx * (double)wide - ux * (double)tall;
            double y0 = cy - uy * (double)tall;
            double z0 = cz - rz * (double)wide - uz * (double)tall;
            double x1 = cx + rx * (double)wide - ux * (double)tall;
            double z1 = cz + rz * (double)wide - uz * (double)tall;
            double x2 = cx + rx * (double)wide + ux * (double)tall;
            double y2 = cy + uy * (double)tall;
            double z2 = cz + rz * (double)wide + uz * (double)tall;
            double x3 = cx - rx * (double)wide + ux * (double)tall;
            double z3 = cz - rz * (double)wide + uz * (double)tall;
            float thin = 0.008f * pose.grow;
            Cards.stroke(mesh, ribbon, x0, y0, z0, x1, y0, z1, thin, border, border, pose.alpha);
            Cards.stroke(mesh, ribbon, x1, y0, z1, x2, y2, z2, thin, border, border, pose.alpha);
            Cards.stroke(mesh, ribbon, x2, y2, z2, x3, y2, z3, thin, border, border, pose.alpha);
            Cards.stroke(mesh, ribbon, x3, y2, z3, x0, y0, z0, thin, border, border, pose.alpha);
            float pixel = wide * 1.3f / 7.0f;
            PixelArt.draw(mesh, PixelArt.SUITS[i % PixelArt.SUITS.length], cx, cy, cz, (float)(rx * (double)pixel), 0.0f, (float)(rz * (double)pixel), (float)(ux * (double)pixel), (float)(uy * (double)pixel), (float)(uz * (double)pixel), FxColor.hot(color, 0.3f), pose.alpha);
        }
    }
}

