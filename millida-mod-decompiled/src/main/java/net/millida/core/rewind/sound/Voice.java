/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.TargetDataLine;
import net.millida.core.rewind.Mov;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class Voice {
    public static final int RATE = 48000;
    static final int BLOCK = 960;
    static final long KEEP_MILLIS = 75000L;
    private static final Voice INSTANCE = new Voice();
    private final Preferences prefs = Voice.preferences();
    private final List<Block> blocks = new ArrayList<Block>();
    private volatile boolean enabled;
    private volatile boolean listening;
    private volatile String problem;
    private volatile float level;
    private long pinnedFrom = Long.MAX_VALUE;
    private RandomAccessFile spill;
    private File spillFile;
    private Thread thread;
    private int settled;

    public static Voice get() {
        return INSTANCE;
    }

    private Voice() {
        this.enabled = this.prefs != null && this.prefs.getBoolean("voice", false);
    }

    private static Preferences preferences() {
        try {
            return Preferences.userRoot().node("net/millida/rewind");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    public boolean enabled() {
        return this.enabled;
    }

    public void enabled(boolean value) {
        this.enabled = value;
        if (this.prefs != null) {
            try {
                this.prefs.putBoolean("voice", value);
                this.prefs.flush();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        if (!value) {
            this.stop();
        }
    }

    public String problem() {
        return this.problem;
    }

    public float level() {
        return this.listening ? this.level : 0.0f;
    }

    public synchronized void tick(boolean recording) {
        boolean want;
        boolean bl = want = this.enabled && recording;
        if (want && this.thread == null) {
            this.problem = null;
            this.thread = new Thread(new Runnable(){

                @Override
                public void run() {
                    Voice.this.listen();
                }
            }, "millida-voice");
            this.thread.setDaemon(true);
            this.thread.start();
        } else if (!want && this.thread != null) {
            this.stop();
        }
    }

    private synchronized void stop() {
        Thread running = this.thread;
        this.thread = null;
        this.listening = false;
        if (running != null) {
            running.interrupt();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void listen() {
        AudioFormat format = new AudioFormat(48000.0f, 16, 1, true, false);
        TargetDataLine line = null;
        try {
            line = AudioSystem.getTargetDataLine(format);
            line.open(format, 15360);
            line.start();
            this.listening = true;
            byte[] raw = new byte[1920];
            while (this.thread == Thread.currentThread() && !Thread.currentThread().isInterrupted()) {
                int read;
                int got;
                for (read = 0; read < raw.length && (got = line.read(raw, read, raw.length - read)) > 0; read += got) {
                }
                if (read < raw.length) {
                    break;
                }
                short[] data = new short[960];
                float peak = 0.0f;
                for (int i = 0; i < 960; ++i) {
                    data[i] = (short)(raw[i * 2] & 0xFF | raw[i * 2 + 1] << 8);
                    peak = Math.max(peak, (float)Math.abs(data[i]) / 32768.0f);
                }
                this.level = this.level * 0.7f + peak * 0.3f;
                this.heard(System.currentTimeMillis() - 20L, data);
            }
        }
        catch (Error | Exception unavailable) {
            this.problem = unavailable.getMessage() == null ? unavailable.getClass().getSimpleName() : unavailable.getMessage();
        }
        finally {
            this.listening = false;
            if (line != null) {
                try {
                    line.stop();
                    line.close();
                }
                catch (RuntimeException runtimeException) {}
            }
        }
    }

    void heard(long at, short[] data) {
        this.add(new Block(at, data));
    }

    synchronized int held() {
        return this.blocks.size();
    }

    private synchronized void add(Block block) {
        this.blocks.add(block);
        long keep = block.at - 75000L;
        int drop = 0;
        int spilled = 0;
        for (int i = this.settled; i < this.blocks.size(); ++i) {
            Block old = this.blocks.get(i);
            if (old.at >= keep) break;
            if (old.at >= this.pinnedFrom || spilled > 0) {
                this.spill(old);
                ++spilled;
                continue;
            }
            ++drop;
        }
        if (drop > 0) {
            this.blocks.subList(this.settled, this.settled + drop).clear();
        }
        this.settled += spilled;
    }

    private void spill(Block block) {
        if (block.data == null) {
            return;
        }
        try {
            if (this.spill == null) {
                this.spillFile = File.createTempFile("millida-voice", ".pcm");
                this.spillFile.deleteOnExit();
                this.spill = new RandomAccessFile(this.spillFile, "rw");
            }
            long at = this.spill.length();
            this.spill.seek(at);
            byte[] raw = new byte[block.data.length * 2];
            for (int i = 0; i < block.data.length; ++i) {
                raw[i * 2] = (byte)block.data[i];
                raw[i * 2 + 1] = (byte)(block.data[i] >> 8);
            }
            this.spill.write(raw);
            block.spilled = at;
            block.data = null;
        }
        catch (IOException full) {
            block.data = null;
        }
    }

    public synchronized void pin(long from) {
        this.pinnedFrom = Math.min(this.pinnedFrom, from);
    }

    public synchronized void unpin() {
        this.pinnedFrom = Long.MAX_VALUE;
        ArrayList<Block> kept = new ArrayList<Block>();
        for (Block block : this.blocks) {
            if (block.data == null) continue;
            kept.add(block);
        }
        this.blocks.clear();
        this.blocks.addAll(kept);
        this.settled = 0;
        if (this.spill != null) {
            try {
                this.spill.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            this.spill = null;
            this.spillFile.delete();
            this.spillFile = null;
        }
    }

    private synchronized short[] data(Block block) {
        if (block.data != null) {
            return block.data;
        }
        if (block.spilled < 0L || this.spill == null) {
            return null;
        }
        try {
            byte[] raw = new byte[1920];
            this.spill.seek(block.spilled);
            this.spill.readFully(raw);
            short[] out = new short[960];
            for (int i = 0; i < 960; ++i) {
                out[i] = (short)(raw[i * 2] & 0xFF | raw[i * 2 + 1] << 8);
            }
            return out;
        }
        catch (IOException unreadable) {
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Mov.Feed feed(List<long[]> spans) {
        ArrayList<Block> copy;
        if (spans.isEmpty()) {
            return null;
        }
        Voice voice = this;
        synchronized (voice) {
            long from = spans.get(0)[0];
            long to = spans.get(spans.size() - 1)[1];
            copy = new ArrayList<Block>();
            for (Block block : this.blocks) {
                if (block.at + 20L <= from || block.at >= to) continue;
                copy.add(block);
            }
        }
        if (copy.isEmpty()) {
            return null;
        }
        final long[][] stretches = (long[][])spans.toArray(new long[0][]);
        return new Mov.Feed(){
            int span;
            long done;
            int cursor;
            Block lastBlock;
            short[] lastData;

            @Override
            public int fill(short[] out, int frames) {
                int written = 0;
                while (written < frames && this.span < stretches.length) {
                    long length = Math.max(0L, (stretches[this.span][1] - stretches[this.span][0]) * 48000L / 1000L);
                    if (this.done >= length) {
                        ++this.span;
                        this.done = 0L;
                        continue;
                    }
                    double t = (double)stretches[this.span][0] + (double)this.done * 1000.0 / 48000.0;
                    while (this.cursor + 1 < copy.size() && (double)((Block)copy.get((int)(this.cursor + 1))).at <= t) {
                        ++this.cursor;
                    }
                    while (this.cursor > 0 && (double)((Block)copy.get((int)this.cursor)).at > t) {
                        --this.cursor;
                    }
                    Block block = (Block)copy.get(this.cursor);
                    int index = (int)Math.round((t - (double)block.at) * 48000.0 / 1000.0);
                    if (block != this.lastBlock) {
                        this.lastBlock = block;
                        this.lastData = Voice.this.data(block);
                    }
                    short[] data = index >= 0 && index < 960 ? this.lastData : null;
                    out[written] = data == null ? (short)0 : data[index];
                    ++written;
                    ++this.done;
                }
                return written;
            }
        };
    }

    private static final class Block {
        final long at;
        short[] data;
        long spilled = -1L;

        Block(long at, short[] data) {
            this.at = at;
            this.data = data;
        }
    }
}

