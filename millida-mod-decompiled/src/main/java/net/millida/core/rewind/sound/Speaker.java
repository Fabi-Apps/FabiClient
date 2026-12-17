/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.util.Arrays;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import net.millida.core.rewind.sound.ProjectSound;
import net.millida.core.rewind.sound.SoundMix;

public final class Speaker {
    static final int BLOCK = 1024;
    private volatile ProjectSound sound;
    private volatile boolean playing;
    private volatile double startMs;
    private volatile long startFrame;
    private volatile long startWall;
    private double cursor;
    private Thread thread;
    private SourceDataLine line;
    private volatile boolean silentLine;
    private volatile float volume = 1.0f;

    private static boolean muted() {
        String shots = System.getProperty("millida.shots");
        return shots != null && !shots.isEmpty();
    }

    public synchronized void play(ProjectSound mix, double fromMs) {
        ProjectSound old = this.sound;
        this.sound = mix;
        if (old != null && old != mix) {
            old.close();
        }
        this.startMs = fromMs;
        this.cursor = fromMs;
        this.startWall = System.currentTimeMillis();
        if (this.line != null) {
            this.line.flush();
            this.startFrame = this.line.getLongFramePosition();
            this.line.start();
        }
        this.playing = true;
        if (this.thread == null) {
            this.thread = new Thread(new Runnable(){

                @Override
                public void run() {
                    Speaker.this.loop();
                }
            }, "millida-studio-sound");
            this.thread.setDaemon(true);
            this.thread.start();
        }
        this.notifyAll();
    }

    public synchronized void stop() {
        this.playing = false;
        if (this.line != null) {
            this.line.stop();
            this.line.flush();
        }
    }

    public boolean playing() {
        return this.playing;
    }

    public void volume(float value) {
        this.volume = Math.max(0.0f, Math.min(2.0f, value));
    }

    public double position() {
        SourceDataLine known = this.line;
        if (known != null && !this.silentLine) {
            return this.startMs + (double)(known.getLongFramePosition() - this.startFrame) * 1000.0 / 48000.0;
        }
        return this.startMs + (double)(System.currentTimeMillis() - this.startWall);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loop() {
        byte[] bytes;
        float[] right;
        float[] left;
        block19: {
            left = new float[1024];
            right = new float[1024];
            bytes = new byte[4096];
            try {
                if (!Speaker.muted()) {
                    AudioFormat format = new AudioFormat(48000.0f, 16, 2, true, false);
                    SourceDataLine opened = AudioSystem.getSourceDataLine(format);
                    opened.open(format, 24576);
                    Speaker speaker = this;
                    synchronized (speaker) {
                        this.line = opened;
                        this.startFrame = opened.getLongFramePosition();
                        if (this.playing) {
                            opened.start();
                        }
                        break block19;
                    }
                }
                this.silentLine = true;
            }
            catch (Error | Exception unavailable) {
                this.silentLine = true;
            }
        }
        while (true) {
            double at;
            ProjectSound mix;
            Speaker speaker = this;
            synchronized (speaker) {
                while (!this.playing) {
                    try {
                        this.wait();
                    }
                    catch (InterruptedException stop) {
                        return;
                    }
                }
                mix = this.sound;
                at = this.cursor;
                this.cursor += 21.333333333333332;
            }
            if (this.silentLine || this.line == null) {
                try {
                    Thread.sleep(20L);
                }
                catch (InterruptedException stop) {
                    return;
                }
            }
            Arrays.fill(left, 0.0f);
            Arrays.fill(right, 0.0f);
            if (mix != null) {
                mix.render(at, left, right, 1024);
            }
            float gain = this.volume;
            for (int i = 0; i < 1024; ++i) {
                short l = SoundMix.clip(left[i] * gain);
                short r = SoundMix.clip(right[i] * gain);
                bytes[i * 4] = (byte)l;
                bytes[i * 4 + 1] = (byte)(l >> 8);
                bytes[i * 4 + 2] = (byte)r;
                bytes[i * 4 + 3] = (byte)(r >> 8);
            }
            SourceDataLine known = this.line;
            if (known == null || !this.playing) continue;
            known.write(bytes, 0, bytes.length);
        }
    }

    public synchronized void close() {
        this.playing = false;
        Thread running = this.thread;
        this.thread = null;
        if (running != null) {
            running.interrupt();
        }
        if (this.line != null) {
            this.line.stop();
            this.line.close();
            this.line = null;
        }
        if (this.sound != null) {
            this.sound.close();
            this.sound = null;
        }
    }
}

