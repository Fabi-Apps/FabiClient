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
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.ModIcons;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.mods.ModLibrary;
import net.millida.core.packs.PackCatalog;

final class ModDraw {
    private ModDraw() {
    }

    static void plate(MenuLook look, HudCanvas canvas, float x, float y, float w, float h, float lit) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, look.u(12.0f), MenuLook.mix(-15066339, -14671580, lit));
            Gfx.outline(canvas, x, y, w, h, look.u(12.0f), Math.max(look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), MenuLook.mix(0xFFFFFFF, 0x24FFFFFF, lit));
            return;
        }
        int fill = Px.blend(-15000545, Math.round(20.0f * lit) << 24 | 0xFFFFFF);
        Px.framed(canvas, x, y, w, h, look.u(5.0f), MenuLook.mix(-13947599, -7565419, lit * 0.3f), look.u(2.0f), look.u(4.0f), fill, 0xFFFFFFF, look.u(2.0f), 0x59000000, look.u(4.0f));
    }

    static void block(MenuLook look, HudCanvas canvas, float x, float y, float w, float h, int argb) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, look.u(8.0f), argb);
        } else {
            Gfx.notch(canvas, x, y, w, h, look.u(3.0f), argb);
        }
    }

    static void ring(MenuLook look, HudCanvas canvas, float x, float y, float w, float h, int argb) {
        if (look.modern) {
            Gfx.outline(canvas, x, y, w, h, look.u(12.0f), look.u(2.0f), argb);
        } else {
            Gfx.notchRing(canvas, x, y, w, h, look.u(5.0f), look.u(2.0f), argb);
        }
    }

    static float tagWidth(MenuLook look, HudCanvas canvas, String text) {
        return Type.width(canvas, text, Type.Face.BOLD, look.u(10.5f)) + look.u(14.0f);
    }

    static float tag(MenuLook look, HudCanvas canvas, float x, float y, String text, int fill, int ink) {
        float size = look.u(10.5f);
        float w = ModDraw.tagWidth(look, canvas, text);
        float h = look.u(22.0f);
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, look.u(7.0f), fill);
        } else {
            Gfx.notch(canvas, x, y, w, h, look.u(2.0f), fill);
        }
        Type.draw(canvas, text, x + look.u(7.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) + (look.modern ? 0.0f : look.u(0.5f)), Type.Face.BOLD, size, ink);
        return w;
    }

    static int tint(int argb, int alpha) {
        return argb & 0xFFFFFF | alpha << 24;
    }

    static int neutral(MenuLook look) {
        return look.modern ? 0x14FFFFFF : -14013650;
    }

    static void spinner(MenuLook look, HudCanvas canvas, float cx, float cy, float r, long now) {
        for (int i = 0; i < 8; ++i) {
            double angle = (double)i * Math.PI / 4.0;
            float alpha = (float)((((long)i - now / 90L) % 8L + 8L) % 8L) / 8.0f;
            float d = look.u(3.5f);
            Gfx.rect(canvas, cx + (float)Math.cos(angle) * r - d / 2.0f, cy + (float)Math.sin(angle) * r - d / 2.0f, d, d, ModDraw.tint(-1183762, Math.round(230.0f * alpha)));
        }
    }

    static void letterTile(MenuLook look, HudCanvas canvas, String name, float x, float y, float size) {
        look.iconPlate(canvas, x, y, size, size, 0.0f, false);
        String letter = name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
        float text = size * 0.42f;
        float lw = Type.width(canvas, letter, Type.Face.BOLD, text);
        Type.draw(canvas, letter, x + (size - lw) / 2.0f, y + (size - text * 1.2f) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), Type.Face.BOLD, text, -1460801554);
    }

    static void picture(MenuLook look, HudCanvas canvas, PackCatalog.Picture icon, String key, String name, float x, float y, float size) {
        float radius;
        float f = radius = look.modern ? look.u(8.0f) : look.u(2.0f);
        if (icon != null) {
            boolean drawn;
            boolean bl = drawn = look.modern ? Gfx.picture(canvas, key, icon.argb, icon.width, icon.height, x, y, size, radius) : Gfx.notchedPicture(canvas, key, icon.argb, icon.width, icon.height, x, y, size, radius);
            if (drawn) {
                return;
            }
        }
        ModDraw.letterTile(look, canvas, name, x, y, size);
    }

    static void jarIcon(MenuLook look, HudCanvas canvas, ModIcons icons, ModLibrary.Mod mod, float x, float y, float size) {
        ModDraw.picture(look, canvas, icons.get(mod), "mod." + ModIcons.key(mod), mod.name, x, y, size);
    }

    static float stat(MenuLook look, HudCanvas canvas, float x, float y, float width, String label, String value) {
        float size = look.u(12.5f);
        Type.draw(canvas, label, x, y, Type.Face.REGULAR, size, -2131890194);
        float lw = Type.width(canvas, label, Type.Face.REGULAR, size) + look.u(16.0f);
        String shown = HudMenu.fitBold(canvas, value, width - lw, size);
        float vw = Type.width(canvas, shown, Type.Face.BOLD, size);
        Type.draw(canvas, shown, x + width - vw, y, Type.Face.BOLD, size, -1183762);
        Gfx.rect(canvas, x, y + look.u(24.0f), width, look.u(1.0f), look.modern ? 0xFFFFFFF : -14013650);
        return y + look.u(32.0f);
    }

    static void empty(MenuLook look, HudCanvas canvas, float x, float top, float width, float bottom, String title, String hint) {
        float titleSize = look.u(15.0f);
        float hintSize = look.u(12.0f);
        float cy = (top + bottom) / 2.0f - (hint == null ? look.u(10.0f) : look.u(20.0f));
        String shownTitle = HudMenu.fitBold(canvas, title, width - look.u(32.0f), titleSize);
        float tw = Type.width(canvas, shownTitle, Type.Face.BOLD, titleSize);
        Type.draw(canvas, shownTitle, x + (width - tw) / 2.0f, cy, Type.Face.BOLD, titleSize, -1183762);
        if (hint == null) {
            return;
        }
        float ly = cy + look.u(26.0f);
        for (String line : RewindPage.wrap(canvas, hint, Math.min(width - look.u(32.0f), look.u(520.0f)), hintSize, 3)) {
            float lw = Type.width(canvas, line, Type.Face.REGULAR, hintSize);
            Type.draw(canvas, line, x + (width - lw) / 2.0f, ly, Type.Face.REGULAR, hintSize, -2131890194);
            ly += look.u(17.0f);
        }
    }

    static void scrollbar(MenuLook look, HudCanvas canvas, float x, float top, float height, float content, float offset) {
        if (content <= height) {
            return;
        }
        float thumb = Math.max(look.u(40.0f), height * height / content);
        float range = content - height;
        float at = top + (height - thumb) * Math.max(0.0f, Math.min(offset, range)) / Math.max(1.0f, range);
        look.scrollbar(canvas, x, top, height, at, thumb);
    }

    static float button(MenuLook look, HudCanvas canvas, Hits hits, float x, float y, float h, String label, String icon, MenuLook.Kind kind, boolean enabled, float lit, Runnable action) {
        float size = look.u(13.0f);
        float iconSize = icon == null ? 0.0f : look.u(16.0f);
        float gap = icon == null ? 0.0f : look.u(8.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + iconSize + gap + look.u(32.0f);
        if (!enabled) {
            Gfx.pushAlpha(0.4f);
        }
        look.plate(canvas, x, y, w, h, kind, enabled ? lit : 0.0f, false);
        float lift = look.modern ? 0.0f : look.u(1.0f);
        int ink = MenuLook.ink(kind);
        float cx = x + look.u(16.0f);
        if (icon != null) {
            PxArt.icon(canvas, icon, cx, y + (h - iconSize) / 2.0f - lift, iconSize, true, ink);
            cx += iconSize + gap;
        }
        Type.draw(canvas, label, cx, y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
        if (!enabled) {
            Gfx.popAlpha();
        }
        if (enabled && action != null) {
            hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        }
        return w;
    }

    static float buttonWidth(MenuLook look, HudCanvas canvas, String label, String icon) {
        float size = look.u(13.0f);
        return Type.width(canvas, label, Type.Face.BOLD, size) + (icon == null ? 0.0f : look.u(24.0f)) + look.u(32.0f);
    }
}

