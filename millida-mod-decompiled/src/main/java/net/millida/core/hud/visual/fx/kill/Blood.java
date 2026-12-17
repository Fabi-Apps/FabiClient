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

final class Blood
extends KillScene {
    static final int FRESH = -4189154;
    static final int DRIED = -10877424;
    static final int POOL_MS = 2600;

    Blood() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        double chest = spot.y + (double)spot.height * 0.6;
        double floor = spot.y + 0.03;
        int drops = 24 + look.size * 4;
        for (int n = 0; n < drops; ++n) {
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float speed = (1.2f + random.nextFloat() * 2.4f) * spot.grow;
            int color = Blood.tone(random.nextFloat());
            this.spec.reset(0, 0, spot.now, 900 + random.nextInt(500)).at(spot.x, floor, spot.z).velocity((float)Math.cos(angle) * speed, 2.6f + random.nextFloat() * 2.8f, (float)Math.sin(angle) * speed).size(0.08f * spot.grow, 0.05f * spot.grow).colors(color, -10877424);
            this.spec.drag = 1.4f;
            this.spec.gravity = -11.0f;
            this.spec.fadeFrom = 0.7f;
            this.spec.flags = 32;
            pool.spawn(this.spec, limit);
        }
        int spray = 12 + look.size * 2;
        for (int n = 0; n < spray; ++n) {
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float speed = 2.5f + random.nextFloat() * 2.5f;
            int color = Blood.tone(random.nextFloat());
            this.spec.reset(2, 5, spot.now, 420 + random.nextInt(200)).at(spot.x, chest, spot.z).velocity((float)Math.cos(angle) * speed, 1.5f + random.nextFloat() * 2.0f, (float)Math.sin(angle) * speed).size(0.05f, 0.03f).colors(color, -10877424);
            this.spec.drag = 2.5f;
            this.spec.gravity = -9.0f;
            pool.spawn(this.spec, limit);
        }
        int splats = 5 + look.size / 2;
        for (int n = 0; n < splats; ++n) {
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float reach = random.nextFloat() * 0.9f * spot.grow;
            int color = Blood.tone(random.nextFloat());
            this.spec.reset(1, 0, spot.now + 250L + (long)random.nextInt(250), 2600).at(spot.x + Math.cos(angle) * (double)reach, floor, spot.z + Math.sin(angle) * (double)reach).size(0.02f, (0.18f + random.nextFloat() * 0.22f) * spot.grow).colors(color, -10877424);
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.fadeFrom = 0.75f;
            pool.spawn(this.spec, limit);
        }
    }

    private static int tone(float t) {
        return FxColor.lerp(-4189154, -10877424, t * 0.4f);
    }
}

