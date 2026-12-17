/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.hand.EatMotion;

public final class HandFeel {
    public static final String CRUMBS_SLOT = "eating_crumbs";
    static final float PERCENT = 100.0f;
    private static final EatMotion EAT = new EatMotion();
    private static final EatMotion.Tuning EAT_TUNING = new EatMotion.Tuning();
    private static final float[] MEAL = new float[10];
    private static boolean textured;

    private HandFeel() {
    }

    public static synchronized float[] eat(boolean right, boolean drink, int remaining, int stackId) {
        ModuleState state = HandFeel.state("eating_animation");
        if (state == null || drink && !state.bool("drinks")) {
            EAT.reset();
            return null;
        }
        HandFeel.EAT_TUNING.bites = state.integer("bites");
        HandFeel.EAT_TUNING.shrink = textured ? 0.0f : (float)state.integer("shrink") / 100.0f;
        HandFeel.EAT_TUNING.crumbs = state.bool("crumbs");
        HandFeel.EAT_TUNING.crumbAmount = state.integer("crumbAmount");
        HandFeel.EAT_TUNING.chew = state.bool("chew");
        long nanos = System.nanoTime();
        EAT.observe(remaining, stackId, drink, nanos, EAT_TUNING);
        EAT.pose(right ? 1 : -1, nanos, EAT_TUNING, MEAL);
        return MEAL;
    }

    public static synchronized int biteStage() {
        return HudHooks.active("eating_animation") ? EAT.stage(System.nanoTime()) : 0;
    }

    public static synchronized int biteStages() {
        return EAT.stages();
    }

    public static synchronized boolean drinking() {
        return EAT.drinking();
    }

    public static synchronized void textured(boolean value) {
        textured = value;
    }

    public static synchronized int crumbs() {
        int pending = EAT.takeCrumbs();
        if (pending <= 0) {
            return 0;
        }
        EffectBudget budget = EffectBudget.client();
        float share = budget.share(budget.slot(CRUMBS_SLOT), System.currentTimeMillis());
        return Math.round((float)pending * share);
    }

    public static void crumbsSpent(long nanos) {
        EffectBudget.client().slot(CRUMBS_SLOT).spent(nanos, System.currentTimeMillis());
    }

    private static ModuleState state(String id) {
        return HudHooks.active(id) ? HudHooks.state(id) : null;
    }
}

