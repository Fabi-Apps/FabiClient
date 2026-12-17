/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class ShieldDome {
    static final int LIFE_MS = 1100;
    static final int RINGS = 4;
    static final int AROUND = 16;
    static final int RISE_MS = 220;
    static final float RADIUS = 1.25f;
    private final FxPool.Spec spec = new FxPool.Spec();

    ShieldDome() {
    }

    void play(FxPool pool, int limit, FxLook look, TotemSpot spot) {
        float radius = 1.25f * spot.grow;
        double base = spot.y + 0.05;
        for (int ring = 0; ring < 4; ++ring) {
            double lat0 = 1.5707963267948966 * (double)ring / 4.0;
            double lat1 = 1.5707963267948966 * (double)(ring + 1) / 4.0;
            long at = spot.now + (long)((float)(220 * ring) / 4.0f);
            int color = look.pick((float)ring / 4.0f, spot.now);
            for (int k = 0; k < 16; ++k) {
                double a0 = Math.PI * 2 * (double)k / 16.0;
                double a1 = Math.PI * 2 * (double)(k + 1) / 16.0;
                double r0 = Math.cos(lat0) * (double)radius;
                double y0 = base + Math.sin(lat0) * (double)radius;
                double ax = spot.x + Math.cos(a0) * r0;
                double az = spot.z + Math.sin(a0) * r0;
                this.edge(pool, limit, look, ax, y0, az, spot.x + Math.cos(a1) * r0, y0, spot.z + Math.sin(a1) * r0, color, at, spot.now);
                if ((k & 1) == 0) {
                    double r1 = Math.cos(lat1) * (double)radius;
                    this.edge(pool, limit, look, ax, y0, az, spot.x + Math.cos(a0) * r1, base + Math.sin(lat1) * (double)radius, spot.z + Math.sin(a0) * r1, color, at, spot.now);
                }
                if (ring <= 0 || (k & 1) != 0) continue;
                this.spec.reset(0, 0, at, 1100 - (int)(at - spot.now)).at(ax, y0, az).size(0.02f, 0.06f * spot.grow).colors(FxColor.hot(color, 0.6f), color);
                this.spec.glow = look.glow;
                this.spec.fadeFrom = 0.65f;
                this.spec.flags = 17;
                this.spec.angle = (float)a0;
                pool.spawn(this.spec, limit);
            }
        }
        int top = look.pick(1.0f, spot.now);
        this.spec.reset(0, 0, spot.now + 220L, 880).at(spot.x, base + (double)radius, spot.z).size(0.05f, 0.18f * spot.grow).colors(FxColor.hot(top, 0.6f), top);
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.6f;
        this.spec.flags = 16;
        pool.spawn(this.spec, limit);
        this.spec.reset(1, 1, spot.now, 1100).at(spot.x, base, spot.z).size(radius * 0.6f, radius * 1.05f).colors(FxColor.hot(look.pick(0.0f, spot.now), 0.3f), top);
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.6f;
        pool.spawn(this.spec, limit);
    }

    private void edge(FxPool pool, int limit, FxLook look, double ax, double ay, double az, double bx, double by, double bz, int color, long at, long now) {
        this.spec.reset(3, 5, at, 1100 - (int)(at - now)).at(ax, ay, az).velocity((float)(bx - ax), (float)(by - ay), (float)(bz - az)).size(0.008f, 0.02f).colors(FxColor.hot(color, 0.3f), color);
        this.spec.alpha = 0.75f;
        this.spec.glow = look.glow * 0.7f;
        this.spec.fadeFrom = 0.6f;
        pool.spawn(this.spec, limit);
    }
}

