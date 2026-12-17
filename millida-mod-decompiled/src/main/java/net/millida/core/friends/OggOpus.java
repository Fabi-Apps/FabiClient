/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.friends;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class OggOpus {
    public static final int RATE = 48000;
    public static final int MAX_BYTES = 0x400000;
    static final int MAX_PACKET = 8192;
    static final int MAX_PACKETS = 40000;
    static final int PAGE_PACKETS = 50;
    static final int MAX_SEGMENTS = 255;
    static final int FLAG_CONTINUED = 1;
    static final int FLAG_FIRST = 2;
    static final int FLAG_LAST = 4;
    static final String VENDOR = "millida";
    private static final Charset LATIN = Charset.forName("ISO-8859-1");
    private static final int[] CRC = OggOpus.table();

    private OggOpus() {
    }

    public static Stream read(byte[] data) {
        if (data == null || data.length < 27 || data.length > 0x400000) {
            return null;
        }
        ArrayList<byte[]> packets = new ArrayList<byte[]>();
        ByteArrayOutputStream partial = null;
        int at = 0;
        long serial = -1L;
        long expected = 0L;
        long granule = 0L;
        boolean ended = false;
        while (at < data.length) {
            if (ended || data.length - at < 27 || data[at] != 79 || data[at + 1] != 103 || data[at + 2] != 103 || data[at + 3] != 83 || data[at + 4] != 0) {
                return null;
            }
            int flags = data[at + 5] & 0xFF;
            long pageGranule = OggOpus.getLong(data, at + 6);
            long pageSerial = (long)OggOpus.getInt(data, at + 14) & 0xFFFFFFFFL;
            long sequence = (long)OggOpus.getInt(data, at + 18) & 0xFFFFFFFFL;
            int segments = data[at + 26] & 0xFF;
            int bodyAt = at + 27 + segments;
            if (bodyAt > data.length) {
                return null;
            }
            int size = 0;
            for (int i = 0; i < segments; ++i) {
                size += data[at + 27 + i] & 0xFF;
            }
            int end = bodyAt + size;
            if (end > data.length || !OggOpus.checksumMatches(data, at, end)) {
                return null;
            }
            boolean first = serial < 0L;
            if (first != ((flags & 2) != 0) || !first && pageSerial != serial || sequence != expected) {
                return null;
            }
            if ((flags & 1) != 0 != (partial != null)) {
                return null;
            }
            serial = pageSerial;
            expected = sequence + 1L;
            int read = bodyAt;
            for (int i = 0; i < segments; ++i) {
                int lace = data[at + 27 + i] & 0xFF;
                if (partial == null) {
                    partial = new ByteArrayOutputStream();
                }
                partial.write(data, read, lace);
                read += lace;
                if (partial.size() > 8192) {
                    return null;
                }
                if (lace >= 255) continue;
                if (packets.size() >= 40002) {
                    return null;
                }
                packets.add(partial.toByteArray());
                partial = null;
            }
            if (pageGranule != -1L) {
                if (pageGranule < granule) {
                    return null;
                }
                granule = pageGranule;
            }
            ended = (flags & 4) != 0;
            at = end;
        }
        if (partial != null || packets.size() < 3) {
            return null;
        }
        byte[] head = (byte[])packets.get(0);
        if (head.length < 19 || !"OpusHead".equals(new String(head, 0, 8, LATIN)) || (head[8] & 0xF0) != 0 || head[18] != 0) {
            return null;
        }
        int channels = head[9] & 0xFF;
        if (channels < 1 || channels > 2) {
            return null;
        }
        byte[] tags = (byte[])packets.get(1);
        if (tags.length < 8 || !"OpusTags".equals(new String(tags, 0, 8, LATIN))) {
            return null;
        }
        int preSkip = head[10] & 0xFF | (head[11] & 0xFF) << 8;
        if (granule <= (long)preSkip) {
            return null;
        }
        return new Stream(channels, preSkip, Collections.unmodifiableList(new ArrayList(packets.subList(2, packets.size()))), granule);
    }

    static byte[] head(int channels, int preSkip) {
        byte[] head = new byte[19];
        System.arraycopy("OpusHead".getBytes(LATIN), 0, head, 0, 8);
        head[8] = 1;
        head[9] = (byte)channels;
        head[10] = (byte)preSkip;
        head[11] = (byte)(preSkip >>> 8);
        OggOpus.putInt(head, 12, 48000);
        return head;
    }

    static byte[] tags() {
        byte[] vendor = VENDOR.getBytes(LATIN);
        byte[] tags = new byte[12 + vendor.length + 4];
        System.arraycopy("OpusTags".getBytes(LATIN), 0, tags, 0, 8);
        OggOpus.putInt(tags, 8, vendor.length);
        System.arraycopy(vendor, 0, tags, 12, vendor.length);
        return tags;
    }

    private static boolean checksumMatches(byte[] data, int from, int to) {
        int stored = OggOpus.getInt(data, from + 22);
        byte[] page = new byte[to - from];
        System.arraycopy(data, from, page, 0, page.length);
        OggOpus.putInt(page, 22, 0);
        return OggOpus.crc(page, 0, page.length) == stored;
    }

    static int crc(byte[] data, int offset, int length) {
        int crc = 0;
        for (int i = offset; i < offset + length; ++i) {
            crc = crc << 8 ^ CRC[(crc >>> 24 ^ data[i]) & 0xFF];
        }
        return crc;
    }

    private static int[] table() {
        int[] table = new int[256];
        for (int i = 0; i < 256; ++i) {
            int r = i << 24;
            for (int k = 0; k < 8; ++k) {
                r = (r & Integer.MIN_VALUE) != 0 ? r << 1 ^ 0x4C11DB7 : r << 1;
            }
            table[i] = r;
        }
        return table;
    }

    private static void putInt(byte[] target, int at, int value) {
        target[at] = (byte)value;
        target[at + 1] = (byte)(value >>> 8);
        target[at + 2] = (byte)(value >>> 16);
        target[at + 3] = (byte)(value >>> 24);
    }

    private static void putLong(byte[] target, int at, long value) {
        OggOpus.putInt(target, at, (int)value);
        OggOpus.putInt(target, at + 4, (int)(value >>> 32));
    }

    private static int getInt(byte[] source, int at) {
        return source[at] & 0xFF | (source[at + 1] & 0xFF) << 8 | (source[at + 2] & 0xFF) << 16 | (source[at + 3] & 0xFF) << 24;
    }

    private static long getLong(byte[] source, int at) {
        return (long)OggOpus.getInt(source, at) & 0xFFFFFFFFL | (long)OggOpus.getInt(source, at + 4) << 32;
    }

    public static final class Stream {
        public final int channels;
        public final int preSkip;
        public final List<byte[]> packets;
        public final long granule;

        Stream(int channels, int preSkip, List<byte[]> packets, long granule) {
            this.channels = channels;
            this.preSkip = preSkip;
            this.packets = packets;
            this.granule = granule;
        }

        public long samples() {
            return Math.max(0L, this.granule - (long)this.preSkip);
        }

        public long durationMillis() {
            return this.samples() * 1000L / 48000L;
        }
    }

    public static final class Writer {
        private final int serial;
        private final int preSkip;
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();
        private final List<byte[]> pending = new ArrayList<byte[]>();
        private int pendingSegments;
        private int sequence;
        private long samples;
        private int audioPackets;

        public Writer(int serial, int preSkip) {
            this.serial = serial;
            this.preSkip = Math.max(0, Math.min(65535, preSkip));
            this.page(2, 0L, Collections.singletonList(OggOpus.head(1, this.preSkip)));
            this.page(0, 0L, Collections.singletonList(OggOpus.tags()));
        }

        public void add(byte[] packet, int packetSamples) {
            if (packet == null || packet.length == 0 || packet.length > 8192) {
                throw new IllegalArgumentException("opus packet of " + (packet == null ? -1 : packet.length));
            }
            int segments = packet.length / 255 + 1;
            if (!(this.pending.isEmpty() || this.pending.size() < 50 && this.pendingSegments + segments <= 255)) {
                this.flush(0);
            }
            this.pending.add(packet);
            this.pendingSegments += segments;
            this.samples += (long)Math.max(0, packetSamples);
            ++this.audioPackets;
        }

        public int packets() {
            return this.audioPackets;
        }

        public byte[] finish() {
            if (this.audioPackets == 0) {
                return null;
            }
            this.flush(4);
            return this.out.toByteArray();
        }

        private void flush(int flags) {
            this.page(flags, this.samples, this.pending);
            this.pending.clear();
            this.pendingSegments = 0;
        }

        private void page(int flags, long granule, List<byte[]> packets) {
            int segments = 0;
            int size = 0;
            for (byte[] packet : packets) {
                segments += packet.length / 255 + 1;
                size += packet.length;
            }
            byte[] page = new byte[27 + segments + size];
            page[0] = 79;
            page[1] = 103;
            page[2] = 103;
            page[3] = 83;
            page[5] = (byte)flags;
            OggOpus.putLong(page, 6, granule);
            OggOpus.putInt(page, 14, this.serial);
            OggOpus.putInt(page, 18, this.sequence++);
            page[26] = (byte)segments;
            int lace = 27;
            int body = 27 + segments;
            for (byte[] packet : packets) {
                int left;
                for (left = packet.length; left >= 255; left -= 255) {
                    page[lace++] = -1;
                }
                page[lace++] = (byte)left;
                System.arraycopy(packet, 0, page, body, packet.length);
                body += packet.length;
            }
            OggOpus.putInt(page, 22, OggOpus.crc(page, 0, page.length));
            this.out.write(page, 0, page.length);
        }
    }
}

