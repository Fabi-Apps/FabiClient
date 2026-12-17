/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.util.Arrays;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

public final class Px {
    private Px() {
    }

    public static void bevel(HudCanvas canvas, float x, float y, float width, float height, float cut, int fill, int hi, float hiHeight, int lo, float loHeight) {
        Px.bevel(canvas, x, y, width, height, cut, fill, hi, hiHeight, lo, loHeight, true, true);
    }

    public static void bevel(HudCanvas canvas, float x, float y, float width, float height, float cut, int fill, int hi, float hiHeight, int lo, float loHeight, boolean cutTop, boolean cutBottom) {
        fill = Gfx.fade(fill);
        if (width <= 0.0f || height <= 0.0f || fill >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int c = Gfx.cutPixels(cut, scale, right - left, bottom - top);
        int hiPx = Math.min(bottom - top, Px.band(hiHeight, scale));
        int loPx = Math.min(bottom - top - hiPx, Px.band(loHeight, scale));
        int top2 = Px.blend(fill, hi);
        int bottom2 = Px.blend(fill, lo);
        int[] edges = new int[]{top, top + c, top + hiPx, bottom - loPx, bottom - c, bottom};
        Arrays.sort(edges);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        for (int i = 0; i < edges.length - 1; ++i) {
            boolean corner;
            int from = Math.max(top, edges[i]);
            int to = Math.min(bottom, edges[i + 1]);
            if (to <= from) continue;
            boolean bl = corner = cutTop && from < top + c || cutBottom && from >= bottom - c;
            int colour = from < top + hiPx ? top2 : (from >= bottom - loPx ? bottom2 : fill);
            canvas.fill(corner ? left + c : left, from, corner ? right - c : right, to, colour);
        }
        canvas.pop();
    }

    public static void framed(HudCanvas canvas, float x, float y, float width, float height, float cut, int edge, float edgeWidth, float innerCut, int fill, int hi, float hiHeight, int lo, float loHeight) {
        Gfx.notch(canvas, x, y, width, height, cut, edge);
        Px.bevel(canvas, x + edgeWidth, y + edgeWidth, width - edgeWidth * 2.0f, height - edgeWidth * 2.0f, innerCut, fill, hi, hiHeight, lo, loHeight);
    }

    public static void well(HudCanvas canvas, float x, float y, float width, float height, float cut, int fill, int ring, float topShadow) {
        Px.bevel(canvas, x, y, width, height, cut, fill, 0x66000000, topShadow, 0, 0.0f);
        Gfx.notchRing(canvas, x, y, width, height, cut, 1.0f / (float)Math.max(1, canvas.guiScale()), ring);
    }

    static int band(float height, int scale) {
        return height <= 0.0f ? 0 : Math.max(1, Math.round(height * (float)scale));
    }

    public static int blend(int under, int over) {
        int a = over >>> 24 & 0xFF;
        if (a == 0) {
            return under;
        }
        float k = (float)a / 255.0f;
        int r = Math.round((float)(under >> 16 & 0xFF) * (1.0f - k) + (float)(over >> 16 & 0xFF) * k);
        int g = Math.round((float)(under >> 8 & 0xFF) * (1.0f - k) + (float)(over >> 8 & 0xFF) * k);
        int b = Math.round((float)(under & 0xFF) * (1.0f - k) + (float)(over & 0xFF) * k);
        return under & 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static int shade(int argb, float factor) {
        int target = factor > 0.0f ? 0xFFFFFF : 0;
        float k = Math.min(1.0f, Math.abs(factor));
        int r = Math.round((float)(argb >> 16 & 0xFF) + (float)((target >> 16 & 0xFF) - (argb >> 16 & 0xFF)) * k);
        int g = Math.round((float)(argb >> 8 & 0xFF) + (float)((target >> 8 & 0xFF) - (argb >> 8 & 0xFF)) * k);
        int b = Math.round((float)(argb & 0xFF) + (float)((target & 0xFF) - (argb & 0xFF)) * k);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static int dim(int argb, float saturate, float brightness) {
        float r = (float)(argb >> 16 & 0xFF) / 255.0f;
        float g = (float)(argb >> 8 & 0xFF) / 255.0f;
        float b = (float)(argb & 0xFF) / 255.0f;
        float l = 0.2126f * r + 0.7152f * g + 0.0722f * b;
        r = (l + (r - l) * saturate) * brightness;
        g = (l + (g - l) * saturate) * brightness;
        b = (l + (b - l) * saturate) * brightness;
        return argb & 0xFF000000 | Px.channel(r) << 16 | Px.channel(g) << 8 | Px.channel(b);
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255.0f)));
    }
}

