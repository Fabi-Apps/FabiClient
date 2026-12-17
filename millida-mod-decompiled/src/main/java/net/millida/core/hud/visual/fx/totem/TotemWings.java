/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class TotemWings {
    static final int FRAMES = 5;
    static final int FRAME_MS = 200;
    static final int OVERLAP_MS = 60;
    static final int FEATHERS = 6;
    static final int PER_FEATHER = 5;
    static final double FLAP = 0.32;
    static final float BACK = 0.25f;
    private final FxPool.Spec spec = new FxPool.Spec();

    TotemWings() {
    }

    void play(FxPool pool, int limit, FxLook look, TotemSpot spot) {
        double rootY = spot.y + (double)spot.height * 0.75;
        int root = look.pick(0.0f, spot.now);
        int tip = look.pick(1.0f, spot.now);
        for (int frame = 0; frame < 5; ++frame) {
            long at = spot.now + (long)frame * 200L;
            int life = frame == 4 ? 400 : 260;
            double flap = (frame & 1) == 0 ? 0.32 : -0.192;
            float open = frame == 0 ? 0.7f : 1.0f;
            for (int sideSign = -1; sideSign <= 1; sideSign += 2) {
                for (int f = 0; f < 6; ++f) {
                    float t = (float)f / 5.0f;
                    double angle = Math.toRadians(-10.0f + 115.0f * t) + flap * (1.0 - (double)t * 0.5);
                    float length = (1.15f - 0.45f * t) * spot.grow * open;
                    for (int p = 1; p <= 5; ++p) {
                        float along = length * (float)p / 5.0f;
                        float out = 0.12f + (float)Math.cos(angle) * along;
                        float lift = (float)Math.sin(angle) * along;
                        float back = 0.25f + along * 0.3f;
                        int color = FxColor.lerp(root, tip, (float)p / 5.0f);
                        this.spec.reset(0, p == 5 ? 7 : 0, at, life).at(spot.x + (double)(spot.rightX * out * (float)sideSign) - (double)(spot.forwardX * back), rootY + (double)lift, spot.z + (double)(spot.rightZ * out * (float)sideSign) - (double)(spot.forwardZ * back)).size(0.15f * spot.grow, (0.17f - 0.012f * (float)p) * spot.grow).colors(FxColor.hot(color, 0.25f), color);
                        this.spec.angle = (float)(sideSign > 0 ? -angle : angle + Math.PI);
                        this.spec.glow = look.glow * 0.6f;
                        this.spec.fadeFrom = frame == 4 ? 0.4f : 0.75f;
                        pool.spawn(this.spec, limit);
                    }
                }
            }
        }
    }
}

