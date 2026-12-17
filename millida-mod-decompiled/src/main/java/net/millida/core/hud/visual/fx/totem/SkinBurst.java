/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class SkinBurst {
    static final float AHEAD = 1.3f;
    static final float PICTURE = 0.9f;
    static final int HOLD_MS = 160;
    static final int OPAQUE = 128;
    private final FxPool.Spec spec = new FxPool.Spec();

    SkinBurst() {
    }

    static int pieces(int[] sprite) {
        int count = 0;
        for (int i = 0; i < 256; ++i) {
            if ((sprite[i] >>> 24 & 0xFF) < 128) continue;
            ++count;
        }
        return count;
    }

    void play(FxPool pool, int limit, FxLook look, TotemSpot spot, int[] sprite, Random random) {
        int size = 16;
        boolean still = !FxScene.lowQuality();
        float cell = 0.9f * spot.grow / (float)size;
        double cx = spot.x + (double)(spot.forwardX * 1.3f);
        double cy = spot.y + (double)spot.height * 0.85;
        double cz = spot.z + (double)(spot.forwardZ * 1.3f);
        for (int row = 0; row < size; ++row) {
            for (int column = 0; column < size; ++column) {
                long at;
                int argb = sprite[row * size + column];
                if ((argb >>> 24 & 0xFF) < 128) continue;
                float right = ((float)column - (float)(size - 1) * 0.5f) * cell;
                float up = ((float)(size - 1) * 0.5f - (float)row) * cell;
                double px = cx + (double)(spot.rightX * right);
                double pz = cz + (double)(spot.rightZ * right);
                double py = cy + (double)up;
                float outward = (2.4f + random.nextFloat() * 2.2f) * spot.grow;
                float length = (float)Math.sqrt(right * right + up * up) + 0.001f;
                float dirX = spot.rightX * right / length;
                float dirZ = spot.rightZ * right / length;
                float dirY = up / length;
                int color = 0xFF000000 | argb & 0xFFFFFF;
                long l = at = still ? spot.now + 160L + (long)(length / cell * 6.0f) : spot.now;
                if (still) {
                    this.spec.reset(0, 6, spot.now, (int)(at - spot.now) + 40).at(px, py, pz).size(cell * 0.55f, cell * 0.55f).colors(color, color);
                    this.spec.fadeFrom = 0.9f;
                    pool.spawn(this.spec, limit);
                }
                this.spec.reset(0, 6, at, 1100 + random.nextInt(500)).at(px, py, pz).velocity(dirX * outward + spot.forwardX * 0.6f * SkinBurst.spread(random), dirY * outward + 1.2f, dirZ * outward + spot.forwardZ * 0.6f * SkinBurst.spread(random)).size(cell * 0.55f, cell * 0.2f).colors(FxColor.hot(color, 0.15f), color);
                this.spec.drag = 2.4f;
                this.spec.gravity = -3.0f;
                this.spec.angle = random.nextFloat() * 0.4f;
                this.spec.spin = SkinBurst.spread(random) * 8.0f;
                this.spec.glow = look.glow * 0.5f;
                this.spec.fadeFrom = 0.5f;
                pool.spawn(this.spec, limit);
            }
        }
    }

    static float spread(Random random) {
        return random.nextFloat() * 2.0f - 1.0f;
    }
}

