/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Mov {
    static final int TIMESCALE = 1000;
    public static final int MAX_FRAMES = 1000000;

    private Mov() {
    }

    public static void write(File target, int width, int height, List<Frame> frames) throws IOException {
        Mov.write(target, width, height, frames, null);
    }

    public static void write(File target, int width, int height, List<Frame> frames, List<Sound> sounds) throws IOException {
        Writer writer = new Writer(target, width, height);
        try {
            for (Frame frame : frames) {
                writer.add(frame.jpeg, frame.millis);
            }
            if (sounds != null) {
                for (Sound sound : sounds) {
                    writer.sound(sound);
                }
            }
            writer.finish();
        }
        catch (IOException | RuntimeException failed) {
            writer.abandon();
            throw failed;
        }
    }

    public static int pcm(RandomAccessFile in, Track track, long first, short[] out, int count) throws IOException {
        int take;
        int bytesPerFrame = 2 * track.channels;
        int done = 0;
        Arrays.fill(out, 0, Math.min(out.length, count * track.channels), (short)0);
        byte[] raw = new byte[Math.min(count, 48000) * bytesPerFrame];
        for (long at = Math.max(0L, first); done < count && at < track.frames; done += take, at += (long)take) {
            long chunkEnd;
            int chunk = Arrays.binarySearch(track.chunkFirst, at);
            if (chunk < 0) {
                chunk = -chunk - 2;
            }
            if ((take = (int)Math.min(Math.min((long)(count - done), (chunkEnd = chunk + 1 < track.chunkFirst.length ? track.chunkFirst[chunk + 1] : track.frames) - at), (long)(raw.length / bytesPerFrame))) <= 0) break;
            in.seek(track.chunkOffsets[chunk] + (at - track.chunkFirst[chunk]) * (long)bytesPerFrame);
            in.readFully(raw, 0, take * bytesPerFrame);
            for (int i = 0; i < take * track.channels; ++i) {
                int lo = raw[i * 2] & 0xFF;
                int hi = raw[i * 2 + 1] & 0xFF;
                out[done * track.channels + i] = (short)(track.little ? hi << 8 | lo : lo << 8 | hi);
            }
        }
        return done;
    }

    private static byte[] soundTrak(Written track, int id) throws IOException {
        long last;
        Sound sound = track.sound;
        int bytesPerFrame = 2 * sound.channels;
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        DataOutputStream entry = new DataOutputStream(raw);
        entry.write(new byte[6]);
        entry.writeShort(1);
        entry.writeShort(0);
        entry.writeShort(0);
        entry.writeInt(0);
        entry.writeShort(sound.channels);
        entry.writeShort(16);
        entry.writeShort(0);
        entry.writeShort(0);
        entry.writeInt((int)((long)sound.rate << 16));
        Atoms stbl = new Atoms();
        stbl.atom("stsd", Mov.concat(Mov.ints(0, 1), Mov.atomBytes("sowt", raw.toByteArray())));
        stbl.atom("stts", Mov.ints(0, 1, (int)track.frames, 1));
        ArrayList<int[]> runs = new ArrayList<int[]>();
        for (int i = 0; i < track.chunks.size(); ++i) {
            int frames = (int)track.chunks.get(i)[1];
            if (!runs.isEmpty() && ((int[])runs.get(runs.size() - 1))[1] == frames) continue;
            runs.add(new int[]{i + 1, frames, 1});
        }
        int[] stsc = new int[2 + runs.size() * 3];
        stsc[1] = runs.size();
        for (int i = 0; i < runs.size(); ++i) {
            System.arraycopy(runs.get(i), 0, stsc, 2 + i * 3, 3);
        }
        stbl.atom("stsc", Mov.ints(stsc));
        stbl.atom("stsz", Mov.ints(0, bytesPerFrame, (int)track.frames));
        long l = last = track.chunks.isEmpty() ? 0L : track.chunks.get(track.chunks.size() - 1)[0];
        if (last > 0xFFFFFFFFL) {
            ByteArrayOutputStream wide = new ByteArrayOutputStream();
            DataOutputStream co = new DataOutputStream(wide);
            co.writeInt(0);
            co.writeInt(track.chunks.size());
            for (long[] chunk : track.chunks) {
                co.writeLong(chunk[0]);
            }
            stbl.atom("co64", wide.toByteArray());
        } else {
            int[] stco = new int[2 + track.chunks.size()];
            stco[1] = track.chunks.size();
            for (int i = 0; i < track.chunks.size(); ++i) {
                stco[2 + i] = (int)track.chunks.get(i)[0];
            }
            stbl.atom("stco", Mov.ints(stco));
        }
        Atoms dinf = new Atoms();
        dinf.atom("dref", Mov.concat(Mov.ints(0, 1), Mov.atomBytes("alis", Mov.ints(1))));
        Atoms minf = new Atoms();
        minf.atom("smhd", new byte[8]);
        minf.atom("hdlr", Mov.hdlr("dhlr", "alis"));
        minf.atom("dinf", dinf.bytes());
        minf.atom("stbl", stbl.bytes());
        int millis = (int)Math.min(Integer.MAX_VALUE, track.frames * 1000L / (long)Math.max(1, sound.rate));
        Atoms mdia = new Atoms();
        mdia.atom("mdhd", Mov.ints(0, 0, 0, sound.rate, (int)Math.min(Integer.MAX_VALUE, track.frames), 0));
        mdia.atom("hdlr", Mov.hdlr("mhlr", "soun", sound.kind));
        mdia.atom("minf", minf.bytes());
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        DataOutputStream tkhd = new DataOutputStream(head);
        tkhd.writeInt(15);
        tkhd.writeInt(0);
        tkhd.writeInt(0);
        tkhd.writeInt(id);
        tkhd.writeInt(0);
        tkhd.writeInt(millis);
        tkhd.writeLong(0L);
        tkhd.writeShort(0);
        tkhd.writeShort(0);
        tkhd.writeShort(256);
        tkhd.writeShort(0);
        Mov.matrix(tkhd);
        tkhd.writeInt(0);
        tkhd.writeInt(0);
        Atoms trak = new Atoms();
        trak.atom("tkhd", head.toByteArray());
        trak.atom("mdia", mdia.bytes());
        return Mov.atomBytes("trak", trak.bytes());
    }

    private static void moov(DataOutputStream out, int width, int height, int[] frameSizes, int[] frameMillis, int count, int duration, long firstFrame, List<Written> sounds) throws IOException {
        Atoms stbl = new Atoms();
        stbl.atom("stsd", Mov.stsd(width, height));
        stbl.atom("stts", Mov.stts(frameMillis, count));
        stbl.atom("stsc", Mov.ints(0, 1, 1, count, 1));
        int[] sizes = new int[count + 3];
        sizes[0] = 0;
        sizes[1] = 0;
        sizes[2] = count;
        System.arraycopy(frameSizes, 0, sizes, 3, count);
        stbl.atom("stsz", Mov.ints(sizes));
        stbl.atom("stco", Mov.ints(0, 1, (int)firstFrame));
        Atoms dinf = new Atoms();
        dinf.atom("dref", Mov.concat(Mov.ints(0, 1), Mov.atomBytes("alis", Mov.ints(1))));
        Atoms minf = new Atoms();
        minf.atom("vmhd", new byte[]{0, 0, 0, 1, 0, 64, 0, 0, 0, 0, 0, 0});
        minf.atom("hdlr", Mov.hdlr("dhlr", "alis"));
        minf.atom("dinf", dinf.bytes());
        minf.atom("stbl", stbl.bytes());
        Atoms mdia = new Atoms();
        mdia.atom("mdhd", Mov.ints(0, 0, 0, 1000, duration, 0));
        mdia.atom("hdlr", Mov.hdlr("mhlr", "vide"));
        mdia.atom("minf", minf.bytes());
        Atoms trak = new Atoms();
        trak.atom("tkhd", Mov.tkhd(width, height, duration));
        trak.atom("mdia", mdia.bytes());
        Atoms moov = new Atoms();
        moov.atom("mvhd", Mov.mvhd(duration, 2 + sounds.size()));
        moov.atom("trak", trak.bytes());
        for (int i = 0; i < sounds.size(); ++i) {
            moov.out.write(Mov.soundTrak(sounds.get(i), 2 + i));
        }
        out.write(Mov.atomBytes("moov", moov.bytes()));
    }

    private static byte[] stsd(int width, int height) throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        DataOutputStream entry = new DataOutputStream(raw);
        entry.write(new byte[6]);
        entry.writeShort(1);
        entry.writeShort(0);
        entry.writeShort(0);
        entry.writeBytes("mlda");
        entry.writeInt(0);
        entry.writeInt(512);
        entry.writeShort(width);
        entry.writeShort(height);
        entry.writeInt(0x480000);
        entry.writeInt(0x480000);
        entry.writeInt(0);
        entry.writeShort(1);
        byte[] name = new byte[32];
        byte[] text = "Photo - JPEG".getBytes(StandardCharsets.US_ASCII);
        name[0] = (byte)text.length;
        System.arraycopy(text, 0, name, 1, text.length);
        entry.write(name);
        entry.writeShort(24);
        entry.writeShort(-1);
        return Mov.concat(Mov.ints(0, 1), Mov.atomBytes("jpeg", raw.toByteArray()));
    }

    private static byte[] stts(int[] frameMillis, int count) {
        ArrayList<int[]> runs = new ArrayList<int[]>();
        for (int i = 0; i < count; ++i) {
            int[] last;
            int[] nArray = last = runs.isEmpty() ? null : (int[])runs.get(runs.size() - 1);
            if (last != null && last[1] == frameMillis[i]) {
                last[0] = last[0] + 1;
                continue;
            }
            runs.add(new int[]{1, frameMillis[i]});
        }
        int[] values = new int[2 + runs.size() * 2];
        values[1] = runs.size();
        for (int i = 0; i < runs.size(); ++i) {
            values[2 + i * 2] = ((int[])runs.get(i))[0];
            values[3 + i * 2] = ((int[])runs.get(i))[1];
        }
        return Mov.ints(values);
    }

    private static byte[] hdlr(String type, String subtype) throws IOException {
        return Mov.hdlr(type, subtype, "");
    }

    private static byte[] hdlr(String type, String subtype, String name) throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(raw);
        out.writeInt(0);
        out.writeBytes(type);
        out.writeBytes(subtype);
        out.writeInt(0);
        out.writeInt(0);
        out.writeInt(0);
        byte[] text = name.getBytes(StandardCharsets.US_ASCII);
        out.writeByte(text.length);
        out.write(text);
        return raw.toByteArray();
    }

    private static byte[] tkhd(int width, int height, int duration) throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(raw);
        out.writeInt(15);
        out.writeInt(0);
        out.writeInt(0);
        out.writeInt(1);
        out.writeInt(0);
        out.writeInt(duration);
        out.writeLong(0L);
        out.writeShort(0);
        out.writeShort(0);
        out.writeShort(0);
        out.writeShort(0);
        Mov.matrix(out);
        out.writeInt(width << 16);
        out.writeInt(height << 16);
        return raw.toByteArray();
    }

    private static byte[] mvhd(int duration, int nextTrack) throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(raw);
        out.writeInt(0);
        out.writeInt(0);
        out.writeInt(0);
        out.writeInt(1000);
        out.writeInt(duration);
        out.writeInt(65536);
        out.writeShort(256);
        out.write(new byte[10]);
        Mov.matrix(out);
        out.write(new byte[24]);
        out.writeInt(nextTrack);
        return raw.toByteArray();
    }

    private static void matrix(DataOutputStream out) throws IOException {
        int[] values;
        for (int value : values = new int[]{65536, 0, 0, 0, 65536, 0, 0, 0, 0x40000000}) {
            out.writeInt(value);
        }
    }

    private static byte[] ints(int ... values) {
        byte[] out = new byte[values.length * 4];
        for (int i = 0; i < values.length; ++i) {
            out[i * 4] = (byte)(values[i] >>> 24);
            out[i * 4 + 1] = (byte)(values[i] >>> 16);
            out[i * 4 + 2] = (byte)(values[i] >>> 8);
            out[i * 4 + 3] = (byte)values[i];
        }
        return out;
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    private static byte[] atomBytes(String type, byte[] body) {
        byte[] out = new byte[8 + body.length];
        int size = out.length;
        out[0] = (byte)(size >>> 24);
        out[1] = (byte)(size >>> 16);
        out[2] = (byte)(size >>> 8);
        out[3] = (byte)size;
        byte[] name = type.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(name, 0, out, 4, 4);
        System.arraycopy(body, 0, out, 8, body.length);
        return out;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static Info read(File file) {
        try (RandomAccessFile in = new RandomAccessFile(file, "r");){
            Reader reader = new Reader(in);
            reader.walk(0L, in.length(), 0);
            if (reader.timescale <= 0L) {
                Info info = null;
                return info;
            }
            long duration = reader.duration * 1000L / reader.timescale;
            long[] offsets = null;
            if (reader.jpeg && reader.sizes != null && reader.chunks != null && reader.chunks.length > 0) {
                offsets = new long[reader.sizes.length];
                long at = reader.chunks[0];
                for (int i = 0; i < reader.sizes.length; at += (long)reader.sizes[i], ++i) {
                    offsets[i] = at;
                }
            }
            Info info = new Info(duration, reader.width, reader.height, reader.jpeg, offsets, reader.sizes, reader.frameMillis, reader.tracks);
            return info;
        }
        catch (IOException | RuntimeException unreadable) {
            return null;
        }
    }

    public static byte[] frame(File file, Info info, int index) throws IOException {
        if (info == null || !info.playable() || index < 0 || index >= info.frames()) {
            return null;
        }
        int size = info.sizes[index];
        if (size <= 0 || size > 0x800000) {
            return null;
        }
        byte[] out = new byte[size];
        try (RandomAccessFile in = new RandomAccessFile(file, "r");){
            in.seek(info.offsets[index]);
            in.readFully(out);
        }
        return out;
    }

    public static final class Writer {
        private final File target;
        private final File partial;
        private final RandomAccessFile out;
        private final int width;
        private final int height;
        private int[] sizes = new int[1024];
        private int[] millis = new int[1024];
        private int count;
        private long data;
        private long duration;
        private final List<Sound> sounds = new ArrayList<Sound>();

        public Writer(File target, int width, int height) throws IOException {
            this.target = target;
            this.partial = new File(target.getPath() + ".part");
            this.width = width;
            this.height = height;
            this.out = new RandomAccessFile(this.partial, "rw");
            this.out.setLength(0L);
            this.out.writeInt(20);
            this.out.writeBytes("ftyp");
            this.out.writeBytes("qt  ");
            this.out.writeInt(512);
            this.out.writeBytes("qt  ");
            this.out.writeInt(1);
            this.out.writeBytes("mdat");
            this.out.writeLong(16L);
        }

        public synchronized void add(byte[] jpeg, int frameMillis) throws IOException {
            if (this.count >= 1000000) {
                throw new IOException("clip too long");
            }
            if (this.count == this.sizes.length) {
                this.sizes = Arrays.copyOf(this.sizes, this.count * 2);
                this.millis = Arrays.copyOf(this.millis, this.count * 2);
            }
            this.out.write(jpeg);
            this.sizes[this.count] = jpeg.length;
            this.millis[this.count] = Math.max(1, frameMillis);
            ++this.count;
            this.data += (long)jpeg.length;
            this.duration += (long)Math.max(1, frameMillis);
        }

        public synchronized long millis() {
            return this.duration;
        }

        public synchronized int frames() {
            return this.count;
        }

        public synchronized boolean nearlyFull() {
            return this.count >= 999999;
        }

        public synchronized void sound(Sound sound) {
            if (sound != null && sound.feed != null) {
                this.sounds.add(sound);
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        public synchronized File finish() throws IOException {
            try {
                this.out.seek(36L + this.data);
                long end = 36L + this.data;
                ArrayList<Written> written = new ArrayList<Written>();
                for (Sound sound : this.sounds) {
                    Written track = this.writeSound(sound, end);
                    if (track != null && track.frames > 0L) {
                        written.add(track);
                    }
                    end = this.out.getFilePointer();
                }
                this.out.seek(28L);
                this.out.writeLong(end - 20L);
                this.out.seek(end);
                ByteArrayOutputStream index = new ByteArrayOutputStream();
                Mov.moov(new DataOutputStream(index), this.width, this.height, this.sizes, this.millis, this.count, (int)Math.min(Integer.MAX_VALUE, this.duration), 36L, written);
                this.out.write(index.toByteArray());
                this.out.setLength(end + (long)index.size());
            }
            finally {
                this.out.close();
            }
            if (this.target.exists() && !this.target.delete()) {
                throw new IOException("cannot replace " + this.target);
            }
            if (!this.partial.renameTo(this.target)) {
                this.partial.delete();
                throw new IOException("cannot finish " + this.target);
            }
            return this.target;
        }

        private Written writeSound(Sound sound, long at) throws IOException {
            int perChunk = sound.rate;
            short[] block = new short[perChunk * sound.channels];
            byte[] bytes = new byte[block.length * 2];
            ArrayList<long[]> chunks = new ArrayList<long[]>();
            long frames = 0L;
            long position = at;
            short[] part = new short[block.length];
            boolean over = false;
            while (!over) {
                int filled;
                int got;
                for (filled = 0; filled < perChunk; filled += got) {
                    got = sound.feed.fill(part, perChunk - filled);
                    if (got <= 0) {
                        over = true;
                        break;
                    }
                    got = Math.min(got, perChunk - filled);
                    System.arraycopy(part, 0, block, filled * sound.channels, got * sound.channels);
                }
                if (filled <= 0) break;
                int values = filled * sound.channels;
                for (int i = 0; i < values; ++i) {
                    bytes[i * 2] = (byte)block[i];
                    bytes[i * 2 + 1] = (byte)(block[i] >> 8);
                }
                this.out.write(bytes, 0, values * 2);
                chunks.add(new long[]{position, filled});
                position += (long)values * 2L;
                frames += (long)filled;
                if (filled >= perChunk) continue;
                break;
            }
            return new Written(sound, chunks, frames);
        }

        public synchronized void abandon() {
            try {
                this.out.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            this.partial.delete();
        }
    }

    public static final class Frame {
        final byte[] jpeg;
        final int millis;

        public Frame(byte[] jpeg, int millis) {
            this.jpeg = jpeg;
            this.millis = Math.max(1, millis);
        }
    }

    public static final class Sound {
        public static final String GAME = "game";
        public static final String VOICE = "voice";
        final String kind;
        final int rate;
        final int channels;
        final Feed feed;

        public Sound(String kind, int rate, int channels, Feed feed) {
            this.kind = kind;
            this.rate = rate;
            this.channels = Math.max(1, Math.min(2, channels));
            this.feed = feed;
        }
    }

    public static final class Track {
        public final String kind;
        public final int rate;
        public final int channels;
        public final long frames;
        final boolean little;
        final long[] chunkOffsets;
        final long[] chunkFirst;

        Track(String kind, int rate, int channels, boolean little, long[] chunkOffsets, long[] chunkFirst, long frames) {
            this.kind = kind;
            this.rate = rate;
            this.channels = channels;
            this.little = little;
            this.chunkOffsets = chunkOffsets;
            this.chunkFirst = chunkFirst;
            this.frames = frames;
        }

        public long millis() {
            return this.rate <= 0 ? 0L : this.frames * 1000L / (long)this.rate;
        }
    }

    private static final class Written {
        final Sound sound;
        final List<long[]> chunks;
        final long frames;

        Written(Sound sound, List<long[]> chunks, long frames) {
            this.sound = sound;
            this.chunks = chunks;
            this.frames = frames;
        }
    }

    private static final class Atoms {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        private Atoms() {
        }

        void atom(String type, byte[] body) throws IOException {
            this.out.write(Mov.atomBytes(type, body));
        }

        byte[] bytes() {
            return this.out.toByteArray();
        }
    }

    private static final class Reader {
        final RandomAccessFile in;
        long timescale;
        long duration;
        int width;
        int height;
        boolean jpeg;
        int[] sizes;
        long[] chunks;
        int[] frameMillis;
        long mediaScale;
        boolean video;
        boolean audio;
        String audioKind;
        boolean audioPcm;
        boolean audioLittle;
        int audioChannels;
        int audioRate;
        int[] audioStsc;
        long[] audioChunks;
        long audioFrames;
        final List<Track> tracks = new ArrayList<Track>();

        Reader(RandomAccessFile in) {
            this.in = in;
        }

        void walk(long from, long to, int depth) throws IOException {
            long at = from;
            while (at + 8L <= to && depth < 12) {
                this.in.seek(at);
                long size = (long)this.in.readInt() & 0xFFFFFFFFL;
                String type = Reader.type(this.in.readInt());
                long header = 8L;
                if (size == 1L) {
                    size = this.in.readLong();
                    header = 16L;
                } else if (size == 0L) {
                    size = to - at;
                }
                if (size < header || at + size > to) {
                    return;
                }
                long body = at + header;
                long end = at + size;
                if ("moov".equals(type) || "trak".equals(type) || "mdia".equals(type) || "minf".equals(type) || "stbl".equals(type)) {
                    if ("trak".equals(type)) {
                        this.video = false;
                        this.audio = false;
                        this.audioKind = "";
                        this.audioPcm = false;
                        this.audioStsc = null;
                        this.audioChunks = null;
                        this.audioFrames = 0L;
                    }
                    this.walk(body, end, depth + 1);
                    if ("trak".equals(type) && this.audio) {
                        this.soundTrack();
                    }
                } else if ("mvhd".equals(type)) {
                    int version = this.in.readUnsignedByte();
                    this.in.skipBytes(3);
                    if (version == 1) {
                        this.in.skipBytes(16);
                        this.timescale = (long)this.in.readInt() & 0xFFFFFFFFL;
                        this.duration = this.in.readLong();
                    } else {
                        this.in.skipBytes(8);
                        this.timescale = (long)this.in.readInt() & 0xFFFFFFFFL;
                        this.duration = (long)this.in.readInt() & 0xFFFFFFFFL;
                    }
                } else if ("mdhd".equals(type)) {
                    int version = this.in.readUnsignedByte();
                    this.in.skipBytes(3 + (version == 1 ? 16 : 8));
                    this.mediaScale = (long)this.in.readInt() & 0xFFFFFFFFL;
                } else if ("hdlr".equals(type)) {
                    this.in.skipBytes(8);
                    String handler = Reader.type(this.in.readInt());
                    if ("vide".equals(handler)) {
                        this.video = true;
                    } else if ("soun".equals(handler)) {
                        this.video = false;
                        this.audio = true;
                        if (end - this.in.getFilePointer() > 13L) {
                            this.in.skipBytes(12);
                            int length = this.in.readUnsignedByte();
                            if (length > 0 && length < 32 && this.in.getFilePointer() + (long)length <= end) {
                                byte[] name = new byte[length];
                                this.in.readFully(name);
                                this.audioKind = new String(name, StandardCharsets.US_ASCII);
                            }
                        }
                    } else if ("soun".equals(handler) || "text".equals(handler) || "meta".equals(handler) || "subt".equals(handler) || "sbtl".equals(handler) || "hint".equals(handler)) {
                        this.video = false;
                    }
                } else if ("tkhd".equals(type)) {
                    int version = this.in.readUnsignedByte();
                    this.in.seek(end - 8L);
                    int w = this.in.readInt() >>> 16;
                    int h = this.in.readInt() >>> 16;
                    if (w > 0 && h > 0 && this.width == 0) {
                        this.width = w;
                        this.height = h;
                    }
                } else if (this.audio && "stsd".equals(type)) {
                    this.in.skipBytes(12);
                    String format = Reader.type(this.in.readInt());
                    this.audioPcm = "sowt".equals(format) || "twos".equals(format);
                    this.audioLittle = "sowt".equals(format);
                    this.in.skipBytes(16);
                    this.audioChannels = this.in.readUnsignedShort();
                    int bits = this.in.readUnsignedShort();
                    this.in.skipBytes(4);
                    this.audioRate = this.in.readInt() >>> 16;
                    this.audioPcm &= bits == 16 && this.audioChannels >= 1 && this.audioChannels <= 2 && this.audioRate > 0;
                } else if (this.audio && "stsc".equals(type)) {
                    this.in.skipBytes(4);
                    int runs = this.in.readInt();
                    if (runs < 0 || runs > 100000) {
                        return;
                    }
                    this.audioStsc = new int[runs * 2];
                    for (int i = 0; i < runs; ++i) {
                        this.audioStsc[i * 2] = this.in.readInt();
                        this.audioStsc[i * 2 + 1] = this.in.readInt();
                        this.in.readInt();
                    }
                } else if (this.audio && ("stco".equals(type) || "co64".equals(type))) {
                    this.in.skipBytes(4);
                    int count = this.in.readInt();
                    if (count < 0 || count > 1000000) {
                        return;
                    }
                    this.audioChunks = new long[count];
                    for (int i = 0; i < count; ++i) {
                        this.audioChunks[i] = "co64".equals(type) ? this.in.readLong() : (long)this.in.readInt() & 0xFFFFFFFFL;
                    }
                } else if (this.audio && "stsz".equals(type)) {
                    this.in.skipBytes(4);
                    int fixed = this.in.readInt();
                    long count = (long)this.in.readInt() & 0xFFFFFFFFL;
                    this.audioFrames = fixed > 0 ? count : 0L;
                } else if (this.video && "stsd".equals(type)) {
                    this.in.skipBytes(12);
                    this.jpeg = "jpeg".equals(Reader.type(this.in.readInt()));
                } else if (this.video && "stsz".equals(type)) {
                    this.in.skipBytes(4);
                    int fixed = this.in.readInt();
                    int count = this.in.readInt();
                    if (count < 0 || count > 1000000) {
                        return;
                    }
                    this.sizes = new int[count];
                    for (int i = 0; i < count; ++i) {
                        this.sizes[i] = fixed != 0 ? fixed : this.in.readInt();
                    }
                } else if (this.video && "stco".equals(type)) {
                    this.in.skipBytes(4);
                    int count = this.in.readInt();
                    if (count < 0 || count > 1000000) {
                        return;
                    }
                    this.chunks = new long[count];
                    for (int i = 0; i < count; ++i) {
                        this.chunks[i] = (long)this.in.readInt() & 0xFFFFFFFFL;
                    }
                } else if (this.video && "stts".equals(type)) {
                    this.in.skipBytes(4);
                    int runs = this.in.readInt();
                    int[] out = new int[1024];
                    int filled = 0;
                    for (int i = 0; i < runs && filled < 1000000; ++i) {
                        int count = this.in.readInt();
                        int delta = this.in.readInt();
                        int ms = (int)Math.max(1L, this.mediaScale > 0L ? (long)delta * 1000L / this.mediaScale : (long)delta);
                        for (int k = 0; k < count && filled < 1000000; ++k) {
                            if (filled == out.length) {
                                out = Arrays.copyOf(out, Math.min(1000000, filled * 2));
                            }
                            out[filled++] = ms;
                        }
                    }
                    this.frameMillis = Arrays.copyOf(out, filled);
                }
                at = end;
            }
        }

        private void soundTrack() {
            if (!this.audioPcm || this.audioChunks == null || this.audioStsc == null || this.audioStsc.length == 0) {
                return;
            }
            long[] first = new long[this.audioChunks.length];
            long at = 0L;
            int run = 0;
            for (int c = 0; c < this.audioChunks.length; ++c) {
                while (run + 1 < this.audioStsc.length / 2 && this.audioStsc[(run + 1) * 2] <= c + 1) {
                    ++run;
                }
                first[c] = at;
                at += (long)this.audioStsc[run * 2 + 1];
            }
            long frames = this.audioFrames > 0L ? Math.min(this.audioFrames, at) : at;
            this.tracks.add(new Track(this.audioKind == null || this.audioKind.isEmpty() ? "game" : this.audioKind, this.audioRate, this.audioChannels, this.audioLittle, this.audioChunks, first, frames));
        }

        private static String type(int value) {
            return new String(new byte[]{(byte)(value >>> 24), (byte)(value >>> 16), (byte)(value >>> 8), (byte)value}, StandardCharsets.ISO_8859_1);
        }
    }

    public static final class Info {
        public final long durationMillis;
        public final int width;
        public final int height;
        public final boolean jpeg;
        final long[] offsets;
        final int[] sizes;
        final int[] millis;
        public final List<Track> sounds;

        Info(long durationMillis, int width, int height, boolean jpeg, long[] offsets, int[] sizes, int[] millis) {
            this(durationMillis, width, height, jpeg, offsets, sizes, millis, new ArrayList<Track>());
        }

        Info(long durationMillis, int width, int height, boolean jpeg, long[] offsets, int[] sizes, int[] millis, List<Track> sounds) {
            this.durationMillis = durationMillis;
            this.width = width;
            this.height = height;
            this.jpeg = jpeg;
            this.offsets = offsets;
            this.sizes = sizes;
            this.millis = millis;
            this.sounds = sounds;
        }

        public Track sound(String kind) {
            for (Track track : this.sounds) {
                if (!kind.equals(track.kind)) continue;
                return track;
            }
            return null;
        }

        public boolean playable() {
            return this.jpeg && this.offsets != null && this.offsets.length > 0;
        }

        public int frames() {
            return this.offsets == null ? 0 : this.offsets.length;
        }

        public int frameMillis(int index) {
            return this.millis == null || index >= this.millis.length ? 33 : this.millis[index];
        }
    }

    public static interface Feed {
        public int fill(short[] var1, int var2) throws IOException;
    }
}

