/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.Locale;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuPalette;

final class MenuLook {
    static final float MOCK_WIDTH = 1200.0f;
    static final float MOCK_HEIGHT = 780.0f;
    static final float MAX_K = 0.66f;
    static final int EDGE = -16777216;
    static final int WINDOW = -15000545;
    static final int PANEL = -14803168;
    static final int ROW = -14474201;
    static final int ROW_HOVER = -14013650;
    static final int WELL = -15790063;
    static final int INPUT = -15329512;
    static final int BUTTON = -14013650;
    static final int LINE = -14013650;
    static final int TILE_EDGE = -13947599;
    static final int TEXT = -1183762;
    static final int TEXT_2 = -1460801554;
    static final int TEXT_3 = -2131890194;
    static final int BASE_ACCENT = -10566067;
    static final int BASE_ACCENT_HI = -7938954;
    static final int BASE_ACCENT_LO = -12939474;
    static final int BASE_ACCENT_EDGE = -13665756;
    static final int BASE_ACCENT_HOVER = -9382561;
    static final int BASE_ON_ACCENT = -16375794;
    static final int BASE_SWITCH_ON = -13996512;
    static int ACCENT = -10566067;
    static int ACCENT_HI = -7938954;
    static int ACCENT_LO = -12939474;
    static int ACCENT_EDGE = -13665756;
    static int ACCENT_HOVER = -9382561;
    static int ON_ACCENT = -16375794;
    static int SWITCH_ON = -13996512;
    static final int KNOB = -7565419;
    static final int KNOB_ON_LO = -4670282;
    static final int GOLD = -10179;
    static final int DANGER = -1750963;
    static final int M_WINDOW = -15592684;
    static final int M_PANEL = -15263718;
    static final int M_ROW = -15066339;
    static final int M_ROW_HOVER = -14671580;
    static final int M_BUTTON = -14474201;
    static final int M_BUTTON_HOVER = -13947856;
    static final int M_INPUT = -15855856;
    static final int M_ON = -15260646;
    static final int BASE_M_ON_RING = -12613068;
    static final int BASE_M_ON_RING_HOVER = -11557821;
    static int M_ON_RING = -12613068;
    static int M_ON_RING_HOVER = -11557821;
    static final int M_RING = 0x14FFFFFF;
    static final int M_ROW_RING = 0xFFFFFFF;
    static final int M_ROW_RING_HOVER = 0x24FFFFFF;
    static final int M_TAB_TEXT = -6644317;
    static final int M_SWITCH_OFF = 0x24FFFFFF;
    static final int M_CAPTION = 1727133170;
    final float k;
    final boolean modern;

    MenuLook(float k) {
        this(k, false);
    }

    MenuLook(float k, boolean modern) {
        this.k = k;
        this.modern = modern;
    }

    static MenuLook fit(int screenWidth, int screenHeight) {
        return MenuLook.fit(screenWidth, screenHeight, false);
    }

    static MenuLook fit(int screenWidth, int screenHeight, boolean modern) {
        return MenuLook.fit(screenWidth, screenHeight, modern, 1.0f);
    }

    static MenuLook fit(int screenWidth, int screenHeight, boolean modern, float scale) {
        float room = Math.min(((float)screenWidth - 16.0f) / 1200.0f, ((float)screenHeight - 12.0f) / 780.0f);
        float k = Math.min(room, Math.min(0.66f, room) * scale);
        return new MenuLook(Math.max(0.3f, k), modern);
    }

    static boolean modern(String themeId) {
        return "modern".equals(themeId);
    }

    float u(float mock) {
        return mock * this.k;
    }

    int ui(float mock) {
        return Math.round(mock * this.k);
    }

    private void ring(HudCanvas canvas, float x, float y, float width, float height, float radius, int argb) {
        Gfx.outline(canvas, x, y, width, height, this.u(radius), Math.max(this.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), argb);
    }

    private void flat(HudCanvas canvas, float x, float y, float width, float height, float radius, int fill, int ring) {
        Gfx.roundRect(canvas, x, y, width, height, this.u(radius), fill);
        if (ring >>> 24 != 0) {
            this.ring(canvas, x, y, width, height, radius, ring);
        }
    }

    static void paint(Theme theme) {
        MenuPalette palette = MenuPalette.of(theme);
        ACCENT = palette.accent;
        ACCENT_HI = palette.accentHi;
        ACCENT_LO = palette.accentLo;
        ACCENT_EDGE = palette.accentEdge;
        ACCENT_HOVER = palette.accentHover;
        ON_ACCENT = palette.onAccent;
        SWITCH_ON = palette.switchOn;
        M_ON_RING = palette.onRing;
        M_ON_RING_HOVER = palette.onRingHover;
    }

    void window(HudCanvas canvas, float x, float y, float width, float height) {
        if (this.modern) {
            Gfx.dropShadow(canvas, x, y + this.u(30.0f), width, height, this.u(18.0f), this.u(70.0f), -1946157056);
            this.flat(canvas, x, y, width, height, 18.0f, -15592684, 0x14FFFFFF);
            return;
        }
        Gfx.dropShadow(canvas, x, y + this.u(24.0f), width, height, this.u(5.0f), this.u(60.0f), -1946157056);
        Px.framed(canvas, x, y, width, height, this.u(5.0f), -16777216, this.u(3.0f), this.u(4.0f), -15000545, 0xAFFFFFF, this.u(3.0f), 0x73000000, this.u(5.0f));
    }

    void tab(HudCanvas canvas, float x, float y, float width, float height, int colour, String label, int key, String icon, boolean selected, float hover) {
        float iconSize;
        int fill;
        if (this.modern) {
            this.modernTab(canvas, x, y, width, height, colour, label, key, icon, selected, hover);
            return;
        }
        int n = fill = selected ? colour : Px.dim(colour, 0.85f + 0.15f * hover, 0.85f + 0.15f * hover);
        if (selected) {
            Px.framed(canvas, x, y, width, height, this.u(5.0f), -1, this.u(3.0f), this.u(3.0f), fill, 0x40FFFFFF, this.u(3.0f), 0x4D000000, this.u(6.0f));
        } else {
            Px.bevel(canvas, x, y, width, height, this.u(5.0f), fill, 0x38FFFFFF, this.u(3.0f), 0x4D000000, this.u(5.0f));
        }
        if (MenuLook.colourIcon(icon)) {
            iconSize = Math.max(this.u(16.0f), Math.min(this.u(32.0f), height - this.u(38.0f)));
            float lift = this.u(2.0f) * hover;
            PxArt.icon(canvas, icon, x + width - iconSize - this.u(10.0f), y + height - iconSize - this.u(9.0f) - lift, iconSize, false, -1);
        } else {
            canvas.clip(Math.round(x + this.u(3.0f)), Math.round(y + this.u(3.0f)), Math.round(x + width - this.u(3.0f)), Math.round(y + height - this.u(5.0f)));
            iconSize = Math.min(this.u(58.0f), height - this.u(14.0f));
            PxArt.icon(canvas, icon, x + width - iconSize * 0.86f, y + height - iconSize * 0.86f, iconSize, true, selected ? 0x66FFFFFF : 0x47FFFFFF);
            canvas.unclip();
        }
        float labelSize = MenuLook.fitted(canvas, label, width - this.u(20.0f), this.u(15.0f), this.u(10.0f));
        Type.draw(canvas, HudMenu.fitBold(canvas, label, width - this.u(20.0f), labelSize), x + this.u(12.0f), y + this.u(10.0f), Type.Face.BOLD, labelSize, -1);
        if (key > 0) {
            this.pixelKey(canvas, x + this.u(12.0f), y + height - this.u(11.0f) - this.u(21.0f), key, fill, selected);
        }
    }

    private void pixelKey(HudCanvas canvas, float x, float y, int key, int under, boolean selected) {
        String digit = String.valueOf(key);
        float size = this.u(11.0f);
        float h = this.u(21.0f);
        float side = this.u(selected ? 2.0f : 4.0f);
        float w = Math.max(this.u(22.0f), Type.width(canvas, digit, Type.Face.BOLD, size) + this.u(12.0f));
        float sink = selected ? this.u(2.0f) : 0.0f;
        int face = selected ? -1 : Px.blend(under, 0x52000000);
        int lo = selected ? Px.blend(-1, Px.shade(under, -0.25f) & 0xFFFFFF | 0x8C000000) : Px.blend(under, -1728053248);
        Px.bevel(canvas, x, y + sink, w, h - sink, this.u(3.0f), face, selected ? 0 : 0x1AFFFFFF, this.u(1.0f), lo, side);
        float faceH = h - sink - side;
        int ink = selected ? Px.shade(under, -0.3f) : -1;
        Type.draw(canvas, digit, x + (w - Type.width(canvas, digit, Type.Face.BOLD, size)) / 2.0f, y + sink + faceH / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, ink);
    }

    private void modernTab(HudCanvas canvas, float x, float y, float width, float height, int colour, String label, int key, String icon, boolean selected, float hover) {
        int text;
        int n = text = selected ? ON_ACCENT : MenuLook.mix(-6644317, -1, hover);
        if (selected) {
            Gfx.roundRect(canvas, x, y, width, height, this.u(12.0f), ACCENT);
        } else {
            this.flat(canvas, x, y, width, height, 12.0f, MenuLook.mix(-15066339, -14671580, hover), 0xFFFFFFF);
        }
        float pad = this.u(12.0f);
        if (!(!MenuLook.colourIcon(icon) || selected && MenuLook.light(ACCENT))) {
            float iconSize = this.u(24.0f) + this.u(2.0f) * hover;
            PxArt.icon(canvas, icon, x + pad - this.u(1.0f) * hover, y + this.u(9.0f) - this.u(1.5f) * hover, iconSize, false, -1);
        } else {
            PxArt.icon(canvas, icon, x + pad, y + this.u(11.0f), this.u(22.0f), true, selected ? ON_ACCENT : MenuLook.mix(colour, -1, 0.15f * hover));
        }
        float size = MenuLook.fitted(canvas, label, width - pad * 2.0f, this.u(13.0f), this.u(9.0f));
        Type.draw(canvas, HudMenu.fitBold(canvas, label, width - pad * 2.0f, size), x + pad, y + height - this.u(12.0f) - size * 1.2f, Type.Face.BOLD, size, text);
        if (key > 0) {
            this.modernKey(canvas, x + width - this.u(8.0f), y + this.u(8.0f), key, selected, hover);
        }
    }

    static boolean light(int argb) {
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int b = argb & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 > 150;
    }

    private static boolean colourIcon(String icon) {
        return icon != null && icon.startsWith("tab-");
    }

    private void modernKey(HudCanvas canvas, float right, float y, int key, boolean selected, float hover) {
        String digit = String.valueOf(key);
        float size = this.u(10.5f);
        float h = this.u(19.0f);
        float w = Math.max(h, Type.width(canvas, digit, Type.Face.BOLD, size) + this.u(10.0f));
        float x = right - w;
        int base = selected ? 0x33000000 : 0x59000000;
        int face = selected ? 0x26000000 | ON_ACCENT & 0xFFFFFF : MenuLook.mix(0xFFFFFFF, 0x1AFFFFFF, hover);
        int ring = selected ? 0x33000000 | ON_ACCENT & 0xFFFFFF : MenuLook.mix(0x1AFFFFFF, 0x2EFFFFFF, hover);
        Gfx.roundRect(canvas, x, y + this.u(1.5f), w, h, this.u(6.0f), base);
        this.flat(canvas, x, y, w, h, 6.0f, face, ring);
        int ink = selected ? 0xCC000000 | ON_ACCENT & 0xFFFFFF : MenuLook.mix(-1712459794, -419430401, hover);
        Type.draw(canvas, digit, x + (w - Type.width(canvas, digit, Type.Face.BOLD, size)) / 2.0f, y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, ink);
    }

    static float fitted(HudCanvas canvas, String label, float room, float size, float least) {
        float w = Type.width(canvas, label, Type.Face.BOLD, size);
        return w <= room ? size : Math.max(least, size * room / w);
    }

    void tile(HudCanvas canvas, float x, float y, float width, float height, boolean on, float hover) {
        if (this.modern) {
            if (on) {
                this.flat(canvas, x, y, width, height, 12.0f, -15260646, MenuLook.mix(M_ON_RING, M_ON_RING_HOVER, hover));
            } else {
                this.flat(canvas, x, y, width, height, 12.0f, -15066339, MenuLook.mix(0xFFFFFFF, 0x24FFFFFF, hover));
            }
            return;
        }
        if (on) {
            Px.framed(canvas, x, y, width, height, this.u(5.0f), ACCENT_EDGE, this.u(2.0f), this.u(4.0f), ACCENT, ACCENT_HI, this.u(3.0f), ACCENT_LO, this.u(5.0f));
            return;
        }
        int fill = Px.blend(-15000545, Math.round(20.0f * hover) << 24 | 0xFFFFFF);
        Px.framed(canvas, x, y, width, height, this.u(5.0f), -13947599, this.u(2.0f), this.u(4.0f), fill, 0xFFFFFFF, this.u(2.0f), 0x59000000, this.u(4.0f));
    }

    int tileText(boolean on) {
        return on && !this.modern ? ON_ACCENT : -1183762;
    }

    void gear(HudCanvas canvas, float x, float y, float size, boolean on) {
        if (this.modern) {
            Gfx.roundRect(canvas, x, y, size, size, this.u(10.0f), 0x12FFFFFF);
        } else {
            Px.bevel(canvas, x, y, size, size, this.u(4.0f), on ? 0x33000000 : 0x14FFFFFF, 0, 0.0f, 0, 0.0f);
        }
        PxArt.icon(canvas, "settings", x + this.u(6.0f), y + this.u(6.0f), size - this.u(12.0f), true, on && !this.modern ? ON_ACCENT : -1460801554);
    }

    void toggle(HudCanvas canvas, float x, float y, float progress) {
        float w = this.u(42.0f);
        float h = this.u(22.0f);
        if (this.modern) {
            Gfx.roundRect(canvas, x, y, w, h, h / 2.0f, MenuLook.mix(0x24FFFFFF, ACCENT, progress));
            float knob = this.u(16.0f);
            float kx = x + this.u(3.0f) + (w - this.u(6.0f) - knob) * progress;
            Gfx.circle(canvas, kx + knob / 2.0f, y + h / 2.0f, knob / 2.0f, -1);
            return;
        }
        int track = MenuLook.mix(-15790063, SWITCH_ON, progress);
        Px.bevel(canvas, x, y, w, h, this.u(4.0f), track, Integer.MIN_VALUE, this.u(2.0f), 0, 0.0f);
        Gfx.notchRing(canvas, x, y, w, h, this.u(4.0f), 1.0f / (float)Math.max(1, canvas.guiScale()), 0x14FFFFFF);
        float knobX = x + this.u(3.0f) + (w - this.u(6.0f) - this.u(16.0f)) * progress;
        int knob = MenuLook.mix(-7565419, -1, progress);
        int lo = MenuLook.mix(Px.blend(-7565419, 0x4D000000), -4670282, progress);
        int hi = MenuLook.mix(Px.blend(-7565419, 0x40FFFFFF), -1, progress);
        Px.bevel(canvas, knobX, y + this.u(3.0f), this.u(16.0f), h - this.u(6.0f), 0.0f, knob, hi, this.u(2.0f), lo, this.u(3.0f));
    }

    void plate(HudCanvas canvas, float x, float y, float width, float height, Kind kind, float hover, boolean pressed) {
        int fill;
        int n = kind == Kind.GREEN ? MenuLook.mix(ACCENT, ACCENT_HOVER, hover) : (fill = kind == Kind.DANGER ? MenuLook.mix(-869658092, -432006627, hover) : MenuLook.mix(-871100659, -433578213, hover));
        int ringColor = kind == Kind.GREEN ? 0x4D000000 : (kind == Kind.DANGER ? -1275106466 : MenuLook.mix(570418376, 1509421546, hover));
        Gfx.roundRect(canvas, x, y, width, height, this.u(10.0f), fill);
        Gfx.outline(canvas, x, y, width, height, this.u(10.0f), this.u(1.0f), ringColor);
        if (pressed) {
            Gfx.roundRect(canvas, x, y, width, height, this.u(10.0f), 0x24000000);
        }
    }

    static int ink(Kind kind) {
        return kind == Kind.GREEN ? ON_ACCENT : (kind == Kind.DANGER ? -29553 : -1183762);
    }

    void button(HudCanvas canvas, float x, float y, float width, float height, String label, Kind kind, float hover, boolean pressed, float textSize) {
        this.plate(canvas, x, y, width, height, kind, hover, pressed);
        float sink = pressed ? this.u(this.modern ? 1.0f : 2.0f) : 0.0f;
        float w = Type.width(canvas, label, Type.Face.BOLD, textSize);
        Type.draw(canvas, label, x + (width - w) / 2.0f, y + (height - textSize * 1.2f) / 2.0f - (this.modern ? 0.0f : this.u(1.0f)) + sink, Type.Face.BOLD, textSize, MenuLook.ink(kind));
    }

    float chip(HudCanvas canvas, float x, float y, String label, String count, boolean on, float hover) {
        float size = this.u(13.0f);
        float lw = Type.width(canvas, label, Type.Face.BOLD, size);
        float cw = count == null ? 0.0f : Type.width(canvas, count, Type.Face.REGULAR, size) + this.u(10.0f);
        float w = this.u(32.0f) + lw + cw;
        float h = this.u(34.0f);
        if (this.modern) {
            if (on) {
                Gfx.roundRect(canvas, x, y, w, h, this.u(10.0f), MenuLook.mix(ACCENT, ACCENT_HOVER, hover));
            } else {
                this.flat(canvas, x, y, w, h, 10.0f, MenuLook.mix(-14474201, -13947856, hover), 0x14FFFFFF);
            }
        } else if (on) {
            Px.bevel(canvas, x, y, w, h, this.u(4.0f), MenuLook.mix(ACCENT, ACCENT_HOVER, hover), ACCENT_HI, this.u(3.0f), ACCENT_LO, this.u(5.0f));
        } else {
            Px.bevel(canvas, x, y, w, h, this.u(4.0f), MenuLook.mix(-14013392, -13355461, hover), 0x1FFFFFFF, this.u(2.0f), 0x66000000, this.u(4.0f));
        }
        float ty = y + (h - size * 1.2f) / 2.0f - (this.modern ? 0.0f : this.u(1.0f));
        Type.draw(canvas, label, x + this.u(16.0f), ty, Type.Face.BOLD, size, on ? ON_ACCENT : -1183762);
        if (count != null) {
            Type.draw(canvas, count, x + this.u(16.0f) + lw + this.u(10.0f), ty, Type.Face.REGULAR, size, on ? 0x99000000 | ON_ACCENT & 0xFFFFFF : -1460801554);
        }
        return w;
    }

    void switchTab(HudCanvas canvas, float x, float y, float w, float h, boolean on, float hover) {
        if (this.modern) {
            if (on) {
                Gfx.roundRect(canvas, x, y, w, h, this.u(10.0f), -15590896);
                Gfx.roundRect(canvas, x, y, w, h, this.u(10.0f), ACCENT & 0xFFFFFF | 0x38000000);
                this.ring(canvas, x, y, w, h, 10.0f, ACCENT);
            } else {
                this.flat(canvas, x, y, w, h, 10.0f, MenuLook.mix(-14474201, -13947856, hover), 0x14FFFFFF);
            }
            return;
        }
        int fill = on ? -15590896 : MenuLook.mix(-15462643, -14014941, hover);
        Gfx.notch(canvas, x, y, w, h, this.u(5.0f), fill);
        if (on) {
            Gfx.notch(canvas, x, y, w, h, this.u(5.0f), ACCENT & 0xFFFFFF | 0x38000000);
        }
        int ringColour = on ? ACCENT : MenuLook.mix(-13948893, -9738399, hover);
        Gfx.notchRing(canvas, x, y, w, h, this.u(5.0f), this.u(2.0f), ringColour);
    }

    void panel(HudCanvas canvas, float x, float y, float width, float height) {
        if (this.modern) {
            Gfx.roundRect(canvas, x, y, width, height, this.u(14.0f), -15263718);
            return;
        }
        Px.framed(canvas, x, y, width, height, this.u(5.0f), -13947599, this.u(2.0f), this.u(4.0f), -15197924, 0, 0.0f, 0x59000000, this.u(5.0f));
    }

    void popup(HudCanvas canvas, float x, float y, float width, float height) {
        if (this.modern) {
            Gfx.dropShadow(canvas, x, y + this.u(8.0f), width, height, this.u(12.0f), this.u(24.0f), Integer.MIN_VALUE);
            this.flat(canvas, x, y, width, height, 12.0f, -15066339, 0x14FFFFFF);
            return;
        }
        Gfx.dropShadow(canvas, x, y + this.u(8.0f), width, height, this.u(5.0f), this.u(24.0f), Integer.MIN_VALUE);
        Px.framed(canvas, x, y, width, height, this.u(5.0f), -16777216, this.u(2.0f), this.u(4.0f), -14474201, 0x14FFFFFF, this.u(2.0f), 0x59000000, this.u(4.0f));
    }

    void popupRow(HudCanvas canvas, float x, float y, float width, float height, boolean selected, float hover) {
        int fill;
        if (selected) {
            if (this.modern) {
                Gfx.roundRect(canvas, x, y, width, height, this.u(8.0f), MenuLook.mix(ACCENT, ACCENT_HOVER, hover));
            } else {
                Px.bevel(canvas, x, y, width, height, this.u(3.0f), MenuLook.mix(ACCENT, ACCENT_HOVER, hover), ACCENT_HI, this.u(2.0f), ACCENT_LO, this.u(3.0f));
            }
            return;
        }
        if (hover <= 0.01f) {
            return;
        }
        int n = fill = this.modern ? Math.round(17.0f * hover) << 24 | 0xFFFFFF : MenuLook.mix(-14474201, -14013650, hover);
        if (this.modern) {
            Gfx.roundRect(canvas, x, y, width, height, this.u(8.0f), fill);
        } else {
            Px.bevel(canvas, x, y, width, height, this.u(3.0f), fill, 0, 0.0f, 0, 0.0f);
        }
    }

    void toast(HudCanvas canvas, float x, float y, float width, float height) {
        if (this.modern) {
            Gfx.dropShadow(canvas, x, y + this.u(6.0f), width, height, this.u(12.0f), this.u(20.0f), Integer.MIN_VALUE);
            this.flat(canvas, x, y, width, height, 12.0f, -15790063, 0x14FFFFFF);
            return;
        }
        Gfx.dropShadow(canvas, x, y + this.u(6.0f), width, height, this.u(5.0f), this.u(20.0f), Integer.MIN_VALUE);
        Px.framed(canvas, x, y, width, height, this.u(5.0f), -13947599, this.u(2.0f), this.u(4.0f), -15790063, 0, 0.0f, 0x66000000, this.u(4.0f));
    }

    void scrollbar(HudCanvas canvas, float x, float top, float height, float thumbY, float thumbHeight) {
        float w = this.u(6.0f);
        if (this.modern) {
            Gfx.roundRect(canvas, x, top, w, height, w / 2.0f, 0xAFFFFFF);
            Gfx.roundRect(canvas, x, thumbY, w, thumbHeight, w / 2.0f, 0x33FFFFFF);
            return;
        }
        Gfx.rect(canvas, x, top, w, height, 0xAFFFFFF);
        Px.bevel(canvas, x, thumbY, w, thumbHeight, 0.0f, -12960961, 0x14FFFFFF, this.u(1.0f), 0x40000000, this.u(2.0f));
    }

    void iconPlate(HudCanvas canvas, float x, float y, float width, float height, float hover, boolean pressed) {
        if (this.modern) {
            this.plate(canvas, x, y, width, height, Kind.DARK, hover, pressed);
            return;
        }
        Px.bevel(canvas, x, y, width, height, this.u(4.0f), MenuLook.mix(-14013392, -13355461, hover), pressed ? 0x38000000 : 0x1FFFFFFF, this.u(2.0f), 0x66000000, this.u(pressed ? 2.0f : 4.0f));
    }

    void iconButton(HudCanvas canvas, float x, float y, float width, float height, String icon, float hover, boolean pressed) {
        this.iconPlate(canvas, x, y, width, height, hover, pressed);
        float icon16 = this.u(18.0f);
        float lift = this.modern ? 0.0f : this.u(1.0f);
        PxArt.icon(canvas, icon, x + (width - icon16) / 2.0f, y + (height - icon16) / 2.0f - lift + (pressed ? this.u(1.0f) : 0.0f), icon16, true, -1183762);
    }

    void fieldBox(HudCanvas canvas, float x, float y, float width, float height, boolean focused) {
        if (this.modern) {
            this.flat(canvas, x, y, width, height, 10.0f, -15855856, focused ? 0x8C000000 | ACCENT & 0xFFFFFF : 0x14FFFFFF);
            return;
        }
        Px.well(canvas, x, y, width, height, this.u(4.0f), -15855856, focused ? 0x5C000000 | ACCENT & 0xFFFFFF : 0x1AFFFFFF, this.u(3.0f));
    }

    void field(HudCanvas canvas, float x, float y, float width, float height, String text, String placeholder, boolean focused, long now) {
        this.fieldBox(canvas, x, y, width, height, focused);
        float size = this.u(14.0f);
        boolean empty = text == null || text.isEmpty();
        float ty = y + (height - size * 1.2f) / 2.0f;
        float drawn = Type.draw(canvas, empty ? placeholder : text, x + this.u(14.0f), ty, Type.Face.REGULAR, size, empty ? -2131890194 : -1183762);
        if (focused && now / 500L % 2L == 0L) {
            Gfx.rect(canvas, x + this.u(14.0f) + (empty ? 0.0f : drawn) + this.u(1.0f), ty, this.u(2.0f), size * 1.2f, -1183762);
        }
    }

    void well(HudCanvas canvas, float x, float y, float width, float height) {
        if (this.modern) {
            this.flat(canvas, x, y, width, height, 10.0f, -15855856, 0x14FFFFFF);
            return;
        }
        Px.well(canvas, x, y, width, height, this.u(5.0f), -15790063, 401469422, this.u(3.0f));
    }

    void accentSquare(HudCanvas canvas, float x, float y, float size, float hover) {
        if (this.modern) {
            Gfx.roundRect(canvas, x, y, size, size, this.u(8.0f), MenuLook.mix(ACCENT, ACCENT_HOVER, hover));
            return;
        }
        Px.bevel(canvas, x, y, size, size, this.u(4.0f), MenuLook.mix(ACCENT, ACCENT_HOVER, hover), ACCENT_HI, this.u(2.0f), ACCENT_LO, this.u(4.0f));
    }

    void drawer(HudCanvas canvas, float x, float y, float width, float height, float headHeight, int colour) {
        if (this.modern) {
            Gfx.shadow(canvas, x, y, width, height, this.u(16.0f), this.u(32.0f), 0x73000000);
            this.flat(canvas, x, y, width, height, 16.0f, -15263718, 0x14FFFFFF);
            Gfx.rect(canvas, x + this.u(16.0f), y + headHeight - this.u(1.0f), width - this.u(32.0f), this.u(1.0f), 0xFFFFFFF);
            Gfx.roundRect(canvas, x + this.u(16.0f), y + this.u(16.0f), this.u(64.0f), this.u(64.0f), this.u(12.0f), colour & 0xFFFFFF | 0x33000000);
            return;
        }
        Gfx.shadow(canvas, x, y, width, height, this.u(10.0f), this.u(48.0f), -1728053248);
        Px.framed(canvas, x, y, width, height, this.u(10.0f), colour, this.u(2.0f), this.u(8.0f), -14013391, 0, 0.0f, 0, 0.0f);
        Px.bevel(canvas, x + this.u(2.0f), y + this.u(2.0f), width - this.u(4.0f), headHeight - this.u(2.0f), this.u(8.0f), colour, 0, 0.0f, 0x40000000, this.u(4.0f), true, false);
        Px.bevel(canvas, x + this.u(16.0f), y + this.u(16.0f), this.u(64.0f), this.u(64.0f), this.u(4.0f), 0x33000000, 0, 0.0f, 0, 0.0f);
    }

    void bubble(HudCanvas canvas, float x, float y, float width, float height, boolean mine) {
        if (this.modern) {
            this.flat(canvas, x, y, width, height, 12.0f, mine ? -15260646 : -14474201, mine ? M_ON_RING : 0xFFFFFFF);
            return;
        }
        if (mine) {
            Px.framed(canvas, x, y, width, height, this.u(5.0f), ACCENT_EDGE, this.u(2.0f), this.u(4.0f), -14730726, 0x14FFFFFF, this.u(2.0f), 0x59000000, this.u(3.0f));
        } else {
            Px.framed(canvas, x, y, width, height, this.u(5.0f), -13947599, this.u(2.0f), this.u(4.0f), -14474201, 0xFFFFFFF, this.u(2.0f), 0x59000000, this.u(3.0f));
        }
    }

    void badge(HudCanvas canvas, float x, float y, float width, float height) {
        if (this.modern) {
            this.flat(canvas, x, y, width, height, height / (2.0f * this.k), -15066339, 0xFFFFFFF);
            return;
        }
        Px.bevel(canvas, x, y, width, height, this.u(3.0f), -14474201, 0xFFFFFFF, this.u(2.0f), 0x4D000000, this.u(2.0f));
    }

    void keyCap(HudCanvas canvas, float x, float y, float w, float h, String label, float size) {
        float depth = this.u(3.0f);
        float faceH = h - depth;
        if (this.modern) {
            Gfx.roundRect(canvas, x, y + depth, w, faceH, this.u(7.0f), -16053235);
            Gfx.roundRect(canvas, x, y, w, faceH, this.u(7.0f), -13947856);
            Gfx.outline(canvas, x, y, w, faceH, this.u(7.0f), Math.max(this.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), 0x24FFFFFF);
        } else {
            Px.bevel(canvas, x, y, w, h, this.u(3.0f), -13355461, 0x26FFFFFF, this.u(2.0f), -15461097, depth);
        }
        float tw = Type.width(canvas, label, Type.Face.BOLD, size);
        Type.draw(canvas, label, x + (w - tw) / 2.0f, y + faceH / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) + (this.modern ? 0.0f : this.u(1.0f)), Type.Face.BOLD, size, -1183762);
    }

    void caption(HudCanvas canvas, String text, float x, float y) {
        Type.draw(canvas, text.toUpperCase(Locale.ROOT), x, y, Type.Face.BOLD, this.u(12.0f), this.modern ? 1727133170 : -2131890194);
    }

    static int mix(int from, int to, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int a = Math.round((float)(from >>> 24 & 0xFF) + (float)((to >>> 24 & 0xFF) - (from >>> 24 & 0xFF)) * t);
        int r = Math.round((float)(from >> 16 & 0xFF) + (float)((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
        int g = Math.round((float)(from >> 8 & 0xFF) + (float)((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
        int b = Math.round((float)(from & 0xFF) + (float)((to & 0xFF) - (from & 0xFF)) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    static enum Kind {
        GREEN,
        DARK,
        DANGER;

    }
}

