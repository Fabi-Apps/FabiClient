/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

import java.util.Map;
import java.util.TreeMap;

public final class JitterBuffer {
    static final int PREBUFFER = 3;
    static final int MAX_CONCEALED = 3;
    static final int MAX_GAP = 10;
    static final int MAX_FRAMES = 25;
    static final int RESTART_DISTANCE = 100;
    private final TreeMap<Long, byte[]> frames = new TreeMap();
    private long next = -1L;
    private boolean playing;
    private boolean ending;
    private int concealed;

    public synchronized void offer(long sequence, byte[] opus) {
        if (opus == null || opus.length == 0) {
            this.ending = true;
            return;
        }
        if (this.next >= 0L && sequence < this.next) {
            if (this.next - sequence < 100L) {
                return;
            }
            this.reset();
        }
        this.ending = false;
        this.frames.put(sequence, opus);
        while (this.frames.size() > 25) {
            this.frames.pollFirstEntry();
            if (!this.playing) continue;
            this.next = this.frames.firstKey();
        }
    }

    public synchronized Frame poll() {
        byte[] exact;
        if (!this.playing) {
            if (this.frames.isEmpty()) {
                if (this.ending) {
                    this.ending = false;
                    return this.next >= 0L ? this.endStream() : Frame.NONE;
                }
                return Frame.NONE;
            }
            if (this.frames.size() < 3 && !this.ending) {
                return Frame.NONE;
            }
            this.playing = true;
            this.next = this.frames.firstKey();
        }
        if ((exact = this.frames.remove(this.next)) != null) {
            ++this.next;
            this.concealed = 0;
            return new Frame(Kind.AUDIO, exact);
        }
        if (this.frames.isEmpty()) {
            if (this.ending || this.concealed >= 3) {
                return this.endStream();
            }
            ++this.concealed;
            ++this.next;
            return Frame.LOST;
        }
        Map.Entry<Long, byte[]> first = this.frames.firstEntry();
        if (this.ending || first.getKey() - this.next > 10L) {
            this.frames.remove(first.getKey());
            this.next = first.getKey() + 1L;
            this.concealed = 0;
            return new Frame(Kind.AUDIO, first.getValue());
        }
        ++this.next;
        return Frame.LOST;
    }

    public synchronized int size() {
        return this.frames.size();
    }

    public synchronized void reset() {
        this.frames.clear();
        this.next = -1L;
        this.playing = false;
        this.ending = false;
        this.concealed = 0;
    }

    private Frame endStream() {
        boolean wasPlaying = this.playing || this.next >= 0L;
        this.frames.clear();
        this.next = -1L;
        this.playing = false;
        this.ending = false;
        this.concealed = 0;
        return wasPlaying ? Frame.END : Frame.NONE;
    }

    public static final class Frame {
        public static final Frame NONE = new Frame(Kind.NONE, null);
        public static final Frame LOST = new Frame(Kind.LOST, null);
        public static final Frame END = new Frame(Kind.END, null);
        public final Kind kind;
        public final byte[] opus;

        Frame(Kind kind, byte[] opus) {
            this.kind = kind;
            this.opus = opus;
        }
    }

    public static enum Kind {
        NONE,
        AUDIO,
        LOST,
        END;

    }
}

