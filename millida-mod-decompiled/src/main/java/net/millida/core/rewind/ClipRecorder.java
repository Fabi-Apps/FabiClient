/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.prefs.Preferences;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.Markers;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.sound.SoundBank;
import net.millida.core.rewind.sound.SoundLog;
import net.millida.core.rewind.sound.SoundMix;
import net.millida.core.rewind.sound.Voice;

public final class ClipRecorder {
    public static final int FPS = 30;
    public static final int HEIGHT = 720;
    public static final int LIGHT_HEIGHT = 540;
    public static final int LIGHT_FPS = 24;
    static final int POOL = 4;
    public static final int[] LENGTHS = new int[]{15, 30, 60};
    static final float QUALITY = 0.72f;
    static final long MAX_BYTES = 0xA000000L;
    static final long LIVE_MILLIS = 1500L;
    private static final ClipRecorder INSTANCE = new ClipRecorder();
    private static volatile boolean available;
    private final Preferences prefs = ClipRecorder.preferences();
    private volatile boolean enabled;
    private volatile int seconds;
    private volatile boolean light;
    private final ArrayDeque<byte[]> pool = new ArrayDeque();
    private final ArrayDeque<Frame> frames = new ArrayDeque();
    private long bytes;
    private volatile long lastFrameAt;
    private volatile long lastOfferAt;
    private final AtomicInteger pending = new AtomicInteger();
    private final AtomicBoolean saving = new AtomicBoolean();
    private final ExecutorService encoder = Executors.newSingleThreadExecutor(ClipRecorder.daemon("millida-rewind-encode"));
    private final ExecutorService writer = Executors.newSingleThreadExecutor(ClipRecorder.daemon("millida-rewind-save"));
    private int width;
    private int height;
    private volatile String problem;
    private volatile Session session;
    private BufferedImage image;
    private ImageWriter jpegWriter;
    private ImageWriteParam jpegParam;
    private final ByteArrayOutputStream jpegOut = new ByteArrayOutputStream(131072);

    public static ClipRecorder get() {
        return INSTANCE;
    }

    public static void available(boolean value) {
        available = value;
    }

    public static boolean available() {
        return available;
    }

    private ClipRecorder() {
        this.enabled = this.prefs != null && this.prefs.getBoolean("enabled", false);
        this.seconds = this.prefs == null ? 30 : ClipRecorder.nearest(this.prefs.getInt("seconds", 30));
        this.light = this.prefs != null && this.prefs.getBoolean("light", false);
    }

    private static Preferences preferences() {
        try {
            String node = System.getProperty("millida.shots") == null ? "net/millida/rewind" : "net/millida/shots/rewind";
            return Preferences.userRoot().node(node);
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    private void store() {
        if (this.prefs == null) {
            return;
        }
        try {
            this.prefs.putBoolean("enabled", this.enabled);
            this.prefs.putInt("seconds", this.seconds);
            this.prefs.putBoolean("light", this.light);
            this.prefs.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    static int nearest(int value) {
        int best = LENGTHS[0];
        for (int each : LENGTHS) {
            if (Math.abs(each - value) >= Math.abs(best - value)) continue;
            best = each;
        }
        return best;
    }

    public boolean light() {
        return this.light;
    }

    public void light(boolean value) {
        if (this.light != value) {
            this.light = value;
            this.store();
        }
    }

    public int height() {
        Session current = this.session;
        if (current != null && current.lines > 0) {
            return current.lines;
        }
        return this.light ? 540 : 720;
    }

    public int fps() {
        return this.light ? 24 : 30;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public byte[] buffer(int size) {
        ArrayDeque<byte[]> arrayDeque = this.pool;
        synchronized (arrayDeque) {
            while (!this.pool.isEmpty()) {
                byte[] kept = this.pool.pollFirst();
                if (kept.length != size) continue;
                return kept;
            }
        }
        return new byte[size];
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void recycle(byte[] used) {
        ArrayDeque<byte[]> arrayDeque = this.pool;
        synchronized (arrayDeque) {
            if (this.pool.size() < 4) {
                this.pool.addLast(used);
            }
        }
    }

    public boolean enabled() {
        return this.enabled;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void enabled(boolean value) {
        if (this.enabled == value) {
            return;
        }
        this.enabled = value;
        if (!value) {
            ArrayDeque<Frame> arrayDeque = this.frames;
            synchronized (arrayDeque) {
                this.frames.clear();
                this.bytes = 0L;
            }
        }
        this.problem = null;
        this.store();
    }

    public int seconds() {
        return this.seconds;
    }

    public void seconds(int value) {
        this.seconds = ClipRecorder.nearest(value);
        this.store();
        this.trim(System.currentTimeMillis());
    }

    public boolean recording() {
        return this.enabled && available && System.currentTimeMillis() - this.lastFrameAt < 1500L;
    }

    public boolean fullRecording() {
        return this.session != null;
    }

    public boolean fullPaused() {
        Session current = this.session;
        return current != null && current.paused;
    }

    public long fullMillis() {
        Session current = this.session;
        return current == null ? 0L : current.millis();
    }

    public synchronized boolean startFull(String label) {
        File dir = ClipFolder.folder();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            this.problem = "folder";
            return false;
        }
        return this.startFull(ClipFolder.fresh(label));
    }

    public synchronized boolean startFull(File target) {
        if (this.session != null || !available) {
            return false;
        }
        this.session = new Session(target);
        SoundLog.get().pin(System.currentTimeMillis());
        Voice.get().pin(System.currentTimeMillis());
        return true;
    }

    public void pauseFull(boolean paused) {
        Session current = this.session;
        if (current != null && current.paused != paused) {
            current.paused = paused;
            if (!paused) {
                current.resumed = true;
            }
        }
    }

    public boolean marker() {
        final Session current = this.session;
        if (current == null) {
            return false;
        }
        final long at = current.millis();
        this.encoder.execute(new Runnable(){

            @Override
            public void run() {
                current.markers.add(at);
            }
        });
        return true;
    }

    public synchronized void stopFull(final Saved done) {
        final Session current = this.session;
        this.session = null;
        if (current == null) {
            done.saved(null, "empty");
            return;
        }
        this.encoder.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                File made = null;
                String why = current.failure;
                try {
                    if (current.spanStart >= 0L) {
                        current.spans.add(new long[]{current.spanStart, current.heldAt + 1000L / (long)ClipRecorder.this.fps()});
                    }
                    if (current.writer != null) {
                        for (Mov.Sound sound : ClipRecorder.sounds(current.spans)) {
                            current.writer.sound(sound);
                        }
                    }
                    if (current.writer != null && current.held != null) {
                        current.writer.add(current.held, 1000 / ClipRecorder.this.fps());
                    }
                    if (current.writer == null || current.writer.frames() < 2) {
                        if (current.writer != null) {
                            current.writer.abandon();
                        }
                        why = why == null ? "empty" : why;
                    } else {
                        made = current.writer.finish();
                        Markers.write(made, current.markers);
                    }
                }
                catch (Exception failed) {
                    why = failed.getMessage() == null ? failed.getClass().getSimpleName() : failed.getMessage();
                    made = null;
                }
                finally {
                    SoundLog.get().unpin();
                    Voice.get().unpin();
                }
                done.saved(made, why);
            }
        });
    }

    private void record(Session current, byte[] jpeg, long at, int w, int h) {
        if (current.paused || current.failure != null) {
            return;
        }
        try {
            if (current.writer == null) {
                current.writer = new Mov.Writer(current.target, w, h);
                current.width = w;
                current.lines = h;
            } else if (w != current.width || h != current.lines) {
                return;
            }
            if (current.writer.nearlyFull()) {
                current.failure = "too long";
                return;
            }
            if (current.held != null) {
                long gap = current.resumed ? 1000L / (long)this.fps() : Math.max(1L, Math.min(1000L, at - current.heldAt));
                current.writer.add(current.held, (int)gap);
            }
            if (current.spanStart < 0L) {
                current.spanStart = at;
            } else if (current.resumed && current.held != null) {
                current.spans.add(new long[]{current.spanStart, current.heldAt + 1000L / (long)this.fps()});
                current.spanStart = at;
            }
            current.resumed = false;
            current.held = jpeg;
            current.heldAt = at;
        }
        catch (Exception failed) {
            current.failure = failed.getMessage() == null ? "disk" : failed.getMessage();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public long kept() {
        ArrayDeque<Frame> arrayDeque = this.frames;
        synchronized (arrayDeque) {
            return this.frames.isEmpty() ? 0L : this.frames.getLast().at - this.frames.getFirst().at;
        }
    }

    public String problem() {
        return this.problem;
    }

    public boolean wants(long now) {
        return (this.enabled || this.session != null) && now - this.lastOfferAt >= 1000L / (long)this.fps() - 2L && this.pending.get() < 2;
    }

    public void offer(final byte[] rgba, final int frameWidth, final int frameHeight, final long now) {
        if (!this.enabled && this.session == null || rgba == null || rgba.length < frameWidth * frameHeight * 4) {
            return;
        }
        this.lastOfferAt = now;
        this.pending.incrementAndGet();
        this.encoder.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    byte[] jpeg = ClipRecorder.this.encode(rgba, frameWidth, frameHeight);
                    if (jpeg != null) {
                        Session current = ClipRecorder.this.session;
                        if (current != null) {
                            ClipRecorder.this.record(current, jpeg, now, frameWidth, frameHeight);
                        }
                        if (ClipRecorder.this.enabled) {
                            ClipRecorder.this.add(jpeg, now, frameWidth, frameHeight);
                        } else {
                            ClipRecorder.this.lastFrameAt = now;
                        }
                    }
                }
                catch (Throwable failed) {
                    ClipRecorder.this.problem = failed.getClass().getSimpleName();
                }
                finally {
                    ClipRecorder.this.recycle(rgba);
                    ClipRecorder.this.pending.decrementAndGet();
                }
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void add(byte[] jpeg, long at, int frameWidth, int frameHeight) {
        ArrayDeque<Frame> arrayDeque = this.frames;
        synchronized (arrayDeque) {
            if (frameWidth != this.width || frameHeight != this.height) {
                this.frames.clear();
                this.bytes = 0L;
                this.width = frameWidth;
                this.height = frameHeight;
            }
            this.frames.addLast(new Frame(jpeg, at));
            this.bytes += (long)jpeg.length;
        }
        this.lastFrameAt = at;
        this.trim(at);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void trim(long now) {
        long window = (long)this.seconds * 1000L;
        ArrayDeque<Frame> arrayDeque = this.frames;
        synchronized (arrayDeque) {
            while (!(this.frames.isEmpty() || now - this.frames.getFirst().at <= window && this.bytes <= 0xA000000L)) {
                this.bytes -= (long)this.frames.removeFirst().jpeg.length;
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    byte[] encode(byte[] rgba, int w, int h) throws IOException {
        if (this.image == null || this.image.getWidth() != w || this.image.getHeight() != h) {
            this.image = new BufferedImage(w, h, 5);
        }
        byte[] bgr = ((DataBufferByte)this.image.getRaster().getDataBuffer()).getData();
        for (int y = 0; y < h; ++y) {
            int src = (h - 1 - y) * w * 4;
            int dst = y * w * 3;
            for (int x = 0; x < w; ++x) {
                bgr[dst] = rgba[src + 2];
                bgr[dst + 1] = rgba[src + 1];
                bgr[dst + 2] = rgba[src];
                src += 4;
                dst += 3;
            }
        }
        if (this.jpegWriter == null) {
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
            if (!writers.hasNext()) {
                this.problem = "jpeg";
                return null;
            }
            this.jpegWriter = writers.next();
            this.jpegParam = this.jpegWriter.getDefaultWriteParam();
            this.jpegParam.setCompressionMode(2);
            this.jpegParam.setCompressionQuality(0.72f);
        }
        ByteArrayOutputStream out = this.jpegOut;
        out.reset();
        try (MemoryCacheImageOutputStream stream = new MemoryCacheImageOutputStream(out);){
            this.jpegWriter.setOutput(stream);
            this.jpegWriter.write(null, new IIOImage(this.image, null, null), this.jpegParam);
        }
        return out.toByteArray();
    }

    public boolean save(String label, Saved done) {
        return this.save(label, null, done);
    }

    public boolean save(File target, Saved done) {
        return this.save(null, target, done);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean save(final String label, final File chosen, final Saved done) {
        int h;
        int w;
        ArrayList<Frame> copy;
        ArrayDeque<Frame> arrayDeque = this.frames;
        synchronized (arrayDeque) {
            copy = new ArrayList<Frame>(this.frames);
            w = this.width;
            h = this.height;
        }
        if (copy.size() < 2) {
            done.saved(null, "empty");
            return true;
        }
        if (!this.saving.compareAndSet(false, true)) {
            return false;
        }
        this.writer.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                File target = null;
                String why = null;
                try {
                    ArrayList<Mov.Frame> out = new ArrayList<Mov.Frame>(copy.size());
                    for (int i = 0; i < copy.size(); ++i) {
                        long next = i + 1 < copy.size() ? ((Frame)copy.get((int)(i + 1))).at : ((Frame)copy.get((int)i)).at + 1000L / (long)ClipRecorder.this.fps();
                        out.add(new Mov.Frame(((Frame)copy.get((int)i)).jpeg, (int)Math.min(1000L, next - ((Frame)copy.get((int)i)).at)));
                    }
                    File dir = ClipFolder.folder();
                    if (!dir.isDirectory() && !dir.mkdirs()) {
                        throw new IOException("folder");
                    }
                    target = chosen != null ? chosen : ClipFolder.fresh(label);
                    ArrayList<long[]> spans = new ArrayList<long[]>();
                    spans.add(new long[]{((Frame)copy.get((int)0)).at, ((Frame)copy.get((int)(copy.size() - 1))).at + 1000L / (long)ClipRecorder.this.fps()});
                    Mov.write(target, w, h, out, ClipRecorder.sounds(spans));
                }
                catch (Exception failed) {
                    why = failed.getMessage() == null ? failed.getClass().getSimpleName() : failed.getMessage();
                    target = null;
                }
                finally {
                    ClipRecorder.this.saving.set(false);
                }
                done.saved(target, why);
            }
        });
        return true;
    }

    public boolean saving() {
        return this.saving.get();
    }

    static List<Mov.Sound> sounds(List<long[]> spans) {
        return ClipRecorder.sounds(spans, true);
    }

    public static List<Mov.Sound> sounds(List<long[]> spans, boolean voice) {
        Mov.Feed mic;
        SoundMix game;
        ArrayList<Mov.Sound> out = new ArrayList<Mov.Sound>();
        if (spans.isEmpty()) {
            return out;
        }
        long from = spans.get(0)[0];
        long to = spans.get(spans.size() - 1)[1];
        if (SoundBank.ready() && !(game = new SoundMix(SoundLog.get().snapshot(from, to), spans)).silent()) {
            out.add(new Mov.Sound("game", 48000, 2, game));
        }
        Mov.Feed feed = mic = voice ? Voice.get().feed(spans) : null;
        if (mic != null) {
            out.add(new Mov.Sound("voice", 48000, 1, mic));
        }
        return out;
    }

    private static ThreadFactory daemon(final String name) {
        return new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, name);
                thread.setDaemon(true);
                thread.setPriority(2);
                return thread;
            }
        };
    }

    private static final class Session {
        final File target;
        Mov.Writer writer;
        byte[] held;
        long heldAt;
        volatile boolean paused;
        boolean resumed;
        final List<Long> markers = new ArrayList<Long>();
        final List<long[]> spans = new ArrayList<long[]>();
        long spanStart = -1L;
        volatile String failure;
        volatile int lines;
        int width;

        Session(File target) {
            this.target = target;
        }

        long millis() {
            Mov.Writer known = this.writer;
            return known == null ? 0L : known.millis();
        }
    }

    public static interface Saved {
        public void saved(File var1, String var2);
    }

    private static final class Frame {
        final byte[] jpeg;
        final long at;

        Frame(byte[] jpeg, long at) {
            this.jpeg = jpeg;
            this.at = at;
        }
    }
}

