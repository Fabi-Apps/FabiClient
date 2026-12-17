/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4588
 */
package net.millida.mod.actions.render;

import net.minecraft.class_4588;

public final class CullingQuadConsumer
implements class_4588 {
    private final class_4588 out;
    private final float[] pos = new float[12];
    private final float[] uv = new float[8];
    private final float[] normal = new float[12];
    private final int[] color = new int[4];
    private final int[] overlay = new int[4];
    private final int[] light = new int[4];
    private int n = -1;

    public CullingQuadConsumer(class_4588 out) {
        this.out = out;
    }

    private void flushIfComplete() {
        if (this.n == 3) {
            this.n = -1;
            float[] p = this.pos;
            float ax = p[3] - p[0];
            float ay = p[4] - p[1];
            float az = p[5] - p[2];
            float bx = p[6] - p[0];
            float by = p[7] - p[1];
            float bz = p[8] - p[2];
            float nx = ay * bz - az * by;
            float ny = az * bx - ax * bz;
            float nz = ax * by - ay * bx;
            if (nx == 0.0f && ny == 0.0f && nz == 0.0f) {
                bx = p[9] - p[0];
                by = p[10] - p[1];
                bz = p[11] - p[2];
                ax = p[6] - p[0];
                ay = p[7] - p[1];
                az = p[8] - p[2];
                nx = ay * bz - az * by;
                ny = az * bx - ax * bz;
                nz = ax * by - ay * bx;
            }
            if (!(nx * p[0] + ny * p[1] + nz * p[2] >= 0.0f)) {
                for (int i = 0; i < 4; ++i) {
                    this.out.method_23919(p[i * 3], p[i * 3 + 1], p[i * 3 + 2], this.color[i], this.uv[i * 2], this.uv[i * 2 + 1], this.overlay[i], this.light[i], this.normal[i * 3], this.normal[i * 3 + 1], this.normal[i * 3 + 2]);
                }
            }
        }
    }

    public class_4588 method_22912(float x, float y, float z) {
        this.flushIfComplete();
        ++this.n;
        int i = this.n;
        this.pos[i * 3] = x;
        this.pos[i * 3 + 1] = y;
        this.pos[i * 3 + 2] = z;
        this.color[i] = -1;
        this.overlay[i] = 0;
        this.light[i] = 0xF000F0;
        return this;
    }

    public class_4588 method_1336(int r, int g, int b, int a) {
        return this.method_39415((a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF);
    }

    public class_4588 method_39415(int argb) {
        if (this.n >= 0) {
            this.color[this.n] = argb;
        }
        return this;
    }

    public class_4588 method_22913(float u, float v) {
        if (this.n >= 0) {
            this.uv[this.n * 2] = u;
            this.uv[this.n * 2 + 1] = v;
        }
        return this;
    }

    public class_4588 method_60796(int u, int v) {
        if (this.n >= 0) {
            this.overlay[this.n] = u & 0xFFFF | v << 16;
        }
        return this;
    }

    public class_4588 method_22921(int u, int v) {
        if (this.n >= 0) {
            this.light[this.n] = u & 0xFFFF | v << 16;
        }
        return this;
    }

    public class_4588 setUv3(float u, float v) {
        return this;
    }

    public class_4588 method_22914(float x, float y, float z) {
        if (this.n >= 0) {
            this.normal[this.n * 3] = x;
            this.normal[this.n * 3 + 1] = y;
            this.normal[this.n * 3 + 2] = z;
        }
        this.flushIfComplete();
        return this;
    }

    public class_4588 method_75298(float width) {
        return this;
    }
}

