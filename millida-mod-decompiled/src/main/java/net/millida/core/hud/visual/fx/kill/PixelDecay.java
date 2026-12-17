/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillScene;
import net.millida.core.hud.visual.fx.kill.KillSpot;

final class PixelDecay
extends KillScene {
    static final int COLUMNS = 4;
    static final int LAYERS = 2;

    PixelDecay() {
    }

    static int rows(int size) {
        return 8 + Math.max(1, Math.min(10, size));
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int rows = PixelDecay.rows(look.size);
        float cell = spot.height / (float)rows;
        float across = spot.width / 4.0f;
        for (int row = 0; row < rows; ++row) {
            float up = ((float)row + 0.5f) / (float)rows;
            for (int column = 0; column < 4; ++column) {
                for (int layer = 0; layer < 2; ++layer) {
                    float side = ((float)column + 0.5f) * across - spot.width * 0.5f;
                    float depth = ((float)layer - 0.5f) * across;
                    double px = spot.x + (double)(spot.sideX * side) + (double)(spot.towardX * depth);
                    double pz = spot.z + (double)(spot.sideZ * side) + (double)(spot.towardZ * depth);
                    double py = spot.y + (double)(spot.height * up);
                    int color = look.pick(up, spot.now);
                    float drift = 0.25f + 0.5f * random.nextFloat();
                    this.spec.reset(0, 6, spot.now, 1100 + random.nextInt(500)).at(px, py, pz).velocity(spot.sideX * side * 1.6f + PixelDecay.spread(random) * drift, 0.15f * random.nextFloat(), spot.sideZ * side * 1.6f + PixelDecay.spread(random) * drift).size(cell * 0.55f * spot.grow, cell * 0.12f).colors(FxColor.hot(color, 0.25f * random.nextFloat()), color);
                    this.spec.gravity = 0.8f + 3.4f * up;
                    this.spec.drag = 1.1f;
                    this.spec.angle = random.nextFloat() * 0.3f;
                    this.spec.spin = PixelDecay.spread(random) * 3.0f;
                    this.spec.glow = look.glow * 0.4f;
                    this.spec.fadeFrom = 0.45f;
                    pool.spawn(this.spec, limit);
                }
            }
        }
        this.flash(pool, limit, look.pick(0.0f, spot.now), spot.x, spot.middle(), spot.z, 1.1f * spot.grow, spot.now);
    }
}

