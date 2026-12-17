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

final class GlacialVerdict
extends PropScene {
    static final int LIFE_MS = 2700;
    static final float FALL_END = 0.36f;
    static final float SWORD = 0.85f;
    static final float BLADE = 2.6125f;
    static final float DROP = 6.5f;
    static final int CRYSTALS = 8;
    static final float CRYSTAL = 2.3f;
    static final int ICE = -7546625;
    static final int FROST = -1508609;

    GlacialVerdict() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float sword = 0.85f * spot.grow;
        float rest = 2.6125f * sword * 0.62f;
        float heading = GlacialVerdict.facing(spot);
        float drop = 6.5f * spot.grow;
        this.prop("ice_sword", (prop, seconds, share, pose) -> {
            float fall = FxEase.inQuad(GlacialVerdict.span(seconds, 0.0f, 0.36f));
            prop.pitch = (float)Math.PI;
            prop.dy = rest + drop * (1.0f - fall);
            prop.alpha = GlacialVerdict.fadeOut(share, 0.78f);
            float shake = seconds > 0.36f ? 0.05f * (float)Math.exp(-(seconds - 0.36f) * 7.0f) : 0.0f;
            prop.roll = shake * (float)Math.sin(seconds * 70.0f);
        }, spot, 0L, 2700, spot.x, spot.y, spot.z, heading, sword);
        long impact = spot.now + 360L;
        float start = random.nextFloat() * ((float)Math.PI * 2);
        for (int n = 0; n < 8; ++n) {
            float around = start + (float)Math.PI * 2 * (float)n / 8.0f + GlacialVerdict.spread(random) * 0.25f;
            float reach = (0.45f + random.nextFloat() * 0.35f) * spot.grow;
            float tilt = 0.35f + random.nextFloat() * 0.35f;
            float scale = 2.3f * spot.grow * (0.7f + random.nextFloat() * 0.45f);
            float delay = 0.36f + (float)n * 0.025f;
            this.prop("ice_crystal", (prop, seconds, share, pose) -> {
                float grow = FxEase.outBack(GlacialVerdict.span(seconds, delay, delay + 0.22f));
                float melt = FxEase.inQuad(GlacialVerdict.span(share, 0.75f, 1.0f));
                prop.scale = scale * grow * (1.0f - melt * 0.6f);
                prop.pitch = tilt;
                prop.alpha = 1.0f - melt;
                prop.dy = 0.2f * scale - 0.3f * melt;
            }, spot, 0L, 2700, spot.x + Math.sin(around) * (double)reach, spot.y, spot.z + Math.cos(around) * (double)reach, around, scale);
        }
        int ice = FxColor.lerp(-7546625, look.pick(0.0f, spot.now), 0.3f);
        int frost = FxColor.lerp(-1508609, look.pick(1.0f, spot.now), 0.2f);
        this.glowAt(pool, limit, frost, spot.x, spot.y + (double)(6.5f * spot.grow), spot.z, 0.9f * spot.grow, spot.now, 420, 0.6f);
        this.flash(pool, limit, frost, spot.x, spot.middle(), spot.z, 1.6f * spot.grow, impact);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 2.2f * spot.grow, impact);
        this.groundGlow(pool, limit, spot, ice, 1.6f * spot.grow, impact, 1900, 0.55f);
        this.shards(pool, limit, spot, random, impact, 20 + look.size * 2, ice, frost, spot.y + 0.3, 2.6f * spot.grow);
        this.spray(pool, limit, spot, random, impact, 18 + look.size, ice, frost, 2.2f * spot.grow, 2.5f, -3.0f, look.glow * 0.6f);
    }
}

