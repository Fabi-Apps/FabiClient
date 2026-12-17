/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.Arrays;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.FeatureLook;

public final class BlockFill {
    public static final double GROW = 0.002;
    public static final int STRIDE = 9;
    public static final int HIGH_CONTRAST_BACKING = -16777216;
    static final float UV = 0.5f;
    private static final int QUAD_FLOATS = 36;
    private static final int[][] FACES = new int[][]{{0, 1, 5, 4}, {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}, {0, 4, 6, 2}, {1, 3, 7, 5}};
    private final double[] corners = new double[24];
    private float[] vertices = new float[36 * FACES.length];
    private int quads;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private float red;
    private float green;
    private float blue;
    private float alpha;

    public boolean begin(double x, double y, double z) {
        this.quads = 0;
        ModuleState state = FeatureLook.outline();
        if (state == null || !state.bool("fill")) {
            return false;
        }
        int color = state.integer("fillColor");
        this.red = (float)(color >> 16 & 0xFF) / 255.0f;
        this.green = (float)(color >> 8 & 0xFF) / 255.0f;
        this.blue = (float)(color & 0xFF) / 255.0f;
        this.alpha = (float)(color >>> 24 & 0xFF) / 255.0f;
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
        return this.alpha > 0.0f;
    }

    public void box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        double lowX = this.offsetX + minX - 0.002;
        double lowY = this.offsetY + minY - 0.002;
        double lowZ = this.offsetZ + minZ - 0.002;
        double highX = this.offsetX + maxX + 0.002;
        double highY = this.offsetY + maxY + 0.002;
        double highZ = this.offsetZ + maxZ + 0.002;
        for (int corner = 0; corner < 8; ++corner) {
            this.corners[corner * 3] = (corner & 4) == 0 ? lowX : highX;
            this.corners[corner * 3 + 1] = (corner & 2) == 0 ? lowY : highY;
            this.corners[corner * 3 + 2] = (corner & 1) == 0 ? lowZ : highZ;
        }
        int needed = (this.quads + FACES.length) * 36;
        if (this.vertices.length < needed) {
            this.vertices = Arrays.copyOf(this.vertices, Math.max(needed, this.vertices.length * 2));
        }
        int at = this.quads * 36;
        int[][] nArray = FACES;
        int n = nArray.length;
        for (int i = 0; i < n; ++i) {
            int[] face;
            for (int corner : face = nArray[i]) {
                this.vertices[at] = (float)this.corners[corner * 3];
                this.vertices[at + 1] = (float)this.corners[corner * 3 + 1];
                this.vertices[at + 2] = (float)this.corners[corner * 3 + 2];
                this.vertices[at + 3] = 0.5f;
                this.vertices[at + 4] = 0.5f;
                this.vertices[at + 5] = this.red;
                this.vertices[at + 6] = this.green;
                this.vertices[at + 7] = this.blue;
                this.vertices[at + 8] = this.alpha;
                at += 9;
            }
        }
        this.quads += FACES.length;
    }

    public float[] vertices() {
        return this.vertices;
    }

    public int quads() {
        return this.quads;
    }

    public float red() {
        return this.red;
    }

    public float green() {
        return this.green;
    }

    public float blue() {
        return this.blue;
    }

    public float alpha() {
        return this.alpha;
    }
}

