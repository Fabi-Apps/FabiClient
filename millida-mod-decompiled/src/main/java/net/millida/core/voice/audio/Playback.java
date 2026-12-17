/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.LineUnavailableException;
import net.millida.core.voice.VoiceLog;
import net.millida.core.voice.audio.AudioLines;
import net.millida.core.voice.audio.JitterBuffer;
import net.millida.core.voice.audio.OpusCodec;
import net.millida.core.voice.audio.SpatialMixer;
import net.millida.core.voice.wire.VoicePacket;

public final class Playback
implements Runnable {
    static final long SPEAKING_MILLIS = 250L;
    static final long IDLE_CHANNEL_MILLIS = 30000L;
    static final long REOPEN_MILLIS = 5000L;
    static final long SHORT_WRITE_PAUSE_MILLIS = 10L;
    static final int MAX_SHORT_WRITES = 50;
    static final int KIND_PLAYER = 0;
    static final int KIND_GROUP = 1;
    static final int KIND_LOCATION = 2;
    private final Control control;
    private final AudioLines lines;
    private final Thread thread;
    private final ConcurrentHashMap<UUID, Channel> channels = new ConcurrentHashMap();
    private final int[] mix = new int[1920];
    private final byte[] out = new byte[3840];
    private AudioLines.Output line;
    private long retryAt;
    private int shortWrites;
    private volatile boolean running = true;
    private volatile boolean failed;
    private volatile boolean reopen;

    public Playback(Control control) {
        this(control, AudioLines.SYSTEM);
    }

    public Playback(Control control, AudioLines lines) {
        this.control = control;
        this.lines = lines;
        this.thread = new Thread(this, "millida-voice-speaker");
        this.thread.setDaemon(true);
    }

    public void start() {
        this.thread.start();
    }

    public void stop() {
        this.running = false;
        this.thread.interrupt();
    }

    public void reopen() {
        this.reopen = true;
    }

    public boolean failed() {
        return this.failed;
    }

    public void accept(VoicePacket.Sound sound) {
        Channel raced;
        if (this.control.deafened() || this.failed) {
            return;
        }
        Channel channel = this.channels.get(sound.channel);
        if (channel == null && (raced = this.channels.putIfAbsent(sound.channel, channel = new Channel())) != null) {
            channel = raced;
        }
        long now = System.currentTimeMillis();
        channel.sender = sound.sender;
        if (sound instanceof VoicePacket.PlayerSound) {
            channel.kind = 0;
            channel.distance = ((VoicePacket.PlayerSound)sound).distance;
        } else if (sound instanceof VoicePacket.LocationSound) {
            VoicePacket.LocationSound located = (VoicePacket.LocationSound)sound;
            channel.kind = 2;
            channel.distance = located.distance;
            channel.location = new double[]{located.x, located.y, located.z};
        } else {
            channel.kind = 1;
        }
        channel.lastPacket = now;
        if (!sound.endOfStream()) {
            channel.lastAudio = now;
        }
        channel.buffer.offer(sound.sequence, sound.opus);
    }

    public boolean speaking(UUID sender, long now) {
        for (Channel channel : this.channels.values()) {
            if (!sender.equals(channel.sender) || now - channel.lastAudio >= 250L) continue;
            return true;
        }
        return false;
    }

    public List<UUID> senders() {
        ArrayList<UUID> out = new ArrayList<UUID>();
        for (Channel channel : this.channels.values()) {
            UUID sender = channel.sender;
            if (sender == null || out.contains(sender)) continue;
            out.add(sender);
        }
        return out;
    }

    public void clear() {
        this.channels.clear();
    }

    @Override
    public void run() {
        try {
            while (this.running) {
                long pause = this.cycle(System.currentTimeMillis());
                if (pause <= 0L) continue;
                Thread.sleep(pause);
            }
        }
        catch (InterruptedException stopping) {
            Thread.currentThread().interrupt();
        }
        catch (Throwable broken) {
            VoiceLog.once("speakers", broken);
            this.failed = true;
            this.channels.clear();
        }
        finally {
            this.closeLine();
        }
    }

    boolean lineOpen() {
        return this.line != null;
    }

    int channelCount() {
        return this.channels.size();
    }

    long cycle(long now) {
        if (this.reopen) {
            this.reopen = false;
            this.closeLine();
            this.retryAt = 0L;
        }
        if (this.line == null) {
            if (now < this.retryAt) {
                return 20L;
            }
            try {
                this.line = this.lines.openOutput(this.control.device());
                this.failed = false;
                this.shortWrites = 0;
            }
            catch (LineUnavailableException unavailable) {
                return this.deviceFailed(now);
            }
            catch (RuntimeException unavailable) {
                return this.deviceFailed(now);
            }
        }
        this.mixFrame(this.mix, now);
        for (int i = 0; i < this.mix.length; ++i) {
            int sample = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, this.mix[i]));
            this.out[i * 2] = (byte)sample;
            this.out[i * 2 + 1] = (byte)(sample >> 8);
        }
        if (this.line.write(this.out, 0, this.out.length) < this.out.length) {
            if (++this.shortWrites >= 50) {
                this.closeLine();
                return this.deviceFailed(now);
            }
            return 10L;
        }
        this.shortWrites = 0;
        return 0L;
    }

    private long deviceFailed(long now) {
        this.failed = true;
        this.retryAt = now + 5000L;
        this.channels.clear();
        return 20L;
    }

    private void closeLine() {
        AudioLines.Output current = this.line;
        this.line = null;
        if (current != null) {
            current.close();
        }
    }

    void mixFrame(int[] mix, long now) {
        Arrays.fill(mix, 0);
        boolean deafened = this.control.deafened();
        float master = this.control.master();
        double[] listener = this.control.listener();
        float yaw = this.control.yaw();
        Iterator<Map.Entry<UUID, Channel>> entries = this.channels.entrySet().iterator();
        while (entries.hasNext()) {
            float volume;
            short[] pcm;
            Channel channel = entries.next().getValue();
            if (now - channel.lastPacket > 30000L) {
                entries.remove();
                continue;
            }
            JitterBuffer.Frame frame = channel.buffer.poll();
            if (frame.kind == JitterBuffer.Kind.AUDIO) {
                pcm = channel.decoder.decode(frame.opus);
            } else if (frame.kind == JitterBuffer.Kind.LOST) {
                pcm = channel.decoder.decode(null);
            } else {
                if (frame.kind != JitterBuffer.Kind.END) continue;
                channel.decoder.reset();
                continue;
            }
            if (deafened || (volume = master * this.control.volumeOf(channel.sender)) <= 0.0f) continue;
            SpatialMixer.Gain gain = this.gainOf(channel, listener, yaw);
            float left = gain.left * volume;
            float right = gain.right * volume;
            if (left <= 0.0f && right <= 0.0f) continue;
            for (int i = 0; i < pcm.length; ++i) {
                int n = i * 2;
                mix[n] = mix[n] + Math.round((float)pcm[i] * left);
                int n2 = i * 2 + 1;
                mix[n2] = mix[n2] + Math.round((float)pcm[i] * right);
            }
        }
    }

    private SpatialMixer.Gain gainOf(Channel channel, double[] listener, float yaw) {
        if (channel.kind == 1) {
            return SpatialMixer.CENTERED;
        }
        double[] source = channel.kind == 2 ? channel.location : this.control.positionOf(channel.sender);
        return SpatialMixer.gain(listener, yaw, source, channel.distance);
    }

    public static interface Control {
        public String device();

        public boolean deafened();

        public float master();

        public float volumeOf(UUID var1);

        public double[] listener();

        public float yaw();

        public double[] positionOf(UUID var1);
    }

    private static final class Channel {
        final JitterBuffer buffer = new JitterBuffer();
        final OpusCodec.Decoder decoder = new OpusCodec.Decoder();
        volatile UUID sender;
        volatile int kind;
        volatile double[] location;
        volatile float distance;
        volatile long lastPacket;
        volatile long lastAudio;

        private Channel() {
        }
    }
}

