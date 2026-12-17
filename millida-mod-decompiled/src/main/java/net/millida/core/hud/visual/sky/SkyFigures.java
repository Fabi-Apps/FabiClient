/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import java.util.Locale;
import java.util.Random;

public final class SkyFigures {
    public static final int MAX_FIGURES = 12;
    public static final int MAX_POINTS = 8;
    public static final int MAX_EDGES = 10;
    static final float UNIT = 0.065f;
    static final float FRIEND_LOW = 0.42f;
    static final float FRIEND_HIGH = 1.15f;
    static final float FRIEND_STEP = 1.1f;
    private static final float[][] CLASSIC_POINTS = new float[][]{{0.0f, 0.0f, 1.0f, 0.3f, 1.9f, 0.35f, 2.8f, 0.2f, 3.0f, -0.7f, 4.1f, -0.9f, 4.3f, 0.1f}, {0.0f, 0.0f, 1.0f, -0.8f, 2.0f, 0.0f, 3.0f, -0.9f, 4.0f, 0.1f}, {0.0f, 2.0f, 2.0f, 1.8f, 0.7f, 0.0f, 1.0f, 0.1f, 1.3f, 0.2f, 0.2f, -1.8f, 2.2f, -1.6f}, {0.0f, 2.0f, 0.0f, 0.0f, 0.0f, -2.2f, -1.6f, 0.3f, 1.6f, -0.2f}, {0.0f, 1.0f, 0.4f, 0.0f, 0.9f, 0.1f, 0.6f, -0.9f, 1.1f, -0.8f}};
    private static final int[][] CLASSIC_EDGES = new int[][]{{0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 3}, {0, 1, 1, 2, 2, 3, 3, 4}, {0, 1, 0, 2, 2, 3, 3, 4, 4, 1, 2, 5, 4, 6}, {0, 1, 1, 2, 3, 1, 1, 4}, {0, 1, 1, 2, 1, 3, 2, 4, 3, 4}};
    private static final float[][] CLASSIC_PLACE = new float[][]{{0.6f, 1.05f, 1.2f}, {2.7f, 0.95f, 1.0f}, {4.3f, 0.5f, 1.1f}, {1.6f, 1.25f, 1.0f}, {5.5f, 0.75f, 0.9f}};
    final float[] x = new float[96];
    final float[] y = new float[96];
    final float[] z = new float[96];
    final int[] points = new int[12];
    final int[] edges = new int[240];
    final int[] edgeCount = new int[12];
    final float[] shine = new float[12];
    final boolean[] accent = new boolean[12];
    final long[] flashAt = new long[12];
    final String[] owner = new String[12];
    private final float[] local = new float[16];
    private int count;

    public void clear() {
        this.count = 0;
    }

    public int count() {
        return this.count;
    }

    public void classic() {
        for (int i = 0; i < CLASSIC_POINTS.length && this.count < 12; ++i) {
            float[] place = CLASSIC_PLACE[i];
            this.add(null, CLASSIC_POINTS[i], CLASSIC_POINTS[i].length / 2, CLASSIC_EDGES[i], place[0], place[1], place[2], 0.8f, false);
        }
    }

    public boolean friend(String id, String nickname, boolean bright) {
        if (this.count >= 12 || nickname == null || nickname.isEmpty()) {
            return false;
        }
        Random random = new Random(SkyFigures.seed(nickname));
        int shown = 4 + Math.min(4, nickname.length() / 3);
        float heading = random.nextFloat() * ((float)Math.PI * 2);
        float px = 0.0f;
        float py = 0.0f;
        for (int p = 0; p < shown; ++p) {
            this.local[p * 2] = px;
            this.local[p * 2 + 1] = py;
            float step = 1.1f * (0.6f + 0.8f * random.nextFloat());
            px += (float)Math.cos(heading += (random.nextFloat() - 0.5f) * 2.2f) * step;
            py += (float)Math.sin(heading) * step;
        }
        int[] links = new int[(shown - 1) * 2 + 2];
        int linked = 0;
        int p = 1;
        while (p < shown) {
            links[linked++] = p - 1;
            links[linked++] = p++;
        }
        if (shown > 4) {
            links[linked++] = shown - 1;
            links[linked++] = 1 + random.nextInt(shown - 3);
        }
        int[] used = new int[linked];
        System.arraycopy(links, 0, used, 0, linked);
        float around = random.nextFloat() * ((float)Math.PI * 2);
        float elevation = 0.42f + 0.73f * random.nextFloat();
        this.add(id, this.local, shown, used, around, elevation, 0.9f, bright ? 1.0f : 0.45f, bright);
        return true;
    }

    public void flash(String id, long wall) {
        for (int i = 0; i < this.count; ++i) {
            if (id == null || !id.equals(this.owner[i])) continue;
            this.flashAt[i] = wall;
        }
    }

    public boolean center(String id, float[] out) {
        for (int i = 0; i < this.count; ++i) {
            if (id == null || !id.equals(this.owner[i]) || this.points[i] <= 0) continue;
            float sx = 0.0f;
            float sy = 0.0f;
            float sz = 0.0f;
            for (int p = 0; p < this.points[i]; ++p) {
                int at = i * 8 + p;
                sx += this.x[at];
                sy += this.y[at];
                sz += this.z[at];
            }
            float length = (float)Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (length < 1.0E-4f) {
                return false;
            }
            out[0] = sx / length;
            out[1] = sy / length;
            out[2] = sz / length;
            return true;
        }
        return false;
    }

    static long seed(String nickname) {
        long hash = 1125899906842597L;
        String lower = nickname.toLowerCase(Locale.ROOT);
        for (int i = 0; i < lower.length(); ++i) {
            hash = 31L * hash + (long)lower.charAt(i);
        }
        return hash;
    }

    private void add(String id, float[] flat, int shown, int[] links, float around, float elevation, float scale, float bright, boolean highlighted) {
        int figure = this.count;
        float cx = 0.0f;
        float cy = 0.0f;
        for (int p = 0; p < shown; ++p) {
            cx += flat[p * 2];
            cy += flat[p * 2 + 1];
        }
        cx /= (float)shown;
        cy /= (float)shown;
        float ring = (float)Math.cos(elevation);
        float centerX = ring * (float)Math.cos(around);
        float centerY = (float)Math.sin(elevation);
        float centerZ = ring * (float)Math.sin(around);
        float eastX = -((float)Math.sin(around));
        float eastZ = (float)Math.cos(around);
        float northX = -((float)Math.sin(elevation)) * (float)Math.cos(around);
        float northY = ring;
        float northZ = -((float)Math.sin(elevation)) * (float)Math.sin(around);
        for (int p = 0; p < shown && p < 8; ++p) {
            float u = (flat[p * 2] - cx) * 0.065f * scale;
            float v = (flat[p * 2 + 1] - cy) * 0.065f * scale;
            float px = centerX + eastX * u + northX * v;
            float py = centerY + northY * v;
            float pz = centerZ + eastZ * u + northZ * v;
            float length = (float)Math.sqrt(px * px + py * py + pz * pz);
            int at = figure * 8 + p;
            this.x[at] = px / length;
            this.y[at] = py / length;
            this.z[at] = pz / length;
        }
        this.points[figure] = Math.min(shown, 8);
        int pairs = Math.min(10, links.length / 2);
        for (int e = 0; e < pairs; ++e) {
            this.edges[(figure * 10 + e) * 2] = links[e * 2];
            this.edges[(figure * 10 + e) * 2 + 1] = links[e * 2 + 1];
        }
        this.edgeCount[figure] = pairs;
        this.shine[figure] = bright;
        this.accent[figure] = highlighted;
        this.flashAt[figure] = -4611686018427387904L;
        this.owner[figure] = id;
        ++this.count;
    }
}

