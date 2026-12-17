/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxShapes {
    private static final float[][] CUBE = new float[][]{{-1.0f, -1.0f, -1.0f}, {1.0f, -1.0f, -1.0f}, {1.0f, 1.0f, -1.0f}, {-1.0f, 1.0f, -1.0f}, {-1.0f, -1.0f, 1.0f}, {1.0f, -1.0f, 1.0f}, {1.0f, 1.0f, 1.0f}, {-1.0f, 1.0f, 1.0f}};
    private static final int[] CUBE_EDGES = new int[]{0, 1, 1, 2, 2, 3, 3, 0, 4, 5, 5, 6, 6, 7, 7, 4, 0, 4, 1, 5, 2, 6, 3, 7};
    private static final float[] CORNERS = new float[CUBE.length * 3];

    private FxShapes() {
    }

    public static void cube(FxMesh mesh, double x, double y, double z, float half, float yaw, float tilt, int color, float alpha) {
        float cosY = (float)Math.cos(yaw);
        float sinY = (float)Math.sin(yaw);
        float cosT = (float)Math.cos(tilt);
        float sinT = (float)Math.sin(tilt);
        float ox = (float)(x - mesh.originX);
        float oy = (float)(y - mesh.originY);
        float oz = (float)(z - mesh.originZ);
        for (int p = 0; p < CUBE.length; ++p) {
            float px = CUBE[p][0] * cosT - CUBE[p][1] * sinT;
            float py = CUBE[p][0] * sinT + CUBE[p][1] * cosT;
            float pz = CUBE[p][2];
            FxShapes.CORNERS[p * 3] = ox + (px * cosY - pz * sinY) * half;
            FxShapes.CORNERS[p * 3 + 1] = oy + py * half;
            FxShapes.CORNERS[p * 3 + 2] = oz + (px * sinY + pz * cosY) * half;
        }
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        float width = half * 0.06f;
        for (int e = 0; e < CUBE_EDGES.length; e += 2) {
            int a = CUBE_EDGES[e] * 3;
            int c = CUBE_EDGES[e + 1] * 3;
            FxRibbon.line(mesh, CORNERS[a], CORNERS[a + 1], CORNERS[a + 2], CORNERS[c], CORNERS[c + 1], CORNERS[c + 2], width, r, g, b, alpha, alpha);
        }
    }
}

