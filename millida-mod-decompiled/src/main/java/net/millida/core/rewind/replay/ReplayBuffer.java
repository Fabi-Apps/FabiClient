/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.rewind.replay.Blocks;

public final class ReplayBuffer {
    public static final long SEGMENT_MILLIS = 15000L;
    private final long keepMillis;
    private final int snapshotEvery;
    private final Sink sink;
    private final ArrayList<Segment> segments = new ArrayList();
    private List<byte[]> config = Collections.emptyList();
    private int made;
    private boolean force;

    public static ReplayBuffer rolling(long keepMillis) {
        return new ReplayBuffer(keepMillis, 1, null);
    }

    public static ReplayBuffer full(int snapshotEvery, Sink sink) {
        return new ReplayBuffer(0L, Math.max(1, snapshotEvery), sink);
    }

    private ReplayBuffer(long keepMillis, int snapshotEvery, Sink sink) {
        this.keepMillis = keepMillis;
        this.snapshotEvery = snapshotEvery;
        this.sink = sink;
    }

    public synchronized void config(List<byte[]> packets) {
        this.config = packets == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<byte[]>(packets));
    }

    public synchronized List<byte[]> config() {
        return this.config;
    }

    public synchronized boolean started() {
        return !this.segments.isEmpty();
    }

    public synchronized boolean wantsSegment(long now) {
        return this.segments.isEmpty() || now - this.segments.get((int)(this.segments.size() - 1)).start >= 15000L;
    }

    public synchronized boolean wantsSnapshot() {
        return this.force || this.made % this.snapshotEvery == 0;
    }

    public synchronized void forceSnapshot() {
        this.force = true;
    }

    public synchronized void segment(long now, List<byte[]> snapshot) {
        Segment last;
        Segment segment = last = this.segments.isEmpty() ? null : this.segments.get(this.segments.size() - 1);
        if (last != null) {
            last.end = Math.max(last.end, now);
        }
        boolean keep = this.force || this.made % this.snapshotEvery == 0;
        this.force = false;
        ++this.made;
        Segment next = new Segment(now, keep && snapshot != null ? Collections.unmodifiableList(new ArrayList<byte[]>(snapshot)) : null);
        this.segments.add(next);
        if (this.sink != null && last != null) {
            this.segments.remove(last);
            this.sink.sealed(last);
        }
        this.trim(now);
    }

    public synchronized void record(long now, byte[] packet) {
        if (this.segments.isEmpty()) {
            return;
        }
        Segment open = this.segments.get(this.segments.size() - 1);
        long at = Math.max(open.start, now);
        open.records.varint(at);
        open.records.varint(packet.length);
        open.records.write(packet);
        open.end = Math.max(open.end, at);
        ++open.count;
    }

    private void trim(long now) {
        if (this.keepMillis <= 0L) {
            return;
        }
        while (this.segments.size() > 1 && this.segments.get((int)1).start <= now - this.keepMillis) {
            this.segments.remove(0);
        }
    }

    public synchronized void close(long now) {
        if (!this.segments.isEmpty()) {
            Segment last = this.segments.get(this.segments.size() - 1);
            last.end = Math.max(last.end, now);
            if (this.sink != null) {
                this.sink.sealed(last);
            }
        }
        this.segments.clear();
    }

    public synchronized void clear() {
        this.segments.clear();
        this.made = 0;
    }

    public synchronized long covered(long now) {
        if (this.segments.isEmpty()) {
            return 0L;
        }
        return Math.max(0L, now - this.segments.get((int)0).start);
    }

    public synchronized long bytes() {
        long total = 0L;
        for (Segment segment : this.segments) {
            total += segment.bytes();
        }
        return total;
    }

    public synchronized List<Segment> take(long from) {
        int i;
        ArrayList<Segment> out = new ArrayList<Segment>();
        int first = 0;
        for (i = 0; i < this.segments.size(); ++i) {
            if (this.segments.get((int)i).start > from || this.segments.get((int)i).snapshot == null) continue;
            first = i;
        }
        for (i = first; i < this.segments.size(); ++i) {
            out.add(this.segments.get(i).freeze());
        }
        return out;
    }

    public static interface Sink {
        public void sealed(Segment var1);
    }

    public static final class Segment {
        public final long start;
        public final List<byte[]> snapshot;
        final Blocks records;
        long end;
        int count;

        Segment(long start, List<byte[]> snapshot) {
            this(start, snapshot, new Blocks());
        }

        private Segment(long start, List<byte[]> snapshot, Blocks records) {
            this.start = start;
            this.snapshot = snapshot;
            this.records = records;
            this.end = start;
        }

        public long end() {
            return this.end;
        }

        public int count() {
            return this.count;
        }

        public long bytes() {
            return this.records.size();
        }

        Segment freeze() {
            Segment copy = new Segment(this.start, this.snapshot, this.records.freeze());
            copy.end = this.end;
            copy.count = this.count;
            return copy;
        }
    }
}

