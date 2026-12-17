/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.wire;

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.UUID;

public final class VoiceBuffer {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private byte[] data;
    private int writeIndex;
    private int readIndex;
    private final int limit;

    public VoiceBuffer() {
        this.data = new byte[64];
        this.limit = Integer.MAX_VALUE;
    }

    public VoiceBuffer(byte[] source) {
        this(source, 0, source.length);
    }

    public VoiceBuffer(byte[] source, int offset, int length) {
        if (offset < 0 || length < 0 || offset + length > source.length) {
            throw new Malformed("slice outside of the source");
        }
        this.data = source;
        this.readIndex = offset;
        this.writeIndex = offset + length;
        this.limit = offset + length;
    }

    public int readable() {
        return this.writeIndex - this.readIndex;
    }

    public byte[] toBytes() {
        return Arrays.copyOfRange(this.data, this.readIndex, this.writeIndex);
    }

    private void ensure(int extra) {
        if (this.limit != Integer.MAX_VALUE) {
            throw new Malformed("buffer is read-only");
        }
        if (this.writeIndex + extra > this.data.length) {
            this.data = Arrays.copyOf(this.data, Math.max(this.data.length * 2, this.writeIndex + extra));
        }
    }

    private void need(int bytes) {
        if (bytes < 0 || this.readable() < bytes) {
            throw new Malformed("unexpected end of packet");
        }
    }

    public VoiceBuffer writeByte(int value) {
        this.ensure(1);
        this.data[this.writeIndex++] = (byte)value;
        return this;
    }

    public VoiceBuffer writeBoolean(boolean value) {
        return this.writeByte(value ? 1 : 0);
    }

    public VoiceBuffer writeInt(int value) {
        this.ensure(4);
        this.data[this.writeIndex++] = (byte)(value >>> 24);
        this.data[this.writeIndex++] = (byte)(value >>> 16);
        this.data[this.writeIndex++] = (byte)(value >>> 8);
        this.data[this.writeIndex++] = (byte)value;
        return this;
    }

    public VoiceBuffer writeLong(long value) {
        this.writeInt((int)(value >>> 32));
        return this.writeInt((int)value);
    }

    public VoiceBuffer writeFloat(float value) {
        return this.writeInt(Float.floatToIntBits(value));
    }

    public VoiceBuffer writeDouble(double value) {
        return this.writeLong(Double.doubleToLongBits(value));
    }

    public VoiceBuffer writeVarInt(int value) {
        int rest = value;
        while ((rest & 0xFFFFFF80) != 0) {
            this.writeByte(rest & 0x7F | 0x80);
            rest >>>= 7;
        }
        return this.writeByte(rest);
    }

    public VoiceBuffer writeUuid(UUID value) {
        this.writeLong(value.getMostSignificantBits());
        return this.writeLong(value.getLeastSignificantBits());
    }

    public VoiceBuffer writeBytes(byte[] raw) {
        this.ensure(raw.length);
        System.arraycopy(raw, 0, this.data, this.writeIndex, raw.length);
        this.writeIndex += raw.length;
        return this;
    }

    public VoiceBuffer writeByteArray(byte[] raw) {
        this.writeVarInt(raw.length);
        return this.writeBytes(raw);
    }

    public VoiceBuffer writeUtf(String value, int maxChars) {
        if (value.length() > maxChars) {
            throw new Malformed("string longer than " + maxChars);
        }
        return this.writeByteArray(value.getBytes(UTF8));
    }

    public byte readByte() {
        this.need(1);
        return this.data[this.readIndex++];
    }

    public int readUnsignedByte() {
        return this.readByte() & 0xFF;
    }

    public boolean readBoolean() {
        return this.readByte() != 0;
    }

    public int readInt() {
        this.need(4);
        int value = (this.data[this.readIndex] & 0xFF) << 24 | (this.data[this.readIndex + 1] & 0xFF) << 16 | (this.data[this.readIndex + 2] & 0xFF) << 8 | this.data[this.readIndex + 3] & 0xFF;
        this.readIndex += 4;
        return value;
    }

    public long readLong() {
        long high = (long)this.readInt() & 0xFFFFFFFFL;
        long low = (long)this.readInt() & 0xFFFFFFFFL;
        return high << 32 | low;
    }

    public float readFloat() {
        return Float.intBitsToFloat(this.readInt());
    }

    public double readDouble() {
        return Double.longBitsToDouble(this.readLong());
    }

    public int readVarInt() {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            int part = this.readUnsignedByte();
            value |= (part & 0x7F) << shift;
            if ((part & 0x80) != 0) continue;
            return value;
        }
        throw new Malformed("varint longer than 5 bytes");
    }

    public UUID readUuid() {
        long most = this.readLong();
        return new UUID(most, this.readLong());
    }

    public byte[] readBytes(int length) {
        this.need(length);
        byte[] out = Arrays.copyOfRange(this.data, this.readIndex, this.readIndex + length);
        this.readIndex += length;
        return out;
    }

    public byte[] readByteArray(int maxLength) {
        int length = this.readVarInt();
        if (length < 0 || length > maxLength) {
            throw new Malformed("byte array of " + length + " exceeds " + maxLength);
        }
        return this.readBytes(length);
    }

    public String readUtf(int maxChars) {
        int length = this.readVarInt();
        if (length < 0 || length > maxChars * 3) {
            throw new Malformed("string of " + length + " bytes exceeds " + maxChars + " chars");
        }
        String value = new String(this.readBytes(length), UTF8);
        if (value.length() > maxChars) {
            throw new Malformed("string longer than " + maxChars);
        }
        return value;
    }

    public static final class Malformed
    extends RuntimeException {
        public Malformed(String message) {
            super(message);
        }
    }
}

