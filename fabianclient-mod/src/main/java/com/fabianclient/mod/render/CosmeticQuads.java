package com.fabianclient.mod.render;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Construye los quads de cada tipo de cosmético como vértices crudos
 * (mismo formato que Compat.drawParticles de Millida: x,y,z,u,v,r,g,b,a por vértice).
 * Las rotaciones se hornean en los vértices para no depender de MatrixStack.multiply.
 */
public final class CosmeticQuads {
    private CosmeticQuads() {
    }

    /** Cape: plano tras el torso, en el espacio local de la parte body (unidades de modelo 1/16). */
    public static float[] cape(float sway) {
        float w = 10f;   // ancho (0.625 bloques)
        float h = 13f;   // alto
        float z = 2.4f;  // detrás del torso (la caja del cuerpo llega a z=2)
        float x0 = -w / 2, x1 = w / 2;
        float y0 = 1.0f, y1 = y0 + h;
        // el vaivén curva la parte baja hacia atrás
        float zb = z + 0.8f + sway;
        float zt = z + sway * 0.35f;
        return quad(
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
        return quad(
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
        return quad(
                new float[]{x1, y1, z, x0, y1, z, x0, y0, z, x1, y0, z},
                new float[]{0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f},
                new float[]{0f, 0f, -1f});
    }

    /**
     * Empaqueta un quad (4 esquinas + 4 UV + normal) en el array de 36 floats que
     * espera draw: por vértice x,y,z,u,v,r,g,b,a.
     */
    private static float[] quad(float[] corners, float[] uvs, float[] normal) {
        float[] out = new float[36];
        int i = 0;
        for (int v = 0; v < 4; v++) {
            out[i] = corners[v * 3];
            out[i + 1] = corners[v * 3 + 1];
            out[i + 2] = corners[v * 3 + 2];
            out[i + 3] = uvs[v * 2];
            out[i + 4] = uvs[v * 2 + 1];
            out[i + 5] = 1.0f;
            out[i + 6] = 1.0f;
            out[i + 7] = 1.0f;
            out[i + 8] = 1.0f;
            i += 9;
        }
        return out;
    }

    /** Dibuja el array de vértices con la cadena de VertexConsumer de 1.21.11 (igual que Compat.drawParticles). */
    public static void draw(float[] vertices, MatrixStack.Entry matrices, VertexConsumer consumer, int light) {
        org.joml.Matrix4fc matrix = matrices.getPositionMatrix();
        for (int at = 0; at < vertices.length; at += 9) {
            consumer.vertex(matrix, vertices[at], vertices[at + 1], vertices[at + 2])
                    .color(vertices[at + 5], vertices[at + 6], vertices[at + 7], vertices[at + 8])
                    .texture(vertices[at + 3], vertices[at + 4])
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(matrices, 0.0f, 1.0f, 0.0f);
        }
    }
}
