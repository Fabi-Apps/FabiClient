/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

public final class TwoSidedLight {
    private TwoSidedLight() {
    }

    public static void faceViewer(float[] vertices, int quadCount, float zx, float zy, float zz, float eyeZ) {
        if (eyeZ == 0.0f) {
            return;
        }
        for (int quad = 0; quad < quadCount; ++quad) {
            int at = quad * 32;
            float toEye = (zx * vertices[at + 5] + zy * vertices[at + 6] + zz * vertices[at + 7]) * eyeZ;
            if (toEye >= 0.0f) continue;
            for (int vertex = 0; vertex < 4; ++vertex) {
                int n = at + vertex * 8 + 5;
                vertices[n] = -vertices[n];
                vertices[n + 1] = -vertices[n + 1];
                vertices[n + 2] = -vertices[n + 2];
            }
        }
    }

    public static boolean onScreen(float m00, float m10, float m20) {
        return m00 * m00 + m10 * m10 + m20 * m20 > 576.0f;
    }
}

