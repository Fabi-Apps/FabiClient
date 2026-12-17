/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.Random;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.fx.FxEase;

final class TargetSparks {
    static final int CAPACITY = 32;
    static final int PER_HIT = 10;
    static final long LIFE_MILLIS = 650L;
    static final float GRAVITY = 160.0f;
    static final float SPEED = 60.0f;
    private final float[] along = new float[32];
    private final float[] velocityX = new float[32];
    private final float[] velocityY = new float[32];
    private final float[] size = new float[32];
    private final long[] born = new long[32];
    private final boolean[] warm = new boolean[32];
    private final Random random = new Random();
    private int next;

    TargetSparks() {
        for (int i = 0; i < 32; ++i) {
            this.born[i] = Long.MIN_VALUE;
        }
    }

    void hit(long now, float from, float to) {
        if (!EffectBudget.client().decorative(now)) {
            return;
        }
        int count = 10;
        float low = Math.min(from, to);
        float high = Math.max(from, to);
        for (int i = 0; i < count; ++i) {
            int slot = this.next;
            this.next = (this.next + 1) % 32;
            this.along[slot] = low + (high - low) * this.random.nextFloat();
            double angle = -1.5707963267948966 + (double)(this.random.nextFloat() - 0.5f) * Math.PI * 0.9;
            float speed = 60.0f * (0.5f + this.random.nextFloat());
            this.velocityX[slot] = (float)Math.cos(angle) * speed;
            this.velocityY[slot] = (float)Math.sin(angle) * speed;
            this.size[slot] = 1.0f + this.random.nextFloat() * 1.5f;
            this.warm[slot] = this.random.nextFloat() < 0.7f;
            this.born[slot] = now;
        }
    }

    void draw(HudContext context, float x, float y, float width) {
        for (int i = 0; i < 32; ++i) {
            long age = context.now - this.born[i];
            if (this.born[i] == Long.MIN_VALUE || age < 0L || age > 650L) continue;
            float seconds = (float)age / 1000.0f;
            float k = (float)age / 650.0f;
            float px = x + this.along[i] * width + this.velocityX[i] * seconds;
            float py = y + this.velocityY[i] * seconds + 80.0f * seconds * seconds;
            float fade = 1.0f - FxEase.inQuad(k);
            int tone = this.warm[i] ? -38050 : -1;
            float s = this.size[i] * (1.0f - 0.5f * k);
            Gfx.roundRect(context.canvas, px - s / 2.0f, py - s / 2.0f, s, s, s / 2.0f, Plates.alpha(tone, fade));
        }
    }
}

