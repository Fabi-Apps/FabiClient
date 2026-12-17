/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

public final class BlockMatrix {
    public static final int SIZE = 16;

    private BlockMatrix() {
    }

    public static float[] identity(float[] out) {
        for (int i = 0; i < 16; ++i) {
            out[i] = i % 5 == 0 ? 1.0f : 0.0f;
        }
        return out;
    }

    public static float[] rotationAbout(float[] out, float px, float py, float pz, float ax, float ay, float az, float degrees) {
        float length = (float)Math.sqrt(ax * ax + ay * ay + az * az);
        if (length < 1.0E-6f || Math.abs(degrees) < 1.0E-6f) {
            return BlockMatrix.identity(out);
        }
        float x = ax / length;
        float y = ay / length;
        float z = az / length;
        double radians = Math.toRadians(degrees);
        float c = (float)Math.cos(radians);
        float s = (float)Math.sin(radians);
        float t = 1.0f - c;
        out[0] = t * x * x + c;
        out[1] = t * x * y + s * z;
        out[2] = t * x * z - s * y;
        out[3] = 0.0f;
        out[4] = t * x * y - s * z;
        out[5] = t * y * y + c;
        out[6] = t * y * z + s * x;
        out[7] = 0.0f;
        out[8] = t * x * z + s * y;
        out[9] = t * y * z - s * x;
        out[10] = t * z * z + c;
        out[11] = 0.0f;
        out[12] = px - (out[0] * px + out[4] * py + out[8] * pz);
        out[13] = py - (out[1] * px + out[5] * py + out[9] * pz);
        out[14] = pz - (out[2] * px + out[6] * py + out[10] * pz);
        out[15] = 1.0f;
        return out;
    }

    public static float[] scaleAbout(float[] out, float px, float py, float pz, float sx, float sy, float sz) {
        BlockMatrix.identity(out);
        out[0] = sx;
        out[5] = sy;
        out[10] = sz;
        out[12] = px - sx * px;
        out[13] = py - sy * py;
        out[14] = pz - sz * pz;
        return out;
    }

    public static float[] multiply(float[] out, float[] left, float[] right) {
        float[] result = new float[16];
        for (int column = 0; column < 4; ++column) {
            for (int row = 0; row < 4; ++row) {
                float sum = 0.0f;
                for (int k = 0; k < 4; ++k) {
                    sum += left[k * 4 + row] * right[column * 4 + k];
                }
                result[column * 4 + row] = sum;
            }
        }
        System.arraycopy(result, 0, out, 0, 16);
        return out;
    }

    public static float[] apply(float[] matrix, float x, float y, float z) {
        return new float[]{matrix[0] * x + matrix[4] * y + matrix[8] * z + matrix[12], matrix[1] * x + matrix[5] * y + matrix[9] * z + matrix[13], matrix[2] * x + matrix[6] * y + matrix[10] * z + matrix[14]};
    }

    public static float[] axisRotation(float[] out, int axis, float px, float py, float pz, float degrees) {
        return BlockMatrix.rotationAbout(out, px, py, pz, axis == 0 ? 1.0f : 0.0f, axis == 1 ? 1.0f : 0.0f, axis == 2 ? 1.0f : 0.0f, degrees);
    }
}

