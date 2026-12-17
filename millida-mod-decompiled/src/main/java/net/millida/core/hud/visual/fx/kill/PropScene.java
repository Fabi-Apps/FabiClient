/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillProp;
import net.millida.core.hud.visual.fx.kill.KillProps;
import net.millida.core.hud.visual.fx.kill.KillScene;
import net.millida.core.hud.visual.fx.kill.KillSpot;

abstract class PropScene
extends KillScene {
    static final float HALF_PI = 1.5707964f;
    static final float PI = (float)Math.PI;

    PropScene() {
    }

    static float facing(KillSpot spot) {
        return (float)Math.atan2(-spot.towardX, -spot.towardZ);
    }

    static float span(float seconds, float from, float to) {
        return FxEase.clamp((seconds - from) / Math.max(0.001f, to - from));
    }

    static float fadeOut(float share, float from) {
        return share <= from ? 1.0f : 1.0f - FxEase.clamp((share - from) / (1.0f - from));
    }

    KillProp prop(String model, KillProp.Motion motion, KillSpot spot, long delay, int lifeMs, double x, double y, double z, float heading, float size) {
        return KillProps.target().add(model, motion, spot.now + delay, lifeMs, x, y, z, heading, size);
    }

    KillProp follow(KillProp prop, int body) {
        if (prop != null) {
            prop.body = body;
        }
        return prop;
    }

    void spray(FxPool pool, int limit, KillSpot spot, Random random, long at, int count, int first, int second, float reach, float lift, float gravity, float glow) {
        for (int n = 0; n < count; ++n) {
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float speed = (0.4f + random.nextFloat() * 0.6f) * reach;
            int color = FxColor.lerp(first, second, random.nextFloat());
            this.spec.reset(0, 0, at + (long)random.nextInt(90), 600 + random.nextInt(500)).at(spot.x + Math.cos(angle) * 0.25 * (double)spot.grow, spot.y + 0.1, spot.z + Math.sin(angle) * 0.25 * (double)spot.grow).velocity((float)Math.cos(angle) * speed, lift * (0.6f + random.nextFloat() * 0.8f), (float)Math.sin(angle) * speed).size(0.09f * spot.grow, 0.03f * spot.grow).colors(FxColor.hot(color, 0.3f), color);
            this.spec.gravity = gravity;
            this.spec.drag = 1.2f;
            this.spec.glow = glow;
            this.spec.fadeFrom = 0.55f;
            pool.spawn(this.spec, limit);
        }
    }

    void shards(FxPool pool, int limit, KillSpot spot, Random random, long at, int count, int first, int second, double centreY, float reach) {
        for (int n = 0; n < count; ++n) {
            float u = random.nextFloat() * 2.0f - 1.0f;
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float speed = (0.5f + random.nextFloat() * 0.7f) * reach;
            int color = FxColor.lerp(first, second, random.nextFloat());
            this.spec.reset(4, 0, at, 700 + random.nextInt(500)).at(spot.x + (double)(PropScene.spread(random) * spot.width) * 0.5, centreY + (double)(PropScene.spread(random) * spot.height) * 0.4, spot.z + (double)(PropScene.spread(random) * spot.width) * 0.5).velocity(flat * (float)Math.cos(angle) * speed, Math.abs(u) * speed + 1.2f, flat * (float)Math.sin(angle) * speed).size((0.05f + random.nextFloat() * 0.07f) * spot.grow, 0.02f * spot.grow).colors(FxColor.hot(color, 0.25f), color);
            this.spec.gravity = -9.0f;
            this.spec.drag = 0.8f;
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = PropScene.spread(random) * 9.0f;
            this.spec.glow = 0.35f;
            this.spec.fadeFrom = 0.7f;
            this.spec.flags = 32;
            pool.spawn(this.spec, limit);
        }
    }

    void glowAt(FxPool pool, int limit, int color, double x, double y, double z, float size, long at, int life, float alpha) {
        this.spec.reset(0, 0, at, life).at(x, y, z).size(size, size).colors(color, color);
        this.spec.alpha = alpha;
        this.spec.fadeFrom = 0.6f;
        pool.spawn(this.spec, limit);
    }

    void groundGlow(FxPool pool, int limit, KillSpot spot, int color, float radius, long at, int life, float alpha) {
        this.spec.reset(1, 0, at, life).at(spot.x, spot.y + 0.03, spot.z).size(radius * 0.6f, radius).colors(FxColor.hot(color, 0.2f), color);
        this.spec.alpha = alpha;
        this.spec.fadeFrom = 0.6f;
        pool.spawn(this.spec, limit);
    }
}

