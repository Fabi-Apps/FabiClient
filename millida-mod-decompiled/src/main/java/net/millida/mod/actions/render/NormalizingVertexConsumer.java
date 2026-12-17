/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4588
 */
package net.millida.mod.actions.render;

import net.millida.mod.actions.compat.Gfx;
import net.minecraft.class_4588;

public final class NormalizingVertexConsumer
implements class_4588 {
    private final class_4588 out;

    public NormalizingVertexConsumer(class_4588 out) {
        this.out = out;
    }

    public void method_23919(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
        float len = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-8f && Math.abs(len - 1.0f) > 1.0E-4f) {
            nx /= len;
            ny /= len;
            nz /= len;
        }
        this.out.method_23919(x, y, z, color, u, v, overlay, light, nx, ny, nz);
    }

    public class_4588 method_22912(float x, float y, float z) {
        this.out.method_22912(x, y, z);
        return this;
    }

    public class_4588 method_1336(int r, int g, int b, int a) {
        this.out.method_1336(r, g, b, a);
        return this;
    }

    public class_4588 method_39415(int argb) {
        this.out.method_39415(argb);
        return this;
    }

    public class_4588 method_22913(float u, float v) {
        this.out.method_22913(u, v);
        return this;
    }

    public class_4588 method_60796(int u, int v) {
        this.out.method_60796(u, v);
        return this;
    }

    public class_4588 method_22921(int u, int v) {
        this.out.method_22921(u, v);
        return this;
    }

    public class_4588 setUv3(float u, float v) {
        Gfx.uv3(this.out, u, v);
        return this;
    }

    public class_4588 method_22914(float x, float y, float z) {
        float len = (float)Math.sqrt(x * x + y * y + z * z);
        if (len > 1.0E-8f) {
            this.out.method_22914(x / len, y / len, z / len);
        } else {
            this.out.method_22914(x, y, z);
        }
        return this;
    }

    public class_4588 method_75298(float width) {
        this.out.method_75298(width);
        return this;
    }
}

