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

final class SoulCrystal
extends PropScene {
    static final int LIFE_MS = 2600;
    static final float SIZE = 2.6f;
    static final float LAUNCH = 1.75f;
    static final int SOUL = -4961025;
    static final int SPIRIT = -993025;
    static final int DEEP = -10873676;

    SoulCrystal() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float size = 2.6f * spot.grow;
        double middle = spot.middle() + 0.15 * (double)spot.grow;
        KillProp.Motion motion = (prop, seconds, share, pose) -> {
            float appear = FxEase.outBack(SoulCrystal.span(seconds, 0.0f, 0.4f));
            float launch = FxEase.inQuad(SoulCrystal.span(seconds, 1.75f, 2.35f));
            float pulse = 1.0f + 0.06f * (float)Math.sin(seconds * 11.0f);
            prop.scale = prop.size * appear * pulse * (1.0f - launch * 0.7f);
            prop.yaw = prop.heading + seconds * (2.2f + seconds * 2.5f);
            prop.dy = 0.12f * (float)Math.sin(seconds * 4.0f) + 5.0f * launch;
            prop.alpha = (prop.additive ? 0.5f : 1.0f) * (1.0f - launch);
            boolean bl = prop.hidden = seconds > 2.35f;
            if (prop.additive) {
                prop.color = -4961025;
            }
        };
        this.prop("soul_crystal", motion, spot, 0L, 2600, spot.x, middle, spot.z, SoulCrystal.facing(spot), size);
        KillProp halo = this.prop("soul_crystal", motion, spot, 0L, 2600, spot.x, middle, spot.z, SoulCrystal.facing(spot), size * 1.18f);
        if (halo != null) {
            halo.additive = true;
        }
        int soul = FxColor.lerp(-4961025, look.pick(0.0f, spot.now), 0.2f);
        int spirit = FxColor.lerp(-993025, look.pick(1.0f, spot.now), 0.2f);
        this.flash(pool, limit, soul, spot.x, middle, spot.z, 1.4f * spot.grow, spot.now);
        this.glowAt(pool, limit, soul, spot.x, middle, spot.z, 1.1f * spot.grow, spot.now, 1750, 0.45f);
        int wisps = 30 + look.size * 3;
        float drag = 3.0f;
        for (int n = 0; n < wisps; ++n) {
            float u = random.nextFloat();
            double fromX = spot.x + (double)SoulCrystal.spread(random) * 1.4 * (double)spot.grow;
            double fromY = spot.y + (double)(u * spot.height) * 1.2;
            double fromZ = spot.z + (double)SoulCrystal.spread(random) * 1.4 * (double)spot.grow;
            long at = spot.now + 100L + (long)random.nextInt(1300);
            this.spec.reset(0, 0, at, 650 + random.nextInt(250)).at(fromX, fromY, fromZ).velocity((float)(spot.x - fromX) * drag, (float)(middle - fromY) * drag, (float)(spot.z - fromZ) * drag).size(0.11f * spot.grow, 0.03f).colors(spirit, soul);
            this.spec.drag = drag;
            this.spec.glow = 0.7f;
            this.spec.fadeFrom = 0.6f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
        for (int i = 0; i < 2; ++i) {
            this.spec.reset(5, 0, spot.now + 200L + (long)(i * 300), 1300).at(spot.x, middle, spot.z).velocity(0.15f * (i == 0 ? 1.0f : -1.0f), 1.0f, 0.2f).size((0.7f + (float)i * 0.25f) * spot.grow, 0.0f).colors(FxColor.hot(soul, 0.4f), -10873676);
            this.spec.spin = i == 0 ? 4.0f : -3.0f;
            this.spec.glow = 0.7f;
            this.spec.fadeFrom = 0.5f;
            pool.spawn(this.spec, limit);
        }
        long launch = spot.now + 1750L;
        for (int n = 0; n < 14; ++n) {
            this.spec.reset(2, 5, launch + (long)(n * 25), 500).at(spot.x + (double)SoulCrystal.spread(random) * 0.15, middle + (double)n * 0.2, spot.z + (double)SoulCrystal.spread(random) * 0.15).velocity(0.0f, 9.0f, 0.0f).size(0.12f * spot.grow, 0.05f).colors(spirit, soul);
            this.spec.glow = 0.8f;
            pool.spawn(this.spec, limit);
        }
        this.flash(pool, limit, spirit, spot.x, middle + 1.2, spot.z, 1.8f * spot.grow, launch + 250L);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 1.9f * spot.grow, spot.now);
        this.groundGlow(pool, limit, spot, soul, 1.3f * spot.grow, spot.now, 2000, 0.4f);
    }
}

