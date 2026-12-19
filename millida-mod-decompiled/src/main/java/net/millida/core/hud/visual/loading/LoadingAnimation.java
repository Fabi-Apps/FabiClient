/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import java.util.function.Supplier;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.loading.LoadingBlocks;
import net.millida.core.hud.visual.loading.LoadingConflicts;
import net.millida.core.hud.visual.loading.LoadingCue;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.hud.visual.loading.LoadingLook;
import net.millida.core.hud.visual.loading.LoadingPace;
import net.millida.core.hud.visual.loading.LoadingPainter;
import net.millida.core.hud.visual.loading.LoadingPickaxe;
import net.millida.core.hud.visual.loading.LoadingProgress;
import net.millida.core.hud.visual.loading.LoadingSounds;
import net.millida.core.hud.visual.loading.LoadingTimeline;
import net.millida.core.platform.ModLogger;

public final class LoadingAnimation {
    static final float FADE_OUT_MS = 1000.0f;
    static final float FADE_IN_MS = 500.0f;
    static final float CATCH_RATE = 4.0f;
    static final long MAX_HOLD_MS = 3200L;
    static final int SEED = 5050842;
    private static volatile boolean warned;
    private final LoadingLook look;
    private final long born;
    private final LoadingProgress progress = new LoadingProgress();
    private final LoadingPace pace = new LoadingPace();
    private final LoadingCue cue;
    private final LoadingBlocks blocks = new LoadingBlocks(5050842);
    private final LoadingPickaxe pickaxe = new LoadingPickaxe(5050842);
    private final LoadingSounds sounds = new LoadingSounds(5050842);
    private long doneAt = Long.MIN_VALUE;
    private long deadline;
    private float donePaced;
    private boolean holding;

    LoadingAnimation(LoadingLook look, long born) {
        this.look = look;
        this.born = born;
        this.cue = LoadingCue.live(look.style.buildEnd());
    }

    public static LoadingAnimation begin(long now) {
        return LoadingAnimation.begin(now, LoadingConflicts::installed);
    }

    static LoadingAnimation begin(long now, Supplier<String> rival) {
        if (!HudHooks.started()) {
            return null;
        }
        String other = rival.get();
        if (other != null) {
            ModLogger log = HudHooks.logger();
            if (log != null) {
                log.warn("FabiClient: another loading screen mod is installed (" + other + "), the game's own loading screen stays");
            }
            return null;
        }
        HudHooks.provide("loading_screen");
        ModuleState state = HudHooks.state("loading_screen");
        if (state == null || !HudHooks.active("loading_screen")) {
            return null;
        }
        return new LoadingAnimation(LoadingLook.of(state), now);
    }

    public LoadingFrame frame(long now, long fadeOutStart, long fadeInStart, boolean fadeIn, float actualProgress, boolean done) {
        float out;
        float f = out = fadeOutStart > -1L ? (float)(now - fadeOutStart) / 1000.0f : -1.0f;
        float in = fadeIn ? (fadeInStart > -1L ? (float)(now - fadeInStart) / 500.0f : 0.0f) : -1.0f;
        boolean finishing = out >= 0.0f;
        float shown = this.progress.advance(actualProgress, done || finishing, now);
        float introMs = this.look.style.introMs();
        float step = this.pace.step(now - this.born) * LoadingTimeline.speed(this.look.speed);
        if (finishing && this.cue.reached() < introMs) {
            step *= 4.0f;
        }
        this.cue.advance(step, shown, done || finishing);
        this.hold(now, done, finishing, introMs);
        float sinceDone = this.doneAt == Long.MIN_VALUE ? -1.0f : this.pace.clock() - this.donePaced;
        return LoadingTimeline.frame(this.cue, this.pace.clock(), out, in, shown, introMs, sinceDone);
    }

    public boolean holdsFadeOut() {
        return this.holding && System.nanoTime() - this.deadline < 0L;
    }

    public void draw(HudCanvas canvas, LoadingFrame frame, int width, int height, int vanillaArgb, Object mojangLogo) {
        LoadingPainter.paint(canvas, frame, this.look, this.blocks, this.pickaxe, width, height, vanillaArgb, mojangLogo);
    }

    public void sound(LoadingFrame frame, Speaker speaker) {
        this.sounds.collect(this.look, frame, this.blocks, this.pickaxe, this.doneAt != Long.MIN_VALUE || frame.finishing(), speaker);
    }

    private void hold(long now, boolean done, boolean finishing, float introMs) {
        if (!done || finishing) {
            this.holding = false;
            return;
        }
        if (this.doneAt == Long.MIN_VALUE) {
            this.doneAt = now;
            this.donePaced = this.pace.clock();
            this.deadline = System.nanoTime() + 3200000000L;
        }
        this.holding = this.cue.reached() < introMs + 150.0f && now - this.doneAt < 3200L;
    }

    public static void failed(Throwable cause) {
        ModLogger log = HudHooks.logger();
        if (!warned && log != null) {
            warned = true;
            log.warn("FabiClient: the animated loading screen gave way to the game's own: " + cause);
        }
    }

    public static interface Speaker {
        public void play(String var1, float var2, float var3);
    }
}

