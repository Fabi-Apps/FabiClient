/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.io.File;
import java.io.IOException;
import net.millida.core.rewind.ClipEdit;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.Mov;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class KillCam {
    public static final int MIN_SECONDS = 3;
    public static final int MAX_SECONDS = 10;
    static final long COOLDOWN_MS = 12000L;
    static final long MAX_HOLD_MS = 15000L;
    private static final KillCam CLIENT = new KillCam(new Recorder(){

        @Override
        public boolean recording() {
            return ClipRecorder.available() && ClipRecorder.get().enabled() && ClipRecorder.get().recording();
        }

        @Override
        public int bufferSeconds() {
            return ClipRecorder.get().seconds();
        }

        @Override
        public boolean save(String label, ClipRecorder.Saved done) {
            return ClipRecorder.get().save(label, done);
        }
    });
    private final Recorder recorder;
    private long first = Long.MIN_VALUE;
    private long due = Long.MIN_VALUE;
    private long lastDone = Long.MIN_VALUE;
    private boolean death;
    private int before = 5;
    private int after = 5;
    private volatile int kept;
    private volatile String problem = "";

    public KillCam(Recorder recorder) {
        this.recorder = recorder;
    }

    public static KillCam client() {
        return CLIENT;
    }

    public int kept() {
        return this.kept;
    }

    public String problem() {
        return this.problem;
    }

    public void reset() {
        this.first = Long.MIN_VALUE;
        this.due = Long.MIN_VALUE;
    }

    public boolean waiting() {
        return this.due != Long.MIN_VALUE;
    }

    public void moment(long now, boolean ownDeath, int beforeSeconds, int afterSeconds) {
        if (!this.recorder.recording()) {
            return;
        }
        this.before = KillCam.clamp(beforeSeconds);
        this.after = KillCam.clamp(afterSeconds);
        if (this.due == Long.MIN_VALUE) {
            if (this.lastDone != Long.MIN_VALUE && now - this.lastDone < 12000L) {
                return;
            }
            this.first = now;
            this.death = ownDeath;
        } else if (ownDeath) {
            this.death = true;
        }
        long wanted = now + (long)this.after * 1000L;
        this.due = this.first + 15000L < wanted ? this.first + 15000L : wanted;
    }

    public void tick(long now) {
        long window = KillCam.windowMillis(this.before, this.after, this.first, now, this.recorder.bufferSeconds());
        if (this.due == Long.MIN_VALUE || now < this.due) {
            return;
        }
        if (!this.recorder.recording()) {
            this.reset();
            return;
        }
        boolean dying = this.death;
        if (this.recorder.save(dying ? "\u0421\u043c\u0435\u0440\u0442\u044c" : "\u0423\u0431\u0438\u0439\u0441\u0442\u0432\u043e", new ClipRecorder.Saved(){
            @Override
            public void saved(File file, String why) {
                if (file == null) {
                    KillCam.this.problem = why == null ? "" : why;
                    return;
                }
                try {
                    KillCam.trim(file, window);
                    KillCam.this.kept++;
                    KillCam.this.problem = "";
                }
                catch (IOException | RuntimeException failed) {
                    KillCam.this.problem = failed.getMessage() == null ? "cut" : failed.getMessage();
                }
            }
        })) {
            this.lastDone = now;
            this.reset();
        }
    }

    public static long windowMillis(int before, int after, long first, long last, int bufferSeconds) {
        long spread = Math.max(0L, last - first - (long)after * 1000L);
        long wanted = (long)(before + after) * 1000L + spread;
        return Math.min(wanted, (long)bufferSeconds * 1000L);
    }

    public static int firstFrame(int[] frameMillis, long windowMillis) {
        int first = frameMillis.length;
        for (long sum = 0L; first > 0 && sum < windowMillis; sum += (long)Math.max(1, frameMillis[--first])) {
        }
        return first;
    }

    private static void trim(File file, long window) throws IOException {
        Mov.Info info = Mov.read(file);
        if (info == null || !info.playable() || info.millis == null) {
            return;
        }
        int from = KillCam.firstFrame(info.millis, window);
        if (from <= 0) {
            return;
        }
        File piece = ClipEdit.cut(file, from, info.millis.length - 1, 1.0f);
        ClipEdit.delete(file);
        try {
            ClipEdit.rename(piece, ClipFolder.clean(file.getName().replaceAll("\\.[^.]*$", "")));
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static int clamp(int seconds) {
        return Math.max(3, Math.min(10, seconds));
    }

    public static interface Recorder {
        public boolean recording();

        public int bufferSeconds();

        public boolean save(String var1, ClipRecorder.Saved var2);
    }
}

