/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillSpot;

final class RagdollAccents {
    static final int DUST = -2503240;
    static final int STAR_GOLD = -8090;
    static final int STARS = 3;
    static final int MOTES = 22;
    private final FxPool.Spec spec = new FxPool.Spec();

    RagdollAccents() {
    }

    void play(int motion, FxPool pool, int limit, FxLook look, KillSpot spot, float push, Random random) {
        switch (motion) {
            case 1: {
                this.dust(pool, limit, spot.x - (double)(spot.towardX * spot.height) * 0.55, spot.y, spot.z - (double)(spot.towardZ * spot.height) * 0.55, spot.now + 750L + 420L, 0.8f, random);
                break;
            }
            case 2: {
                this.knockout(pool, limit, spot, random);
                break;
            }
            case 3: {
                this.knockback(pool, limit, look, spot, push, random);
                break;
            }
            case 4: {
                this.telekinesis(pool, limit, look, spot, random);
                break;
            }
        }
    }

    private void knockout(FxPool pool, int limit, KillSpot spot, Random random) {
        double headX = spot.x + (double)(spot.towardX * spot.height) * 0.85;
        double headZ = spot.z + (double)(spot.towardZ * spot.height) * 0.85;
        long landed = spot.now + 700L;
        this.dust(pool, limit, (spot.x + headX) * 0.5, spot.y, (spot.z + headZ) * 0.5, landed, 1.1f, random);
        for (int n = 0; n < 3; ++n) {
            this.spec.reset(0, 2, landed + 60L, 1500).at(headX, spot.y + 0.42, headZ).size(0.1f * spot.grow, 0.13f * spot.grow).colors(-1, -8090);
            this.spec.swirlRadius = 0.24f * spot.grow;
            this.spec.swirlSpeed = 5.5f;
            this.spec.angle = (float)(Math.PI * 2 * (double)n / 3.0);
            this.spec.spin = 3.0f;
            this.spec.glow = 0.7f;
            this.spec.fadeFrom = 0.7f;
            this.spec.flags = 16;
            pool.spawn(this.spec, limit);
        }
    }

    private void knockback(FxPool pool, int limit, FxLook look, KillSpot spot, float push, Random random) {
        float reach = push * 1.45f;
        int hit = look.pick(0.0f, spot.now);
        for (int n = 0; n < 10; ++n) {
            float side = (random.nextFloat() - 0.5f) * 2.4f;
            this.spec.reset(2, 0, spot.now, 260 + random.nextInt(160)).at(spot.x, spot.y + (double)spot.height * 0.6, spot.z).velocity(spot.towardX * 7.0f + spot.sideX * side, 1.2f + random.nextFloat() * 1.5f, spot.towardZ * 7.0f + spot.sideZ * side).size(0.03f, 0.01f).colors(FxColor.hot(hit, 0.5f), hit);
            this.spec.drag = 3.0f;
            this.spec.glow = look.glow;
            pool.spawn(this.spec, limit);
        }
        int steps = 7;
        for (int n = 1; n <= steps; ++n) {
            float t = (float)n / (float)(steps + 1);
            long at = spot.now + (long)(600.0f * t);
            double height = spot.height * (0.56f * (1.0f - t) + 0.1f * t) + 4.4f * t * (1.0f - t);
            this.spec.reset(0, 0, at, 380).at(spot.x + (double)(spot.towardX * reach * t), spot.y + height, spot.z + (double)(spot.towardZ * reach * t)).size(0.16f * spot.grow, 0.04f).colors(FxColor.hot(hit, 0.3f), hit);
            this.spec.alpha = 0.55f;
            this.spec.glow = look.glow * 0.6f;
            pool.spawn(this.spec, limit);
        }
        this.dust(pool, limit, spot.x + (double)(spot.towardX * reach), spot.y, spot.z + (double)(spot.towardZ * reach), spot.now + 600L, 1.2f, random);
    }

    private void telekinesis(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int first = look.pick(0.0f, spot.now);
        int second = look.pick(1.0f, spot.now);
        int life = 2250;
        this.spec.reset(1, 1, spot.now, life).at(spot.x, spot.y + 0.03, spot.z).size(0.3f * spot.grow, 1.1f * spot.grow).colors(FxColor.hot(first, 0.3f), second);
        this.spec.spin = 1.5f;
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.75f;
        pool.spawn(this.spec, limit);
        this.spec.reset(1, 6, spot.now + 120L, life - 120).at(spot.x, spot.y + 0.04, spot.z).size(0.2f * spot.grow, 0.75f * spot.grow).colors(first, second);
        this.spec.spin = -2.2f;
        this.spec.glow = look.glow * 0.6f;
        this.spec.fadeFrom = 0.75f;
        pool.spawn(this.spec, limit);
        for (int n = 0; n < 22; ++n) {
            int color = FxColor.lerp(first, second, random.nextFloat());
            this.spec.reset(0, 0, spot.now + (long)random.nextInt(900), 900 + random.nextInt(700)).at(spot.x, spot.y + (double)random.nextFloat() * 0.4, spot.z).velocity(0.0f, 0.9f + random.nextFloat() * 0.9f, 0.0f).size(0.07f, 0.02f).colors(FxColor.hot(color, 0.4f), color);
            this.spec.swirlRadius = (0.55f + random.nextFloat() * 0.35f) * spot.grow;
            this.spec.swirlSpeed = 3.0f + random.nextFloat() * 2.5f;
            this.spec.angle = random.nextFloat() * 6.28f;
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.6f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
    }

    private void dust(FxPool pool, int limit, double x, double y, double z, long at, float spread, Random random) {
        this.spec.reset(1, 1, at, 520).at(x, y + 0.02, z).size(0.2f, 0.9f * spread).colors(-2503240, -2503240);
        this.spec.alpha = 0.5f;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
        for (int n = 0; n < 9; ++n) {
            double turn = Math.PI * 2 * (double)n / 9.0 + (double)random.nextFloat() * 0.4;
            float speed = (1.2f + random.nextFloat()) * spread;
            this.spec.reset(0, 0, at, 450 + random.nextInt(250)).at(x, y + 0.08, z).velocity((float)Math.cos(turn) * speed, 0.5f + random.nextFloat() * 0.5f, (float)Math.sin(turn) * speed).size(0.1f, 0.22f).colors(-2503240, -2503240);
            this.spec.alpha = 0.35f;
            this.spec.drag = 3.5f;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
    }
}

