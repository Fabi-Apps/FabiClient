/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import java.awt.image.BufferedImage;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.visual.loading.LoadingArt;
import net.millida.core.hud.visual.loading.LoadingEase;
import net.millida.core.hud.visual.loading.LoadingFinale;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.menu.LogoLayout;

final class LoadingMark {
    static final float INTRO_MS = 700.0f;
    static final float BUILD_END_MS = 0.0f;
    static final float FADE_MS = 450.0f;
    static final float DRIFT_MS = 700.0f;
    static final float START_ZOOM = 0.94f;
    static final float DRIFT = 0.35f;
    static final float EXIT_START = 0.3f;
    static final float EXIT_SPAN = 0.7f;
    static final float LEAVE = 0.75f;
    static final float DIM = 0.28f;
    static final float MARK_SHARE = 0.35f;
    static final int BACKGROUND = 4044116;
    static final int WHITE = 0xFFFFFF;
    static final float CORNER_ALPHA = 0.6f;
    static final int WORD_WIDTH = 1024;
    static final int WORD_HEIGHT = 144;
    static final String WORD_PATH = "/assets/millida/textures/gui/loading/word.png";
    static final String LOGO_PATH = "/assets/millida/textures/gui/logo.png";
    static final float GAP = 0.4f;
    static final float WORD_ASPECT = 7.111111f;
    static final float TOTAL = 8.511111f;
    static final float FULL_WIDTH_SHARE = 0.72f;
    static final float FULL_HEIGHT_SHARE = 0.2f;
    static final float FULL_CENTRE_Y = 0.42f;
    static final float COMPACT_WIDTH_SHARE = 0.3f;
    static final float COMPACT_HEIGHT_SHARE = 0.1f;
    static final float CORNER_HEIGHT_SHARE = 0.03f;
    static final float CORNER_MIN_SIDE = 7.0f;
    static final float CORNER_MARGIN = 1.3f;
    private static final Object LOCK = new Object();
    private static final Object UNSUPPORTED = new Object();
    private static Object word;
    private static Object logo;
    private static int logoWidth;
    private static int logoHeight;

    private LoadingMark() {
    }

    static Place centre(int width, int height, boolean compact) {
        float centreY;
        float side;
        if (compact) {
            side = Math.min((float)width * 0.3f / 8.511111f, (float)height * 0.1f);
            centreY = (float)height * 0.5f;
        } else {
            side = Math.min((float)width * 0.72f / 8.511111f, (float)height * 0.2f);
            centreY = (float)height * 0.42f;
        }
        return new Place(side, (float)width / 2.0f - side * 8.511111f / 2.0f, centreY - side / 2.0f);
    }

    static Place corner(int width, int height) {
        float side = Math.max(7.0f, 72.0f * (float)width / 1440.0f);
        return new Place(side, ((float)width - side * 8.511111f) / 2.0f, Math.max(24.0f * (float)width / 1440.0f, (float)height * 122.0f / 900.0f));
    }

    static float appear(float introClock) {
        return LoadingEase.smooth(introClock / 450.0f);
    }

    static float settle(float introClock) {
        return LoadingEase.outCubic(introClock / 700.0f);
    }

    static float markLit(float progress) {
        return LoadingEase.clamp(progress / 0.35f);
    }

    static float wordLit(float progress) {
        return LoadingEase.clamp((progress - 0.35f) / 0.65f);
    }

    static float flight(float fadeOut) {
        return fadeOut < 0.0f ? 0.0f : LoadingEase.outCubic((fadeOut - 0.3f) / 0.7f);
    }

    static float leave(float fadeOut) {
        return fadeOut < 1.0f ? 1.0f : 1.0f - LoadingEase.smooth((fadeOut - 1.0f) / 0.75f);
    }

    static void paint(HudCanvas canvas, LoadingFrame frame, int width, int height) {
        float progress;
        boolean compact = frame.fadeIn >= 0.0f;
        Place at = LoadingMark.centre(width, height, compact);
        float[] spot = LogoLayout.spot(canvas, width, height);
        Place to = new Place(spot[3], spot[0] - spot[3] * 8.511111f / 2.0f, spot[1] - spot[3] / 2.0f);
        float settle = LoadingMark.settle(frame.introClock);
        float fly = LoadingMark.flight(frame.fadeOut);
        float in = LoadingMark.appear(frame.introClock) * frame.arrival;
        float alpha = (in + (1.0f - in) * fly) * LoadingMark.leave(frame.fadeOut);
        float zoom = 0.94f + 0.060000002f * settle;
        float rise = (1.0f - settle) * 0.35f * at.side;
        float ms = LoadingFinale.clock(frame.fadeOut);
        float side = (at.side * zoom + (to.side - at.side * zoom) * fly) * LoadingFinale.breath(ms);
        float cx = at.centreX() + (to.centreX() - at.centreX()) * fly;
        float cy = at.centreY() + rise * (1.0f - fly) + (to.centreY() - at.centreY() - rise) * fly;
        if (fly >= 1.0f) {
            side = to.side;
            cx = to.centreX();
            cy = to.centreY();
        }
        float f = progress = frame.fadeOut >= 0.0f ? 1.0f : frame.progress;
        if (frame.fadeOut >= 0.0f) {
            LoadingFinale.halo(canvas, cx, cy, side, alpha, ms);
        }
        float menu = LoadingEase.smooth(fly / 0.4f);
        LoadingMark.draw(canvas, LoadingMark.logo(canvas), LoadingMark.word(canvas), cx, cy, side, alpha * (1.0f - menu), LoadingMark.markLit(progress), LoadingMark.wordLit(progress));
        if (menu > 0.0f && alpha > 0.0f) {
            Gfx.pushAlpha(alpha * menu);
            canvas.push();
            canvas.translate(cx, cy);
            canvas.scale(side / to.side);
            canvas.translate(-spot[0], -spot[1]);
            LogoLayout.drawFor(canvas, width, height);
            canvas.pop();
            Gfx.popAlpha();
        }
        if (frame.fadeOut >= 0.0f && LoadingFinale.active(ms)) {
            LoadingFinale.sparks(canvas, cx, cy, side, alpha, ms);
        }
    }

    private static void draw(HudCanvas canvas, Object logoTex, Object texture, float centreX, float centreY, float side, float alpha, float mark, float word) {
        if (alpha <= 0.0f || side <= 0.0f) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        float total = side * 8.511111f * (float)scale;
        float left = centreX * (float)scale - total / 2.0f;
        float top = centreY * (float)scale - side * (float)scale / 2.0f;
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        if (logoTex != null && logoWidth > 0 && logoHeight > 0) {
            int lx = Math.round(left);
            int ly = Math.round(top);
            int lSide = Math.round(side * (float)scale);
            canvas.imageRegion(logoTex, lx, ly, lSide, lSide, logoWidth, logoHeight, 0, 0, logoWidth, logoHeight, LoadingMark.argb(alpha * (0.28f + 0.72f * LoadingEase.clamp(mark))));
        }
        if (texture != null) {
            int x0 = Math.round(left + side * (float)scale * 1.4f);
            int x1 = Math.round(left + total);
            int y0 = Math.round(top);
            int y1 = Math.round(top + side * (float)scale);
            canvas.imageRegion(texture, x0, y0, x1 - x0, y1 - y0, 1024, 144, 0, 0, 1024, 144, LoadingMark.argb(alpha * 0.28f));
            int lit = Math.round(1024.0f * LoadingEase.clamp(word));
            if (lit > 0) {
                int edge = x0 + Math.round((float)((x1 - x0) * lit) / 1024.0f);
                canvas.imageRegion(texture, x0, y0, edge - x0, y1 - y0, 1024, 144, 0, 0, lit, 144, LoadingMark.argb(alpha));
            }
        }
        canvas.pop();
    }

    private static int argb(float alpha) {
        return Math.round(255.0f * LoadingEase.clamp(alpha)) << 24 | 0xFFFFFF;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void forgetWord() {
        Object object = LOCK;
        synchronized (object) {
            word = null;
            logo = null;
            logoWidth = 0;
            logoHeight = 0;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Object logo(HudCanvas canvas) {
        Object object = LOCK;
        synchronized (object) {
            if (logo == null) {
                Object made = null;
                BufferedImage image = LoadingArt.image(LOGO_PATH);
                if (image != null && image.getWidth() > 0 && image.getHeight() > 0) {
                    int w = image.getWidth();
                    int h = image.getHeight();
                    int[] pixels = image.getRGB(0, 0, w, h, null, 0, w);
                    for (int i = 0; i < pixels.length; ++i) {
                        int px = pixels[i];
                        int sa = px >>> 24 & 0xFF;
                        int r = px >>> 16 & 0xFF;
                        int g = px >>> 8 & 0xFF;
                        int b = px & 0xFF;
                        int lum = Math.max(r, Math.max(g, b));
                        int a = lum < 24 ? 0 : Math.min(255, lum) * sa / 255;
                        pixels[i] = a << 24 | 0xFFFFFF;
                    }
                    try {
                        made = canvas.texture("loading.logo", w, h, pixels);
                        logoWidth = w;
                        logoHeight = h;
                    }
                    catch (RuntimeException unsupported) {
                        made = null;
                    }
                }
                logo = made == null ? UNSUPPORTED : made;
            }
            return logo == UNSUPPORTED ? null : logo;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Object word(HudCanvas canvas) {
        Object object = LOCK;
        synchronized (object) {
            if (word == null) {
                Object made = null;
                BufferedImage image = LoadingArt.image(WORD_PATH);
                if (image != null && image.getWidth() == 1024 && image.getHeight() == 144) {
                    try {
                        made = canvas.texture("loading.word", 1024, 144, image.getRGB(0, 0, 1024, 144, null, 0, 1024));
                    }
                    catch (RuntimeException unsupported) {
                        made = null;
                    }
                }
                word = made == null ? UNSUPPORTED : made;
            }
            return word == UNSUPPORTED ? null : word;
        }
    }

    static void bar(HudCanvas canvas, LoadingFrame frame, int width, int height) {
        boolean compact = frame.fadeIn >= 0.0f;
        Place at = LoadingMark.centre(width, height, compact);
        float length = at.width();
        float thick = Math.max(5.0f, (float)Math.round((float)height * (compact ? 0.018f : 0.03f)));
        float y = compact ? at.top + at.side * 1.9f : (float)height * 0.66f;
        int scale = Math.max(1, canvas.guiScale());
        int x0 = Math.round(((float)width / 2.0f - length / 2.0f) * (float)scale);
        int x1 = Math.round(((float)width / 2.0f + length / 2.0f) * (float)scale);
        int y0 = Math.round(y * (float)scale);
        int y1 = Math.round((y + thick) * (float)scale);
        int line = scale;
        int fill = -1;
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        Gfx.pushAlpha(frame.bar);
        canvas.fill(x0, y0, x1, y0 + line, fill);
        canvas.fill(x0, y1 - line, x1, y1, fill);
        canvas.fill(x0, y0 + line, x0 + line, y1 - line, fill);
        canvas.fill(x1 - line, y0 + line, x1, y1 - line, fill);
        int inner0 = x0 + 2 * line;
        int inner1 = x1 - 2 * line;
        int filled = Math.round((float)(inner1 - inner0) * frame.progress);
        if (filled > 0) {
            canvas.fill(inner0, y0 + 2 * line, inner0 + filled, y1 - 2 * line, fill);
        }
        Gfx.popAlpha();
        canvas.pop();
    }

    static final class Place {
        final float side;
        final float left;
        final float top;

        Place(float side, float left, float top) {
            this.side = side;
            this.left = left;
            this.top = top;
        }

        float width() {
            return this.side * 8.511111f;
        }

        float centreX() {
            return this.left + this.width() / 2.0f;
        }

        float centreY() {
            return this.top + this.side / 2.0f;
        }
    }
}

