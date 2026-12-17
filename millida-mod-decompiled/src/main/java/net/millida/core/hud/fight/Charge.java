/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

import java.util.Locale;
import net.millida.core.hud.HudSnapshot;

public final class Charge {
    static final int BOW_FULL_TICKS = 20;
    static final int SPEAR_FULL_TICKS = 10;
    static final int CROSSBOW_RELEASE_TICKS = 3;
    public final float progress;
    public final Tone tone;

    Charge(float progress, Tone tone) {
        this.progress = progress;
        this.tone = tone;
    }

    public static Charge read(HudSnapshot game, boolean withUse) {
        float clamped;
        float use;
        if (withUse && (use = Charge.use(game.useKind, game.useTicks, game.useDuration)) >= 0.0f) {
            return new Charge(use, Charge.food(game.useKind) ? Tone.FOOD : Tone.BOW);
        }
        float strength = game.attackStrength;
        if (strength < 0.0f) {
            return null;
        }
        return new Charge(clamped, (clamped = Math.min(1.0f, strength)) >= 1.0f ? Tone.READY : Tone.ATTACK);
    }

    public static float use(String kind, int ticks, int duration) {
        if (kind == null || ticks < 0) {
            return -1.0f;
        }
        String name = kind.toLowerCase(Locale.ROOT);
        if (Charge.food(name)) {
            return duration > 0 ? Math.min(1.0f, (float)ticks / (float)duration) : -1.0f;
        }
        if ("bow".equals(name)) {
            return Math.min(1.0f, (float)ticks / 20.0f);
        }
        if ("spear".equals(name) || "trident".equals(name)) {
            return Math.min(1.0f, (float)ticks / 10.0f);
        }
        if ("crossbow".equals(name)) {
            int full = duration - 3;
            return full > 0 ? Math.min(1.0f, (float)ticks / (float)full) : -1.0f;
        }
        return -1.0f;
    }

    static boolean food(String kind) {
        if (kind == null) {
            return false;
        }
        String name = kind.toLowerCase(Locale.ROOT);
        return "eat".equals(name) || "drink".equals(name);
    }

    public static enum Tone {
        ATTACK,
        READY,
        FOOD,
        BOW;

    }
}

