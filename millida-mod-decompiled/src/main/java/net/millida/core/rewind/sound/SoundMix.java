/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.util.Arrays;
import java.util.List;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.sound.SoundBank;
import net.millida.core.rewind.sound.SoundLog;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class SoundMix
implements Mov.Feed {
    public static final int RATE = 48000;
    static final int BLOCK = 1024;
    private final SoundLog.Snapshot snapshot;
    private final long[][] spans;
    private final float[] left = new float[1024];
    private final float[] right = new float[1024];
    private int span;
    private long done;

    public SoundMix(SoundLog.Snapshot snapshot, List<long[]> spans) {
        this.snapshot = snapshot;
        this.spans = (long[][])spans.toArray(new long[0][]);
    }

    public boolean silent() {
        return this.snapshot == null || this.snapshot.silent() || this.spans.length == 0;
    }

    @Override
    public int fill(short[] block, int frames) {
        int written = 0;
        while (written < frames && this.span < this.spans.length) {
            long to = this.spans[this.span][1];
            long from = this.spans[this.span][0];
            long length = Math.max(0L, (to - from) * 48000L / 1000L);
            if (this.done >= length) {
                ++this.span;
                this.done = 0L;
                continue;
            }
            int n = (int)Math.min(Math.min((long)(frames - written), length - this.done), 1024L);
            this.render((double)from + (double)this.done * 1000.0 / 48000.0, n);
            for (int i = 0; i < n; ++i) {
                block[(written + i) * 2] = SoundMix.clip(this.left[i]);
                block[(written + i) * 2 + 1] = SoundMix.clip(this.right[i]);
            }
            written += n;
            this.done += (long)n;
        }
        return written;
    }

    static short clip(float value) {
        float magnitude = Math.abs(value);
        if (magnitude > 0.8f) {
            magnitude = 0.8f + 0.2f * (float)Math.tanh((magnitude - 0.8f) / 0.2f);
        }
        return (short)Math.round(Math.signum(value) * Math.min(1.0f, magnitude) * 32767.0f);
    }

    private void render(double startMs, int n) {
        Arrays.fill(this.left, 0, n, 0.0f);
        Arrays.fill(this.right, 0, n, 0.0f);
        if (this.snapshot == null) {
            return;
        }
        double endMs = startMs + (double)n * 1000.0 / 48000.0;
        SoundLog.Pose pose = this.pose(startMs);
        block0: for (SoundLog.Event event : this.snapshot.events) {
            float rightGain;
            float leftGain;
            SoundBank.Pcm pcm;
            if ((double)event.at >= endMs || (double)event.end() <= startMs || event.volume <= 0.0f || (pcm = SoundBank.get(event.sound)) == null || pcm.frames == 0) continue;
            float gain = event.volume;
            float pan = 0.0f;
            if (pose != null) {
                double dx = event.relative ? event.x : event.x - pose.x;
                double dy = event.relative ? event.y : event.y - pose.y;
                double dz = event.relative ? event.z : event.z - pose.z;
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (!event.relative && event.range > 0.0f) {
                    gain *= (float)Math.max(0.0, 1.0 - distance / (double)event.range);
                }
                if (distance > 0.05 && !event.relative) {
                    pan = (float)((dx * pose.rightX + dy * pose.rightY + dz * pose.rightZ) / distance);
                }
            }
            if (gain <= 1.0E-4f) continue;
            if (pcm.channels == 2) {
                leftGain = gain;
                rightGain = gain;
            } else {
                double angle = ((double)Math.max(-1.0f, Math.min(1.0f, pan)) + 1.0) * Math.PI / 4.0;
                leftGain = gain * (float)Math.cos(angle) * 1.2f;
                rightGain = gain * (float)Math.sin(angle) * 1.2f;
            }
            double step = (double)pcm.rate * (double)event.pitch / 48000.0;
            int first = (int)Math.max(0.0, Math.ceil(((double)event.at - startMs) * 48000.0 / 1000.0));
            double position = (startMs + (double)first * 1000.0 / 48000.0 - (double)event.at) / 1000.0 * (double)pcm.rate * (double)event.pitch;
            long stop = event.stoppedAt;
            int i = first;
            while (!(i >= n || stop != Long.MAX_VALUE && startMs + (double)i * 1000.0 / 48000.0 >= (double)stop)) {
                int next;
                double at = position;
                if (at >= (double)(pcm.frames - 1)) {
                    if (!event.looping) continue block0;
                    at %= (double)pcm.frames;
                }
                int index = (int)at;
                float frac = (float)(at - (double)index);
                int n2 = index + 1 < pcm.frames ? index + 1 : (next = event.looping ? 0 : index);
                if (pcm.channels == 2) {
                    float l = (float)pcm.data[index * 2] + (float)(pcm.data[next * 2] - pcm.data[index * 2]) * frac;
                    float r = (float)pcm.data[index * 2 + 1] + (float)(pcm.data[next * 2 + 1] - pcm.data[index * 2 + 1]) * frac;
                    int n3 = i;
                    this.left[n3] = this.left[n3] + l / 32768.0f * leftGain;
                    int n4 = i;
                    this.right[n4] = this.right[n4] + r / 32768.0f * rightGain;
                } else {
                    float v = ((float)pcm.data[index] + (float)(pcm.data[next] - pcm.data[index]) * frac) / 32768.0f;
                    int n5 = i;
                    this.left[n5] = this.left[n5] + v * leftGain;
                    int n6 = i;
                    this.right[n6] = this.right[n6] + v * rightGain;
                }
                ++i;
                position += step;
            }
        }
    }

    private SoundLog.Pose pose(double at) {
        List<SoundLog.Pose> poses = this.snapshot.poses;
        if (poses.isEmpty()) {
            return null;
        }
        int low = 0;
        int high = poses.size() - 1;
        while (low < high) {
            int middle = low + high + 1 >>> 1;
            if ((double)poses.get((int)middle).at <= at) {
                low = middle;
                continue;
            }
            high = middle - 1;
        }
        return poses.get(low);
    }
}

