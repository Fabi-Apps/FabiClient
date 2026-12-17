/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.Motion;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.SignIn;

final class HubFrame {
    final HudCanvas canvas;
    final Theme theme;
    final MenuLook look;
    final int mouseX;
    final int mouseY;
    final long now;
    final boolean live;
    final int screenWidth;
    final int screenHeight;
    private final HubView view;
    private final Hits hits;
    private final Motion motion;
    private float clipLeft = -3.4028235E38f;
    private float clipTop = -3.4028235E38f;
    private float clipRight = Float.MAX_VALUE;
    private float clipBottom = Float.MAX_VALUE;
    static final Runnable SIGN_IN = new Runnable(){

        @Override
        public void run() {
            SignIn.open(new Runnable(){

                @Override
                public void run() {
                }
            });
        }
    };

    HubFrame(HubView view, HudCanvas canvas, Theme theme, MenuLook look, Hits hits, Motion motion, int mouseX, int mouseY, long now, boolean live, int screenWidth, int screenHeight) {
        this.view = view;
        this.canvas = canvas;
        this.theme = theme;
        this.look = look;
        this.hits = hits;
        this.motion = motion;
        this.mouseX = live ? mouseX : -100000;
        this.mouseY = live ? mouseY : -100000;
        this.now = now;
        this.live = live;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    HubFrame pointer(int x, int y) {
        HubFrame out = new HubFrame(this.view, this.canvas, this.theme, this.look, this.hits, this.motion, x, y, this.now, this.live, this.screenWidth, this.screenHeight);
        out.clipLeft = this.clipLeft;
        out.clipTop = this.clipTop;
        out.clipRight = this.clipRight;
        out.clipBottom = this.clipBottom;
        return out;
    }

    HubFrame within(float x, float y, float width, float height) {
        boolean inside = (float)this.mouseX >= x && (float)this.mouseX < x + width && (float)this.mouseY >= y && (float)this.mouseY < y + height;
        HubFrame out = this.pointer(inside ? this.mouseX : -100000, inside ? this.mouseY : -100000);
        out.clipLeft = Math.max(this.clipLeft, x);
        out.clipTop = Math.max(this.clipTop, y);
        out.clipRight = Math.min(this.clipRight, x + width);
        out.clipBottom = Math.min(this.clipBottom, y + height);
        return out;
    }

    HubView view() {
        return this.view;
    }

    float u(float mock) {
        return this.look.u(mock);
    }

    int ui(float mock) {
        return this.look.ui(mock);
    }

    boolean modern() {
        return this.look.modern;
    }

    boolean over(float x, float y, float width, float height) {
        return this.live && (float)this.mouseX >= x && (float)this.mouseX < x + width && (float)this.mouseY >= y && (float)this.mouseY < y + height;
    }

    float hover(String key, boolean over) {
        return this.motion.to(key, over ? 1.0f : 0.0f, this.now, 120L);
    }

    float ease(String key, float target) {
        return this.motion.to(key, target, this.now, 120L);
    }

    void snap(String key, float value) {
        this.motion.snap(key, value, this.now);
    }

    void hit(float x, float y, float width, float height, final Runnable action) {
        this.hit(x, y, width, height, new Hits.Action(){

            @Override
            public void run(int button) {
                action.run();
            }
        });
    }

    void hit(float x, float y, float width, float height, Hits.Action action) {
        float left = Math.max(x, this.clipLeft);
        float top = Math.max(y, this.clipTop);
        float right = Math.min(x + width, this.clipRight);
        float bottom = Math.min(y + height, this.clipBottom);
        if (this.live && right > left && bottom > top) {
            this.hits.add(Math.round(left), Math.round(top), Math.round(right - left), Math.round(bottom - top), action);
        }
    }

    float text(String text, float x, float y, float size, int colour) {
        return Type.draw(this.canvas, text, x, y, Type.Face.REGULAR, size, colour);
    }

    float bold(String text, float x, float y, float size, int colour) {
        return Type.draw(this.canvas, text, x, y, Type.Face.BOLD, size, colour);
    }

    float width(String text, float size, boolean bold) {
        return Type.width(this.canvas, text, bold ? Type.Face.BOLD : Type.Face.REGULAR, size);
    }

    String fit(String text, float size, boolean bold, float width) {
        return Type.fit(this.canvas, text, bold ? Type.Face.BOLD : Type.Face.REGULAR, size, Math.max(0.0f, width));
    }

    void icon(String name, float x, float y, float size, int tint) {
        PxArt.icon(this.canvas, name, x, y, size, true, tint);
    }

    void picture(String name, float x, float y, float size) {
        PxArt.icon(this.canvas, name, x, y, size, false, -1);
    }

    void rect(float x, float y, float width, float height, int argb) {
        Gfx.rect(this.canvas, x, y, width, height, argb);
    }

    void spinner(float cx, float cy, float radius, int tint) {
        int alphaMax = tint >>> 24;
        float dot = this.u(3.0f);
        for (int i = 0; i < 8; ++i) {
            double angle = (double)i * Math.PI / 4.0;
            float alpha = (float)((((long)i - this.now / 90L) % 8L + 8L) % 8L) / 8.0f;
            Gfx.rect(this.canvas, cx + (float)Math.cos(angle) * radius - dot / 2.0f, cy + (float)Math.sin(angle) * radius - dot / 2.0f, dot, dot, Math.round((float)alphaMax * alpha) << 24 | tint & 0xFFFFFF);
        }
    }

    void panel(float x, float y, float width, float height) {
        this.look.panel(this.canvas, x, y, width, height);
    }

    void plate(float x, float y, float width, float height, int colour) {
        if (this.look.modern) {
            Gfx.roundRect(this.canvas, x, y, width, height, this.u(8.0f), colour);
            return;
        }
        Px.bevel(this.canvas, x, y, width, height, this.u(4.0f), colour, 0x4DFFFFFF, this.u(3.0f), 0x4D000000, this.u(4.0f));
    }

    void caption(String text, float x, float y) {
        this.look.caption(this.canvas, text, x, y);
    }

    void line(float x, float y, float width) {
        Gfx.rect(this.canvas, x, y, width, Math.max(this.u(1.0f), 1.0f / (float)Math.max(1, this.canvas.guiScale())), 0xFFFFFFF);
    }

    void button(float x, float y, float width, float height, String label, MenuLook.Kind kind, String key, Runnable action) {
        boolean over = this.over(x, y, width, height);
        float lit = this.hover(key, over);
        this.look.button(this.canvas, x, y, width, height, label, kind, lit, false, this.u(12.0f));
        this.hit(x, y, width, height, action);
    }

    float buttonWidth(String label) {
        return this.width(label, this.u(12.0f), true) + this.u(28.0f);
    }

    float chip(float x, float y, String label, String count, boolean on, String key, Runnable action) {
        float size = this.u(13.0f);
        float probe = this.u(32.0f) + this.width(label, size, true) + (count == null ? 0.0f : this.width(count, size, false) + this.u(10.0f));
        boolean over = this.over(x, y, probe, this.u(34.0f));
        float width = this.look.chip(this.canvas, x, y, label, count, on, this.hover(key, over));
        this.hit(x, y, width, this.u(34.0f), action);
        return width;
    }

    void iconButton(float x, float y, float size, String icon, String key, Runnable action) {
        boolean over = this.over(x, y, size, size);
        this.look.iconButton(this.canvas, x, y, size, size, icon, this.hover(key, over), false);
        this.hit(x, y, size, size, action);
    }

    void glyphButton(float x, float y, float size, String icon, boolean on, String key, Runnable action) {
        boolean over = this.over(x, y, size, size);
        float lit = this.hover(key, over);
        if (lit > 0.0f) {
            int wash = Math.round(lit * 20.0f) << 24 | 0xFFFFFF;
            if (this.look.modern) {
                Gfx.roundRect(this.canvas, x, y, size, size, this.u(6.0f), wash);
            } else {
                Gfx.rect(this.canvas, x, y, size, size, wash);
            }
        }
        int ink = on ? -10566067 : MenuLook.mix(-2131890194, -1183762, lit);
        float glyph = this.u(16.0f);
        this.icon(icon, x + (size - glyph) / 2.0f, y + (size - glyph) / 2.0f, glyph, ink);
        this.hit(x, y, size, size, action);
    }

    float toggle(float x, float y, boolean on, String key, Runnable action) {
        float progress = this.ease(key, on ? 1.0f : 0.0f);
        this.look.toggle(this.canvas, x, y, progress);
        this.hit(x, y, this.u(42.0f), this.u(22.0f), action);
        return this.u(42.0f);
    }

    void slider(float x, float y, float width, float fraction, String key, Slide slide) {
        float height = this.u(22.0f);
        float track = this.u(6.0f);
        float ty = y + (height - track) / 2.0f;
        float clamped = Math.max(0.0f, Math.min(1.0f, fraction));
        float knob = this.u(14.0f);
        float kx = x + (width - knob) * clamped;
        float lit = this.hover(key, this.over(x, y, width, height));
        if (this.look.modern) {
            Gfx.roundRect(this.canvas, x, ty, width, track, track / 2.0f, 0x24FFFFFF);
            Gfx.roundRect(this.canvas, x, ty, Math.max(track, kx + knob / 2.0f - x), track, track / 2.0f, MenuLook.ACCENT);
            Gfx.circle(this.canvas, kx + knob / 2.0f, y + height / 2.0f, knob / 2.0f, MenuLook.mix(-1644314, -1, lit));
        } else {
            Px.bevel(this.canvas, x, ty, width, track, 0.0f, -15790063, Integer.MIN_VALUE, this.u(2.0f), 0, 0.0f);
            Px.bevel(this.canvas, x, ty, Math.max(0.0f, kx + knob / 2.0f - x), track, 0.0f, MenuLook.ACCENT, MenuLook.ACCENT_HI, this.u(1.0f), MenuLook.ACCENT_LO, this.u(1.0f));
            Px.bevel(this.canvas, kx, y + this.u(2.0f), knob, height - this.u(4.0f), this.u(2.0f), MenuLook.mix(-7565419, -1, lit), 0x40FFFFFF, this.u(2.0f), 0x4D000000, this.u(3.0f));
        }
        this.view.slider(this, x, y, width, height, slide);
    }

    void signIn(float x, float y, float width, float height, String icon, String title, String key) {
        float bh = this.u(34.0f);
        float block = this.u(48.0f) + this.u(12.0f) + this.u(16.0f) * 1.3f + this.u(16.0f) + bh;
        float top = y + Math.max(this.u(8.0f), (height - block) / 2.0f);
        this.empty(x, top, width, block - bh - this.u(16.0f), icon, title, null);
        String label = Lang.tr("hub.signin");
        float bw = this.buttonWidth(label);
        this.button(x + (width - bw) / 2.0f, top + block - bh, bw, bh, label, MenuLook.Kind.GREEN, key, SIGN_IN);
    }

    void empty(float x, float y, float width, float height, String icon, String title, String hint) {
        float size = this.u(48.0f);
        float titleSize = this.u(16.0f);
        float hintSize = this.u(13.0f);
        List<String> lines = this.wrap(hint, hintSize, false, Math.min(width - this.u(24.0f), this.u(300.0f)));
        float total = size + this.u(12.0f) + titleSize * 1.3f + this.u(8.0f) + (float)lines.size() * hintSize * 1.35f;
        float top = y + Math.max(this.u(8.0f), (height - total) / 2.0f);
        this.icon(icon, x + (width - size) / 2.0f, top, size, -2131890194);
        float ty = top + size + this.u(12.0f);
        String shown = this.fit(title, titleSize, true, width - this.u(24.0f));
        this.bold(shown, x + (width - this.width(shown, titleSize, true)) / 2.0f, ty, titleSize, -1183762);
        ty += titleSize * 1.3f + this.u(8.0f);
        for (String line : lines) {
            this.text(line, x + (width - this.width(line, hintSize, false)) / 2.0f, ty, hintSize, -2131890194);
            ty += hintSize * 1.35f;
        }
    }

    List<String> wrap(String text, float size, boolean bold, float width) {
        ArrayList<String> out = new ArrayList<String>();
        if (text == null) {
            return out;
        }
        for (String paragraph : text.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ", -1)) {
                String next;
                String string = next = line.length() == 0 ? word : line + " " + word;
                if (line.length() > 0 && this.width(next, size, bold) > width) {
                    out.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                } else {
                    line.setLength(0);
                    line.append(next);
                }
                while (line.length() > 1 && this.width(line.toString(), size, bold) > width) {
                    int cut;
                    for (cut = line.length() - 1; cut > 1 && this.width(line.substring(0, cut), size, bold) > width; --cut) {
                    }
                    out.add(line.substring(0, cut));
                    line.delete(0, cut);
                }
            }
            out.add(line.toString());
        }
        return out;
    }

    void say(String text) {
        this.view.say(text, this.now);
    }

    static interface Slide {
        public void to(float var1);
    }
}

