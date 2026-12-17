/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fall;

import java.util.List;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FallForecast {
    public static final int MAX_SCAN = 384;
    static final double SAFE_DISTANCE = 3.0;
    static final double RESISTANCE_PER_LEVEL = 0.2;
    static final double HAY = 0.2;
    static final double BED = 0.5;
    private Ground ground = Ground.NONE;
    private double landY;
    private double drop;
    private float damage;

    public boolean read(WorldProbe probe, double x, double y, double z, double fallDistance, boolean sneaking, List<HudSnapshot.Effect> effects) {
        this.ground = Ground.NONE;
        this.damage = 0.0f;
        this.drop = 0.0;
        if (probe == null) {
            return false;
        }
        int bx = (int)Math.floor(x);
        int bz = (int)Math.floor(z);
        int start = (int)Math.floor(y);
        for (int i = 0; i <= 384; ++i) {
            int at = start - i;
            int kind = probe.kind(bx, at, bz);
            if (kind == 0 || kind == 6) continue;
            this.landY = (double)at + 1.0;
            this.drop = Math.max(0.0, fallDistance + y - this.landY);
            if (kind == 2 || kind == 3) {
                this.ground = Ground.WATER;
                return true;
            }
            this.ground = kind == 4 ? Ground.LAVA : Ground.SOLID;
            this.damage = FallForecast.damage(this.drop, FallForecast.softness(probe.blockId(bx, at, bz), sneaking), effects);
            return true;
        }
        return false;
    }

    public static float damage(double drop, double softness, List<HudSnapshot.Effect> effects) {
        double raw;
        double safe = 3.0;
        double resistance = 0.0;
        if (effects != null) {
            for (HudSnapshot.Effect effect : effects) {
                if ("slow_falling".equals(effect.id)) {
                    return 0.0f;
                }
                if ("jump_boost".equals(effect.id)) {
                    safe += (double)(effect.amplifier + 1);
                }
                if (!"resistance".equals(effect.id)) continue;
                resistance = Math.min(1.0, (double)(effect.amplifier + 1) * 0.2);
            }
        }
        return (raw = Math.ceil((drop - safe) * softness)) <= 0.0 ? 0.0f : (float)(raw * (1.0 - resistance));
    }

    public static double softness(String blockId, boolean sneaking) {
        if (blockId == null) {
            return 1.0;
        }
        if (blockId.endsWith("slime_block")) {
            return sneaking ? 1.0 : 0.0;
        }
        if (blockId.endsWith("hay_block") || blockId.endsWith("honey_block")) {
            return 0.2;
        }
        return blockId.endsWith("_bed") ? 0.5 : 1.0;
    }

    public Ground ground() {
        return this.ground;
    }

    public double landY() {
        return this.landY;
    }

    public double drop() {
        return this.drop;
    }

    public float damage() {
        return this.damage;
    }

    public static enum Ground {
        NONE,
        SOLID,
        WATER,
        LAVA;

    }
}

