/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class TotemJoker {
    static final int CARD = -2848;
    static final int[] SUITS = new int[]{-52395, -5219073, -11665510, -11170};
    static final int[] PIPS = new int[]{3, 2, 6, 2};
    static final int FAN = 7;
    static final int FAN_STEP_MS = 45;
    static final int FAN_MS = 560;
    static final int VORTEX_FROM_MS = 380;
    static final int VORTEX = 18;
    static final int CONFETTI = 26;
    private final FxPool.Spec spec = new FxPool.Spec();

    TotemJoker() {
    }

    void play(FxPool pool, int limit, FxLook look, TotemSpot spot, Random random) {
        float glow = Math.max(0.35f, look.glow);
        this.fan(pool, limit, glow, spot);
        this.vortex(pool, limit, glow, spot, random);
        this.confetti(pool, limit, glow, spot, random);
    }

    private void fan(FxPool pool, int limit, float glow, TotemSpot spot) {
        double cx = spot.x + (double)(spot.forwardX * 0.75f);
        double cz = spot.z + (double)(spot.forwardZ * 0.75f);
        double cy = spot.y + (double)spot.height * 0.85;
        float reach = 0.55f * spot.grow;
        for (int n = 0; n < 7; ++n) {
            float t = (float)n / 6.0f - 0.5f;
            double angle = (double)t * 1.6;
            float side = (float)Math.sin(angle) * reach;
            float up = (float)Math.cos(angle) * reach - reach * 0.6f;
            long at = spot.now + (long)n * 45L;
            int life = 560 - n * 45 + 120;
            this.card(pool, limit, glow, spot, cx + (double)(spot.rightX * side), cy + (double)up, cz + (double)(spot.rightZ * side), at, life, (float)(-angle), 0.21f * spot.grow, n, 16);
        }
    }

    private void vortex(FxPool pool, int limit, float glow, TotemSpot spot, Random random) {
        for (int n = 0; n < 18; ++n) {
            long at = spot.now + 380L + (long)n * 22L;
            int life = 1100 + random.nextInt(350);
            double y = spot.y + 0.15 + (double)((float)(n % 6) * spot.height) * 0.12;
            float rise = 0.9f + random.nextFloat() * 0.6f;
            this.spec.reset(0, 6, at, life).at(spot.x, y, spot.z).velocity(0.0f, rise, 0.0f).size(0.2f * spot.grow, 0.17f * spot.grow).colors(-2848, -2848);
            float angle = (float)(Math.PI * 2 * (double)n / 18.0 * 2.0);
            float radius = (0.75f + 0.2f * (float)(n % 3)) * spot.grow;
            float speed = 5.2f + 0.3f * (float)(n % 4);
            this.swirl(angle, radius, speed);
            this.spec.glow = glow * 0.5f;
            this.spec.fadeFrom = 0.7f;
            pool.spawn(this.spec, limit);
            int suit = n % SUITS.length;
            this.spec.reset(0, PIPS[suit], at, life).at(spot.x, y, spot.z).velocity(0.0f, rise, 0.0f).size(0.09f * spot.grow, 0.08f * spot.grow).colors(SUITS[suit], SUITS[suit]);
            this.swirl(angle, radius, speed);
            this.spec.glow = glow;
            this.spec.fadeFrom = 0.7f;
            pool.spawn(this.spec, limit);
        }
    }

    private void swirl(float angle, float radius, float speed) {
        this.spec.angle = angle;
        this.spec.swirlRadius = radius;
        this.spec.swirlSpeed = speed;
        this.spec.spin = speed;
        this.spec.drag = 0.8f;
    }

    private void confetti(FxPool pool, int limit, float glow, TotemSpot spot, Random random) {
        long at = spot.now + 380L + 900L;
        for (int n = 0; n < 26; ++n) {
            double a = (double)random.nextFloat() * Math.PI * 2.0;
            float speed = 1.5f + random.nextFloat() * 2.0f;
            int suit = n % SUITS.length;
            this.spec.reset(0, PIPS[suit], at + (long)random.nextInt(150), 600 + random.nextInt(300)).at(spot.x, spot.y + (double)spot.height + 0.8, spot.z).velocity((float)Math.cos(a) * speed, 1.5f + random.nextFloat() * 1.5f, (float)Math.sin(a) * speed).size(0.08f * spot.grow, 0.05f * spot.grow).colors(FxColor.hot(SUITS[suit], 0.3f), SUITS[suit]);
            this.spec.drag = 2.0f;
            this.spec.gravity = -4.0f;
            this.spec.spin = (random.nextFloat() - 0.5f) * 10.0f;
            this.spec.glow = glow;
            this.spec.fadeFrom = 0.5f;
            pool.spawn(this.spec, limit);
        }
    }

    private void card(FxPool pool, int limit, float glow, TotemSpot spot, double x, double y, double z, long at, int life, float angle, float size, int index, int flags) {
        this.spec.reset(0, 6, at, life).at(x, y, z).size(size, size).colors(-2848, -2848);
        this.spec.angle = angle;
        this.spec.glow = glow * 0.5f;
        this.spec.fadeFrom = 0.75f;
        this.spec.flags = flags;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 6, at, life).at(x, y, z).size(size * 0.78f, size * 0.78f).colors(-2848, -2848);
        this.spec.angle = angle;
        this.spec.alpha = 0.45f;
        this.spec.fadeFrom = 0.75f;
        this.spec.flags = flags;
        pool.spawn(this.spec, limit);
        int suit = index % SUITS.length;
        this.spec.reset(0, PIPS[suit], at, life).at(x, y, z).size(size * 0.5f, size * 0.5f).colors(SUITS[suit], SUITS[suit]);
        this.spec.angle = angle + (PIPS[suit] == 6 ? 0.785f : 0.0f);
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.75f;
        this.spec.flags = flags;
        pool.spawn(this.spec, limit);
    }
}

