/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import net.millida.core.sound.GameSounds;

public final class PhraseSounds {
    private static final String[] EVENTS = new String[]{"phrase.no", "phrase.careful", "phrase.thanks", "phrase.follow", "phrase.hello", "phrase.yes"};

    private PhraseSounds() {
    }

    public static boolean play(int phrase, float volume, long nowMs) {
        return phrase >= 0 && phrase < EVENTS.length && GameSounds.play(EVENTS[phrase], volume, 1.0f, nowMs);
    }

    static int count() {
        return EVENTS.length;
    }
}

