/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.nio.charset.Charset;

public final class Base64Png {
    public static final int MAX_BYTES = 0x400000;
    private static final String PREFIX = "data:image/png;base64,";
    private static final byte[] MAGIC = new byte[]{-119, 80, 78, 71, 13, 10, 26, 10};
    private static final int[] TABLE = new int[128];

    private Base64Png() {
    }

    public static byte[] decode(String source) {
        if (source == null) {
            return null;
        }
        String trimmed = source.trim();
        if (!trimmed.startsWith(PREFIX)) {
            return null;
        }
        byte[] data = Base64Png.decodeBase64(trimmed.substring(PREFIX.length()));
        return (byte[])(Base64Png.isPng(data) ? data : null);
    }

    static boolean isPng(byte[] data) {
        if (data == null || data.length < MAGIC.length) {
            return false;
        }
        for (int i = 0; i < MAGIC.length; ++i) {
            if (data[i] == MAGIC[i]) continue;
            return false;
        }
        return true;
    }

    static byte[] decodeBase64(String text) {
        byte[] raw = text.getBytes(Charset.forName("US-ASCII"));
        byte[] out = new byte[raw.length / 4 * 3 + 3];
        int written = 0;
        int buffer = 0;
        int bits = 0;
        for (byte symbol : raw) {
            int value;
            if (symbol == 61) break;
            int n = value = symbol >= 0 && symbol < TABLE.length ? TABLE[symbol] : -1;
            if (value < 0) continue;
            buffer = buffer << 6 | value;
            if ((bits += 6) < 8) continue;
            bits -= 8;
            if (written >= out.length || written >= 0x400000) {
                return null;
            }
            out[written] = (byte)(buffer >> bits & 0xFF);
            ++written;
        }
        byte[] exact = new byte[written];
        System.arraycopy(out, 0, exact, 0, written);
        return exact;
    }

    static {
        for (int i = 0; i < TABLE.length; ++i) {
            Base64Png.TABLE[i] = -1;
        }
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        for (int i = 0; i < alphabet.length(); ++i) {
            Base64Png.TABLE[alphabet.charAt((int)i)] = i;
        }
    }
}

