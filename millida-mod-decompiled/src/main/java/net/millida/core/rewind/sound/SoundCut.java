/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Arrays;
import net.millida.core.rewind.Mov;

public final class SoundCut
implements Mov.Feed {
    private final File file;
    private final Mov.Track track;
    private final long first;
    private final long count;
    private final double step;
    private final long out;
    private long written;
    private RandomAccessFile in;
    private short[] window = new short[0];
    private long windowFirst = -1L;
    private int windowFrames;

    public SoundCut(File file, Mov.Track track, long first, long count, float pace) {
        this.file = file;
        this.track = track;
        this.first = Math.max(0L, first);
        this.count = Math.max(0L, count);
        this.step = pace <= 0.0f ? 1.0 : (double)pace;
        this.out = (long)Math.floor((double)this.count / this.step);
    }

    @Override
    public int fill(short[] block, int frames) throws IOException {
        if (this.written >= this.out) {
            this.close();
            return 0;
        }
        if (this.in == null) {
            this.in = new RandomAccessFile(this.file, "r");
        }
        int channels = this.track.channels;
        int n = (int)Math.min((long)frames, this.out - this.written);
        for (int i = 0; i < n; ++i) {
            double at = (double)this.first + (double)(this.written + (long)i) * this.step;
            long index = (long)at;
            float frac = (float)(at - (double)index);
            for (int c = 0; c < channels; ++c) {
                float a = this.sample(index, c);
                float b = frac > 0.0f ? this.sample(index + 1L, c) : a;
                block[i * channels + c] = (short)Math.round(a + (b - a) * frac);
            }
        }
        this.written += (long)n;
        if (this.written >= this.out) {
            this.close();
        }
        return n;
    }

    private float sample(long frame, int channel) throws IOException {
        if (frame < this.windowFirst || frame >= this.windowFirst + (long)this.windowFrames) {
            int size = 16384;
            if (this.window.length != size * this.track.channels) {
                this.window = new short[size * this.track.channels];
            }
            this.windowFirst = frame;
            this.windowFrames = Mov.pcm(this.in, this.track, frame, this.window, size);
            if (this.windowFrames <= 0) {
                this.windowFrames = size;
                Arrays.fill(this.window, (short)0);
            }
        }
        return this.window[(int)(frame - this.windowFirst) * this.track.channels + channel];
    }

    private void close() throws IOException {
        if (this.in != null) {
            this.in.close();
            this.in = null;
        }
    }
}

