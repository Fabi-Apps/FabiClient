/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillBodies;
import net.millida.core.hud.visual.fx.kill.KillProp;
import net.millida.core.hud.visual.fx.kill.KillSpot;
import net.millida.core.hud.visual.fx.kill.PropScene;

final class Prison
extends PropScene {
    static final int LIFE_MS = 3200;
    static final float FALL_END = 0.34f;
    static final float LOCKED = 0.62f;
    static final float SINK = 2.45f;
    static final float DROP = 6.0f;
    static final float SIZE = 0.95f;
    static final float TALL = 2.4f;
    static final int IRON = -4668720;
    static final int SPARK = -19362;

    Prison() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int n;
        float size = 0.95f * spot.grow;
        float drop = 6.0f * spot.grow;
        float sink = 2.4f * size;
        int body = KillBodies.client().take(spot, 2450L);
        KillProp.Motion motion = (prop, seconds, share, pose) -> {
            float fall = FxEase.inQuad(Prison.span(seconds, 0.0f, 0.34f));
            float down = FxEase.inQuad(Prison.span(seconds, 2.45f, 3.2f));
            float since = seconds - 0.34f;
            float shake = since > 0.0f ? (float)Math.exp(-since * 6.0f) : 0.0f;
            float tug = (float)Math.exp(-Math.pow((seconds - 1.35f) * 9.0f, 2.0)) * 0.5f;
            prop.dy = drop * (1.0f - fall) - sink * down;
            prop.roll = 0.06f * shake * (float)Math.sin(since * 46.0f) + 0.03f * tug * (float)Math.sin(seconds * 60.0f);
            prop.pitch = 0.03f * tug * (float)Math.cos(seconds * 52.0f);
            prop.alpha = 1.0f - Prison.span(share, 0.94f, 1.0f);
            float clang = Prison.span(seconds, 0.62f, 0.74f);
            prop.turn("lock", 0.0f, 0.0f, 0.35f * (1.0f - clang), pose);
            if (prop.additive) {
                float heat = (float)Math.exp(-Math.max(0.0f, seconds - 0.62f) * 2.2f);
                prop.hidden = seconds < 0.62f || heat < 0.03f;
                prop.alpha *= 0.55f * heat;
                prop.color = FxColor.lerp(-19362, look.pick(0.0f, spot.now), 0.35f);
            }
        };
        float heading = Prison.facing(spot);
        this.follow(this.prop("cage", motion, spot, 0L, 3200, spot.x, spot.y, spot.z, heading, size), body);
        KillProp heat = this.follow(this.prop("cage", motion, spot, 0L, 3200, spot.x, spot.y, spot.z, heading, size * 1.01f), body);
        if (heat != null) {
            heat.additive = true;
        }
        long impact = spot.now + 340L;
        long locked = spot.now + 620L;
        int iron = FxColor.lerp(-4668720, look.pick(0.0f, spot.now), 0.3f);
        int spark = FxColor.lerp(-19362, look.pick(1.0f, spot.now), 0.3f);
        float corner = 0.6f * size;
        double top = spot.y + (double)(2.4f * size);
        for (n = 0; n < 4; ++n) {
            double turn = (double)(heading + 1.5707964f * (float)n) + 0.7853981852531433;
            double px = spot.x + Math.sin(turn) * (double)corner;
            double pz = spot.z + Math.cos(turn) * (double)corner;
            this.beam(px, top, pz, px, top + (double)drop, pz, 0.03f * spot.grow, iron, spot.now, 520);
            this.spec.alpha = 0.7f;
            this.spec.fadeFrom = 0.4f;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 2.1f * spot.grow, impact);
        this.spray(pool, limit, spot, random, impact, 16 + look.size, iron, spark, 2.8f * spot.grow, 1.2f, -5.0f, look.glow * 0.4f);
        this.flash(pool, limit, spark, spot.x + (double)(spot.towardX * -corner), spot.y + 1.1 * (double)size, spot.z + (double)(spot.towardZ * -corner), 0.7f * spot.grow, locked);
        for (n = 0; n < 18; ++n) {
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.reset(2, 5, locked + (long)random.nextInt(60), 420 + random.nextInt(280)).at(spot.x - (double)(spot.towardX * corner), spot.y + 1.1 * (double)size, spot.z - (double)(spot.towardZ * corner)).velocity((float)Math.cos(angle) * 2.4f, 0.8f + random.nextFloat() * 2.2f, (float)Math.sin(angle) * 2.4f).size(0.03f, 0.01f).colors(FxColor.hot(spark, 0.5f), spark);
            this.spec.gravity = -8.0f;
            this.spec.drag = 0.8f;
            this.spec.glow = look.glow * 0.5f;
            pool.spawn(this.spec, limit);
        }
        this.groundGlow(pool, limit, spot, iron, 1.4f * spot.grow, impact, 1800, 0.35f);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 1.5f * spot.grow, spot.now + 2450L);
    }
}

