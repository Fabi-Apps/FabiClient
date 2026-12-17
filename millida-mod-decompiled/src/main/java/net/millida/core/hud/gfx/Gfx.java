/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Masks;

public final class Gfx {
    private static final Object UNSUPPORTED = new Object();
    private static final Map<String, Object> TEXTURES = new HashMap<String, Object>();
    private static final int MAX_RADIUS = 96;
    private static final int MAX_BLUR = 64;
    private static final float[] ALPHA_STACK = new float[32];
    private static int alphaDepth;
    private static float alpha;
    public static volatile boolean cutCorners;

    private Gfx() {
    }

    public static void pushAlpha(float factor) {
        if (alphaDepth < ALPHA_STACK.length) {
            Gfx.ALPHA_STACK[Gfx.alphaDepth] = alpha;
        }
        ++alphaDepth;
        alpha *= Math.max(0.0f, Math.min(1.0f, factor));
    }

    public static void popAlpha() {
        alpha = alphaDepth > 0 ? (--alphaDepth < ALPHA_STACK.length ? ALPHA_STACK[alphaDepth] : alpha) : 1.0f;
    }

    public static int fade(int argb) {
        if (alpha >= 0.999f) {
            return argb;
        }
        int a = Math.round((float)(argb >>> 24 & 0xFF) * alpha);
        return a << 24 | argb & 0xFFFFFF;
    }

    static synchronized Object texture(HudCanvas canvas, String key, int width, int height, Source source) {
        Object known = TEXTURES.get(key);
        if (known == null) {
            Object made = null;
            if (width > 0 && height > 0) {
                try {
                    made = canvas.texture(key, width, height, source.pixels());
                }
                catch (RuntimeException failed) {
                    made = null;
                }
            }
            known = made == null ? UNSUPPORTED : made;
            TEXTURES.put(key, known);
        }
        return known == UNSUPPORTED ? null : known;
    }

    public static boolean smooth(HudCanvas canvas) {
        return Gfx.texture(canvas, "probe", 1, 1, new Source(){

            @Override
            public int[] pixels() {
                return new int[]{-1};
            }
        }) != null;
    }

    public static void rect(HudCanvas canvas, float x, float y, float width, float height, int argb) {
        Gfx.roundRect(canvas, x, y, width, height, 0.0f, argb);
    }

    private static float cutOf(float radius) {
        return Math.max(1.0f, radius * 0.5f);
    }

    public static void roundRect(HudCanvas canvas, float x, float y, float width, float height, float radius, int argb) {
        if (cutCorners && radius >= 1.5f) {
            Gfx.notch(canvas, x, y, width, height, Gfx.cutOf(radius), argb);
            return;
        }
        argb = Gfx.fade(argb);
        if (width <= 0.0f || height <= 0.0f || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int r = Gfx.clampRadius(Math.round(radius * (float)scale), right - left, bottom - top);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        if (r <= 0) {
            canvas.fill(left, top, right, bottom, argb);
        } else if (!Gfx.corners(canvas, "c", r, left, top, right, bottom, argb, new CornerMask(r, -1.0f))) {
            Gfx.stepped(canvas, left, top, right, bottom, r, argb);
        } else {
            canvas.fill(left + r, top, right - r, bottom, argb);
            canvas.fill(left, top + r, left + r, bottom - r, argb);
            canvas.fill(right - r, top + r, right, bottom - r, argb);
        }
        canvas.pop();
    }

    public static void outline(HudCanvas canvas, float x, float y, float width, float height, float radius, float thickness, int argb) {
        boolean drawn;
        if (cutCorners && radius >= 1.5f) {
            Gfx.notchRing(canvas, x, y, width, height, Gfx.cutOf(radius), thickness, argb);
            return;
        }
        argb = Gfx.fade(argb);
        if (width <= 0.0f || height <= 0.0f || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int line = Math.max(1, Math.round(thickness * (float)scale));
        int r = Gfx.clampRadius(Math.round(radius * (float)scale), right - left, bottom - top);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        int edge = Math.max(r, line);
        boolean bl = drawn = r > 0 && Gfx.corners(canvas, "o" + line, r, left, top, right, bottom, argb, new CornerMask(r, line));
        if (!drawn) {
            edge = line;
            if (r > 0) {
                Gfx.steppedOutline(canvas, left, top, right, bottom, r, line, argb);
                edge = r;
            }
        }
        canvas.fill(left + edge, top, right - edge, top + line, argb);
        canvas.fill(left + edge, bottom - line, right - edge, bottom, argb);
        canvas.fill(left, top + edge, left + line, bottom - edge, argb);
        canvas.fill(right - line, top + edge, right, bottom - edge, argb);
        if (!drawn && r <= 0) {
            canvas.fill(left, top, left + line, top + line, argb);
            canvas.fill(right - line, top, right, top + line, argb);
            canvas.fill(left, bottom - line, left + line, bottom, argb);
            canvas.fill(right - line, bottom - line, right, bottom, argb);
        }
        canvas.pop();
    }

    static int cutPixels(float cut, int scale, int width, int height) {
        return Math.max(0, Math.min(Math.round(cut * (float)scale), Math.min(width, height) / 3));
    }

    public static void notch(HudCanvas canvas, float x, float y, float width, float height, float cut, int argb) {
        Gfx.notch(canvas, x, y, width, height, cut, argb, 0);
    }

    public static void notch(HudCanvas canvas, float x, float y, float width, float height, float cut, int argb, int square) {
        argb = Gfx.fade(argb);
        if (width <= 0.0f || height <= 0.0f || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int c = Gfx.cutPixels(cut, scale, right - left, bottom - top);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        canvas.fill(left + c, top, right - c, bottom, argb);
        if (c > 0) {
            canvas.fill(left, top + c, left + c, bottom - c, argb);
            canvas.fill(right - c, top + c, right, bottom - c, argb);
            for (int corner = 0; corner < 4; ++corner) {
                if (!Gfx.squared(square, corner)) continue;
                int cornerX = (corner & 1) == 0 ? left : right - c;
                int cornerY = corner < 2 ? top : bottom - c;
                canvas.fill(cornerX, cornerY, cornerX + c, cornerY + c, argb);
            }
        }
        canvas.pop();
    }

    public static void notchRing(HudCanvas canvas, float x, float y, float width, float height, float cut, float thickness, int argb) {
        Gfx.notchRing(canvas, x, y, width, height, cut, thickness, argb, 0);
    }

    public static void notchRing(HudCanvas canvas, float x, float y, float width, float height, float cut, float thickness, int argb, int square) {
        argb = Gfx.fade(argb);
        if (width <= 0.0f || height <= 0.0f || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int t = Math.max(1, Math.round(thickness * (float)scale));
        int c = Gfx.cutPixels(cut, scale, right - left, bottom - top);
        if (right - left < 2 * (c + t) || bottom - top < 2 * (c + t)) {
            c = 0;
        }
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        canvas.fill(left + c, top, right - c, top + t, argb);
        canvas.fill(left + c, bottom - t, right - c, bottom, argb);
        canvas.fill(left, top + Math.max(c, t), left + t, bottom - Math.max(c, t), argb);
        canvas.fill(right - t, top + Math.max(c, t), right, bottom - Math.max(c, t), argb);
        if (c > 0) {
            int m = Math.max(c, t);
            if (Gfx.squared(square, 0)) {
                canvas.fill(left, top, left + c, top + t, argb);
                canvas.fill(left, top + t, left + t, top + m, argb);
            } else {
                canvas.fill(left + c, top + t, left + c + t, top + c, argb);
                canvas.fill(left + t, top + c, left + c + t, top + c + t, argb);
            }
            if (Gfx.squared(square, 1)) {
                canvas.fill(right - c, top, right, top + t, argb);
                canvas.fill(right - t, top + t, right, top + m, argb);
            } else {
                canvas.fill(right - c - t, top + t, right - c, top + c, argb);
                canvas.fill(right - c - t, top + c, right - t, top + c + t, argb);
            }
            if (Gfx.squared(square, 2)) {
                canvas.fill(left, bottom - t, left + c, bottom, argb);
                canvas.fill(left, bottom - m, left + t, bottom - t, argb);
            } else {
                canvas.fill(left + c, bottom - c, left + c + t, bottom - t, argb);
                canvas.fill(left + t, bottom - c - t, left + c + t, bottom - c, argb);
            }
            if (Gfx.squared(square, 3)) {
                canvas.fill(right - c, bottom - t, right, bottom, argb);
                canvas.fill(right - t, bottom - m, right, bottom - t, argb);
            } else {
                canvas.fill(right - c - t, bottom - c, right - c, bottom - t, argb);
                canvas.fill(right - c - t, bottom - c - t, right - t, bottom - c, argb);
            }
        }
        canvas.pop();
    }

    public static void dropShadow(HudCanvas canvas, float x, float y, float width, float height, float radius, float blur, int argb) {
        Gfx.roundRect(canvas, x, y, width, height, radius, argb);
        Gfx.shadow(canvas, x, y, width, height, radius, blur, argb);
    }

    public static void shadow(HudCanvas canvas, float x, float y, float width, float height, float radius, float blur, int argb) {
        argb = Gfx.fade(argb);
        if (width <= 0.0f || height <= 0.0f || blur <= 0.0f || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        final int r = Gfx.clampRadius(Math.round(radius * (float)scale), right - left, bottom - top);
        final int b = Math.min(64, Math.max(1, Math.round(blur * (float)scale)));
        int size = r + b;
        String base = "s" + r + "." + b;
        Object[] corner = new Object[4];
        for (int i = 0; i < 4; ++i) {
            final boolean flipX = i == 1 || i == 3;
            final boolean flipY = i == 2 || i == 3;
            final int s = size;
            corner[i] = Gfx.texture(canvas, base + "." + i, size, size, new Source(){

                @Override
                public int[] pixels() {
                    return Masks.mirror(Masks.shadowCorner(r, b), s, s, flipX, flipY);
                }
            });
            if (corner[i] != null) continue;
            return;
        }
        Object top0 = Gfx.texture(canvas, "se" + b + ".t", 1, b, new Source(){

            @Override
            public int[] pixels() {
                return Masks.shadowEdge(b);
            }
        });
        Object bottom0 = Gfx.texture(canvas, "se" + b + ".b", 1, b, new Source(){

            @Override
            public int[] pixels() {
                return Masks.mirror(Masks.shadowEdge(b), 1, b, false, true);
            }
        });
        Object left0 = Gfx.texture(canvas, "se" + b + ".l", b, 1, new Source(){

            @Override
            public int[] pixels() {
                return Masks.transpose(Masks.shadowEdge(b), 1, b);
            }
        });
        Object right0 = Gfx.texture(canvas, "se" + b + ".r", b, 1, new Source(){

            @Override
            public int[] pixels() {
                return Masks.mirror(Masks.transpose(Masks.shadowEdge(b), 1, b), b, 1, true, false);
            }
        });
        if (top0 == null || bottom0 == null || left0 == null || right0 == null) {
            return;
        }
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        int ol = left - b;
        int ot = top - b;
        int or = right + b;
        int ob = bottom + b;
        canvas.image(corner[0], ol, ot, size, size, argb);
        canvas.image(corner[1], or - size, ot, size, size, argb);
        canvas.image(corner[2], ol, ob - size, size, size, argb);
        canvas.image(corner[3], or - size, ob - size, size, size, argb);
        int spanX = or - size - (ol + size);
        int spanY = ob - size - (ot + size);
        if (spanX > 0) {
            canvas.image(top0, ol + size, ot, spanX, b, argb);
            canvas.image(bottom0, ol + size, bottom, spanX, b, argb);
        }
        if (spanY > 0) {
            canvas.image(left0, ol, ot + size, b, spanY, argb);
            canvas.image(right0, right, ot + size, b, spanY, argb);
        }
        canvas.pop();
    }

    public static void circle(HudCanvas canvas, float centreX, float centreY, float radius, int argb) {
        Gfx.roundRect(canvas, centreX - radius, centreY - radius, radius * 2.0f, radius * 2.0f, radius, argb);
    }

    static int clampRadius(int radius, int width, int height) {
        return Math.max(0, Math.min(Math.min(radius, 96), Math.min(width, height) / 2));
    }

    private static Object[] pieces(HudCanvas canvas, String kind, int r, CornerMask mask) {
        Object[] pieces = new Object[4];
        for (int i = 0; i < 4; ++i) {
            mask.corner = i;
            pieces[i] = Gfx.texture(canvas, kind + "." + r + "." + i, r, r, mask);
            if (pieces[i] != null) continue;
            return null;
        }
        return pieces;
    }

    private static boolean corners(HudCanvas canvas, String kind, int r, int left, int top, int right, int bottom, int argb, CornerMask mask) {
        Object[] pieces = Gfx.pieces(canvas, kind, r, mask);
        if (pieces == null) {
            return false;
        }
        canvas.image(pieces[0], left, top, r, r, argb);
        canvas.image(pieces[1], right - r, top, r, r, argb);
        canvas.image(pieces[2], left, bottom - r, r, r, argb);
        canvas.image(pieces[3], right - r, bottom - r, r, r, argb);
        return true;
    }

    static int[] insets(int radius) {
        int[] out = new int[radius];
        for (int i = 0; i < radius; ++i) {
            float dy = (float)radius - ((float)i + 0.5f);
            out[i] = Math.round((float)radius - (float)Math.sqrt(Math.max(0.0f, (float)(radius * radius) - dy * dy)));
        }
        return out;
    }

    private static void stepped(HudCanvas canvas, int left, int top, int right, int bottom, int r, int argb) {
        int[] inset = Gfx.insets(r);
        for (int i = 0; i < r; ++i) {
            canvas.fill(left + inset[i], top + i, right - inset[i], top + i + 1, argb);
            canvas.fill(left + inset[i], bottom - i - 1, right - inset[i], bottom - i, argb);
        }
        canvas.fill(left, top + r, right, bottom - r, argb);
    }

    private static void steppedOutline(HudCanvas canvas, int left, int top, int right, int bottom, int r, int line, int argb) {
        int[] inset = Gfx.insets(r);
        for (int corner = 0; corner < 4; ++corner) {
            Gfx.steppedOutlineCorner(canvas, corner, left, top, right, bottom, r, line, inset, argb);
        }
    }

    private static void steppedOutlineCorner(HudCanvas canvas, int corner, int left, int top, int right, int bottom, int r, int line, int[] inset, int argb) {
        for (int i = 0; i < r; ++i) {
            int from = inset[i];
            int to = Math.min(r, i < line ? r : Math.max(from + line, Gfx.insetAt(inset, i - line + 1)));
            if (corner == 0) {
                canvas.fill(left + from, top + i, left + to, top + i + 1, argb);
                continue;
            }
            if (corner == 1) {
                canvas.fill(right - to, top + i, right - from, top + i + 1, argb);
                continue;
            }
            if (corner == 2) {
                canvas.fill(left + from, bottom - i - 1, left + to, bottom - i, argb);
                continue;
            }
            canvas.fill(right - to, bottom - i - 1, right - from, bottom - i, argb);
        }
    }

    private static void steppedCorner(HudCanvas canvas, int corner, int cornerX, int cornerY, int r, int[] inset, int argb) {
        for (int i = 0; i < r; ++i) {
            int row;
            int n = row = corner < 2 ? cornerY + i : cornerY + r - 1 - i;
            if ((corner & 1) == 0) {
                canvas.fill(cornerX + inset[i], row, cornerX + r, row + 1, argb);
                continue;
            }
            canvas.fill(cornerX, row, cornerX + r - inset[i], row + 1, argb);
        }
    }

    private static boolean squared(int square, int corner) {
        return (square >> corner & 1) != 0;
    }

    public static void roundRect(HudCanvas canvas, float x, float y, float width, float height, float radius, int argb, int square) {
        if (square == 0 || radius <= 0.0f) {
            Gfx.roundRect(canvas, x, y, width, height, radius, argb);
            return;
        }
        if (cutCorners && radius >= 1.5f) {
            Gfx.notch(canvas, x, y, width, height, Gfx.cutOf(radius), argb, square);
            return;
        }
        argb = Gfx.fade(argb);
        if (width <= 0.0f || height <= 0.0f || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int r = Gfx.clampRadius(Math.round(radius * (float)scale), right - left, bottom - top);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        if (r <= 0) {
            canvas.fill(left, top, right, bottom, argb);
        } else {
            Object[] pieces = Gfx.pieces(canvas, "c", r, new CornerMask(r, -1.0f));
            int[] inset = pieces == null ? Gfx.insets(r) : null;
            canvas.fill(left + r, top, right - r, bottom, argb);
            canvas.fill(left, top + r, left + r, bottom - r, argb);
            canvas.fill(right - r, top + r, right, bottom - r, argb);
            for (int corner = 0; corner < 4; ++corner) {
                int cornerY;
                int cornerX = (corner & 1) == 0 ? left : right - r;
                int n = cornerY = corner < 2 ? top : bottom - r;
                if (Gfx.squared(square, corner)) {
                    canvas.fill(cornerX, cornerY, cornerX + r, cornerY + r, argb);
                    continue;
                }
                if (pieces != null) {
                    canvas.image(pieces[corner], cornerX, cornerY, r, r, argb);
                    continue;
                }
                Gfx.steppedCorner(canvas, corner, cornerX, cornerY, r, inset, argb);
            }
        }
        canvas.pop();
    }

    public static void outline(HudCanvas canvas, float x, float y, float width, float height, float radius, float thickness, int argb, int square) {
        if (square == 0 || radius <= 0.0f) {
            Gfx.outline(canvas, x, y, width, height, radius, thickness, argb);
            return;
        }
        if (cutCorners && radius >= 1.5f) {
            Gfx.notchRing(canvas, x, y, width, height, Gfx.cutOf(radius), thickness, argb, square);
            return;
        }
        argb = Gfx.fade(argb);
        if (width <= 0.0f || height <= 0.0f || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int line = Math.max(1, Math.round(thickness * (float)scale));
        int r = Gfx.clampRadius(Math.round(radius * (float)scale), right - left, bottom - top);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        Object[] pieces = r > 0 ? Gfx.pieces(canvas, "o" + line, r, new CornerMask(r, line)) : null;
        int[] inset = r > 0 && pieces == null ? Gfx.insets(r) : null;
        int edge = pieces != null || r < line ? Math.max(r, line) : r;
        canvas.fill(left + edge, top, right - edge, top + line, argb);
        canvas.fill(left + edge, bottom - line, right - edge, bottom, argb);
        canvas.fill(left, top + edge, left + line, bottom - edge, argb);
        canvas.fill(right - line, top + edge, right, bottom - edge, argb);
        for (int corner = 0; corner < 4; ++corner) {
            if (r > 0 && !Gfx.squared(square, corner)) {
                if (pieces != null) {
                    canvas.image(pieces[corner], (corner & 1) == 0 ? left : right - r, corner < 2 ? top : bottom - r, r, r, argb);
                    continue;
                }
                Gfx.steppedOutlineCorner(canvas, corner, left, top, right, bottom, r, line, inset, argb);
                continue;
            }
            boolean onLeft = (corner & 1) == 0;
            boolean onTop = corner < 2;
            int outerX = onLeft ? left : right - edge;
            int lineX = onLeft ? left : right - line;
            int rowTop = onTop ? top : bottom - line;
            int sideTop = onTop ? top + line : bottom - edge;
            int sideBottom = onTop ? top + edge : bottom - line;
            canvas.fill(outerX, rowTop, outerX + edge, rowTop + line, argb);
            canvas.fill(lineX, sideTop, lineX + line, sideBottom, argb);
        }
        canvas.pop();
    }

    private static int insetAt(int[] inset, int row) {
        return row < 0 ? inset[0] : inset[Math.min(row, inset.length - 1)];
    }

    public static boolean picture(HudCanvas canvas, String key, final int[] argb, final int pixelsWide, final int pixelsHigh, float x, float y, float size, float radius) {
        if (argb == null || pixelsWide <= 0 || pixelsHigh <= 0 || argb.length < pixelsWide * pixelsHigh) {
            return false;
        }
        final int cut = Math.max(0, Math.round(radius / Math.max(1.0f, size) * (float)Math.min(pixelsWide, pixelsHigh)));
        Object texture = Gfx.texture(canvas, "p." + key + "." + cut, pixelsWide, pixelsHigh, new Source(){

            @Override
            public int[] pixels() {
                return Gfx.rounded(argb, pixelsWide, pixelsHigh, cut);
            }
        });
        if (texture == null) {
            return false;
        }
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(size / (float)Math.max(pixelsWide, pixelsHigh));
        boolean drawn = canvas.image(texture, 0, 0, pixelsWide, pixelsHigh, Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    public static boolean notchedPicture(HudCanvas canvas, String key, final int[] argb, final int pixelsWide, final int pixelsHigh, float x, float y, float size, float cut) {
        if (argb == null || pixelsWide <= 0 || pixelsHigh <= 0 || argb.length < pixelsWide * pixelsHigh) {
            return false;
        }
        final int step = Math.max(0, Math.round(cut / Math.max(1.0f, size) * (float)Math.min(pixelsWide, pixelsHigh)));
        Object texture = Gfx.texture(canvas, "pn." + key + "." + step, pixelsWide, pixelsHigh, new Source(){

            @Override
            public int[] pixels() {
                return Gfx.notched(argb, pixelsWide, pixelsHigh, step);
            }
        });
        if (texture == null) {
            return false;
        }
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(size / (float)Math.max(pixelsWide, pixelsHigh));
        boolean drawn = canvas.image(texture, 0, 0, pixelsWide, pixelsHigh, Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    static int[] notched(int[] argb, int width, int height, int step) {
        int[] out = new int[width * height];
        System.arraycopy(argb, 0, out, 0, out.length);
        int c = Math.min(step, Math.min(width, height) / 3);
        for (int y = 0; y < c; ++y) {
            for (int x = 0; x < c; ++x) {
                out[y * width + x] = 0;
                out[y * width + width - 1 - x] = 0;
                out[(height - 1 - y) * width + x] = 0;
                out[(height - 1 - y) * width + width - 1 - x] = 0;
            }
        }
        return out;
    }

    static int[] rounded(int[] argb, int width, int height, int radius) {
        int[] out = new int[width * height];
        System.arraycopy(argb, 0, out, 0, out.length);
        int r = Math.min(radius, Math.min(width, height) / 2);
        if (r <= 0) {
            return out;
        }
        for (int y = 0; y < r; ++y) {
            for (int x = 0; x < r; ++x) {
                float keep = Masks.coverage(x, y, r, r, 0.0f);
                Gfx.fade(out, width, x, y, keep);
                Gfx.fade(out, width, width - 1 - x, y, keep);
                Gfx.fade(out, width, x, height - 1 - y, keep);
                Gfx.fade(out, width, width - 1 - x, height - 1 - y, keep);
            }
        }
        return out;
    }

    private static void fade(int[] pixels, int width, int x, int y, float keep) {
        int i = y * width + x;
        int alpha = Math.round((float)(pixels[i] >>> 24 & 0xFF) * keep);
        pixels[i] = alpha << 24 | pixels[i] & 0xFFFFFF;
    }

    public static boolean image(HudCanvas canvas, String key, final int[] argb, int pixelsWide, int pixelsHigh, float x, float y, float width, float height) {
        if (argb == null || pixelsWide <= 0 || pixelsHigh <= 0 || argb.length < pixelsWide * pixelsHigh) {
            return false;
        }
        Object texture = Gfx.texture(canvas, "i." + key, pixelsWide, pixelsHigh, new Source(){

            @Override
            public int[] pixels() {
                return argb;
            }
        });
        if (texture == null) {
            return false;
        }
        int scale = Math.max(1, canvas.guiScale());
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        boolean drawn = canvas.image(texture, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round(width * (float)scale), Math.round(height * (float)scale), Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    public static synchronized void forget() {
        TEXTURES.clear();
    }

    static {
        alpha = 1.0f;
        cutCorners = true;
    }

    static interface Source {
        public int[] pixels();
    }

    private static final class CornerMask
    implements Source {
        final int radius;
        final float line;
        int corner;

        CornerMask(int radius, float line) {
            this.radius = radius;
            this.line = line;
        }

        @Override
        public int[] pixels() {
            int[] mask = this.line < 0.0f ? Masks.corner(this.radius) : Masks.ring(this.radius, this.line);
            return Masks.mirror(mask, this.radius, this.radius, this.corner == 1 || this.corner == 3, this.corner == 2 || this.corner == 3);
        }
    }
}

