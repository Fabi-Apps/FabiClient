/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.menu.LogoLayout;

final class Ds {
    static final Type.Face BOLD = Type.Face.BOLD;
    static final Type.Face TEXT = Type.Face.REGULAR;
    final HudCanvas canvas;
    final float u;
    final float width;
    final float height;
    static final float SHADOW_FROM = 20.0f;

    Ds(HudCanvas canvas, int guiWidth, int guiHeight, float u) {
        this.canvas = canvas;
        this.u = u;
        this.width = (float)guiWidth / u;
        this.height = (float)guiHeight / u;
    }

    float centred(float w) {
        return LogoLayout.centred(this.canvas, this.u, this.width, w);
    }

    void rect(float x, float y, float w, float h, int argb) {
        Gfx.rect(this.canvas, x * this.u, y * this.u, w * this.u, h * this.u, argb);
    }

    void plate(float x, float y, float w, float h, float cut, int fill, int ring, float ringWidth, int hi, float hiHeight, int lo, float loHeight) {
        Px.bevel(this.canvas, x * this.u, y * this.u, w * this.u, h * this.u, cut * this.u, fill, hi, hiHeight * this.u, lo, loHeight * this.u);
        if (ring != 0) {
            Gfx.notchRing(this.canvas, x * this.u, y * this.u, w * this.u, h * this.u, cut * this.u, ringWidth * this.u, ring);
        }
    }

    void notch(float x, float y, float w, float h, float cut, int argb) {
        Gfx.notch(this.canvas, x * this.u, y * this.u, w * this.u, h * this.u, cut * this.u, argb);
    }

    void ring(float x, float y, float w, float h, float cut, float thickness, int argb) {
        Gfx.notchRing(this.canvas, x * this.u, y * this.u, w * this.u, h * this.u, cut * this.u, thickness * this.u, argb);
    }

    float text(String text, float x, float y, Type.Face face, float size, int argb) {
        return Type.draw(this.canvas, text, x * this.u, y * this.u, face, size * this.u, argb) / this.u;
    }

    float measure(String text, Type.Face face, float size) {
        return Type.width(this.canvas, text, face, size * this.u) / this.u;
    }

    float textMid(String text, float x, float middle, Type.Face face, float size, int argb) {
        float top = middle * this.u - Type.figureMiddle(this.canvas, face, size * this.u);
        if (size >= 20.0f && argb >>> 24 > 128) {
            float off = Math.max(1.0f, (float)Math.round(size / 14.0f * this.u));
            int alpha = (int)((float)(argb >>> 24) * 0.8f) << 24;
            Type.draw(this.canvas, text, x * this.u + off, top + off, face, size * this.u, alpha);
        }
        return Type.draw(this.canvas, text, x * this.u, top, face, size * this.u, argb) / this.u;
    }

    void textMidCentered(String text, float centreX, float middle, Type.Face face, float size, int argb) {
        this.textMid(text, centreX - this.measure(text, face, size) / 2.0f, middle, face, size, argb);
    }

    String fit(String text, Type.Face face, float size, float maxWidth) {
        return Type.fit(this.canvas, text, face, size * this.u, maxWidth * this.u);
    }

    boolean icon(String name, float x, float y, float size, int argb) {
        return PxArt.icon(this.canvas, name, x * this.u, y * this.u, size * this.u, true, argb);
    }

    boolean modeIcon(String code, float x, float y, float size) {
        return PxArt.modeIcon(this.canvas, code, x * this.u, y * this.u, size * this.u);
    }

    boolean item(String name, float x, float y, float size, int argb) {
        return PxArt.item(this.canvas, name, x * this.u, y * this.u, size * this.u, argb);
    }

    float picture(String file, float x, float y, float h) {
        float w = h * this.aspect(file);
        PxArt.picture(this.canvas, file, x * this.u, y * this.u, w * this.u, h * this.u);
        return w;
    }

    float aspect(String file) {
        return PxArt.aspect(file);
    }

    void clip(float x, float y, float w, float h) {
        this.canvas.clip(Math.round(x * this.u), Math.round(y * this.u), Math.round((x + w) * this.u), Math.round((y + h) * this.u));
    }

    void unclip() {
        this.canvas.unclip();
    }
}

