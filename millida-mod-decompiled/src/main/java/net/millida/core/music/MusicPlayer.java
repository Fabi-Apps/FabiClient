/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import net.millida.core.hud.media.MediaSource;
import net.millida.core.hud.media.MediaState;
import net.millida.core.music.MusicCatalog;
import net.millida.core.music.MusicPrefs;
import net.millida.core.music.MusicSeason;
import net.millida.core.music.MusicStore;
import net.millida.core.music.Station;
import net.millida.core.music.Track;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MusicPlayer
implements MediaSource {
    private static final int CHUNK = 8192;
    private static final float RAMP = 0.035f;
    private static final long FAILED_PAUSE_MILLIS = 600L;
    private final MusicStore store;
    private final MusicPrefs prefs;
    private final Decoder decoder;
    private final GameVolume game;
    private final Object lock = new Object();
    private final Random random = new Random();
    private final ExecutorService fetcher = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-music-fetch");
            thread.setDaemon(true);
            return thread;
        }
    });
    private volatile MusicCatalog catalog = MusicCatalog.EMPTY;
    private volatile Station station;
    private volatile Track track;
    private volatile Phase phase = Phase.IDLE;
    private volatile String problem = "";
    private volatile long position;
    private volatile long sampledAt;
    private volatile boolean closed;
    private volatile boolean wanted;
    private volatile boolean paused;
    private volatile int command;
    private List<Track> order = Collections.emptyList();
    private int at;
    private int failures;
    private Thread thread;
    public static volatile boolean inMenuAllowed = true;
    public static volatile boolean inWorldAllowed = false;
    public static volatile boolean off = false;
    private static volatile boolean worldOpen;
    static final float IN_WORLD = 0.5f;
    private static final long WORLD_GRACE_MILLIS = 1000L;
    private static volatile long worldSeen;

    public MusicPlayer(MusicStore store, MusicPrefs prefs, Decoder decoder, GameVolume game) {
        this.store = store;
        this.prefs = prefs;
        this.decoder = decoder;
        this.game = game;
    }

    public MusicPrefs prefs() {
        return this.prefs;
    }

    public MusicStore store() {
        return this.store;
    }

    public void catalog(MusicCatalog value) {
        MusicCatalog musicCatalog = this.catalog = value == null ? MusicCatalog.EMPTY : value;
        if (this.station == null) {
            Station saved = this.catalog.station(this.prefs.station());
            Station festive = this.catalog.station("ny");
            if (saved != null) {
                this.choose(saved, null, false);
            } else if (festive != null && MusicSeason.festive("", Calendar.getInstance())) {
                this.choose(festive, null, false);
            }
        }
    }

    public void select(Station next) {
        if (this.station == null && next != null) {
            this.choose(next, null, false);
        }
    }

    public MusicCatalog catalog() {
        return this.catalog;
    }

    public Station station() {
        return this.station;
    }

    public Track track() {
        return this.track;
    }

    public Phase phase() {
        return this.phase;
    }

    public String problem() {
        return this.problem;
    }

    public boolean isPlaying() {
        return this.phase == Phase.PLAYING || this.phase == Phase.LOADING && this.wanted;
    }

    public boolean active() {
        return this.track != null && (this.wanted || this.paused || this.phase == Phase.PAUSED);
    }

    public static void world(boolean open) {
        worldOpen = open;
    }

    public static boolean allowedHere() {
        if (off) {
            return false;
        }
        boolean world = worldOpen || System.currentTimeMillis() - worldSeen < 1000L;
        return world ? inWorldAllowed : inMenuAllowed;
    }

    public float level() {
        float scaled;
        if (!MusicPlayer.allowedHere()) {
            return 0.0f;
        }
        float own = (float)this.prefs.volume() / 100.0f;
        float f = scaled = this.prefs.followsGame() ? own * Math.max(0.0f, Math.min(1.0f, this.game.level())) : own;
        if (System.currentTimeMillis() - worldSeen < 1000L) {
            scaled *= 0.5f;
        }
        return scaled * scaled;
    }

    public static void inWorld() {
        worldSeen = System.currentTimeMillis();
    }

    public void play(Station next, Track first) {
        this.choose(next, first, true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void choose(Station next, Track first, boolean start) {
        Object object = this.lock;
        synchronized (object) {
            int found;
            this.station = next;
            this.prefs.station(next.id);
            this.order = new ArrayList<Track>(next.tracks);
            if (this.prefs.shuffle()) {
                Collections.shuffle(this.order, this.random);
            }
            this.at = 0;
            if (first != null && (found = this.order.indexOf(first)) > 0) {
                this.order.remove(found);
                this.order.add(0, first);
            }
            this.track = this.order.isEmpty() ? null : this.order.get(0);
            this.failures = 0;
            this.problem = "";
            this.position = 0L;
            if (start) {
                this.paused = false;
                this.wanted = true;
                this.command = 1;
                this.phase = Phase.LOADING;
                this.begin();
            } else {
                this.phase = Phase.IDLE;
            }
            this.lock.notifyAll();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void shuffle(boolean on) {
        this.prefs.shuffle(on);
        Object object = this.lock;
        synchronized (object) {
            Station current = this.station;
            if (current == null) {
                return;
            }
            Track now = this.track;
            this.order = new ArrayList<Track>(current.tracks);
            if (on) {
                Collections.shuffle(this.order, this.random);
            }
            int found = now == null ? -1 : this.order.indexOf(now);
            this.at = Math.max(0, found);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void play() {
        Object object = this.lock;
        synchronized (object) {
            if (this.track == null) {
                Station first;
                Station station = first = this.station != null ? this.station : this.firstStation();
                if (first != null) {
                    this.choose(first, null, true);
                }
                return;
            }
            this.paused = false;
            this.wanted = true;
            if (this.phase == Phase.IDLE || this.phase == Phase.FAILED) {
                this.command = 1;
                this.phase = Phase.LOADING;
                this.begin();
            }
            this.lock.notifyAll();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void pause() {
        Object object = this.lock;
        synchronized (object) {
            if (this.wanted) {
                this.paused = true;
                if (this.phase == Phase.PLAYING) {
                    this.phase = Phase.PAUSED;
                }
                this.lock.notifyAll();
            }
        }
    }

    public void toggle() {
        if (this.phase == Phase.PLAYING || this.phase == Phase.LOADING && this.wanted && !this.paused) {
            this.pause();
        } else {
            this.play();
        }
    }

    @Override
    public void next() {
        this.step(1);
    }

    @Override
    public void previous() {
        this.step(-1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void step(int delta) {
        Object object = this.lock;
        synchronized (object) {
            if (this.order.isEmpty()) {
                Station first;
                Station station = first = this.station != null ? this.station : this.firstStation();
                if (first != null) {
                    this.choose(first, null, true);
                }
                return;
            }
            this.at = ((this.at + delta) % this.order.size() + this.order.size()) % this.order.size();
            this.track = this.order.get(this.at);
            this.failures = 0;
            this.paused = false;
            this.wanted = true;
            this.command = 1;
            this.phase = Phase.LOADING;
            this.position = 0L;
            this.begin();
            this.lock.notifyAll();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void stop() {
        Object object = this.lock;
        synchronized (object) {
            this.wanted = false;
            this.paused = false;
            this.command = 1;
            this.track = null;
            this.phase = Phase.IDLE;
            this.lock.notifyAll();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void close() {
        this.closed = true;
        Object object = this.lock;
        synchronized (object) {
            this.command = 1;
            this.lock.notifyAll();
        }
        this.fetcher.shutdownNow();
    }

    private Station firstStation() {
        Station saved = this.catalog.station(this.prefs.station());
        if (saved != null) {
            return saved;
        }
        return this.catalog.stations().isEmpty() ? null : this.catalog.stations().get(0);
    }

    private void begin() {
        if (this.thread == null || !this.thread.isAlive()) {
            this.thread = new Thread(new Runnable(){

                @Override
                public void run() {
                    MusicPlayer.this.loop();
                }
            }, "millida-music");
            this.thread.setDaemon(true);
            this.thread.start();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loop() {
        while (!this.closed) {
            Track now;
            Object object = this.lock;
            synchronized (object) {
                while (!(this.closed || this.wanted && this.track != null)) {
                    try {
                        this.lock.wait(500L);
                    }
                    catch (InterruptedException stop) {
                        return;
                    }
                }
                if (this.closed) {
                    return;
                }
                this.command = 0;
                now = this.track;
            }
            boolean ended = this.playOne(now);
            Object object2 = this.lock;
            synchronized (object2) {
                if (this.command != 0 || !ended) {
                    continue;
                }
                if (this.wanted && this.track == now) {
                    this.at = this.order.isEmpty() ? 0 : (this.at + 1) % this.order.size();
                    this.track = this.order.isEmpty() ? null : this.order.get(this.at);
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean playOne(Track now) {
        File file;
        this.setPhase(Phase.LOADING);
        try {
            file = this.store.ensure(now);
        }
        catch (IOException offline) {
            return this.failed(now, "\u041d\u0435\u0442 \u0441\u0432\u044f\u0437\u0438 \u0441 \u043c\u0443\u0437\u044b\u043a\u043e\u0439");
        }
        if (this.command != 0 || this.closed) {
            return false;
        }
        this.prefetch(now);
        PcmStream stream = null;
        DataLine line = null;
        try {
            stream = this.decoder.open(file);
            AudioFormat format = new AudioFormat(stream.rate(), 16, stream.channels(), true, false);
            line = AudioSystem.getSourceDataLine(format);
            ((SourceDataLine)line).open(format, Math.max(16384, stream.rate() * stream.channels() / 2));
            line.start();
            this.failures = 0;
            this.problem = "";
            this.pump(stream, (SourceDataLine)line);
            if (this.command == 0 && !this.closed) {
                line.drain();
                boolean bl = true;
                return bl;
            }
            boolean bl = false;
            return bl;
        }
        catch (IOException | RuntimeException | LineUnavailableException broken) {
            boolean bl = this.failed(now, broken instanceof LineUnavailableException || broken instanceof IllegalArgumentException ? "\u041d\u0435\u0442 \u0432\u044b\u0432\u043e\u0434\u0430 \u0437\u0432\u0443\u043a\u0430" : "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0432\u043e\u0441\u043f\u0440\u043e\u0438\u0437\u0432\u0435\u0441\u0442\u0438");
            return bl;
        }
        finally {
            if (line != null) {
                line.stop();
                line.flush();
                line.close();
            }
            if (stream != null) {
                try {
                    stream.close();
                }
                catch (IOException iOException) {}
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void pump(PcmStream stream, SourceDataLine line) throws IOException {
        byte[] buffer = new byte[8192];
        float gain = 0.0f;
        boolean running = true;
        this.setPhase(this.paused ? Phase.PAUSED : Phase.PLAYING);
        while (!this.closed && this.command == 0) {
            int count;
            if (this.paused) {
                if (running) {
                    line.stop();
                    running = false;
                }
                Object object = this.lock;
                synchronized (object) {
                    if (this.paused && this.command == 0 && !this.closed) {
                        try {
                            this.lock.wait(200L);
                        }
                        catch (InterruptedException stop) {
                            return;
                        }
                    }
                    continue;
                }
            }
            if (!running) {
                line.start();
                running = true;
            }
            if (this.phase != Phase.PLAYING) {
                this.setPhase(Phase.PLAYING);
            }
            if ((count = stream.read(buffer)) < 0) {
                return;
            }
            float target = this.level();
            gain += Math.max(-0.035f, Math.min(0.035f, target - gain));
            MusicPlayer.scale(buffer, count, gain);
            for (int done = 0; done < count && this.command == 0 && !this.closed && !this.paused; done += line.write(buffer, done, count - done)) {
            }
            this.position = line.getMicrosecondPosition() / 1000L;
            this.sampledAt = System.currentTimeMillis();
        }
    }

    static void scale(byte[] pcm, int count, float gain) {
        if (gain >= 0.999f) {
            return;
        }
        int i = 0;
        while (i + 1 < count) {
            short sample = (short)(pcm[i] & 0xFF | pcm[i + 1] << 8);
            int scaled = Math.round((float)sample * gain);
            pcm[i] = (byte)scaled;
            pcm[i + 1] = (byte)(scaled >> 8);
            i += 2;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean failed(Track bad, String text) {
        int total;
        ++this.failures;
        this.problem = text;
        int n = total = this.station == null ? 1 : this.station.tracks.size();
        if (this.failures >= total) {
            Object object = this.lock;
            synchronized (object) {
                this.wanted = false;
                this.phase = Phase.FAILED;
            }
            return false;
        }
        this.phase = Phase.FAILED;
        try {
            Thread.sleep(600L);
        }
        catch (InterruptedException stop) {
            return false;
        }
        return true;
    }

    private void setPhase(Phase value) {
        this.phase = value;
        if (value == Phase.LOADING) {
            this.position = 0L;
            this.sampledAt = System.currentTimeMillis();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void prefetch(Track now) {
        Track following;
        Object object = this.lock;
        synchronized (object) {
            if (this.order.size() < 2) {
                return;
            }
            following = this.order.get((this.order.indexOf(now) + 1) % this.order.size());
        }
        if (this.store.has(following)) {
            return;
        }
        this.fetcher.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    MusicPlayer.this.store.ensure(following);
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
        });
    }

    @Override
    public MediaState state() {
        Track now = this.track;
        if (now == null || !this.wanted && !this.paused) {
            return null;
        }
        Station on = this.station;
        return new MediaState(now.title, now.artist + (on == null ? "" : " \u00b7 " + on.name), 0, null, null, this.position, now.millis(), this.phase == Phase.PLAYING, this.sampledAt);
    }

    public long positionNow() {
        long base = this.position;
        return this.phase == Phase.PLAYING ? base + Math.max(0L, Math.min(250L, System.currentTimeMillis() - this.sampledAt)) : base;
    }

    public static enum Phase {
        IDLE,
        LOADING,
        PLAYING,
        PAUSED,
        FAILED;

    }

    public static interface Decoder {
        public PcmStream open(File var1) throws IOException;
    }

    public static interface GameVolume {
        public float level();
    }

    public static interface PcmStream
    extends Closeable {
        public int rate();

        public int channels();

        public int read(byte[] var1) throws IOException;
    }
}

