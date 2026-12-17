/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillProps;
import net.millida.core.hud.visual.fx.kill.Ragdolls;
import net.millida.core.hud.visual.fx.totem.PixelWings;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class TotemSoul {
    static final int SPIRIT = -8395009;
    static final int PALE = -1770497;
    static final float AHEAD = 1.5f;
    static final float RISE_SPEED = 1.9f;
    static final int WISPS = 16;
    static final float[][] FIGURE = new float[][]{{0.0f, 0.92f, 0.14f}, {0.0f, 0.72f, 0.12f}, {0.0f, 0.55f, 0.12f}, {-0.2f, 0.7f, 0.07f}, {0.2f, 0.7f, 0.07f}, {-0.22f, 0.55f, 0.06f}, {0.22f, 0.55f, 0.06f}, {-0.07f, 0.35f, 0.07f}, {0.07f, 0.35f, 0.07f}, {-0.07f, 0.15f, 0.06f}, {0.07f, 0.15f, 0.06f}};
    static final int[] PALETTE = new int[]{-12604929, -8395009, -1770497, -1};
    private final FxPool.Spec spec = new FxPool.Spec();
    private final PixelWings wings = new PixelWings();

    TotemSoul() {
    }

    void play(FxPool pool, int limit, FxLook look, TotemSpot spot, boolean thirdPerson, Random random) {
        boolean drawn;
        float glow = Math.max(0.35f, look.glow);
        double x = thirdPerson ? spot.x : spot.x + (double)(spot.forwardX * 1.5f);
        double z = thirdPerson ? spot.z : spot.z + (double)(spot.forwardZ * 1.5f);
        float lookX = thirdPerson ? spot.forwardX : -spot.forwardX;
        float lookZ = thirdPerson ? spot.forwardZ : -spot.forwardZ;
        Ragdolls dolls = Ragdolls.client();
        boolean bl = drawn = !KillProps.previewing() && dolls.available(System.currentTimeMillis()) && dolls.soul(x, spot.y, z, spot.height * spot.grow, lookX, lookZ, spot.now);
        if (!drawn) {
            this.figure(pool, limit, glow, spot, x, z);
        }
        if (thirdPerson) {
            this.wings.play(pool, limit, spot, x, spot.y + (double)spot.height * 0.72, z, PALETTE, 0.13f * spot.grow, 1.9f, 0.4f, Math.max(0.6f, glow), spot.now);
        }
        this.spec.reset(1, 1, spot.now, 900).at(spot.x, spot.y + 0.04, spot.z).size(0.25f * spot.grow, 1.3f * spot.grow).colors(-1770497, -8395009);
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
        for (int n = 0; n < 16; ++n) {
            long delay = random.nextInt(900);
            int color = FxColor.lerp(-8395009, -1770497, random.nextFloat());
            this.spec.reset(0, 0, spot.now + delay, 700 + random.nextInt(500)).at(x + (double)((random.nextFloat() - 0.5f) * 0.5f * spot.grow), spot.y + (double)(spot.height * (0.2f + random.nextFloat() * 0.8f)) + (double)(1.9f * (float)delay / 1000.0f), z + (double)((random.nextFloat() - 0.5f) * 0.5f * spot.grow)).velocity(0.0f, 1.9f * (0.8f + random.nextFloat() * 0.6f), 0.0f).size(0.06f * spot.grow, 0.015f).colors(FxColor.hot(color, 0.5f), color);
            this.spec.swirlRadius = 0.12f + random.nextFloat() * 0.2f;
            this.spec.swirlSpeed = 4.0f + random.nextFloat() * 3.0f;
            this.spec.angle = random.nextFloat() * 6.28f;
            this.spec.glow = glow;
            this.spec.fadeFrom = 0.4f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
    }

    private void figure(FxPool pool, int limit, float glow, TotemSpot spot, double x, double z) {
        for (float[] part : FIGURE) {
            float side = part[0] * spot.grow;
            this.spec.reset(0, 0, spot.now, 1400).at(x + (double)(spot.rightX * side), spot.y + (double)(spot.height * part[1]), z + (double)(spot.rightZ * side)).velocity(0.0f, 1.9f, 0.0f).size(part[2] * 2.2f * spot.grow, part[2] * 2.6f * spot.grow).colors(-1770497, -8395009);
            this.spec.drag = 0.4f;
            this.spec.alpha = 0.7f;
            this.spec.glow = glow;
            this.spec.fadeFrom = 0.45f;
            this.spec.flags = 2;
            pool.spawn(this.spec, limit);
        }
    }
}

