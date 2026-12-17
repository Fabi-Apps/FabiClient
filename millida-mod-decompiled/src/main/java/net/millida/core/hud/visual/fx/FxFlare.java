/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxRarity;

public final class FxFlare {
    public static final int[] TIER_COLOR = new int[]{-1, -10566067, -10566401, -4748033};
    static final float TAU = (float)Math.PI * 2;
    private final FxPool.Spec spec = new FxPool.Spec();
    private final Random random;

    public FxFlare(Random random) {
        this.random = random;
    }

    public static int minTier(String stored) {
        return "epic".equals(stored) ? 3 : ("uncommon".equals(stored) ? 1 : 2);
    }

    public static boolean armour(String id) {
        return id != null && (id.endsWith("_helmet") || id.endsWith("_chestplate") || id.endsWith("_leggings") || id.endsWith("_boots") || id.contains("helmet") || id.contains("chestplate") || id.contains("leggings") || id.contains("boots") || id.contains("elytra") || id.contains("turtle_shell"));
    }

    public static int tier(String id, boolean boost) {
        int tier = FxRarity.named(id);
        if (boost && FxFlare.armour(id) && tier < 3) {
            tier = Math.max(tier, 1);
        }
        return tier;
    }

    public int burst(FxPool pool, int limit, int tier, double x, double y, double z, float height, float size, float glow, long now) {
        if (tier < 1) {
            return 0;
        }
        int t = Math.min(3, tier);
        int color = TIER_COLOR[t];
        int hot = FxColor.hot(color, 0.55f);
        float scale = size * (0.8f + 0.25f * (float)t);
        int made = 0;
        double chest = y + (double)height * 0.6;
        this.spec.reset(0, 2, now, 520).at(x, chest, z).size(0.25f * scale, 1.15f * scale).colors(hot, color);
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.25f;
        this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
        this.spec.spin = 1.2f;
        this.spec.flags = 8;
        made += pool.spawn(this.spec, limit) ? 1 : 0;
        this.spec.reset(0, 0, now, 420).at(x, chest, z).size(0.4f * scale, 1.5f * scale).colors(hot, color);
        this.spec.alpha = 0.5f;
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.1f;
        made += pool.spawn(this.spec, limit) ? 1 : 0;
        this.spec.reset(1, 1, now, 560).at(x, y + 0.04, z).size(0.1f * scale, 1.2f * scale).colors(hot, color);
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.3f;
        made += pool.spawn(this.spec, limit) ? 1 : 0;
        int sparks = 5 + t * 3;
        for (int n = 0; n < sparks; ++n) {
            float angle = (float)Math.PI * 2 * (float)n / (float)sparks + this.random.nextFloat() * 0.5f;
            float out = (0.4f + this.random.nextFloat() * 0.5f) * scale;
            this.spec.reset(0, 2, now + (long)this.random.nextInt(120), 480 + this.random.nextInt(300)).at(x, chest, z).velocity((float)Math.cos(angle) * out, 0.9f + this.random.nextFloat() * 1.1f, (float)Math.sin(angle) * out).size(0.09f * scale, 0.02f).colors(hot, color);
            this.spec.gravity = -1.6f;
            this.spec.drag = 2.0f;
            this.spec.glow = glow;
            this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
            this.spec.flags = 1;
            made += pool.spawn(this.spec, limit) ? 1 : 0;
        }
        return made;
    }
}

