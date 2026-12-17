/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

import javax.sound.sampled.LineUnavailableException;
import net.millida.core.voice.VoiceLog;
import net.millida.core.voice.audio.AudioLines;
import net.millida.core.voice.audio.AutoGain;
import net.millida.core.voice.audio.NoiseSuppressor;
import net.millida.core.voice.audio.OpusCodec;
import net.millida.core.voice.audio.SilenceDetector;
import net.millida.core.voice.audio.VoiceActivity;

public final class MicCapture
implements Runnable {
    static final long REOPEN_MILLIS = 5000L;
    static final long CLOSED_POLL_MILLIS = 20L;
    static final long EMPTY_READ_PAUSE_MILLIS = 10L;
    static final int MAX_EMPTY_READS = 50;
    private final Control control;
    private final AudioLines lines;
    private final Thread thread;
    private final VoiceActivity activity = new VoiceActivity();
    private final SilenceDetector silence = new SilenceDetector();
    private final AutoGain autoGain = new AutoGain();
    private final byte[] raw = new byte[1920];
    private final short[] frame = new short[960];
    private AudioLines.Input line;
    private OpusCodec.Encoder encoder;
    private long retryAt;
    private int emptyReads;
    private NoiseSuppressor suppressor;
    private boolean denoising;
    private boolean denoiseBroken;
    private boolean leveling;
    private volatile boolean running = true;
    private volatile boolean talking;
    private volatile boolean failed;
    private volatile boolean silent;
    private volatile double level = -127.0;
    private volatile int codec;
    private volatile int maxBytes = 1275;
    private volatile boolean reconfigure = true;
    private volatile boolean reopen;
    private long sequence;
    private boolean lastWhisper;

    public MicCapture(Control control) {
        this(control, AudioLines.SYSTEM);
    }

    public MicCapture(Control control, AudioLines lines) {
        this.control = control;
        this.lines = lines;
        this.thread = new Thread(this, "millida-voice-mic");
        this.thread.setDaemon(true);
    }

    public void start() {
        this.thread.start();
    }

    public void stop() {
        this.running = false;
        this.thread.interrupt();
    }

    public void configure(int codecId, int maxPayload) {
        this.codec = codecId;
        this.maxBytes = maxPayload;
        this.reconfigure = true;
    }

    public void reopen() {
        this.reopen = true;
    }

    public boolean talking() {
        return this.talking;
    }

    public boolean failed() {
        return this.failed;
    }

    public boolean silent() {
        return this.silent;
    }

    public double levelDb() {
        return this.level;
    }

    boolean lineOpen() {
        return this.line != null;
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
            VoiceLog.once("microphone", broken);
            this.failed = true;
        }
        finally {
            this.endBurst();
            this.closeLine();
        }
    }

    long cycle(long now) {
        int read;
        int got;
        if (this.reopen) {
            this.reopen = false;
            if (this.line != null) {
                this.closeLine();
                this.silence.reset();
                this.silent = false;
                this.denoising = false;
                this.leveling = false;
            }
            this.retryAt = 0L;
        }
        if (!this.control.lineWanted()) {
            this.endBurst();
            this.closeLine();
            this.level = -127.0;
            return 20L;
        }
        if (this.line == null) {
            if (now < this.retryAt) {
                return 100L;
            }
            try {
                this.line = this.lines.openInput(this.control.device());
                this.failed = false;
                this.emptyReads = 0;
            }
            catch (LineUnavailableException unavailable) {
                return this.deviceFailed(now);
            }
            catch (RuntimeException unavailable) {
                return this.deviceFailed(now);
            }
        }
        if (this.reconfigure || this.encoder == null) {
            this.reconfigure = false;
            this.encoder = new OpusCodec.Encoder(this.codec, this.maxBytes);
        }
        for (read = 0; read < this.raw.length && this.running && (got = this.line.read(this.raw, read, this.raw.length - read)) > 0; read += got) {
        }
        if (read < this.raw.length) {
            if (++this.emptyReads >= 50) {
                this.closeLine();
                return this.deviceFailed(now);
            }
            return 10L;
        }
        this.emptyReads = 0;
        for (int i = 0; i < this.frame.length; ++i) {
            this.frame[i] = (short)(this.raw[i * 2] & 0xFF | this.raw[i * 2 + 1] << 8);
        }
        this.silent = this.silence.update(this.frame);
        this.process();
        return 0L;
    }

    private long deviceFailed(long now) {
        this.failed = true;
        this.retryAt = now + 5000L;
        this.endBurst();
        return 100L;
    }

    private void process() {
        boolean speak;
        double frameLevel;
        boolean wanted;
        boolean allowed = this.control.transmitAllowed();
        boolean pushToTalk = this.control.pushToTalk();
        boolean bl = wanted = this.control.meterVisible() || allowed && (!pushToTalk || this.control.keyDown());
        if (!wanted) {
            this.endBurst();
            this.level = -127.0;
            return;
        }
        VoiceActivity.amplify(this.frame, this.control.gain());
        float voice = this.denoise(this.frame);
        this.level = frameLevel = VoiceActivity.levelDb(this.frame);
        boolean bl2 = speak = allowed && this.decide(frameLevel, voice);
        this.applyAutoGain(this.frame, voice >= 0.0f ? voice >= 0.5f : frameLevel > this.control.threshold());
        if (speak) {
            byte[] opus = this.encoder.encode(this.frame);
            if (opus != null && opus.length > 0) {
                this.lastWhisper = this.control.whispering();
                this.control.send(opus, this.sequence++, this.lastWhisper);
                this.talking = true;
            }
        } else {
            this.endBurst();
        }
    }

    private void endBurst() {
        if (this.talking) {
            this.talking = false;
            this.control.send(new byte[0], this.sequence++, this.lastWhisper);
            if (this.encoder != null) {
                this.encoder.reset();
            }
        }
    }

    private void closeLine() {
        AudioLines.Input current = this.line;
        this.line = null;
        if (current != null) {
            current.close();
        }
    }

    private boolean decide(double frameLevel, float voice) {
        if (this.control.pushToTalk()) {
            this.activity.reset();
            return this.control.keyDown();
        }
        return this.activity.update(frameLevel, this.control.threshold(), voice) || this.control.keyDown();
    }

    private float denoise(short[] frame) {
        if (!this.control.denoise() || this.denoiseBroken) {
            this.denoising = false;
            return -1.0f;
        }
        try {
            if (this.suppressor == null) {
                this.suppressor = new NoiseSuppressor();
            } else if (!this.denoising) {
                this.suppressor.reset();
            }
            this.denoising = true;
            return this.suppressor.process(frame);
        }
        catch (RuntimeException broken) {
            return this.giveUpDenoise();
        }
        catch (LinkageError broken) {
            return this.giveUpDenoise();
        }
    }

    private float giveUpDenoise() {
        this.denoiseBroken = true;
        this.denoising = false;
        this.suppressor = null;
        return -1.0f;
    }

    private void applyAutoGain(short[] frame, boolean speech) {
        if (!this.control.agc()) {
            this.leveling = false;
            return;
        }
        if (!this.leveling) {
            this.autoGain.reset();
            this.leveling = true;
        }
        this.autoGain.process(frame, speech);
    }

    public static interface Control {
        public boolean lineWanted();

        public boolean meterVisible();

        public boolean transmitAllowed();

        public boolean pushToTalk();

        public boolean keyDown();

        public boolean whispering();

        public double threshold();

        public float gain();

        public boolean denoise();

        public boolean agc();

        public String device();

        public void send(byte[] var1, long var2, boolean var4);
    }
}

