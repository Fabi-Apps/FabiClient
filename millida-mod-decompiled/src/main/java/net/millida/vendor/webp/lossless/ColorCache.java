/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.webp.lossless;

import net.millida.vendor.webp.Validate;

final class ColorCache {
    private final int[] colors;
    private final int hashShift;
    private static final long K_HASH_MUL = 506832829L;

    private static int hashPix(int argb, int shift) {
        return (int)(((long)argb * 506832829L & 0xFFFFFFFFL) >> shift);
    }

    ColorCache(int hashBits) {
        Validate.isTrue(hashBits > 0, "hasBits must > 0");
        int hashSize = 1 << hashBits;
        this.colors = new int[hashSize];
        this.hashShift = 32 - hashBits;
    }

    int lookup(int key) {
        return this.colors[key];
    }

    void set(int key, int argb) {
        this.colors[key] = argb;
    }

    void insert(int argb) {
        this.colors[this.index((int)argb)] = argb;
    }

    int index(int argb) {
        return ColorCache.hashPix(argb, this.hashShift);
    }

    int contains(int argb) {
        int key = this.index(argb);
        return this.colors[key] == argb ? key : -1;
    }
}

