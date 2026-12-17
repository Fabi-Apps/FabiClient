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

final class Snap
extends KillScene {
    static final int DUST = -7570842;
    static final int SWEEP_MS = 700;
    static final float DUST_SHARE = 0.55f;

    Snap() {
    }

    static int specks(int size) {
        return 70 + Math.max(1, Math.min(10, size)) * 9;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int specks = Snap.specks(look.size);
        float wind = 0.9f + 0.1f * (float)look.size;
        for (int n = 0; n < specks; ++n) {
            float side = Snap.spread(random) * spot.width * 0.5f;
            float depth = Snap.spread(random) * spot.width * 0.3f;
            float up = random.nextFloat();
            float order = (side / spot.width + 0.5f) * 0.6f + (1.0f - up) * 0.4f;
            long at = spot.now + (long)(order * 700.0f) + (long)random.nextInt(80);
            int color = FxColor.lerp(look.pick(up, spot.now), -7570842, 0.55f * random.nextFloat());
            boolean square = (n & 1) == 0;
            this.spec.reset(0, square ? 6 : 0, at, 1300 + random.nextInt(700)).at(spot.x + (double)(spot.sideX * side) + (double)(spot.towardX * depth), spot.y + (double)(spot.height * up), spot.z + (double)(spot.sideZ * side) + (double)(spot.towardZ * depth)).velocity(spot.sideX * wind * (0.6f + random.nextFloat()) + Snap.spread(random) * 0.2f, 0.25f + random.nextFloat() * 0.45f, spot.sideZ * wind * (0.6f + random.nextFloat()) + Snap.spread(random) * 0.2f).size((square ? 0.05f : 0.065f) * spot.grow, 0.012f).colors(color, -7570842);
            this.spec.drag = 0.7f;
            this.spec.gravity = 0.35f;
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = Snap.spread(random) * 4.0f;
            this.spec.glow = look.glow * 0.3f;
            this.spec.fadeFrom = 0.35f;
            this.spec.flags = 2;
            pool.spawn(this.spec, limit);
        }
    }
}

