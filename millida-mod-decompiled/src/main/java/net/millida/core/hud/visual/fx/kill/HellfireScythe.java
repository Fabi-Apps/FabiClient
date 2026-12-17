/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillProp;
import net.millida.core.hud.visual.fx.kill.KillSpot;
import net.millida.core.hud.visual.fx.kill.PropScene;

final class HellfireScythe
extends PropScene {
    static final int LIFE_MS = 2500;
    static final float SIZE = 0.3f;
    static final float SWING_START = 0.12f;
    static final float SWING_END = 0.55f;
    static final float FROM = 2.3f;
    static final float TO = -1.7f;
    static final float REACH = 1.25f;
    static final int ARC = 22;
    static final int EMBER = -42476;
    static final int FLAME = -19396;
    static final int CORE = -3896;

    HellfireScythe() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float size = 0.3f * spot.grow;
        float heading = HellfireScythe.facing(spot);
        double middle = spot.middle();
        this.prop("fire_scythe", (prop, seconds, share, pose) -> {
            float swing = FxEase.outCubic(HellfireScythe.span(seconds, 0.12f, 0.55f));
            float settle = HellfireScythe.span(seconds, 0.55f, 1.4f);
            prop.roll = 2.3f + -4.0f * swing - 0.25f * FxEase.outBack(settle) * (1.0f - settle);
            prop.scale = size * FxEase.outBack(HellfireScythe.span(seconds, 0.0f, 0.17f));
            prop.alpha = HellfireScythe.fadeOut(share, 0.55f);
            prop.dy = -0.4f * FxEase.inQuad(HellfireScythe.span(share, 0.55f, 1.0f));
        }, spot, 0L, 2500, spot.x, middle - 0.1, spot.z, heading, size);
        KillProp halo = this.prop("fire_scythe", (prop, seconds, share, pose) -> {
            float swing = FxEase.outCubic(HellfireScythe.span(seconds, 0.12f, 0.55f));
            prop.roll = 2.3f + -4.0f * swing;
            prop.scale = size * 1.06f;
            prop.alpha = 0.55f * (1.0f - HellfireScythe.span(seconds, 0.55f, 1.1f));
            prop.color = -19396;
        }, spot, 0L, 1100, spot.x, middle - 0.1, spot.z, heading, size);
        if (halo != null) {
            halo.additive = true;
        }
        int ember = FxColor.lerp(-42476, look.pick(0.0f, spot.now), 0.2f);
        int flame = FxColor.lerp(-19396, look.pick(1.0f, spot.now), 0.2f);
        float sideX = (float)Math.cos(heading);
        float sideZ = (float)(-Math.sin(heading));
        for (int n = 0; n < 22; ++n) {
            float t = (float)n / 21.0f;
            float angle = 2.3f + -4.0f * t;
            float reach = 1.25f * spot.grow;
            double ax = spot.x - (double)sideX * Math.sin(angle) * (double)reach;
            double ay = middle - 0.1 + Math.cos(angle) * (double)reach;
            double az = spot.z - (double)sideZ * Math.sin(angle) * (double)reach;
            long at = spot.now + (long)(1000.0f * (0.12f + 0.43f * FxEase.outCubic(t) * 0.6f));
            this.spec.reset(0, 0, at, 520).at(ax, ay, az).velocity(0.0f, 0.3f, 0.0f).size(0.32f * spot.grow, 0.08f * spot.grow).colors(-3896, FxColor.lerp(flame, ember, t));
            this.spec.glow = 0.8f;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
        long burn = spot.now + 550L;
        int ring = 34;
        for (int n = 0; n < ring; ++n) {
            float angle = (float)Math.PI * 2 * (float)n / (float)ring;
            float radius = 1.05f * spot.grow;
            this.spec.reset(0, 0, burn + (long)random.nextInt(250), 900 + random.nextInt(700)).at(spot.x + Math.cos(angle) * (double)radius, spot.y + 0.1, spot.z + Math.sin(angle) * (double)radius).velocity(HellfireScythe.spread(random) * 0.1f, 0.9f + random.nextFloat() * 1.1f, HellfireScythe.spread(random) * 0.1f).size(0.2f * spot.grow, 0.04f).colors(FxColor.hot(flame, 0.3f), ember);
            this.spec.glow = 0.7f;
            this.spec.flags = 2;
            this.spec.fadeFrom = 0.4f;
            pool.spawn(this.spec, limit);
        }
        this.spec.reset(1, 1, burn, 1700).at(spot.x, spot.y + 0.03, spot.z).size(1.2f * spot.grow, 1.2f * spot.grow).colors(flame, ember);
        this.spec.glow = 0.9f;
        this.spec.spin = 1.2f;
        this.spec.fadeFrom = 0.65f;
        pool.spawn(this.spec, limit);
        this.groundGlow(pool, limit, spot, ember, 1.5f * spot.grow, burn, 1700, 0.6f);
        int flames = 24 + look.size * 3;
        for (int n = 0; n < flames; ++n) {
            float u = random.nextFloat();
            this.spec.reset(0, 0, burn + (long)random.nextInt(1100), 600 + random.nextInt(400)).at(spot.x + (double)(HellfireScythe.spread(random) * spot.width) * 0.5, spot.y + (double)(u * spot.height), spot.z + (double)(HellfireScythe.spread(random) * spot.width) * 0.5).velocity(HellfireScythe.spread(random) * 0.15f, 1.0f + random.nextFloat(), HellfireScythe.spread(random) * 0.15f).size(0.18f * spot.grow, 0.03f).colors(FxColor.hot(flame, 0.4f), ember);
            this.spec.glow = 0.7f;
            this.spec.flags = 2;
            pool.spawn(this.spec, limit);
        }
        this.flash(pool, limit, flame, spot.x, middle, spot.z, 1.5f * spot.grow, burn);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 1.6f * spot.grow, burn);
    }
}

