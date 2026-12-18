/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.Project;
import net.millida.core.rewind.sound.MusicBank;
import net.millida.core.rewind.sound.SoundBank;
import net.millida.core.rewind.sound.SoundMix;

public final class ProjectSound implements AutoCloseable {
    public static final int RATE = 48000;
    static final long FADE_MILLIS = 600L;
    static final long MUSIC_FADE_MILLIS = 1500L;
    private final Project project;
    private final long[] starts;
    private final long[] lengths;
    private final long[] skips;
    private final Map<String, Reader> readers = new HashMap<String, Reader>();

    public ProjectSound(Project project) {
        this.project = project.copy();
        int count = this.project.pieces.size();
        this.starts = new long[count];
        this.lengths = new long[count];
        this.skips = new long[count];
        long at = 0L;
        for (int i = 0; i < count; ++i) {
            Project.Piece piece = this.project.pieces.get(i);
            this.starts[i] = at;
            this.lengths[i] = Project.millis(piece);
            at += this.lengths[i];
            Mov.Info info = Project.info(piece.file);
            long skip = 0L;
            if (info != null) {
                for (int f = 0; f < piece.from && f < info.frames(); ++f) {
                    skip += (long)info.frameMillis(f);
                }
            }
            this.skips[i] = skip;
        }
    }

    public long duration() {
        return this.starts.length == 0 ? 0L : this.starts[this.starts.length - 1] + this.lengths[this.lengths.length - 1];
    }

    private Reader reader(File file, String kind) {
        String key = file.getPath() + "#" + kind;
        Reader known = this.readers.get(key);
        if (known == null && !this.readers.containsKey(key)) {
            Mov.Info info = Project.info(file);
            Mov.Track track = info == null ? null : info.sound(kind);
            known = track == null ? null : new Reader(file, track);
            this.readers.put(key, known);
        }
        return known;
    }

    public void render(double atMs, float[] left, float[] right, int frames) {
        double endMs = atMs + (double)frames * 1000.0 / 48000.0;
        for (int p = 0; p < this.starts.length; ++p) {
            if ((double)this.starts[p] >= endMs || (double)(this.starts[p] + this.lengths[p]) <= atMs) continue;
            Project.Piece piece = this.project.pieces.get(p);
            if (!this.project.muteGame && piece.volume > 0.001f) {
                this.mixPiece(p, piece, this.reader(piece.file, "game"), piece.volume, atMs, left, right, frames);
            }
            if (this.project.muteVoice || !(piece.voice > 0.001f)) continue;
            this.mixPiece(p, piece, this.reader(piece.file, "voice"), piece.voice, atMs, left, right, frames);
        }
        if (!this.project.muteMusic) {
            for (Project.Music each : this.project.music) {
                if ((double)each.start >= endMs || (double)(each.start + each.length) <= atMs || each.volume <= 0.001f) continue;
                this.mixMusic(each, atMs, left, right, frames);
            }
        }
    }

    private void mixPiece(int p, Project.Piece piece, Reader reader, float volume, double atMs, float[] left, float[] right, int frames) {
        if (reader == null) {
            return;
        }
        long start = this.starts[p];
        long length = this.lengths[p];
        double perFrame = 0.020833333333333332;
        try {
            for (int i = 0; i < frames; ++i) {
                float r;
                double local = atMs + (double)i * perFrame - (double)start;
                if (local < 0.0 || local >= (double)length) continue;
                float gain = volume;
                if (piece.fadeIn && local < 600.0) {
                    gain *= (float)(local / 600.0);
                }
                if (piece.fadeOut && (double)length - local < 600.0) {
                    gain *= (float)(((double)length - local) / 600.0);
                }
                double sourceMs = (double)this.skips[p] + local * (double)piece.speed;
                double at = sourceMs * (double)reader.track.rate / 1000.0;
                long index = (long)at;
                float frac = (float)(at - (double)index);
                float l = reader.sample(index, 0);
                float f = r = reader.track.channels == 2 ? reader.sample(index, 1) : l;
                if (frac > 0.0f) {
                    float l2 = reader.sample(index + 1L, 0);
                    float r2 = reader.track.channels == 2 ? reader.sample(index + 1L, 1) : l2;
                    l += (l2 - l) * frac;
                    r += (r2 - r) * frac;
                }
                int n = i;
                left[n] = left[n] + l * gain;
                int n2 = i;
                right[n2] = right[n2] + r * gain;
            }
        }
        catch (IOException unreadable) {
            reader.close();
        }
    }

    private void mixMusic(Project.Music each, double atMs, float[] left, float[] right, int frames) {
        SoundBank.Pcm pcm = MusicBank.get(each.file);
        if (pcm == null) {
            return;
        }
        double perFrame = 0.020833333333333332;
        for (int i = 0; i < frames; ++i) {
            double at;
            int index;
            double local = atMs + (double)i * perFrame - (double)each.start;
            if (local < 0.0 || local >= (double)each.length) continue;
            float gain = each.volume;
            if (each.fadeIn && local < 1500.0) {
                gain *= (float)(local / 1500.0);
            }
            if (each.fadeOut && (double)each.length - local < 1500.0) {
                gain *= (float)(((double)each.length - local) / 1500.0);
            }
            if ((index = (int)(at = ((double)each.from + local) * (double)pcm.rate / 1000.0)) < 0 || index + 1 >= pcm.frames) continue;
            float frac = (float)(at - (double)index);
            if (pcm.channels == 2) {
                float l = (float)pcm.data[index * 2] + (float)(pcm.data[index * 2 + 2] - pcm.data[index * 2]) * frac;
                float r = (float)pcm.data[index * 2 + 1] + (float)(pcm.data[index * 2 + 3] - pcm.data[index * 2 + 1]) * frac;
                int n = i;
                left[n] = left[n] + l / 32768.0f * gain;
                int n2 = i;
                right[n2] = right[n2] + r / 32768.0f * gain;
                continue;
            }
            float v = ((float)pcm.data[index] + (float)(pcm.data[index + 1] - pcm.data[index]) * frac) / 32768.0f * gain;
            int n = i;
            left[n] = left[n] + v;
            int n3 = i;
            right[n3] = right[n3] + v;
        }
    }

    public boolean silent() {
        if (this.project.sound == 2) {
            return true;
        }
        for (Project.Piece piece : this.project.pieces) {
            if (!this.project.muteGame && this.reader(piece.file, "game") != null) {
                return false;
            }
            if (this.project.muteVoice || this.reader(piece.file, "voice") == null) continue;
            return false;
        }
        return this.project.muteMusic || this.project.music.isEmpty();
    }

    public Mov.Feed feed(final int channels) {
        final long total = this.duration() * 48000L / 1000L;
        return new Mov.Feed(){
            final float[] l = new float[1024];
            final float[] r = new float[1024];
            long done;

            @Override
            public int fill(short[] block, int frames) {
                int n = (int)Math.min((long)Math.min(frames, 1024), total - this.done);
                if (n <= 0) {
                    ProjectSound.this.close();
                    return 0;
                }
                Arrays.fill(this.l, 0, n, 0.0f);
                Arrays.fill(this.r, 0, n, 0.0f);
                ProjectSound.this.render((double)this.done * 1000.0 / 48000.0, this.l, this.r, n);
                for (int i = 0; i < n; ++i) {
                    if (channels == 1) {
                        block[i] = SoundMix.clip((this.l[i] + this.r[i]) * 0.5f);
                        continue;
                    }
                    block[i * 2] = SoundMix.clip(this.l[i]);
                    block[i * 2 + 1] = SoundMix.clip(this.r[i]);
                }
                this.done += (long)n;
                return n;
            }
        };
    }

    public void close() {
        ArrayList<Reader> all = new ArrayList<Reader>(this.readers.values());
        for (Reader reader : all) {
            if (reader == null) continue;
            reader.close();
        }
    }

    private static final class Reader {
        final File file;
        final Mov.Track track;
        RandomAccessFile in;
        short[] window = new short[0];
        long first = -1L;
        int frames;

        Reader(File file, Mov.Track track) {
            this.file = file;
            this.track = track;
        }

        float sample(long frame, int channel) throws IOException {
            if (frame < 0L || frame >= this.track.frames) {
                return 0.0f;
            }
            if (frame < this.first || frame >= this.first + (long)this.frames) {
                int size;
                if (this.in == null) {
                    this.in = new RandomAccessFile(this.file, "r");
                }
                if (this.window.length != (size = 8192) * this.track.channels) {
                    this.window = new short[size * this.track.channels];
                }
                this.first = frame;
                this.frames = Math.max(1, Mov.pcm(this.in, this.track, frame, this.window, size));
            }
            int c = Math.min(channel, this.track.channels - 1);
            return (float)this.window[(int)(frame - this.first) * this.track.channels + c] / 32768.0f;
        }

        void close() {
            if (this.in != null) {
                try {
                    this.in.close();
                }
                catch (IOException iOException) {
                    // empty catch block
                }
                this.in = null;
            }
        }
    }
    @Override
    public void close() {
    }

}

