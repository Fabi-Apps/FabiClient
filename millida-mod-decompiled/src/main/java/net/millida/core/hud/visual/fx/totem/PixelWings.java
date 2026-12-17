/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class PixelWings {
    static final String[] SHAPE = new String[]{".......ccdd.", ".....ccbbcdd", "...ccbbbbcc.", ".cbbbaabbc..", "cbbaaaabbc..", "baaa.aabb...", "aa...aab....", "......a....."};
    static final int ROOT_ROW = 4;
    static final float[] POSES = new float[]{0.45f, 0.1f};
    static final int[] HOLD_MS = new int[]{160, 520};
    static final float ROOT_OUT = 0.12f;
    static final float SWEEP = 0.28f;
    private final FxPool.Spec spec = new FxPool.Spec();

    PixelWings() {
    }

    void play(FxPool pool, int limit, TotemSpot spot, double x, double y, double z, int[] palette, float pixel, float rise, float drag, float glow, long from) {
        long at = from;
        for (int pose = 0; pose < POSES.length; ++pose) {
            boolean last = pose == POSES.length - 1;
            int life = HOLD_MS[pose] + (last ? 0 : 40);
            float cos = (float)Math.cos(POSES[pose]);
            float sin = (float)Math.sin(POSES[pose]);
            for (int row = 0; row < SHAPE.length; ++row) {
                String line = SHAPE[row];
                for (int col = 0; col < line.length(); ++col) {
                    int tone = line.charAt(col) - 97;
                    if (tone < 0 || tone >= palette.length) continue;
                    float out = 0.12f + (float)col * pixel;
                    float up = (float)(4 - row) * pixel;
                    float turnedOut = out * cos - up * sin;
                    float turnedUp = out * sin + up * cos;
                    float back = 0.22f + turnedOut * 0.28f;
                    for (int side = -1; side <= 1; side += 2) {
                        this.spec.reset(0, 7, at, life).at(x + (double)(spot.rightX * turnedOut * (float)side) - (double)(spot.forwardX * back), y + (double)turnedUp, z + (double)(spot.rightZ * turnedOut * (float)side) - (double)(spot.forwardZ * back)).velocity(0.0f, rise, 0.0f).size(pixel * 0.78f, pixel * 0.78f).colors(palette[tone], palette[tone]);
                        this.spec.angle = (float)(side > 0 ? (double)(POSES[pose] - 0.6f) : 3.741592677431651 - (double)POSES[pose]);
                        this.spec.drag = drag;
                        this.spec.glow = glow * (0.4f + 0.2f * (float)tone);
                        this.spec.fadeFrom = last ? 0.45f : 0.95f;
                        pool.spawn(this.spec, limit);
                    }
                }
            }
            at += (long)HOLD_MS[pose];
        }
    }
}

