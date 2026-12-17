/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.io.ByteArrayOutputStream;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public final class Packed {
    static final byte[] MAGIC = new byte[]{-1, 77, 76, 90};

    private Packed() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static byte[] pack(byte[] raw) {
        if (raw == null || raw.length < 256) {
            return raw;
        }
        Deflater deflater = new Deflater(1);
        try {
            deflater.setInput(raw);
            deflater.finish();
            ByteArrayOutputStream out = new ByteArrayOutputStream(raw.length / 4 + 16);
            out.write(MAGIC, 0, MAGIC.length);
            Packed.writeInt(out, raw.length);
            byte[] buffer = new byte[16384];
            while (!deflater.finished()) {
                int n = deflater.deflate(buffer);
                out.write(buffer, 0, n);
            }
            byte[] packed = out.toByteArray();
            byte[] byArray = packed.length < raw.length ? packed : raw;
            return byArray;
        }
        finally {
            deflater.end();
        }
    }

    public static boolean packed(byte[] data) {
        if (data == null || data.length < MAGIC.length + 4) {
            return false;
        }
        for (int i = 0; i < MAGIC.length; ++i) {
            if (data[i] == MAGIC[i]) continue;
            return false;
        }
        return true;
    }

    public static byte[] unpack(byte[] data) {
        if (!Packed.packed(data)) {
            return data;
        }
        int at = MAGIC.length;
        int length = (data[at] & 0xFF) << 24 | (data[at + 1] & 0xFF) << 16 | (data[at + 2] & 0xFF) << 8 | data[at + 3] & 0xFF;
        Inflater inflater = new Inflater();
        try {
            int filled;
            int n;
            inflater.setInput(data, at + 4, data.length - at - 4);
            byte[] raw = new byte[length];
            for (filled = 0; !(filled >= length || inflater.finished() || (n = inflater.inflate(raw, filled, length - filled)) == 0 && (inflater.needsInput() || inflater.needsDictionary())); filled += n) {
            }
            if (filled != length) {
                throw new IllegalStateException("broken packed packet");
            }
            byte[] byArray = raw;
            return byArray;
        }
        catch (DataFormatException broken) {
            throw new IllegalStateException("broken packed packet", broken);
        }
        finally {
            inflater.end();
        }
    }

    private static void writeInt(ByteArrayOutputStream out, int value) {
        out.write(value >>> 24);
        out.write(value >>> 16);
        out.write(value >>> 8);
        out.write(value);
    }
}

