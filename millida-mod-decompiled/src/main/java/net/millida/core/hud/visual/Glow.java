/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class Glow {
    public static final int STRIDE = 9;
    static final float EMPTY = 1.0E-4f;

    private Glow() {
    }

    public static int[] straight(int[] premultiplied) {
        int[] out = new int[premultiplied.length];
        for (int i = 0; i < premultiplied.length; ++i) {
            out[i] = premultiplied[i] & 0xFF000000 | 0xFFFFFF;
        }
        return out;
    }

    public static void translucent(float[] source, int quads, float[] target) {
        int floats = quads * 4 * 9;
        for (int at = 0; at < floats; at += 9) {
            System.arraycopy(source, at, target, at, 5);
            float r = source[at + 5];
            float g = source[at + 6];
            float b = source[at + 7];
            float peak = Math.max(r, Math.max(g, b));
            if (peak <= 1.0E-4f) {
                target[at + 5] = 0.0f;
                target[at + 6] = 0.0f;
                target[at + 7] = 0.0f;
                target[at + 8] = 0.0f;
                continue;
            }
            float alpha = Math.min(1.0f, peak);
            target[at + 5] = Math.min(1.0f, r / peak);
            target[at + 6] = Math.min(1.0f, g / peak);
            target[at + 7] = Math.min(1.0f, b / peak);
            target[at + 8] = alpha;
        }
    }
}

