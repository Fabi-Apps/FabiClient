/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.friends;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import javax.sound.sampled.LineUnavailableException;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.OggOpus;
import net.millida.core.http.HttpTransport;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.ServiceMessage;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceSettings;
import net.millida.core.voice.audio.AudioLines;
import net.millida.core.voice.audio.VoiceActivity;
import net.millida.vendor.concentus.OpusApplication;
import net.millida.vendor.concentus.OpusDecoder;
import net.millida.vendor.concentus.OpusEncoder;
import net.millida.vendor.concentus.OpusException;
import net.millida.vendor.concentus.OpusPacketInfo;

public final class ChatVoice {
    public static final long MAX_MILLIS = 120000L;
    public static final long MIN_MILLIS = 700L;
    public static final int PEAKS = 48;
    public static final int LIVE_BARS = 48;
    static final int RATE = 48000;
    static final int FRAME = 960;
    static final long FRAME_MILLIS = 20L;
    static final int MAX_FRAME = 5760;
    static final int BITRATE = 24000;
    static final int MAX_EMPTY_READS = 50;
    static final int PREROLL_PACKETS = 4;
    static final int CACHED = 6;
    static final int MAX_BODY_CHARS = 0x556554;
    static final String PATH = "/friends/chat/message/";
    public static final Devices VOICE_SETTINGS = new Devices(){

        @Override
        public String input() {
            VoiceSettings settings = VoiceHooks.settings();
            return settings == null ? "" : settings.inputDevice();
        }

        @Override
        public String output() {
            VoiceSettings settings = VoiceHooks.settings();
            return settings == null ? "" : settings.outputDevice();
        }

        @Override
        public float gain() {
            VoiceSettings settings = VoiceHooks.settings();
            return settings == null ? 1.0f : settings.micGain();
        }

        @Override
        public float volume() {
            VoiceSettings settings = VoiceHooks.settings();
            return settings == null ? 1.0f : settings.masterVolume();
        }
    };
    private final Source source;
    private final Executor executor;
    private final AudioLines lines;
    private final Devices devices;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, OggOpus.Stream> cache = new LinkedHashMap<String, OggOpus.Stream>(8, 0.75f, true);
    private volatile Recorder recorder;
    private volatile Player player;
    private volatile String error;

    public ChatVoice(Source source, Executor executor, AudioLines lines, Devices devices) {
        this.source = source;
        this.executor = executor;
        this.lines = lines;
        this.devices = devices;
    }

    public boolean startRecording() {
        Recorder next;
        if (this.recorder != null) {
            return false;
        }
        this.stopPlayback();
        this.recorder = next = new Recorder();
        ChatVoice.start(next, "millida-chat-voice-mic");
        return true;
    }

    public boolean recording() {
        return this.recorder != null;
    }

    public long recordedMillis() {
        Recorder current = this.recorder;
        return current == null ? 0L : (long)current.frames * 20L;
    }

    public boolean limitReached() {
        Recorder current = this.recorder;
        return current != null && current.limit;
    }

    public boolean recordFailed() {
        Recorder current = this.recorder;
        return current != null && current.failed;
    }

    public float[] liveLevels() {
        Recorder current = this.recorder;
        return current == null ? new float[]{} : current.recent();
    }

    public Take stopRecording() {
        Recorder current = this.recorder;
        this.recorder = null;
        if (current == null) {
            return null;
        }
        current.active = false;
        return current.take(this.random.nextInt());
    }

    public void cancelRecording() {
        Recorder current = this.recorder;
        this.recorder = null;
        if (current != null) {
            current.active = false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void toggle(final String messageId) {
        OggOpus.Stream known;
        Player next;
        if (!FriendsCodec.userId(messageId) || this.recorder != null) {
            return;
        }
        Player current = this.player;
        if (current != null && current.id.equals(messageId) && !current.ended && !current.failed) {
            if (!current.loading) {
                current.paused = !current.paused;
            }
            return;
        }
        this.stopPlayback();
        this.player = next = new Player(messageId);
        Map<String, OggOpus.Stream> map = this.cache;
        synchronized (map) {
            known = this.cache.get(messageId);
        }
        if (known != null) {
            next.begin(known);
            return;
        }
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                OggOpus.Stream stream;
                HttpTransport.Reply reply = ChatVoice.this.source.get(ChatVoice.PATH + messageId + "/voice");
                OggOpus.Stream stream2 = stream = reply.success() ? ChatVoice.stream(reply.body()) : null;
                if (stream == null) {
                    String said = reply.success() ? null : ServiceMessage.from(reply.body());
                    next.failed = true;
                    next.loading = false;
                    if (ChatVoice.this.player == next) {
                        ChatVoice.this.error = said != null ? said : (reply.status() == 0 ? Lang.tr("friends.error.voice_offline") : Lang.tr("friends.error.voice_open"));
                    }
                    return;
                }
                ChatVoice.this.remember(messageId, stream);
                if (ChatVoice.this.player == next && !next.stopped) {
                    next.begin(stream);
                }
            }
        });
    }

    public void seek(String messageId, float fraction) {
        long target;
        OggOpus.Stream stream;
        Player current = this.player;
        OggOpus.Stream stream2 = stream = current == null ? null : current.stream;
        if (stream == null || !current.id.equals(messageId) || current.ended) {
            return;
        }
        current.position = target = (long)(Math.max(0.0f, Math.min(1.0f, fraction)) * (float)stream.samples());
        current.seekTo = target;
    }

    public Status status(String messageId, long knownMillis) {
        Player current = this.player;
        if (current == null || !current.id.equals(messageId) || current.ended || current.failed) {
            return null;
        }
        OggOpus.Stream stream = current.stream;
        long total = knownMillis > 0L ? knownMillis : (stream != null ? stream.durationMillis() : 0L);
        return new Status(current.loading, !current.loading && !current.paused, current.position * 1000L / 48000L, total);
    }

    public void stopPlayback() {
        Player current = this.player;
        this.player = null;
        if (current != null) {
            current.stopped = true;
        }
    }

    public void stopAll() {
        this.cancelRecording();
        this.stopPlayback();
    }

    public String takeError() {
        String value = this.error;
        this.error = null;
        return value;
    }

    static OggOpus.Stream stream(String body) {
        if (body == null || body.length() > 0x556554) {
            return null;
        }
        JsonValue root = Json.parse(body);
        if (!"audio/ogg".equals(root.get("mime").asString(null))) {
            return null;
        }
        try {
            return OggOpus.read(Base64.getDecoder().decode(root.get("data").asString("")));
        }
        catch (IllegalArgumentException broken) {
            return null;
        }
    }

    static int[] envelope(float[] levels) {
        if (levels.length == 0) {
            return new int[0];
        }
        float peak = 0.0f;
        for (float level : levels) {
            peak = Math.max(peak, level);
        }
        if (peak <= 0.0f) {
            peak = 1.0f;
        }
        int[] out = new int[48];
        float per = (float)levels.length / 48.0f;
        for (int i = 0; i < 48; ++i) {
            int from = (int)Math.floor((float)i * per);
            int to = Math.max(from + 1, (int)Math.floor((float)(i + 1) * per));
            float max = 0.0f;
            for (int k = from; k < to && k < levels.length; ++k) {
                max = Math.max(max, levels[k]);
            }
            out[i] = Math.round(max / peak * 100.0f);
        }
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void remember(String messageId, OggOpus.Stream stream) {
        Map<String, OggOpus.Stream> map = this.cache;
        synchronized (map) {
            this.cache.put(messageId, stream);
            Iterator<String> oldest = this.cache.keySet().iterator();
            while (this.cache.size() > 6 && oldest.hasNext()) {
                oldest.next();
                oldest.remove();
            }
        }
    }

    private static void start(Runnable loop, String name) {
        Thread thread = new Thread(loop, name);
        thread.setDaemon(true);
        thread.start();
    }

    public static interface Devices {
        public String input();

        public String output();

        public float gain();

        public float volume();
    }

    private final class Player
    implements Runnable {
        final String id;
        volatile OggOpus.Stream stream;
        volatile boolean loading = true;
        volatile boolean paused;
        volatile boolean failed;
        volatile boolean stopped;
        volatile boolean ended;
        volatile long position;
        volatile long seekTo = -1L;

        Player(String id) {
            this.id = id;
        }

        void begin(OggOpus.Stream value) {
            this.stream = value;
            this.loading = false;
            ChatVoice.start(this, "millida-chat-voice-play");
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void run() {
            AudioLines.Output line;
            OggOpus.Stream s = this.stream;
            try {
                line = ChatVoice.this.lines.openOutput(ChatVoice.this.devices.output());
            }
            catch (LineUnavailableException unavailable) {
                this.fail(Lang.tr("friends.error.speaker"));
                return;
            }
            catch (RuntimeException unavailable) {
                this.fail(Lang.tr("friends.error.speaker"));
                return;
            }
            try {
                this.play(s, line);
            }
            catch (OpusException broken) {
                this.fail(Lang.tr("friends.error.voice_open"));
            }
            catch (InterruptedException stopping) {
                Thread.currentThread().interrupt();
            }
            catch (RuntimeException broken) {
                this.fail(Lang.tr("friends.error.voice_open"));
            }
            finally {
                line.close();
            }
        }

        private void fail(String text) {
            this.failed = true;
            if (ChatVoice.this.player == this) {
                ChatVoice.this.error = text;
            }
        }

        private void play(OggOpus.Stream s, AudioLines.Output line) throws OpusException, InterruptedException {
            OpusDecoder decoder = new OpusDecoder(48000, s.channels);
            int count = s.packets.size();
            long[] starts = new long[count + 1];
            for (int i = 0; i < count; ++i) {
                byte[] packet = s.packets.get(i);
                int samples = OpusPacketInfo.getNumSamples(packet, 0, packet.length, 48000);
                starts[i + 1] = starts[i] + (long)(samples > 0 ? samples : 960);
            }
            short[] pcm = new short[5760 * s.channels];
            byte[] bytes = new byte[23040];
            long end = s.granule;
            long discardUntil = s.preSkip;
            int index = 0;
            while (!this.stopped) {
                long seek = this.seekTo;
                if (seek >= 0L) {
                    this.seekTo = -1L;
                    long target = (long)s.preSkip + seek;
                    int at = 0;
                    while (at + 1 < count && starts[at + 1] <= target) {
                        ++at;
                    }
                    index = Math.max(0, at - 4);
                    decoder.resetState();
                    discardUntil = target;
                }
                if (this.paused) {
                    Thread.sleep(20L);
                    continue;
                }
                if (index >= count) break;
                byte[] packet = s.packets.get(index);
                int got = decoder.decode(packet, 0, packet.length, pcm, 0, 5760, false);
                long from = starts[index];
                ++index;
                int skip = (int)Math.max(0L, Math.min((long)got, discardUntil - from));
                int keep = (int)Math.max(0L, Math.min((long)got, end - from));
                if (keep <= skip) continue;
                float volume = Math.max(0.0f, Math.min(2.0f, ChatVoice.this.devices.volume()));
                int out = 0;
                for (int i = skip; i < keep; ++i) {
                    int mono = s.channels == 2 ? (pcm[i * 2] + pcm[i * 2 + 1]) / 2 : pcm[i];
                    int value = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round((float)mono * volume)));
                    bytes[out++] = (byte)value;
                    bytes[out++] = (byte)(value >> 8);
                    bytes[out++] = (byte)value;
                    bytes[out++] = (byte)(value >> 8);
                }
                if (line.write(bytes, 0, out) < out) {
                    this.fail(Lang.tr("friends.error.speaker"));
                    return;
                }
                if (this.seekTo >= 0L || this.stopped) continue;
                this.position = Math.max(0L, Math.min(end, from + (long)keep) - (long)s.preSkip);
            }
            if (!this.stopped) {
                this.position = 0L;
                this.ended = true;
            }
        }
    }

    public static interface Source {
        public HttpTransport.Reply get(String var1);
    }

    private final class Recorder
    implements Runnable {
        private final List<byte[]> packets = new ArrayList<byte[]>();
        private float[] levels = new float[256];
        private int preSkip;
        volatile boolean active = true;
        volatile boolean failed;
        volatile boolean limit;
        volatile int frames;

        private Recorder() {
        }

        @Override
        public void run() {
            AudioLines.Input line;
            try {
                line = ChatVoice.this.lines.openInput(ChatVoice.this.devices.input());
            }
            catch (LineUnavailableException unavailable) {
                this.failed = true;
                return;
            }
            catch (RuntimeException unavailable) {
                this.failed = true;
                return;
            }
            try {
                this.capture(line);
            }
            catch (OpusException broken) {
                this.failed = true;
            }
            catch (InterruptedException stopping) {
                Thread.currentThread().interrupt();
            }
            catch (RuntimeException broken) {
                this.failed = true;
            }
            finally {
                line.close();
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        private void capture(AudioLines.Input line) throws OpusException, InterruptedException {
            OpusEncoder encoder = new OpusEncoder(48000, 1, OpusApplication.OPUS_APPLICATION_VOIP);
            encoder.setBitrate(24000);
            Recorder recorder = this;
            synchronized (recorder) {
                this.preSkip = encoder.getLookahead();
            }
            byte[] raw = new byte[1920];
            short[] frame = new short[960];
            byte[] out = new byte[1275];
            int emptyReads = 0;
            while (this.active) {
                int read;
                int got;
                for (read = 0; read < raw.length && this.active && (got = line.read(raw, read, raw.length - read)) > 0; read += got) {
                }
                if (!this.active) {
                    return;
                }
                if (read < raw.length) {
                    if (++emptyReads >= 50) {
                        this.failed = true;
                        return;
                    }
                    Thread.sleep(10L);
                    continue;
                }
                emptyReads = 0;
                int peak = 0;
                for (int i = 0; i < 960; ++i) {
                    frame[i] = (short)(raw[i * 2] & 0xFF | raw[i * 2 + 1] << 8);
                }
                VoiceActivity.amplify(frame, Math.max(0.0f, Math.min(4.0f, ChatVoice.this.devices.gain())));
                for (short sample : frame) {
                    peak = Math.max(peak, Math.abs(sample));
                }
                int length = encoder.encode(frame, 0, 960, out, 0, out.length);
                if (length <= 0) continue;
                byte[] packet = new byte[length];
                System.arraycopy(out, 0, packet, 0, length);
                Recorder recorder2 = this;
                synchronized (recorder2) {
                    if (!this.active) {
                        return;
                    }
                    if (this.frames == this.levels.length) {
                        float[] grown = new float[this.levels.length * 2];
                        System.arraycopy(this.levels, 0, grown, 0, this.levels.length);
                        this.levels = grown;
                    }
                    this.packets.add(packet);
                    this.levels[this.frames] = (float)peak / 32768.0f;
                    ++this.frames;
                }
                if ((long)this.frames * 20L < 120000L) continue;
                this.limit = true;
                this.active = false;
            }
        }

        synchronized float[] recent() {
            int count = Math.min(48, this.frames);
            float[] out = new float[count];
            System.arraycopy(this.levels, this.frames - count, out, 0, count);
            return out;
        }

        synchronized Take take(int serial) {
            if ((long)this.frames * 20L < 700L || this.packets.isEmpty()) {
                return null;
            }
            OggOpus.Writer writer = new OggOpus.Writer(serial, this.preSkip);
            for (byte[] packet : this.packets) {
                writer.add(packet, 960);
            }
            float[] heard = new float[this.frames];
            System.arraycopy(this.levels, 0, heard, 0, this.frames);
            return new Take(writer.finish(), (long)this.frames * 20L, ChatVoice.envelope(heard));
        }
    }

    public static final class Take {
        public final byte[] ogg;
        public final long durationMillis;
        public final int[] peaks;

        Take(byte[] ogg, long durationMillis, int[] peaks) {
            this.ogg = ogg;
            this.durationMillis = durationMillis;
            this.peaks = peaks;
        }
    }

    public static final class Status {
        public final boolean loading;
        public final boolean playing;
        public final long positionMillis;
        public final long totalMillis;

        Status(boolean loading, boolean playing, long positionMillis, long totalMillis) {
            this.loading = loading;
            this.playing = playing;
            this.positionMillis = positionMillis;
            this.totalMillis = totalMillis;
        }

        public float progress() {
            return this.totalMillis <= 0L ? 0.0f : Math.max(0.0f, Math.min(1.0f, (float)this.positionMillis / (float)this.totalMillis));
        }
    }
}

