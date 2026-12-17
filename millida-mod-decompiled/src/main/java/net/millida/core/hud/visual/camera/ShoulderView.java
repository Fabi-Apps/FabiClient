/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.camera;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.budget.EffectBudget;

public final class ShoulderView {
    public static final int LEFT = 0;
    public static final int UP = 1;
    public static final int YAW = 2;
    public static final int PITCH = 3;
    public static final float BACK = 4.0f;
    public static final float DEFAULT_FOCUS = 24.0f;
    public static final float MIN_FOCUS = 1.5f;
    public static final float MAX_FOCUS = 256.0f;
    static final float MAX_FRAME_SECONDS = 0.25f;
    static final float FOCUS_FOLLOW = 12.0f;
    static final float SETTLED = 0.002f;
    private static final ShoulderView CLIENT = new ShoulderView();
    private int side = 1;
    private float slide = 1.0f;
    private float blend;
    private float focus = 24.0f;
    private long lastNanos = Long.MIN_VALUE;
    private final float[] out = new float[4];

    public static ShoulderView client() {
        return CLIENT;
    }

    public static float[] camera(long nanos, boolean behind) {
        ModuleState state;
        ShoulderView view = CLIENT;
        ModuleState moduleState = state = HudHooks.active("shoulder_camera") && EffectBudget.cameraAllowed("shoulder_camera") ? HudHooks.state("shoulder_camera") : null;
        if (state == null) {
            view.reset();
            return null;
        }
        view.side("left".equals(state.text("side")) ? -1 : 1, false);
        return view.shift(nanos, behind, (float)state.integer("offset") / 10.0f, (float)state.integer("height") / 10.0f, state.integer("smoothing"), view.focusFor(HudHooks.hud(), state.integer("focus")));
    }

    public void side(int value, boolean force) {
        int wanted;
        this.side = wanted = value < 0 ? -1 : 1;
        if (force) {
            this.slide = wanted;
        }
    }

    public int side() {
        return this.side;
    }

    public void swap() {
        this.side = -this.side;
    }

    public void reset() {
        this.blend = 0.0f;
        this.lastNanos = Long.MIN_VALUE;
        this.focus = 24.0f;
    }

    float focusFor(Hud hud, int fallback) {
        double wanted = fallback;
        if (hud != null) {
            HudSnapshot game = hud.game();
            double nearest = -1.0;
            nearest = ShoulderView.nearer(nearest, game.aimDistance);
            nearest = ShoulderView.nearer(nearest, game.surfaceDistance);
            if ((nearest = ShoulderView.nearer(nearest, game.farDistance)) >= 1.5) {
                wanted = nearest;
            }
        }
        return (float)wanted;
    }

    private static double nearer(double best, double candidate) {
        if (candidate < 0.0) {
            return best;
        }
        return best < 0.0 ? candidate : Math.min(best, candidate);
    }

    public float[] shift(long nanos, boolean behind, float offset, float height, int smoothing, float aim) {
        float dt = this.lastNanos == Long.MIN_VALUE || nanos < this.lastNanos ? 0.0f : Math.min(0.25f, (float)(nanos - this.lastNanos) / 1.0E9f);
        this.lastNanos = nanos;
        float follow = 2.0f + (float)Math.max(1, Math.min(10, smoothing)) * 1.6f;
        float ease = 1.0f - (float)Math.exp(-follow * dt);
        this.slide += ((float)this.side - this.slide) * ease;
        this.blend += ((behind ? 1.0f : 0.0f) - this.blend) * ease;
        float clamped = ShoulderView.clampFocus(aim);
        this.focus += (clamped - this.focus) * (1.0f - (float)Math.exp(-12.0f * dt));
        if (this.blend < 0.002f && !behind) {
            this.blend = 0.0f;
            return null;
        }
        float left = -this.slide * offset * this.blend;
        float up = height * this.blend;
        this.out[0] = left;
        this.out[1] = up;
        this.out[2] = ShoulderView.yawToward(left, this.focus);
        this.out[3] = ShoulderView.pitchToward(up, this.focus);
        return this.out;
    }

    static float clampFocus(float aim) {
        if (Float.isNaN(aim)) {
            return 24.0f;
        }
        return Math.max(1.5f, Math.min(256.0f, aim));
    }

    public static float yawToward(float left, float focus) {
        return (float)Math.toDegrees(Math.atan2(left, focus + 4.0f));
    }

    public static float pitchToward(float up, float focus) {
        return (float)Math.toDegrees(Math.atan2(up, focus + 4.0f));
    }
}

