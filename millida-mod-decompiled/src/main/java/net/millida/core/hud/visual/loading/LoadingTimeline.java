/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.visual.loading.LoadingCue;
import net.millida.core.hud.visual.loading.LoadingEase;
import net.millida.core.hud.visual.loading.LoadingFrame;

final class LoadingTimeline {
    static final float HAND_BACK = 2.0f;
    static final float FADE_IN_SETTLED = 2.0f;
    static final float FADE_IN_FLOOR = 0.15f;
    static final int PIECES = 16;
    static final float PIECE_MS = 560.0f;
    static final float STAGGER_MS = 45.0f;
    static final float INTRO_MS = 1235.0f;
    static final float BUILD_END_MS = 675.0f;
    static final float BAR_DELAY_MS = 200.0f;
    static final float BAR_IN_MS = 450.0f;
    static final float BAR_OUT = 0.35f;
    static final float BAR_DONE_MS = 250.0f;
    static final float HOLD_MS = 150.0f;
    static final float CATCH_UP = 0.45f;
    static final float MAX_CATCH_UP = 0.85f;
    static final float HOLD_GROWTH = 0.035f;
    static final float LEAVE_GROWTH = 0.06f;
    static final float LOGO_LEAVE = 0.75f;
    static final int MIN_SPEED = 25;
    static final int MAX_SPEED = 400;

    private LoadingTimeline() {
    }

    static LoadingFrame frame(float clockMs, int speedPercent, float fadeOut, float fadeIn, float progress) {
        return LoadingTimeline.frame(clockMs, speedPercent, fadeOut, fadeIn, progress, 1235.0f, 0.0f);
    }

    static LoadingFrame frame(float clockMs, int speedPercent, float fadeOut, float fadeIn, float progress, float introMs, float barClock) {
        float clock;
        float introClock = clock = Math.max(0.0f, clockMs) * LoadingTimeline.speed(speedPercent);
        if (fadeOut >= 0.0f) {
            introClock = Math.max(introClock, introMs * LoadingEase.smooth(fadeOut / LoadingTimeline.catchUp(introMs)));
        }
        return LoadingTimeline.build(LoadingCue.fixed(introClock), clock + barClock, fadeOut, fadeIn, progress, introMs, -1.0f);
    }

    static LoadingFrame frame(LoadingCue cue, float barClock, float fadeOut, float fadeIn, float progress, float introMs, float sinceDone) {
        return LoadingTimeline.build(cue, barClock, fadeOut, fadeIn, progress, introMs, sinceDone);
    }

    private static LoadingFrame build(LoadingCue cue, float barClock, float fadeOut, float fadeIn, float progress, float introMs, float sinceDone) {
        float introClock = cue.reached();
        float background = fadeOut >= 1.0f ? 1.0f - LoadingEase.inOutSine(fadeOut - 1.0f) : (fadeIn >= 0.0f ? Math.max(0.15f, LoadingEase.inOutSine(fadeIn)) : 1.0f);
        float arrival = fadeIn >= 0.0f ? LoadingEase.outCubic(fadeIn) : 1.0f;
        float departure = fadeOut >= 1.0f ? 1.0f - LoadingEase.smooth((fadeOut - 1.0f) / 0.75f) : 1.0f;
        float logoAlpha = arrival * departure;
        float logoScale = 1.0f;
        if (fadeOut >= 0.0f) {
            logoScale += 0.035f * LoadingEase.inOutSine(fadeOut) + 0.06f * LoadingEase.outCubic(fadeOut - 1.0f);
        }
        float bar = LoadingEase.smooth((barClock - 200.0f) / 450.0f) * arrival;
        if (sinceDone >= 0.0f) {
            bar *= 1.0f - LoadingEase.smooth(sinceDone / 250.0f);
        }
        if (fadeOut >= 0.0f) {
            bar *= 1.0f - LoadingEase.smooth(fadeOut / 0.35f);
        }
        return new LoadingFrame(cue, fadeOut, fadeIn, background, arrival, logoAlpha, logoScale, introClock, bar, LoadingEase.clamp(progress), sinceDone >= 0.0f || fadeOut >= 0.0f);
    }

    static float catchUp(float introMs) {
        return Math.max(0.45f, Math.min(0.85f, 0.45f * introMs / 1235.0f));
    }

    static float speed(int percent) {
        return (float)Math.max(25, Math.min(400, percent <= 0 ? 100 : percent)) / 100.0f;
    }

    static float piece(float introClock, int index) {
        return LoadingEase.clamp((introClock - (float)index * 45.0f) / 560.0f);
    }
}

