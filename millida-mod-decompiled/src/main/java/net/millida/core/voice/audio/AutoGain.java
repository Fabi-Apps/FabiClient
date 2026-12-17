/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

public final class AutoGain {
    public static final double TARGET_DB = -20.0;
    public static final double MAX_GAIN_DB = 18.0;
    public static final double MIN_GAIN_DB = -12.0;
    public static final int LIMIT = 29200;
    static final double ATTACK_DB_PER_FRAME = 6.0;
    static final double RELEASE_DB_PER_FRAME = 0.15;
    static final float LIMITER_RELEASE = 5.0E-4f;
    private static final double SILENT_DB = -90.0;
    private double gainDb;
    private float appliedGain = 1.0f;
    private float limiterGain = 1.0f;

    public void process(short[] frame, boolean speech) {
        double level;
        if (frame.length == 0) {
            return;
        }
        if (speech && (level = AutoGain.rmsDb(frame)) > -90.0) {
            double wanted = Math.max(-12.0, Math.min(18.0, -20.0 - level));
            this.gainDb = wanted < this.gainDb ? Math.max(wanted, this.gainDb - 6.0) : Math.min(wanted, this.gainDb + 0.15);
        }
        float from = this.appliedGain;
        float to = (float)Math.pow(10.0, this.gainDb / 20.0);
        float step = (to - from) / (float)frame.length;
        float limit = 29200.0f;
        for (int i = 0; i < frame.length; ++i) {
            float gained = (float)frame[i] * (from + step * (float)(i + 1));
            float magnitude = Math.abs(gained);
            float shaped = magnitude * this.limiterGain;
            this.limiterGain = shaped > limit ? limit / magnitude : (this.limiterGain += (1.0f - this.limiterGain) * 5.0E-4f);
            float out = gained * this.limiterGain;
            frame[i] = (short)Math.max(-29200, Math.min(29200, Math.round(out)));
        }
        this.appliedGain = to;
    }

    public double gainDb() {
        return this.gainDb;
    }

    public void reset() {
        this.gainDb = 0.0;
        this.appliedGain = 1.0f;
        this.limiterGain = 1.0f;
    }

    static double rmsDb(short[] frame) {
        double sum = 0.0;
        for (short sample : frame) {
            sum += (double)sample * (double)sample;
        }
        double rms = Math.sqrt(sum / (double)frame.length);
        return rms <= 0.0 ? -127.0 : 20.0 * Math.log10(rms / 32768.0);
    }
}

