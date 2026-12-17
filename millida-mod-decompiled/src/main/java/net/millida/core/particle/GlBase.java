/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

public final class GlBase {
    private GlBase() {
    }

    public static boolean relative(float[] base, float[] current, float[] rows) {
        float a = base[0];
        float e = base[5];
        float i = base[10];
        float f = base[9];
        float h = base[6];
        float coA = e * i - f * h;
        float b = base[4];
        float g = base[2];
        float d = base[1];
        float coB = f * g - d * i;
        float c = base[8];
        float coC = d * h - e * g;
        float det = a * coA + b * coB + c * coC;
        if (Math.abs(det) < 1.0E-12f) {
            return false;
        }
        float inv = 1.0f / det;
        float[] r = new float[]{coA * inv, (c * h - b * i) * inv, (b * f - c * e) * inv, coB * inv, (a * i - c * g) * inv, (c * d - a * f) * inv, coC * inv, (b * g - a * h) * inv, (a * e - b * d) * inv};
        float tx = base[12];
        float ty = base[13];
        float tz = base[14];
        for (int row = 0; row < 3; ++row) {
            float r0 = r[row * 3];
            float r1 = r[row * 3 + 1];
            float r2 = r[row * 3 + 2];
            for (int col = 0; col < 4; ++col) {
                float x = current[col * 4];
                float y = current[col * 4 + 1];
                float z = current[col * 4 + 2];
                if (col == 3) {
                    x -= tx;
                    y -= ty;
                    z -= tz;
                }
                rows[row * 4 + col] = r0 * x + r1 * y + r2 * z;
            }
        }
        return true;
    }

    public static void screenAxis(float[] base, int axis, float[] out) {
        float x = base[axis];
        float y = base[4 + axis];
        float z = base[8 + axis];
        float length = (float)Math.sqrt(x * x + y * y + z * z);
        if (length < 1.0E-12f) {
            out[0] = axis == 0 ? 1.0f : 0.0f;
            out[1] = axis == 1 ? 1.0f : 0.0f;
            out[2] = 0.0f;
            return;
        }
        out[0] = x / length;
        out[1] = y / length;
        out[2] = z / length;
    }
}

