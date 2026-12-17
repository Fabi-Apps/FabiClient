/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Arrays;
import net.millida.core.hud.visual.fx.FxAtlas;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.kill.KillModel;
import net.millida.core.hud.visual.fx.kill.KillProps;

final class FxRaster {
    static final float NEAR = 0.08f;
    final int width;
    final int height;
    private final float[] red;
    private final float[] green;
    private final float[] blue;
    private final float[] cover;
    private final float[] near;
    private final int[] argb;
    private final float[] sx = new float[4];
    private final float[] sy = new float[4];
    private final float[] sd = new float[4];
    private final float[] su = new float[4];
    private final float[] sv = new float[4];
    private final float[] sr = new float[4];
    private final float[] sg = new float[4];
    private final float[] sb = new float[4];
    private final float[] axes = new float[6];
    private float focal = 1.0f;
    private float forwardX;
    private float forwardY;
    private float forwardZ;

    FxRaster(int width, int height) {
        this.width = width;
        this.height = height;
        int size = width * height;
        this.red = new float[size];
        this.green = new float[size];
        this.blue = new float[size];
        this.cover = new float[size];
        this.near = new float[size];
        this.argb = new int[size];
    }

    void begin(FxMesh view, float zoom) {
        this.focal = zoom;
        Arrays.fill(this.red, 0.0f);
        Arrays.fill(this.green, 0.0f);
        Arrays.fill(this.blue, 0.0f);
        Arrays.fill(this.cover, 0.0f);
        Arrays.fill(this.near, 0.0f);
        view.screenAxes(this.axes);
        this.forwardX = view.forwardX;
        this.forwardY = view.forwardY;
        this.forwardZ = view.forwardZ;
    }

    void backdrop(int top, int bottom) {
        for (int y = 0; y < this.height; ++y) {
            int tone = FxColor.lerp(top, bottom, (float)y / (float)Math.max(1, this.height - 1));
            Arrays.fill(this.red, y * this.width, (y + 1) * this.width, FxColor.red(tone));
            Arrays.fill(this.green, y * this.width, (y + 1) * this.width, FxColor.green(tone));
            Arrays.fill(this.blue, y * this.width, (y + 1) * this.width, FxColor.blue(tone));
            Arrays.fill(this.cover, y * this.width, (y + 1) * this.width, 1.0f);
        }
    }

    private boolean project(int slot, float x, float y, float z) {
        float depth = x * this.forwardX + y * this.forwardY + z * this.forwardZ;
        if (depth < 0.08f) {
            return false;
        }
        float scale = this.focal * (float)this.height * 0.5f / depth;
        this.sx[slot] = (float)this.width * 0.5f + (x * this.axes[0] + y * this.axes[1] + z * this.axes[2]) * scale;
        this.sy[slot] = (float)this.height * 0.5f - (x * this.axes[3] + y * this.axes[4] + z * this.axes[5]) * scale;
        this.sd[slot] = 1.0f / depth;
        return true;
    }

    void light(float[] vertices, int quads, int side, float plane) {
        int[] atlas = FxAtlas.pixels();
        for (int q = 0; q < quads; ++q) {
            int at = q * 36;
            boolean shown = true;
            float middle = 0.0f;
            for (int v = 0; v < 4 && shown; ++v) {
                shown = this.project(v, vertices[at], vertices[at + 1], vertices[at + 2]);
                this.su[v] = vertices[at + 3];
                this.sv[v] = vertices[at + 4];
                this.sr[v] = vertices[at + 5];
                this.sg[v] = vertices[at + 6];
                this.sb[v] = vertices[at + 7];
                middle += shown ? 0.25f / this.sd[v] : 0.0f;
                at += 9;
            }
            if (!shown || side < 0 && middle < plane || side > 0 && middle >= plane) continue;
            this.triangle(0, 1, 2, atlas, 512, 256, true, 1.0f);
            this.triangle(0, 2, 3, atlas, 512, 256, true, 1.0f);
        }
    }

    void models(KillProps props, int batches) {
        for (int pass = 0; pass < 2; ++pass) {
            for (int batch = 0; batch < batches; ++batch) {
                boolean additive = props.additive(batch);
                if (additive != (pass == 1)) continue;
                KillModel model = props.model(batch);
                float[] vertices = props.vertices(batch);
                for (int q = 0; q < props.quads(batch); ++q) {
                    int at = q * 4 * 9;
                    boolean shown = true;
                    float alpha = vertices[at + 8];
                    for (int v = 0; v < 4 && shown; ++v) {
                        shown = this.project(v, vertices[at], vertices[at + 1], vertices[at + 2]);
                        this.su[v] = vertices[at + 3];
                        this.sv[v] = vertices[at + 4];
                        this.sr[v] = vertices[at + 5];
                        this.sg[v] = vertices[at + 6];
                        this.sb[v] = vertices[at + 7];
                        at += 9;
                    }
                    if (!shown) continue;
                    this.triangle(0, 1, 2, model.pixels, model.width, model.height, additive, alpha);
                    this.triangle(0, 2, 3, model.pixels, model.width, model.height, additive, alpha);
                }
            }
        }
    }

    void face(float[] corners, int tone) {
        for (int v = 0; v < 4; ++v) {
            if (!this.project(v, corners[v * 3], corners[v * 3 + 1], corners[v * 3 + 2])) {
                return;
            }
            this.sr[v] = FxColor.red(tone);
            this.sg[v] = FxColor.green(tone);
            this.sb[v] = FxColor.blue(tone);
        }
        this.triangle(0, 1, 2, null, 0, 0, false, 1.0f);
        this.triangle(0, 2, 3, null, 0, 0, false, 1.0f);
    }

    private void triangle(int a, int b, int c, int[] texture, int tw, int th, boolean additive, float alpha) {
        float area = (this.sx[b] - this.sx[a]) * (this.sy[c] - this.sy[a]) - (this.sx[c] - this.sx[a]) * (this.sy[b] - this.sy[a]);
        if (Math.abs(area) < 1.0E-4f) {
            return;
        }
        int left = Math.max(0, (int)Math.floor(Math.min(this.sx[a], Math.min(this.sx[b], this.sx[c]))));
        int right = Math.min(this.width - 1, (int)Math.ceil(Math.max(this.sx[a], Math.max(this.sx[b], this.sx[c]))));
        int top = Math.max(0, (int)Math.floor(Math.min(this.sy[a], Math.min(this.sy[b], this.sy[c]))));
        int bottom = Math.min(this.height - 1, (int)Math.ceil(Math.max(this.sy[a], Math.max(this.sy[b], this.sy[c]))));
        float inverse = 1.0f / area;
        for (int y = top; y <= bottom; ++y) {
            float py = (float)y + 0.5f;
            for (int x = left; x <= right; ++x) {
                int at;
                float depth;
                float px = (float)x + 0.5f;
                float wb = ((px - this.sx[a]) * (this.sy[c] - this.sy[a]) - (this.sx[c] - this.sx[a]) * (py - this.sy[a])) * inverse;
                float wc = ((this.sx[b] - this.sx[a]) * (py - this.sy[a]) - (px - this.sx[a]) * (this.sy[b] - this.sy[a])) * inverse;
                float wa = 1.0f - wb - wc;
                if (wa < 0.0f || wb < 0.0f || wc < 0.0f || (depth = wa * this.sd[a] + wb * this.sd[b] + wc * this.sd[c]) < this.near[at = y * this.width + x]) continue;
                float texAlpha = 1.0f;
                float tr = 1.0f;
                float tg = 1.0f;
                float tb = 1.0f;
                if (texture != null) {
                    int tx = (int)((wa * this.su[a] + wb * this.su[b] + wc * this.su[c]) * (float)tw);
                    int ty = (int)((wa * this.sv[a] + wb * this.sv[b] + wc * this.sv[c]) * (float)th);
                    int texel = texture[Math.max(0, Math.min(th - 1, ty)) * tw + Math.max(0, Math.min(tw - 1, tx))];
                    texAlpha = (float)(texel >>> 24) / 255.0f;
                    if (texAlpha <= 0.004f) continue;
                    tr = FxColor.red(texel);
                    tg = FxColor.green(texel);
                    tb = FxColor.blue(texel);
                }
                float r = tr * (wa * this.sr[a] + wb * this.sr[b] + wc * this.sr[c]);
                float g = tg * (wa * this.sg[a] + wb * this.sg[b] + wc * this.sg[c]);
                float bl = tb * (wa * this.sb[a] + wb * this.sb[b] + wc * this.sb[c]);
                if (additive) {
                    int n = at;
                    this.red[n] = this.red[n] + r;
                    int n2 = at;
                    this.green[n2] = this.green[n2] + g;
                    int n3 = at;
                    this.blue[n3] = this.blue[n3] + bl;
                    continue;
                }
                float solid = texAlpha * alpha;
                int n = at;
                this.red[n] = this.red[n] + (r - this.red[at]) * solid;
                int n4 = at;
                this.green[n4] = this.green[n4] + (g - this.green[at]) * solid;
                int n5 = at;
                this.blue[n5] = this.blue[n5] + (bl - this.blue[at]) * solid;
                int n6 = at;
                this.cover[n6] = this.cover[n6] + (1.0f - this.cover[at]) * solid;
                if (!(solid > 0.5f)) continue;
                this.near[at] = depth;
            }
        }
    }

    int[] pixels() {
        for (int i = 0; i < this.argb.length; ++i) {
            float b;
            float g;
            float r = Math.min(1.0f, this.red[i]);
            float a = Math.max(this.cover[i], Math.max(r, Math.max(g = Math.min(1.0f, this.green[i]), b = Math.min(1.0f, this.blue[i]))));
            if (a <= 0.004f) {
                this.argb[i] = 0;
                continue;
            }
            float straight = 255.0f / a;
            this.argb[i] = Math.round(a * 255.0f) << 24 | Math.round(r * straight) << 16 | Math.round(g * straight) << 8 | Math.round(b * straight);
        }
        return this.argb;
    }
}

