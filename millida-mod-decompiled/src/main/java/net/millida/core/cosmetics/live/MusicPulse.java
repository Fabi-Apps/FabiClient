/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics.live;

import net.millida.core.hud.media.Media;
import net.millida.core.hud.media.MediaState;

public final class MusicPulse {
    public static final float SWELL = 0.04f;
    public static final int DEFAULT_BPM = 120;
    public static final int MIN_BPM = 60;
    public static final int MAX_BPM = 200;
    static final int SHARPNESS = 6;

    private MusicPulse() {
    }

    public static float beat(long now) {
        MediaState state;
        try {
            state = Media.state();
        }
        catch (RuntimeException unavailable) {
            return 0.0f;
        }
        if (state == null || !state.playing) {
            return 0.0f;
        }
        return MusicPulse.beat(state.position(now), 120);
    }

    public static float beat(long positionMillis, int bpm) {
        int tempo = Math.max(60, Math.min(200, bpm));
        double beats = (double)(positionMillis * (long)tempo) / 60000.0;
        double within = beats - Math.floor(beats);
        double fall = Math.pow(1.0 - within, 6.0);
        return (float)Math.max(0.0, Math.min(1.0, fall));
    }
}

