/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import net.millida.core.sound.UiSounds;
import net.millida.core.voice.VoiceState;

final class VoiceConnectionCue {
    private boolean known;
    private boolean connected;

    VoiceConnectionCue() {
    }

    static boolean connected(VoiceState state) {
        return state == VoiceState.SVC || state == VoiceState.MILLIDA;
    }

    synchronized boolean observe(boolean now) {
        boolean changed = this.known && now != this.connected;
        this.known = true;
        this.connected = now;
        if (changed) {
            UiSounds.voiceConnected(now);
        }
        return changed;
    }

    synchronized void forget() {
        this.known = false;
        this.connected = false;
    }
}

