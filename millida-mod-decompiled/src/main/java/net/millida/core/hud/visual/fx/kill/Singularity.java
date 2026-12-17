/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillBodies;
import net.millida.core.hud.visual.fx.kill.KillProp;
import net.millida.core.hud.visual.fx.kill.KillSpot;
import net.millida.core.hud.visual.fx.kill.PropScene;

final class Singularity
extends PropScene {
    static final int LIFE_MS = 2400;
    static final float SIZE = 1.5f;
    static final float SWALLOW = 0.9f;
    static final float COLLAPSE = 1.55f;
    static final float COLLAPSE_END = 1.8f;
    static final int RIM = -5213953;
    static final int HOT = -6401;
    static final int DEEP = -12973448;

    Singularity() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float size = 1.5f * spot.grow;
        double middle = spot.middle() + 0.2 * (double)spot.grow;
        KillProp.Motion orb = (prop, seconds, share, pose) -> {
            float scale;
            float grow = FxEase.outCubic(Singularity.span(seconds, 0.0f, 0.5f));
            float collapse = FxEase.inQuad(Singularity.span(seconds, 1.55f, 1.8f));
            prop.scale = scale = prop.size * (0.15f + 0.85f * grow) * (1.0f - collapse);
            prop.yaw = seconds * 3.1f;
            prop.pitch = seconds * 2.3f;
            prop.roll = seconds * 1.7f;
            boolean bl = prop.hidden = seconds >= 1.8f;
            if (prop.additive) {
                prop.color = -5213953;
                prop.alpha = 0.6f + 0.2f * (float)Math.sin(seconds * 13.0f);
            }
        };
        int body = KillBodies.client().take(spot, 900L);
        this.follow(this.prop("void_orb", orb, spot, 0L, 2400, spot.x, middle, spot.z, 0.0f, size), body);
        KillProp rim = this.follow(this.prop("void_orb", orb, spot, 0L, 2400, spot.x, middle, spot.z, 0.0f, size * 1.3f), body);
        if (rim != null) {
            rim.additive = true;
        }
        int rimColor = FxColor.lerp(-5213953, look.pick(0.0f, spot.now), 0.3f);
        int hot = FxColor.lerp(-6401, look.pick(1.0f, spot.now), 0.2f);
        this.glowAt(pool, limit, rimColor, spot.x, middle, spot.z, 1.3f * spot.grow, spot.now, 1800, 0.6f);
        for (int i = 0; i < 3; ++i) {
            this.spec.reset(5, 0, spot.now + (long)(i * 120), 1800 - i * 120).at(spot.x, middle, spot.z).velocity(0.25f + (float)i * 0.1f, 1.0f, -0.15f * (float)i).size((0.75f - (float)i * 0.12f) * spot.grow, 0.0f).colors(hot, FxColor.lerp(rimColor, -12973448, (float)i / 3.0f));
            this.spec.spin = 5.0f + (float)i * 2.0f;
            this.spec.glow = 0.9f;
            this.spec.fadeFrom = 0.8f;
            pool.spawn(this.spec, limit);
        }
        int pulled = 44 + look.size * 4;
        float drag = 2.4f;
        for (int n = 0; n < pulled; ++n) {
            float u = random.nextFloat() * 2.0f - 1.0f;
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float radius = (1.6f + random.nextFloat() * 1.4f) * spot.grow;
            double fromX = spot.x + (double)flat * Math.cos(angle) * (double)radius;
            double fromY = middle + (double)(u * radius) * 0.6;
            double fromZ = spot.z + (double)flat * Math.sin(angle) * (double)radius;
            long at = spot.now + (long)random.nextInt(1050);
            int color = FxColor.lerp(rimColor, hot, random.nextFloat());
            this.spec.reset(2, 5, at, 700).at(fromX, fromY, fromZ).velocity((float)(spot.x - fromX) * drag, (float)(middle - fromY) * drag, (float)(spot.z - fromZ) * drag).size(0.07f * spot.grow, 0.02f).colors(color, -12973448);
            this.spec.drag = drag;
            this.spec.glow = 0.6f;
            this.spec.fadeFrom = 0.7f;
            pool.spawn(this.spec, limit);
        }
        int motes = 26;
        for (int n = 0; n < motes; ++n) {
            double fromX = spot.x + (double)(Singularity.spread(random) * spot.width) * 0.5;
            double fromY = spot.y + (double)(random.nextFloat() * spot.height);
            double fromZ = spot.z + (double)(Singularity.spread(random) * spot.width) * 0.5;
            this.spec.reset(4, 0, spot.now + (long)random.nextInt(900), 900).at(fromX, fromY, fromZ).velocity((float)(spot.x - fromX) * 3.0f, (float)(middle - fromY) * 3.0f, (float)(spot.z - fromZ) * 3.0f).size(0.09f * spot.grow, 0.01f).colors(FxColor.lerp(-12973448, rimColor, 0.5f), -12973448);
            this.spec.drag = 3.0f;
            this.spec.spin = Singularity.spread(random) * 10.0f;
            this.spec.glow = 0.3f;
            pool.spawn(this.spec, limit);
        }
        long burst = spot.now + 1800L;
        this.flash(pool, limit, hot, spot.x, middle, spot.z, 2.2f * spot.grow, burst);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 3.0f * spot.grow, burst);
        this.spec.reset(5, 0, burst, 520).at(spot.x, middle, spot.z).velocity(0.0f, 1.0f, 0.0f).size(0.2f * spot.grow, 2.6f * spot.grow).colors(hot, rimColor);
        this.spec.glow = 1.0f;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
        this.groundGlow(pool, limit, spot, -12973448, 1.6f * spot.grow, spot.now, 1800, 0.5f);
    }
}

