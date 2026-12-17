/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxTiles {
    public static final int MAX_TILES = 60;
    static final float LIFT = 0.012f;
    static final float EDGE = 0.5f;
    static final int TILE_LIFE_MS = 420;
    static final float FADE_POWER = 0.6f;
    static final int[] CORNER_X = new int[]{-1, 1, 1, -1};
    static final int[] CORNER_Z = new int[]{-1, -1, 1, 1};
    private final FxPool.Spec spec = new FxPool.Spec();

    static boolean ground(int kind) {
        return kind == 1 || kind == 7 || kind == 5;
    }

    static boolean open(int kind) {
        return kind == 0 || kind == 6;
    }

    static int surface(WorldProbe probe, int bx, int floorY, int bz) {
        if (probe == null) {
            return floorY;
        }
        for (int dy = 0; dy <= 2; ++dy) {
            int up = floorY + (dy == 2 ? -1 : dy);
            if (!FxTiles.ground(probe.kind(bx, up - 1, bz)) || !FxTiles.open(probe.kind(bx, up, bz))) continue;
            return up;
        }
        return -2147483647;
    }

    public int wave(FxPool pool, int limit, FxLook look, double x, double y, double z, float reach, int duration, boolean outline, long now) {
        return this.wave(pool, limit, look, VisualEffects.client().probe(), x, y, z, reach, duration, outline, now);
    }

    int wave(FxPool pool, int limit, FxLook look, WorldProbe probe, double x, double y, double z, float reach, int duration, boolean outline, long now) {
        int floorY = (int)Math.floor(y + 0.01);
        int cx = (int)Math.floor(x);
        int cz = (int)Math.floor(z);
        int span = (int)Math.ceil(reach);
        int laid = 0;
        for (int ring = 0; ring <= span && laid < 60; ++ring) {
            for (int dx = -ring; dx <= ring && laid < 60; ++dx) {
                for (int dz = -ring; dz <= ring && laid < 60; ++dz) {
                    int top;
                    double tz;
                    double tx;
                    double distance;
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring || (distance = Math.sqrt(((tx = (double)(cx + dx) + 0.5) - x) * (tx - x) + ((tz = (double)(cz + dz) + 0.5) - z) * (tz - z))) > (double)reach || (top = FxTiles.surface(probe, cx + dx, floorY, cz + dz)) == -2147483647) continue;
                    float share = (float)(distance / (double)reach);
                    float strength = (float)Math.pow(1.0f - share, 0.6f);
                    long born = now + (long)(FxEase.clamp(share) * (float)duration * 0.75f);
                    this.tile(pool, limit, look, tx, (float)top + 0.012f, tz, share, strength, born, outline);
                    ++laid;
                }
            }
        }
        return laid;
    }

    private void tile(FxPool pool, int limit, FxLook look, double x, double y, double z, float share, float strength, long born, boolean outline) {
        int color = look.pick(share, born);
        this.spec.reset(1, 6, born, 420).at(x, y, z).size(0.36f, 0.5f).colors(FxColor.hot(color, 0.35f), color);
        this.spec.alpha = 0.55f * strength;
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.25f;
        pool.spawn(this.spec, limit);
        if (!outline) {
            return;
        }
        float width = 0.012f + 0.02f * strength;
        for (int side = 0; side < 4; ++side) {
            int next = (side + 1) % 4;
            double ax = x + (double)((float)CORNER_X[side] * 0.5f);
            double az = z + (double)((float)CORNER_Z[side] * 0.5f);
            double bx = x + (double)((float)CORNER_X[next] * 0.5f);
            double bz = z + (double)((float)CORNER_Z[next] * 0.5f);
            this.spec.reset(3, 5, born, 420).at(ax, y + 0.004, az).velocity((float)(bx - ax), 0.0f, (float)(bz - az)).size(width, width * 0.6f).colors(FxColor.hot(color, 0.5f), color);
            this.spec.alpha = strength;
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
    }
}

