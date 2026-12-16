package com.fabianclient.mod.render;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Construye los quads de cada tipo de cosmético a doble cara para que no
 * desaparezcan al rotar la cámara (12 floats por vértice: x,y,z, u,v, r,g,b,a, nx,ny,nz).
 */
public final class CosmeticQuads {
    private static final int STRIDE = 12;

    private CosmeticQuads() {
    }

    /** Cape: plano tras el torso, en el espacio local de la parte body (unidades de modelo 1/16). */
    public static float[] cape(float sway) {
        float w = 10f;
        float h = 13f;
        float z = 2.4f;
        float x0 = -w / 2, x1 = w / 2;
        float y0 = 1.0f, y1 = y0 + h;
        float zb = z + 0.8f + sway;
        float zt = z + sway * 0.35f;
        return doubleQuad(
                new float[]{x0, y1, zt, x1, y1, zt, x1, y0, zb, x0, y0, zb},
                new float[]{0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f},
                new float[]{0f, 0f, 1f});
    }

    /** Back item: panel cuadrado mayor, un poco más separado del torso. */
    public static float[] backItem(float sway) {
        float s = 11f;
        float z = 3.0f + sway * 0.5f;
        float x0 = -s / 2, x1 = s / 2;
        float y0 = 0.5f, y1 = y0 + s;
        return doubleQuad(
                new float[]{x0, y1, z, x1, y1, z, x1, y0, z, x0, y0, z},
                new float[]{0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f},
                new float[]{0f, 0f, 1f});
    }

    /** Hat: placa frontal sobre la cabeza, en el espacio local de la parte head (la cara mira a -Z). */
    public static float[] hat() {
        float w = 8.2f;
        float h = 3.2f;
        float z = -4.6f;
        float x0 = -w / 2, x1 = w / 2;
        float y0 = -7.8f, y1 = y0 + h;
        return doubleQuad(
                new float[]{x1, y1, z, x0, y1, z, x0, y0, z, x1, y0, z},
                new float[]{0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f},
                new float[]{0f, 0f, -1f});
    }

    private static float[] doubleQuad(float[] corners, float[] uvs, float[] normal) {
        float[] out = new float[8 * STRIDE];
        writeFace(out, 0, corners, uvs, normal[0], normal[1], normal[2], false);
        writeFace(out, 4 * STRIDE, corners, uvs, -normal[0], -normal[1], -normal[2], true);
        return out;
    }

    private static void writeFace(float[] out, int offset, float[] corners, float[] uvs,
                                  float nx, float ny, float nz, boolean reverse) {
        int i = offset;
        for (int idx = 0; idx < 4; idx++) {
            int v = reverse ? (3 - idx) : idx;
            out[i] = corners[v * 3];
            out[i + 1] = corners[v * 3 + 1];
            out[i + 2] = corners[v * 3 + 2];
            out[i + 3] = uvs[v * 2];
            out[i + 4] = uvs[v * 2 + 1];
            out[i + 5] = 1.0f;
            out[i + 6] = 1.0f;
            out[i + 7] = 1.0f;
            out[i + 8] = 1.0f;
            out[i + 9] = nx;
            out[i + 10] = ny;
            out[i + 11] = nz;
            i += STRIDE;
        }
    }

    /** Dibuja los vértices usando el vector normal propio de cada cara. */
    public static void draw(float[] vertices, MatrixStack.Entry matrices, VertexConsumer consumer, int light) {
        org.joml.Matrix4fc matrix = matrices.getPositionMatrix();
        for (int at = 0; at < vertices.length; at += STRIDE) {
            consumer.vertex(matrix, vertices[at], vertices[at + 1], vertices[at + 2])
                    .color(vertices[at + 5], vertices[at + 6], vertices[at + 7], vertices[at + 8])
                    .texture(vertices[at + 3], vertices[at + 4])
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(matrices, vertices[at + 9], vertices[at + 10], vertices[at + 11]);
        }
    }
}
