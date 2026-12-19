/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.rewind.replay;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import net.millida.core.hud.media.Rewind;
import net.millida.core.i18n.Lang;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.sound.SoundLog;
import net.millida.mod.rewind.RewindCapture;
import net.millida.mod.rewind.replay.ReplayRecorder;
import net.millida.mod.rewind.replay.ReplaySession;
import net.minecraft.class_310;

final class ReplayExport {
    static final float QUALITY = 0.9f;
    static final int WARM_FRAMES = 240;
    static final int MIN_WARM_FRAMES = 45;
    final long from;
    final long to;
    private final int height;
    private final int fps;
    private final double frameMillis;
    private final File file;
    private double clock;
    private long frames;
    private int warming;
    private Mov.Writer writer;
    private volatile long filmFrom = -1L;
    private volatile boolean failed;
    private boolean done;
    private final boolean hidGui;
    private final ExecutorService encoder = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "millida-replay-film");
        thread.setDaemon(true);
        return thread;
    });
    private final Semaphore queued = new Semaphore(3);

    ReplayExport(ReplaySession session, long from, long to, int height, int fps) {
        this.from = from;
        this.to = to;
        this.height = Math.max(240, height);
        this.fps = Math.max(10, Math.min(60, fps));
        this.frameMillis = 1000.0 / (double)this.fps;
        this.file = ClipFolder.fresh(session.server());
        this.clock = ReplaySession.timerNow();
        class_310 minecraft = class_310.method_1551();
        this.hidGui = minecraft.field_1690.field_1842;
        SoundLog.clock(() -> this.filmFrom < 0L ? (long)this.clock - 60000L : (long)this.clock);
        SoundLog.get().pin((long)this.clock - 60000L);
        minecraft.field_1690.field_1842 = session.camera() != 1;
    }

    long clock() {
        return (long)this.clock;
    }

    boolean finishedAt(long time) {
        return time >= this.to;
    }

    float progress(long time) {
        return Math.max(0.0f, Math.min(1.0f, (float)(time - this.from) / (float)Math.max(1L, this.to - this.from)));
    }

    void captured() {
        int[] size;
        int[] pixels;
        if (this.done || this.failed) {
            return;
        }
        if (this.warming < 45 || this.warming < 240 && !class_310.method_1551().field_1769.method_3281()) {
            ++this.warming;
            return;
        }
        this.warming = 240;
        if (this.filmFrom < 0L) {
            this.filmFrom = (long)this.clock;
        }
        if ((pixels = RewindCapture.grab(this.height, size = new int[2])) == null) {
            return;
        }
        int w = size[0];
        int h = size[1];
        int millis = (int)(Math.round((double)(this.frames + 1L) * this.frameMillis) - Math.round((double)this.frames * this.frameMillis));
        ++this.frames;
        this.clock += this.frameMillis;
        try {
            this.queued.acquire();
        }
        catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
            return;
        }
        this.encoder.execute(() -> {
            try {
                if (this.failed) {
                    return;
                }
                if (this.writer == null) {
                    this.writer = new Mov.Writer(this.file, w, h);
                }
                this.writer.add(ReplayExport.jpeg(pixels, w, h), millis);
            }
            catch (Exception broken) {
                this.failed = true;
                System.err.println("FabiClient Replays: filming failed: " + String.valueOf(broken));
            }
            finally {
                this.queued.release();
            }
        });
    }

    void finish() {
        if (this.done) {
            return;
        }
        this.done = true;
        long filmEnd = (long)this.clock;
        this.restore();
        this.encoder.execute(() -> {
            try {
                if (this.failed || this.writer == null) {
                    throw new IOException("no frames");
                }
                ArrayList<long[]> spans = new ArrayList<long[]>();
                spans.add(new long[]{this.filmFrom, filmEnd});
                for (Mov.Sound sound : ClipRecorder.sounds(spans, false)) {
                    this.writer.sound(sound);
                }
                File made = this.writer.finish();
                ReplayRecorder.notice(Lang.tr("replay.export.done"), made.getName().replaceAll("(?i)\\.mov$", ""), true);
                Rewind.filmed(made);
            }
            catch (Exception broken) {
                if (this.writer != null) {
                    this.writer.abandon();
                }
                ReplayRecorder.notice(Lang.tr("replay.export.failed"), String.valueOf(broken.getMessage()), false);
            }
            finally {
                SoundLog.get().unpin();
            }
            class_310.method_1551().execute(ReplaySession::backToMontage);
        });
        this.encoder.shutdown();
    }

    void cancel() {
        if (this.done) {
            return;
        }
        this.done = true;
        this.restore();
        SoundLog.get().unpin();
        this.encoder.execute(() -> {
            if (this.writer != null) {
                this.writer.abandon();
            }
        });
        this.encoder.shutdown();
    }

    private void restore() {
        class_310.method_1551().field_1690.field_1842 = this.hidGui;
        SoundLog.clock(null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static byte[] jpeg(int[] pixels, int w, int h) throws IOException {
        BufferedImage image = new BufferedImage(w, h, 1);
        image.setRGB(0, 0, w, h, pixels, 0, w);
        ImageWriter jpeg = ImageIO.getImageWritersByFormatName("jpeg").next();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(w * h / 4);
        MemoryCacheImageOutputStream out = new MemoryCacheImageOutputStream(bytes);
        try {
            jpeg.setOutput(out);
            ImageWriteParam param = jpeg.getDefaultWriteParam();
            param.setCompressionMode(2);
            param.setCompressionQuality(0.9f);
            jpeg.write(null, new IIOImage(image, null, null), param);
        }
        finally {
            jpeg.dispose();
            out.close();
        }
        return bytes.toByteArray();
    }
}

