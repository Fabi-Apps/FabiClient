/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillSpot;
import net.millida.core.hud.visual.fx.kill.PropScene;

final class ThunderCloud
extends PropScene {
    static final int LIFE_MS = 2700;
    static final float SIZE = 2.1f;
    static final float LIFT = 1.5f;
    static final long[] STRIKES = new long[]{450L, 800L, 1150L, 1600L};
    static final int STEPS = 7;
    static final int CLOUD = -8551016;
    static final int BOLT = -4201217;
    static final int CORE = -1;

    ThunderCloud() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float size = 2.1f * spot.grow;
        double base = spot.y + (double)spot.height + (double)(1.5f * spot.grow);
        this.prop("storm_cloud", (prop, seconds, share, pose) -> {
            float grow = FxEase.outBack(ThunderCloud.span(seconds, 0.0f, 0.35f));
            prop.scale = size * Math.max(0.01f, grow) * (1.0f - 0.4f * FxEase.inQuad(ThunderCloud.span(share, 0.85f, 1.0f)));
            prop.alpha = ThunderCloud.fadeOut(share, 0.8f);
            prop.color = ThunderCloud.flashed(seconds);
            prop.animate("animation.nuage_orage.idle", seconds, pose);
        }, spot, 0L, 2700, spot.x, base, spot.z, ThunderCloud.facing(spot), size);
        int bolt = FxColor.lerp(-4201217, look.pick(0.0f, spot.now), 0.4f);
        double cloudBottom = base + 0.4 * (double)spot.grow;
        for (long strike : STRIKES) {
            long at = spot.now + strike;
            double fromX = spot.x + (double)ThunderCloud.spread(random) * 0.5 * (double)spot.grow;
            double fromZ = spot.z + (double)ThunderCloud.spread(random) * 0.5 * (double)spot.grow;
            double toX = spot.x + (double)ThunderCloud.spread(random) * 0.25 * (double)spot.width;
            double toZ = spot.z + (double)ThunderCloud.spread(random) * 0.25 * (double)spot.width;
            this.bolt(pool, limit, look, random, fromX, cloudBottom, fromZ, toX, spot.y, toZ, bolt, at);
            this.flash(pool, limit, bolt, toX, spot.middle(), toZ, 1.3f * spot.grow, at);
            this.shock(pool, limit, look, toX, spot.y + 0.04, toZ, 1.5f * spot.grow, at);
            this.spray(pool, limit, spot, random, at, 8 + look.size, bolt, -1, 1.8f * spot.grow, 3.0f, -9.0f, look.glow);
        }
        this.glowAt(pool, limit, -12563866, spot.x, base + 0.6 * (double)spot.grow, spot.z, 2.6f * spot.grow, spot.now, 2400, 0.25f);
    }

    static int flashed(float seconds) {
        long ms = (long)(seconds * 1000.0f);
        for (long strike : STRIKES) {
            long since = ms - strike;
            if (since < 0L || since >= 140L) continue;
            return FxColor.lerp(-985345, -8551016, (float)since / 140.0f);
        }
        return -8551016;
    }

    private void bolt(FxPool pool, int limit, FxLook look, Random random, double ax, double ay, double az, double bx, double by, double bz, int color, long at) {
        double px = ax;
        double py = ay;
        double pz = az;
        for (int step = 1; step <= 7; ++step) {
            float t = (float)step / 7.0f;
            double jitter = step == 7 ? 0.0 : 0.28;
            double nx = ax + (bx - ax) * (double)t + (double)ThunderCloud.spread(random) * jitter;
            double ny = ay + (by - ay) * (double)t;
            double nz = az + (bz - az) * (double)t + (double)ThunderCloud.spread(random) * jitter;
            this.beam(px, py, pz, nx, ny, nz, 0.11f, color, at, 260);
            this.spec.glow = Math.max(0.6f, look.glow);
            this.spec.fadeFrom = 0.3f;
            this.spec.flags = 4;
            pool.spawn(this.spec, limit);
            this.beam(px, py, pz, nx, ny, nz, 0.04f, -1, at, 220);
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
            if (step == 3 || step == 5) {
                double side = (double)ThunderCloud.spread(random) * 0.6;
                this.beam(nx, ny, nz, nx + side, ny - 0.5, nz + (double)ThunderCloud.spread(random) * 0.6, 0.05f, color, at + 30L, 180);
                this.spec.glow = look.glow;
                this.spec.flags = 4;
                pool.spawn(this.spec, limit);
            }
            px = nx;
            py = ny;
            pz = nz;
        }
    }
}

