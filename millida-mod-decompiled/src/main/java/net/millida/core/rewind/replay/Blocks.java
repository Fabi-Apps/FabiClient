/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

final class Blocks {
    static final int BLOCK = 65536;
    private final List<byte[]> sealed = new ArrayList<byte[]>();
    private byte[] open = new byte[65536];
    private int position;
    private long size;

    Blocks() {
    }

    void write(byte[] data) {
        int n;
        int offset = 0;
        for (int left = data.length; left > 0; left -= n) {
            if (this.position == this.open.length) {
                this.sealed.add(this.open);
                this.open = new byte[65536];
                this.position = 0;
            }
            n = Math.min(left, this.open.length - this.position);
            System.arraycopy(data, offset, this.open, this.position, n);
            this.position += n;
            offset += n;
        }
        this.size += (long)data.length;
    }

    void varint(long value) {
        byte[] out = new byte[10];
        int n = 0;
        long rest = value;
        while ((rest & 0xFFFFFFFFFFFFFF80L) != 0L) {
            out[n++] = (byte)(rest & 0x7FL | 0x80L);
            rest >>>= 7;
        }
        out[n++] = (byte)rest;
        byte[] exact = new byte[n];
        System.arraycopy(out, 0, exact, 0, n);
        this.write(exact);
    }

    long size() {
        return this.size;
    }

    void copyTo(OutputStream out) throws IOException {
        for (byte[] block : this.sealed) {
            out.write(block);
        }
        out.write(this.open, 0, this.position);
    }

    Blocks freeze() {
        Blocks copy = new Blocks();
        copy.sealed.addAll(this.sealed);
        byte[] last = new byte[this.position];
        System.arraycopy(this.open, 0, last, 0, this.position);
        copy.sealed.add(last);
        copy.open = new byte[0];
        copy.position = 0;
        copy.size = this.size;
        return copy;
    }

    static void varint(OutputStream out, long value) throws IOException {
        long rest = value;
        while ((rest & 0xFFFFFFFFFFFFFF80L) != 0L) {
            out.write((int)(rest & 0x7FL | 0x80L));
            rest >>>= 7;
        }
        out.write((int)rest);
    }

    static long readVarint(InputStream in) throws IOException {
        long value = 0L;
        int shift = 0;
        do {
            int b;
            if ((b = in.read()) < 0) {
                if (shift == 0) {
                    return -1L;
                }
                throw new EOFException("cut number");
            }
            value |= (long)(b & 0x7F) << shift;
            if ((b & 0x80) != 0) continue;
            return value;
        } while ((shift += 7) <= 63);
        throw new IOException("number too long");
    }

    static byte[] readFully(InputStream in, int length) throws IOException {
        int n;
        if (length < 0 || length > 0x4000000) {
            throw new IOException("bad length " + length);
        }
        byte[] out = new byte[length];
        for (int at = 0; at < length; at += n) {
            n = in.read(out, at, length - at);
            if (n >= 0) continue;
            throw new EOFException("cut record");
        }
        return out;
    }

    static byte[] readAll(InputStream in) throws IOException {
        int n;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16384];
        while ((n = in.read(buffer)) > 0) {
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }
}

