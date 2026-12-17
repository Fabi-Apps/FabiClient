/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.loading.LoadingBackdrop;
import net.millida.core.hud.visual.loading.LoadingStyle;

final class LoadingLook {
    static final String STYLE = "style";
    static final String BACKDROP = "backdrop";
    static final String SPEED = "speed";
    static final String PROGRESS_BAR = "progress_bar";
    static final String SOUND = "sound";
    static final String VOLUME = "volume";
    final LoadingStyle style;
    final LoadingBackdrop backdrop;
    final int speed;
    final boolean progressBar;
    final boolean sound;
    final int volume;

    LoadingLook(LoadingStyle style, LoadingBackdrop backdrop, int speed, boolean progressBar, boolean sound, int volume) {
        this.style = style;
        this.backdrop = backdrop;
        this.speed = speed;
        this.progressBar = progressBar;
        this.sound = sound;
        this.volume = volume;
    }

    static LoadingLook of(ModuleState state) {
        return new LoadingLook(LoadingStyle.of(state.text(STYLE)), LoadingBackdrop.of(state.text(BACKDROP)), state.integer(SPEED), state.bool(PROGRESS_BAR), state.bool(SOUND), state.integer(VOLUME));
    }
}

