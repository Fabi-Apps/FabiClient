/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import net.millida.core.sound.GameSounds;

public final class NoteSounds {
    public static final char HARP = 'h';
    public static final char BASS = 'b';
    public static final char SNARE = 's';
    public static final char HAT = 't';
    public static final char PLING = 'p';
    public static final int LOWEST = 0;
    public static final int HIGHEST = 24;
    public static final int MIDDLE = 12;

    private NoteSounds() {
    }

    public static String event(char instrument) {
        switch (instrument) {
            case 'h': {
                return "emote.harp";
            }
            case 'b': {
                return "emote.bass";
            }
            case 's': {
                return "emote.snare";
            }
            case 't': {
                return "emote.hat";
            }
            case 'p': {
                return "emote.pling";
            }
        }
        return null;
    }

    public static float pitch(int semitone) {
        int note = Math.max(0, Math.min(24, semitone));
        return (float)Math.pow(2.0, (double)(note - 12) / 12.0);
    }

    public static boolean play(char instrument, int semitone, float volume, long nowMs) {
        String event = NoteSounds.event(instrument);
        if (event == null || !(volume > 0.0f)) {
            return false;
        }
        return GameSounds.play(event, volume, NoteSounds.pitch(semitone), nowMs);
    }
}

