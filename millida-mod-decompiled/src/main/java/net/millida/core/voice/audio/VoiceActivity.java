/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

public final class VoiceActivity {
    public static final double LOWEST_DB = -127.0;
    static final int HOLD_FRAMES = 25;
    public static final float VOICE_GATE = 0.5f;
    public static final float UNKNOWN = -1.0f;
    private int quietFrames = 25;

    public boolean update(short[] frame, double thresholdDb) {
        return this.update(VoiceActivity.levelDb(frame), thresholdDb, -1.0f);
    }

    public boolean update(double levelDb, double thresholdDb, float voiceProbability) {
        boolean voiced;
        boolean bl = voiced = voiceProbability < 0.0f || voiceProbability >= 0.5f;
        if (levelDb > thresholdDb && voiced) {
            this.quietFrames = 0;
            return true;
        }
        if (this.quietFrames < 25) {
            ++this.quietFrames;
            return true;
        }
        return false;
    }

    public void reset() {
        this.quietFrames = 25;
    }

    public static double levelDb(short[] frame) {
        int peak = 0;
        for (short sample : frame) {
            int magnitude = Math.abs(sample);
            if (magnitude <= peak) continue;
            peak = magnitude;
        }
        if (peak == 0) {
            return -127.0;
        }
        double db = 20.0 * Math.log10((double)peak / 32768.0);
        return Math.max(-127.0, Math.min(0.0, db));
    }

    public static void amplify(short[] frame, float gain) {
        if (gain == 1.0f) {
            return;
        }
        for (int i = 0; i < frame.length; ++i) {
            int value = Math.round((float)frame[i] * gain);
            frame[i] = (short)Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, value));
        }
    }
}

