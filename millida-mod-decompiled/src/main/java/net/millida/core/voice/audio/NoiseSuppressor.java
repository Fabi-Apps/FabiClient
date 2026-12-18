/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

import net.millida.vendor.rnnoise.Denoiser;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class NoiseSuppressor {
    private final Denoiser denoiser = new Denoiser();
    private final float[] buffer = new float[960];

    public float process(short[] frame) {
        int halves = frame.length / 480;
        if (halves * 480 != frame.length || frame.length > this.buffer.length) {
            throw new IllegalArgumentException("frame of " + frame.length + " samples is not a multiple of " + 480 + " up to " + this.buffer.length);
        }
        for (int i = 0; i < frame.length; ++i) {
            this.buffer[i] = frame[i];
        }
        float voice = 0.0f;
        for (int half = 0; half < halves; ++half) {
            int offset = half * 480;
            voice = Math.max(voice, this.denoiser.process(this.buffer, offset, this.buffer, offset));
        }
        for (int i = 0; i < frame.length; ++i) {
            frame[i] = NoiseSuppressor.clip(this.buffer[i]);
        }
        return voice;
    }

    public void reset() {
        this.denoiser.reset();
    }

    static short clip(float value) {
        int rounded = Math.round(value);
        return (short)Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, rounded));
    }
}

