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

final class SharkAttack
extends PropScene {
    static final int LIFE_MS = 2300;
    static final float SIZE = 1.15f;
    static final float SNOUT = 1.25f;
    static final float TAIL = 2.125f;
    static final float RISE_END = 0.38f;
    static final float BITE = 0.4f;
    static final float SINK_START = 1.25f;
    static final float SINK_END = 1.85f;
    static final int WATER = -10504976;
    static final int FOAM = -1640705;

    SharkAttack() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float size = 1.15f * spot.grow;
        float top = spot.height * 0.95f - 1.25f * size;
        float under = -1.45f * size;
        float heading = SharkAttack.facing(spot);
        int body = KillBodies.client().take(spot, 400L);
        this.follow(this.prop("shark", (prop, seconds, share, pose) -> {
            float rise = FxEase.outBack(SharkAttack.span(seconds, 0.0f, 0.38f));
            float sink = FxEase.inQuad(SharkAttack.span(seconds, 1.25f, 1.85f));
            prop.dy = under + (top - under) * rise - (top - under + 2.125f * size * 0.3f) * sink;
            prop.pitch = -1.5707964f + 0.12f * (float)Math.sin(seconds * 9.0f) * (1.0f - sink);
            prop.roll = 0.18f * (float)Math.sin(seconds * 5.0f);
            prop.hidden = seconds > 1.85f;
            prop.animate("animation.tiger_shark.eat", Math.max(0.0f, seconds - 0.15f), pose);
        }, spot, 0L, 2300, spot.x, spot.y, spot.z, heading, size), body);
        int water = look.pick(0.0f, spot.now);
        int foam = look.pick(1.0f, spot.now);
        int first = FxColor.lerp(-10504976, water, 0.35f);
        int second = FxColor.lerp(-1640705, foam, 0.2f);
        this.spray(pool, limit, spot, random, spot.now, 26 + look.size * 2, first, second, 2.4f * spot.grow, 5.5f, -12.0f, look.glow * 0.5f);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 1.8f * spot.grow, spot.now);
        this.groundGlow(pool, limit, spot, first, 1.3f * spot.grow, spot.now, 1700, 0.45f);
        long sink = spot.now + 1250L;
        this.spray(pool, limit, spot, random, sink, 18 + look.size, first, second, 1.6f * spot.grow, 4.0f, -12.0f, look.glow * 0.5f);
        this.shock(pool, limit, look, spot.x, spot.y + 0.05, spot.z, 1.3f * spot.grow, sink + 300L);
    }
}

