/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import net.millida.core.hud.HudHooks;
import net.millida.core.platform.ModLogger;
import net.millida.core.sound.SoundGate;

public final class GameSounds {
    public static final float MIN_PITCH = 0.5f;
    public static final float MAX_PITCH = 2.0f;
    private static final SoundGate GATE = new SoundGate();
    private static volatile Output output;
    private static volatile boolean broken;
    private static volatile int played;

    private GameSounds() {
    }

    public static void output(Output value) {
        output = value;
        broken = false;
    }

    public static boolean available() {
        return output != null && !broken;
    }

    static int played() {
        return played;
    }

    static boolean play(String event, float volume, float pitch, long nowMs) {
        Output current = output;
        if (current == null || broken || event == null || !(volume > 0.0f)) {
            return false;
        }
        if (!GATE.allow(event, nowMs)) {
            return false;
        }
        try {
            current.play(event, Math.min(1.0f, volume), Math.max(0.5f, Math.min(2.0f, pitch)));
        }
        catch (LinkageError | RuntimeException failure) {
            broken = true;
            ModLogger logger = HudHooks.logger();
            if (logger != null) {
                logger.warn("FabiClient: mod sounds are off for this session, the game refused millida:" + event + ": " + failure);
            }
            return false;
        }
        ++played;
        return true;
    }

    static void resetForTest() {
        GATE.reset();
        output = null;
        broken = false;
        played = 0;
    }

    public static interface Output {
        public void play(String var1, float var2, float var3);
    }
}

