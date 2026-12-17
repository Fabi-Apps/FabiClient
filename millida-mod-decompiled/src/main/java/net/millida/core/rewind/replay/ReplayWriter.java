/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import net.millida.core.rewind.replay.Blocks;
import net.millida.core.rewind.replay.Packed;
import net.millida.core.rewind.replay.ReplayBuffer;
import net.millida.core.rewind.replay.ReplayMeta;

public final class ReplayWriter
implements Closeable {
    static final int SEGMENT_MAGIC = 1297303346;
    static final Charset UTF8 = Charset.forName("UTF-8");
    private final File target;
    private final File part;
    private final ZipOutputStream zip;
    private final Map<byte[], Integer> blobs = new WeakHashMap<byte[], Integer>();
    private int nextBlob;
    private int segments;
    private boolean closed;

    public ReplayWriter(File target) throws IOException {
        this.target = target;
        File dir = target.getParentFile();
        if (dir != null && !dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("no folder " + dir);
        }
        this.part = new File(dir, target.getName() + ".part");
        this.zip = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(this.part), 65536));
        this.zip.setLevel(1);
    }

    public synchronized void config(List<byte[]> packets) throws IOException {
        this.zip.putNextEntry(new ZipEntry("config.bin"));
        DataOutputStream out = new DataOutputStream(this.zip);
        out.writeInt(packets.size());
        for (byte[] packet : packets) {
            Blocks.varint(out, packet.length);
            out.write(packet);
        }
        out.flush();
        this.zip.closeEntry();
    }

    public synchronized void segment(ReplayBuffer.Segment segment, boolean withSnapshot) throws IOException {
        this.zip.putNextEntry(new ZipEntry(String.format("seg/%06d.bin", this.segments++)));
        DataOutputStream out = new DataOutputStream(this.zip);
        out.writeInt(1297303346);
        Blocks.varint(out, segment.start);
        Blocks.varint(out, segment.end);
        List<byte[]> snapshot = withSnapshot ? segment.snapshot : null;
        int fresh = 0;
        if (snapshot != null) {
            for (byte[] packet : snapshot) {
                if (this.blobs.containsKey(packet)) continue;
                ++fresh;
            }
        }
        Blocks.varint(out, fresh);
        int[] numbers = new int[snapshot == null ? 0 : snapshot.size()];
        if (snapshot != null) {
            for (int i = 0; i < snapshot.size(); ++i) {
                byte[] packet = snapshot.get(i);
                Integer known = this.blobs.get(packet);
                if (known == null) {
                    known = this.nextBlob++;
                    this.blobs.put(packet, known);
                    byte[] raw = Packed.unpack(packet);
                    Blocks.varint(out, raw.length);
                    out.write(raw);
                }
                numbers[i] = known;
            }
        }
        Blocks.varint(out, numbers.length);
        for (int number : numbers) {
            Blocks.varint(out, number);
        }
        segment.records.copyTo(out);
        out.flush();
        this.zip.closeEntry();
    }

    public synchronized File finish(ReplayMeta meta, byte[] thumb) throws IOException {
        this.zip.putNextEntry(new ZipEntry("meta.json"));
        this.zip.write(meta.toJson().getBytes(UTF8));
        this.zip.closeEntry();
        if (thumb != null && thumb.length > 0) {
            ZipEntry entry = new ZipEntry("thumb.jpg");
            entry.setMethod(8);
            this.zip.putNextEntry(entry);
            this.zip.write(thumb);
            this.zip.closeEntry();
        }
        this.zip.close();
        this.closed = true;
        if (this.target.exists() && !this.target.delete()) {
            throw new IOException("cannot replace " + this.target);
        }
        if (!this.part.renameTo(this.target)) {
            throw new IOException("cannot name " + this.target);
        }
        return this.target;
    }

    public synchronized int segments() {
        return this.segments;
    }

    public synchronized void abandon() {
        if (!this.closed) {
            try {
                this.zip.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            this.closed = true;
        }
        if (this.part.exists() && !this.part.delete()) {
            this.part.deleteOnExit();
        }
    }

    @Override
    public void close() {
        this.abandon();
    }

    public static File write(File target, ReplayMeta meta, List<byte[]> config, List<ReplayBuffer.Segment> list, byte[] thumb) throws IOException {
        ReplayWriter writer = new ReplayWriter(target);
        try {
            writer.config(config);
            for (ReplayBuffer.Segment segment : list) {
                writer.segment(segment, segment.snapshot != null);
            }
            return writer.finish(meta, thumb);
        }
        catch (IOException | RuntimeException failed) {
            writer.abandon();
            throw failed;
        }
    }
}

