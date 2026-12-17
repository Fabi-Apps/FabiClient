/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.visual.loading.LoadingCue;

public final class LoadingFrame {
    final LoadingCue cue;
    final float fadeOut;
    final float fadeIn;
    final float background;
    final float arrival;
    final float logoAlpha;
    final float logoScale;
    final float introClock;
    final float bar;
    final float progress;
    final boolean done;

    LoadingFrame(LoadingCue cue, float fadeOut, float fadeIn, float background, float arrival, float logoAlpha, float logoScale, float introClock, float bar, float progress, boolean done) {
        this.cue = cue;
        this.fadeOut = fadeOut;
        this.fadeIn = fadeIn;
        this.background = background;
        this.arrival = arrival;
        this.logoAlpha = logoAlpha;
        this.logoScale = logoScale;
        this.introClock = introClock;
        this.bar = bar;
        this.progress = progress;
        this.done = done;
    }

    float since(float at) {
        return this.cue.since(at);
    }

    public boolean handBack() {
        return this.fadeOut >= 2.0f;
    }

    public boolean screenBehind() {
        return this.fadeOut >= 1.0f || this.fadeIn >= 0.0f && this.fadeIn < 1.0f;
    }

    public boolean stillMouse() {
        return this.fadeOut >= 1.0f;
    }

    public boolean fadeInSettled() {
        return this.fadeIn >= 2.0f;
    }

    boolean finishing() {
        return this.fadeOut >= 0.0f;
    }
}

