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

final class Bloom
extends MarkerMode {
    static final float[] LAYERS = new float[]{0.95f, 0.55f, 0.3f, 0.14f};
    static final float[] LAYER_ALPHA = new float[]{0.22f, 0.35f, 0.55f, 0.9f};
    private final double[] spot = new double[3];

    Bloom() {
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        Bloom.front(mesh, pose, pose.middle(), this.spot);
        double cy = this.spot[1];
        float breathe = 1.0f + 0.08f * (float)Math.sin(pose.phase * 2.4) + pose.flash * 0.35f;
        float strength = 0.5f + 0.5f * Math.max(look.glow, 0.2f);
        for (int layer = 0; layer < LAYERS.length; ++layer) {
            float t = (float)layer / (float)(LAYERS.length - 1);
            int color = layer == LAYERS.length - 1 ? FxColor.hot(Bloom.tone(look, pose, t), 0.6f) : Bloom.tone(look, pose, t);
            Bloom.sprite(mesh, this.spot[0], cy, this.spot[2], LAYERS[layer] * pose.height * breathe * (0.5f + 0.5f * pose.appear), (float)(pose.phase * (double)(layer + 1) * 0.3), 0, color, pose.alpha * LAYER_ALPHA[layer] * strength);
        }
        int beads = Math.max(6, Math.min(16, look.count / 2 + 4));
        for (int b = 0; b < beads && !mesh.full(); ++b) {
            double a = pose.phase * 1.4 + Math.PI * 2 * (double)b / (double)beads;
            double wave = Math.sin(pose.phase * 2.0 + (double)b * 0.8) * 0.12;
            float t = (float)b / (float)beads;
            double reach = (double)pose.radius * 1.05;
            Bloom.glow(mesh, look, pose, pose.x + Math.cos(a) * reach, cy + wave, pose.z + Math.sin(a) * reach, 0.05f * pose.grow, Bloom.tone(look, pose, t), pose.alpha * 0.85f);
        }
    }
}

