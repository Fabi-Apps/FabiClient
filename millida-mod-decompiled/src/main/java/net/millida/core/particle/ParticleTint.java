/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

public final class ParticleTint {
    public static final ParticleTint WHITE = new ParticleTint(new float[]{0.0f}, new float[][]{{1.0f, 1.0f, 1.0f, 1.0f}});
    private final float[] stops;
    private final float[][] colors;

    public ParticleTint(float[] stops, float[][] colors) {
        this.stops = stops;
        this.colors = colors;
    }

    public static ParticleTint constant(float red, float green, float blue, float alpha) {
        return new ParticleTint(new float[]{0.0f}, new float[][]{{red, green, blue, alpha}});
    }

    public void color(float progress, float[] out) {
        int index;
        if (this.stops.length == 1) {
            System.arraycopy(this.colors[0], 0, out, 0, 4);
            return;
        }
        float at = progress < 0.0f ? 0.0f : (progress > 1.0f ? 1.0f : progress);
        for (index = 0; index < this.stops.length - 2 && at > this.stops[index + 1]; ++index) {
        }
        float to = this.stops[index + 1];
        float from = this.stops[index];
        float weight = to <= from ? 0.0f : (at - from) / (to - from);
        for (int i = 0; i < 4; ++i) {
            out[i] = this.colors[index][i] + (this.colors[index + 1][i] - this.colors[index][i]) * weight;
        }
    }
}

