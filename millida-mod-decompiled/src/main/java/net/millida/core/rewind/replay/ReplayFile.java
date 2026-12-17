/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.millida.core.rewind.replay.Blocks;
import net.millida.core.rewind.replay.ReplayMeta;
import net.millida.core.rewind.replay.ReplayWriter;

public final class ReplayFile {
    public static final String EXTENSION = ".mrp";
    public final File file;
    public final ReplayMeta meta;
    public final List<byte[]> config;
    public final List<Segment> segments;

    private ReplayFile(File file, ReplayMeta meta, List<byte[]> config, List<Segment> segments) {
        this.file = file;
        this.meta = meta;
        this.config = config;
        this.segments = segments;
    }

    public static boolean is(File file) {
        return file != null && file.getName().toLowerCase(Locale.ROOT).endsWith(EXTENSION);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    public static ReplayMeta meta(File file) {
        ZipEntry entry;
        ZipFile zip;
        block8: {
            zip = null;
            zip = new ZipFile(file);
            entry = zip.getEntry("meta.json");
            if (entry != null) break block8;
            ReplayMeta replayMeta = null;
            ReplayFile.close(zip);
            return replayMeta;
        }
        InputStream in = zip.getInputStream(entry);
        ReplayMeta replayMeta = ReplayMeta.parse(new String(Blocks.readAll(in), ReplayWriter.UTF8));
        in.close();
        ReplayFile.close(zip);
        return replayMeta;
        {
            catch (Throwable throwable) {
                try {
                    try {
                        in.close();
                        throw throwable;
                    }
                    catch (IOException | RuntimeException unreadable) {
                        ReplayMeta replayMeta2 = null;
                        ReplayFile.close(zip);
                        return replayMeta2;
                    }
                }
                catch (Throwable throwable2) {
                    ReplayFile.close(zip);
                    throw throwable2;
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    public static byte[] thumb(File file) {
        ZipEntry entry;
        ZipFile zip;
        block8: {
            zip = null;
            zip = new ZipFile(file);
            entry = zip.getEntry("thumb.jpg");
            if (entry != null) break block8;
            byte[] byArray = null;
            ReplayFile.close(zip);
            return byArray;
        }
        InputStream in = zip.getInputStream(entry);
        byte[] byArray = Blocks.readAll(in);
        in.close();
        ReplayFile.close(zip);
        return byArray;
        {
            catch (Throwable throwable) {
                try {
                    try {
                        in.close();
                        throw throwable;
                    }
                    catch (IOException | RuntimeException unreadable) {
                        byte[] byArray2 = null;
                        ReplayFile.close(zip);
                        return byArray2;
                    }
                }
                catch (Throwable throwable2) {
                    ReplayFile.close(zip);
                    throw throwable2;
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static ReplayFile load(File file) throws IOException {
        ZipFile zip = new ZipFile(file);
        try {
            ReplayMeta meta;
            ZipEntry metaEntry = zip.getEntry("meta.json");
            ZipEntry configEntry = zip.getEntry("config.bin");
            if (metaEntry == null || configEntry == null) {
                throw new IOException("not a replay");
            }
            try (InputStream metaIn = zip.getInputStream(metaEntry);){
                meta = ReplayMeta.parse(new String(Blocks.readAll(metaIn), ReplayWriter.UTF8));
            }
            ArrayList<byte[]> config = new ArrayList<byte[]>();
            try (DataInputStream configIn = new DataInputStream(new BufferedInputStream(zip.getInputStream(configEntry)));){
                int count = configIn.readInt();
                for (int i = 0; i < count; ++i) {
                    config.add(Blocks.readFully(configIn, (int)Blocks.readVarint(configIn)));
                }
            }
            ArrayList<String> names = new ArrayList<String>();
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (!name.startsWith("seg/") || !name.endsWith(".bin")) continue;
                names.add(name);
            }
            Collections.sort(names);
            ArrayList<byte[]> blobs = new ArrayList<byte[]>();
            ArrayList<Segment> segments = new ArrayList<Segment>();
            for (String name : names) {
                try (DataInputStream in = new DataInputStream(new BufferedInputStream(zip.getInputStream(zip.getEntry(name)), 65536));){
                    segments.add(ReplayFile.segment(in, blobs));
                }
            }
            ReplayFile replayFile = new ReplayFile(file, meta, Collections.unmodifiableList(config), Collections.unmodifiableList(segments));
            return replayFile;
        }
        finally {
            ReplayFile.close(zip);
        }
    }

    private static Segment segment(DataInputStream in, List<byte[]> blobs) throws IOException {
        long length;
        long at;
        if (in.readInt() != 1297303346) {
            throw new IOException("bad stretch");
        }
        long start = Blocks.readVarint(in);
        long end = Blocks.readVarint(in);
        long fresh = Blocks.readVarint(in);
        for (long i = 0L; i < fresh; ++i) {
            blobs.add(Blocks.readFully(in, (int)Blocks.readVarint(in)));
        }
        long size = Blocks.readVarint(in);
        List<byte[]> snapshot = null;
        if (size > 0L) {
            snapshot = new ArrayList((int)size);
            for (long i = 0L; i < size; ++i) {
                int number = (int)Blocks.readVarint(in);
                if (number < 0 || number >= blobs.size()) {
                    throw new IOException("bad blob " + number);
                }
                snapshot.add(blobs.get(number));
            }
            snapshot = Collections.unmodifiableList(snapshot);
        }
        ArrayList<Long> times = new ArrayList<Long>();
        ArrayList<byte[]> packets = new ArrayList<byte[]>();
        while ((at = Blocks.readVarint(in)) >= 0L && (length = Blocks.readVarint(in)) >= 0L) {
            times.add(at);
            packets.add(Blocks.readFully(in, (int)length));
        }
        long[] timeArray = new long[times.size()];
        for (int i = 0; i < timeArray.length; ++i) {
            timeArray[i] = (Long)times.get(i);
        }
        return new Segment(start, end, snapshot, timeArray, (byte[][])packets.toArray((T[])new byte[0][]));
    }

    private static void close(ZipFile zip) {
        if (zip != null) {
            try {
                zip.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    public int snapshotBefore(long time) {
        int found = 0;
        for (int i = 0; i < this.segments.size(); ++i) {
            if (this.segments.get((int)i).snapshot == null || this.segments.get((int)i).start > time) continue;
            found = i;
        }
        return found;
    }

    public static final class Segment {
        public final long start;
        public final long end;
        public final List<byte[]> snapshot;
        public final long[] times;
        public final byte[][] packets;

        Segment(long start, long end, List<byte[]> snapshot, long[] times, byte[][] packets) {
            this.start = start;
            this.end = end;
            this.snapshot = snapshot;
            this.times = times;
            this.packets = packets;
        }
    }
}

