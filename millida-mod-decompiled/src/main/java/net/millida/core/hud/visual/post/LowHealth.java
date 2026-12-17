/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.post;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;

public final class LowHealth {
    public static final String BELOW = "below";
    public static final String INTENSITY = "intensity";
    public static final String GREY = "grey";
    public static final float MAX_GREY = 0.85f;

    private LowHealth() {
    }

    public static float danger(float health, float maxHealth, int belowPercent) {
        if (health < 0.0f || maxHealth <= 0.0f || belowPercent <= 0) {
            return 0.0f;
        }
        float fraction = health / maxHealth;
        float threshold = (float)belowPercent / 100.0f;
        if (fraction >= threshold) {
            return 0.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, 1.0f - fraction / threshold));
    }

    public static float grey() {
        HudSnapshot game;
        if (!HudHooks.active("damage_tint")) {
            return 0.0f;
        }
        ModuleState state = HudHooks.state("damage_tint");
        Hud hud = HudHooks.hud();
        HudSnapshot hudSnapshot = game = hud == null ? null : hud.game();
        if (!(state != null && game != null && game.inWorld && game.canBeHurt && state.bool(GREY))) {
            return 0.0f;
        }
        float danger = LowHealth.danger(game.health, game.maxHealth, state.integer(BELOW));
        return danger * 0.85f * (float)state.integer(INTENSITY) / 100.0f;
    }
}

