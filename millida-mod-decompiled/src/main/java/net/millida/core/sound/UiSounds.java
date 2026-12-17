/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.sound.GameSounds;

public final class UiSounds {
    public static final String MENU = "menu";
    public static final String NOTICES = "notices";
    public static final String VOICE = "voice";
    public static final String VOLUME = "volume";
    static final float[] CLICK_STEPS = new float[]{1.0f, 1.122f, 1.26f, 1.498f, 1.682f};
    static final long CLICK_RUN_RESET_MS = 1500L;
    private static int clickStep;
    private static long lastClickAt;

    private UiSounds() {
    }

    public static int mark() {
        return GameSounds.played();
    }

    public static void clickUnlessPlayed(int mark) {
        if (GameSounds.played() == mark) {
            UiSounds.click();
        }
    }

    public static void click() {
        long now = System.currentTimeMillis();
        UiSounds.play(MENU, "ui.click", UiSounds.nextClickPitch(now), now);
    }

    public static void tab() {
        UiSounds.menu("ui.tab");
    }

    public static void toggle(boolean on) {
        UiSounds.menu(on ? "ui.toggle_on" : "ui.toggle_off");
    }

    public static void open() {
        UiSounds.menu("ui.open");
    }

    public static void close() {
        UiSounds.menu("ui.close");
    }

    public static void error() {
        UiSounds.menu("ui.error");
    }

    public static void equip() {
        UiSounds.menu("wardrobe.equip");
    }

    public static void notice() {
        UiSounds.play(NOTICES, "notice.toast", 1.0f, System.currentTimeMillis());
    }

    public static void message() {
        UiSounds.play(NOTICES, "notice.message", 1.0f, System.currentTimeMillis());
    }

    public static void voiceConnected(boolean connected) {
        UiSounds.play(VOICE, connected ? "voice.join" : "voice.leave", 1.0f, System.currentTimeMillis());
    }

    public static void voiceMuted(boolean muted) {
        UiSounds.play(VOICE, muted ? "voice.mute" : "voice.unmute", 1.0f, System.currentTimeMillis());
    }

    private static void menu(String event) {
        UiSounds.play(MENU, event, 1.0f, System.currentTimeMillis());
    }

    static synchronized float nextClickPitch(long now) {
        if (now - lastClickAt > 1500L || now < lastClickAt) {
            clickStep = 0;
        }
        lastClickAt = now;
        float pitch = CLICK_STEPS[clickStep % CLICK_STEPS.length];
        ++clickStep;
        return pitch;
    }

    static float volume(ModuleState state, String kind) {
        if (state == null || !state.bool(kind)) {
            return 0.0f;
        }
        return (float)Math.max(0, Math.min(100, state.integer(VOLUME))) / 100.0f;
    }

    private static void play(String kind, String event, float pitch, long now) {
        if (!HudHooks.active("ui_sounds")) {
            return;
        }
        float volume = UiSounds.volume(HudHooks.state("ui_sounds"), kind);
        if (volume > 0.0f) {
            GameSounds.play(event, volume, pitch, now);
        }
    }

    static synchronized void resetForTest() {
        clickStep = 0;
        lastClickAt = 0L;
    }
}

