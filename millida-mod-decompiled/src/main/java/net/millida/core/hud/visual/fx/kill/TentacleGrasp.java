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
import net.millida.core.hud.visual.fx.kill.KillSpot;
import net.millida.core.hud.visual.fx.kill.PropScene;

final class TentacleGrasp
extends PropScene {
    static final int LIFE_MS = 2300;
    static final int ARMS = 3;
    static final float SIZE = 0.24f;
    static final float LENGTH = 9.625f;
    static final float RADIUS = 0.8f;
    static final float CURL = 0.5f;
    static final String[] JOINTS = new String[]{"limb_1", "limb_2", "limb_3", "hand"};
    static final float RISE_END = 0.45f;
    static final float GRAB_START = 0.35f;
    static final float GRAB_END = 0.95f;
    static final float PULL_START = 1.15f;
    static final float PULL_END = 1.8f;
    static final int INK = -7463364;
    static final int GLOW = -36982;

    TentacleGrasp() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float size = 0.24f * spot.grow;
        int body = KillBodies.client().take(spot, 950L);
        float start = TentacleGrasp.facing(spot) + 1.0471976f;
        for (int arm = 0; arm < 3; ++arm) {
            float around = start + (float)Math.PI * 2 * (float)arm / 3.0f + TentacleGrasp.spread(random) * 0.3f;
            float reach = 0.8f * spot.grow * (0.85f + random.nextFloat() * 0.3f);
            double x = spot.x + Math.sin(around) * (double)reach;
            double z = spot.z + Math.cos(around) * (double)reach;
            float phase = random.nextFloat() * ((float)Math.PI * 2);
            float delay = (float)arm * 0.07f;
            this.follow(this.prop("tentacle", (prop, seconds, share, pose) -> {
                float t = seconds - delay;
                float rise = FxEase.outBack(TentacleGrasp.span(t, 0.0f, 0.45f));
                float grab = FxEase.inOutSine(TentacleGrasp.span(t, 0.35f, 0.95f));
                float pull = FxEase.inQuad(TentacleGrasp.span(t, 1.15f, 1.8f));
                prop.pitch = (float)Math.PI;
                prop.dy = 9.625f * size * (rise - pull * 1.05f);
                prop.hidden = t < 0.0f || t > 1.8f;
                for (int joint = 0; joint < JOINTS.length; ++joint) {
                    float wave = 0.16f * (float)Math.sin(seconds * 7.0f + phase + (float)joint * 0.9f) * (1.0f - grab * 0.6f);
                    prop.turn(JOINTS[joint], 0.5f * grab * (0.6f + (float)joint * 0.25f) + wave, 0.0f, wave * 0.6f, pose);
                }
            }, spot, 0L, 2300, x, spot.y, z, around + (float)Math.PI, size), body);
        }
        int ink = FxColor.lerp(-7463364, look.pick(0.0f, spot.now), 0.15f);
        int glow = FxColor.lerp(-36982, look.pick(1.0f, spot.now), 0.3f);
        this.groundGlow(pool, limit, spot, glow, 1.7f * spot.grow, spot.now, 2000, 0.55f);
        this.spray(pool, limit, spot, random, spot.now, 22 + look.size * 2, ink, glow, 2.0f * spot.grow, 4.0f, -10.0f, look.glow * 0.4f);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 2.0f * spot.grow, spot.now);
        long pull = spot.now + 1150L;
        this.spray(pool, limit, spot, random, pull, 16 + look.size, ink, glow, 1.4f * spot.grow, 3.0f, -10.0f, look.glow * 0.4f);
        this.shock(pool, limit, look, spot.x, spot.y + 0.05, spot.z, 1.2f * spot.grow, pull + 500L);
    }
}

