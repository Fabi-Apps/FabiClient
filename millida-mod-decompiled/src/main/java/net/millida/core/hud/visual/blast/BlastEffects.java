/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blast;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.blast.BlastWatch;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.fx.FxBlast;
import net.millida.core.hud.visual.fx.FxScene;

public final class BlastEffects {
    private static final FxBlast.Look LOOK = new FxBlast.Look();
    private static int[] fallback = new int[]{-8553091, -7640245};
    private static int fallbackTurn;

    private BlastEffects() {
    }

    public static int explode(double x, double y, double z, float radius) {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.active("explosions")) {
            return 0;
        }
        ModuleState state = hud.state("explosions");
        HudSnapshot game = hud.game();
        if (state == null || game == null || !game.inWorld) {
            return 0;
        }
        long now = System.currentTimeMillis();
        long started = System.nanoTime();
        float size = BlastEffects.size(radius);
        double dx = x - game.x;
        double dy = y - game.y;
        double dz = z - game.z;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        float shake = EffectBudget.cameraAllowed("explosions") ? (float)state.integer("shake") / 100.0f : 0.0f;
        BlastWatch watch = BlastWatch.client();
        if (!watch.admit(distance, size, shake, state.bool("flash"), now)) {
            return 0;
        }
        EffectBudget budget = EffectBudget.client();
        EffectBudget.Slot slot = budget.slot("explosions");
        float share = budget.share(slot, now);
        int pieces = 0;
        if (share > 0.0f) {
            BlastEffects.LOOK.ring = state.bool("ring");
            BlastEffects.LOOK.flash = state.bool("flash");
            BlastEffects.LOOK.share = share;
            FxScene.client().blast(LOOK, x, y, z, size);
            if (state.bool("debris")) {
                pieces = FxBlast.debrisCount(state.integer("amount"), share, size);
                fallback = watch.palette(VisualEffects.client().probe(), x, y, z, size);
            }
        }
        slot.spent(System.nanoTime() - started, now);
        return pieces;
    }

    public static float size(float radius) {
        return radius > 0.0f ? radius : 4.0f;
    }

    public static boolean chunk(double centreX, double centreY, double centreZ, float radius, double fromX, double fromY, double fromZ, float u0, float v0, float u1, float v1, int tint, int light) {
        return FxScene.client().chunk(centreX, centreY, centreZ, BlastEffects.size(radius), fromX, fromY, fromZ, u0, v0, u1, v1, 0xFF000000 | tint, light);
    }

    public static int fallbackTint() {
        int[] colors = fallback;
        fallbackTurn = (fallbackTurn + 1) % Math.max(1, colors.length);
        return colors[fallbackTurn % colors.length];
    }

    public static float[] shake(long now) {
        if (!EffectBudget.cameraAllowed("explosions")) {
            return null;
        }
        return BlastWatch.client().shake(now);
    }

    public static float flash(long now) {
        return HudHooks.active("explosions") ? BlastWatch.client().flash(now) : 0.0f;
    }
}

