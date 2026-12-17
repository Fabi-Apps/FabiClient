/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import net.millida.core.voice.VoiceState;

public final class VoiceOnboarding {
    public static final long HINT_MILLIS = 15000L;
    private boolean shown;
    private boolean dismissed;
    private long shownAt;

    public synchronized boolean hint(VoiceState state, boolean onboarded, long now) {
        boolean connected;
        if (onboarded || this.dismissed) {
            return false;
        }
        boolean bl = connected = state == VoiceState.SVC || state == VoiceState.MILLIDA;
        if (!this.shown) {
            if (!connected) {
                return false;
            }
            this.shown = true;
            this.shownAt = now;
        }
        return connected && now - this.shownAt < 15000L;
    }

    public synchronized void dismiss() {
        this.dismissed = true;
    }
}

