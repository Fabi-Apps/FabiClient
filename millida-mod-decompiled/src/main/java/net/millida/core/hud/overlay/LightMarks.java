/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

import java.util.Arrays;
import net.millida.core.hud.overlay.LightLook;
import net.millida.core.hud.overlay.LightProbe;
import net.millida.core.hud.overlay.MarkMesh;

final class LightMarks {
    static final int MAX_RADIUS = 16;
    static final int MAX_MARKS = 600;
    static final long SCAN_MILLIS = 300L;
    static final int ABOVE = 3;
    static final int BELOW = 6;
    static final float LIFT = 0.02f;
    static final float CROSS_HALF = 0.3f;
    static final float NUMBER_HALF = 0.36f;
    static final float FADE = 2.0f;
    static final float STRENGTH = 0.9f;
    private static final int[][] RING = LightMarks.ring();
    private final int[] xs = new int[600];
    private final int[] ys = new int[600];
    private final int[] zs = new int[600];
    private final byte[] levels = new byte[600];
    private int count;
    private long scannedAt = Long.MIN_VALUE;

    LightMarks() {
    }

    void reset() {
        this.count = 0;
        this.scannedAt = Long.MIN_VALUE;
    }

    int count() {
        return this.count;
    }

    int level(int mark) {
        return this.levels[mark];
    }

    void build(MarkMesh mesh, LightLook look, double cameraX, double cameraY, double cameraZ, float yaw, double playerX, double playerY, double playerZ, long now, LightProbe probe) {
        if (this.scannedAt == Long.MIN_VALUE || now - this.scannedAt >= 300L || now < this.scannedAt) {
            this.scan(look, LightMarks.floor(playerX), LightMarks.floor(playerY), LightMarks.floor(playerZ), probe);
            this.scannedAt = now;
        }
        int quarter = LightMarks.quarter(yaw);
        float half = look.numbers ? 0.36f : 0.3f;
        for (int i = 0; i < this.count; ++i) {
            int cell;
            int level = this.levels[i];
            int color = LightMarks.color(look, level);
            double dx = (double)this.xs[i] + 0.5 - playerX;
            double dz = (double)this.zs[i] + 0.5 - playerZ;
            float alpha = LightMarks.fade(look.radius, (float)Math.sqrt(dx * dx + dz * dz));
            if (color == 0 || alpha <= 0.0f) continue;
            int n = cell = look.numbers ? level : 17;
            if (mesh.flat((float)((double)this.xs[i] + 0.5 - cameraX), (float)((double)((float)this.ys[i] + 0.02f) - cameraY), (float)((double)this.zs[i] + 0.5 - cameraZ), half, quarter, cell, color, alpha * 0.9f)) continue;
            return;
        }
    }

    void scan(LightLook look, int centerX, int centerY, int centerZ, LightProbe probe) {
        this.count = 0;
        int radius = Math.max(1, Math.min(16, look.radius));
        int reach = radius * radius;
        for (int i = 0; i < RING.length && this.count < 600; ++i) {
            int dx = RING[i][0];
            int dz = RING[i][1];
            if (dx * dx + dz * dz > reach) {
                return;
            }
            for (int y = centerY + 3; y >= centerY - 6 && this.count < 600; --y) {
                int level = probe.light(centerX + dx, y, centerZ + dz);
                if (level == -1 || LightMarks.color(look, level) == 0) continue;
                this.xs[this.count] = centerX + dx;
                this.ys[this.count] = y;
                this.zs[this.count] = centerZ + dz;
                this.levels[this.count] = (byte)Math.max(0, Math.min(15, level));
                ++this.count;
            }
        }
    }

    static int color(LightLook look, int level) {
        if (level <= look.threshold) {
            return look.danger;
        }
        return look.safe ? look.safeColor : 0;
    }

    static float fade(int radius, float distance) {
        return Math.max(0.0f, Math.min(1.0f, ((float)radius + 0.5f - distance) / 2.0f));
    }

    static int quarter(float yaw) {
        return Math.round(yaw / 90.0f) & 3;
    }

    static int floor(double value) {
        int whole = (int)value;
        return value < (double)whole ? whole - 1 : whole;
    }

    private static int[][] ring() {
        int side = 33;
        long[] keys = new long[side * side];
        int found = 0;
        for (int dx = -16; dx <= 16; ++dx) {
            for (int dz = -16; dz <= 16; ++dz) {
                int distance = dx * dx + dz * dz;
                if (distance > 256) continue;
                keys[found++] = (long)distance << 16 | (long)(dx + 16 << 8) | (long)(dz + 16);
            }
        }
        Arrays.sort(keys, 0, found);
        int[][] out = new int[found][2];
        for (int i = 0; i < found; ++i) {
            out[i][0] = (int)(keys[i] >> 8 & 0xFFL) - 16;
            out[i][1] = (int)(keys[i] & 0xFFL) - 16;
        }
        return out;
    }
}

