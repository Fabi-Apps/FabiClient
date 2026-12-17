/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;

public final class WardrobeLook {
    public static final float BODY_WIDTH = 1152.0f;
    public static final float STAGE_WIDTH = 340.0f;
    public static final float GAP = 14.0f;
    public static final float TAB_HEIGHT = 92.0f;
    public static final float TAB_GAP = 8.0f;
    public static final float CHIPS_Y = 104.0f;
    public static final float CHIP_HEIGHT = 34.0f;
    public static final float GRID_Y = 154.0f;
    public static final float CARD_HEIGHT = 158.0f;
    public static final float CARD_GAP = 10.0f;
    public static final int COLUMNS = 5;
    public static final int WORN = MenuLook.ACCENT;
    private static final int GOLD_IN = -600203;
    private static final int GOLD_MID = -2511810;
    private static final int GOLD_OUT = -7443938;
    private static final int SPARK = -1929381930;
    private static final float[][] SPARKS = new float[][]{{0.22f, 0.18f, 8.0f}, {0.7f, 0.3f, 6.0f}, {0.15f, 0.62f, 10.0f}, {0.8f, 0.72f, 8.0f}, {0.48f, 0.1f, 5.0f}};
    private static final float RINGS = 24.0f;
    private final MenuLook look;

    public WardrobeLook(float k, boolean modern) {
        this.look = new MenuLook(k, modern);
    }

    public static WardrobeLook of(float k, String themeId) {
        return new WardrobeLook(k, MenuLook.modern(themeId));
    }

    public static float unit(float bodyWidth, int guiScale) {
        return bodyWidth / 1152.0f * (float)Math.max(1, guiScale);
    }

    public int background() {
        return this.look.modern ? -15592684 : -15000545;
    }

    public float u(float mock) {
        return this.look.u(mock);
    }

    public void stage(HudCanvas canvas, float x, float y, float width, float height) {
        float cut = this.u(10.0f);
        float cx = x + width * 0.45f;
        float cy = y + height * 0.62f;
        float reach = (float)Math.hypot(Math.max(cx - x, x + width - cx), Math.max(cy - y, y + height - cy));
        Gfx.notch(canvas, x, y, width, height, cut, -7443938);
        canvas.clip(Math.round(x), Math.round(y), Math.round(x + width), Math.round(y + height));
        for (int i = 23; i >= 1; --i) {
            float t = (float)i / 24.0f;
            float rx = reach * t * (width / Math.max(width, height) + 0.35f);
            float ry = reach * t;
            Gfx.roundRect(canvas, cx - rx, cy - ry, rx * 2.0f, ry * 2.0f, Math.min(rx, ry), WardrobeLook.gold(t));
        }
        canvas.unclip();
        for (float[] spark : SPARKS) {
            Gfx.rect(canvas, x + width * spark[0], y + height * spark[1], this.u(spark[2]), this.u(spark[2]), -1929381930);
        }
    }

    private static int gold(float t) {
        return t < 0.38f ? MenuLook.mix(-600203, -2511810, t / 0.38f) : MenuLook.mix(-2511810, -7443938, (t - 0.38f) / 0.62f);
    }

    public void sectionTab(HudCanvas canvas, float x, float y, float width, float height, String label, String icon, boolean on, boolean hover) {
        int text;
        if (on) {
            Px.bevel(canvas, x, y, width, height, this.u(5.0f), -998838, -8054, this.u(3.0f), -4684259, this.u(5.0f));
            text = -14017275;
        } else {
            Px.bevel(canvas, x, y, width, height, this.u(5.0f), hover ? -13750220 : -14276821, 0xFFFFFFF, this.u(2.0f), 0x66000000, this.u(4.0f));
            text = hover ? -2565410 : -6644317;
        }
        float size = this.u(14.0f);
        float iconSize = this.u(40.0f);
        float block = iconSize + this.u(8.0f) + size * 1.2f;
        float top = y + (height - block) / 2.0f;
        PxArt.item(canvas, icon, x + (width - iconSize) / 2.0f, top, iconSize, text);
        String shown = HudMenu.fitBold(canvas, label, width - this.u(8.0f), size);
        Type.draw(canvas, shown, x + (width - Type.width(canvas, shown, Type.Face.BOLD, size)) / 2.0f, top + iconSize + this.u(8.0f), Type.Face.BOLD, size, text);
    }

    public float chip(HudCanvas canvas, float x, float y, String label, String count, boolean on, float hover) {
        return this.look.chip(canvas, x, y, label, count, on, hover);
    }

    public float chipWidth(HudCanvas canvas, String label, String count) {
        float size = this.u(13.0f);
        float lw = Type.width(canvas, label, Type.Face.BOLD, size);
        float cw = count == null ? 0.0f : Type.width(canvas, count, Type.Face.REGULAR, size) + this.u(10.0f);
        return this.u(32.0f) + lw + cw;
    }

    public void iconButton(HudCanvas canvas, float x, float y, float size, String icon, float hover) {
        this.look.iconButton(canvas, x, y, size, size, icon, hover, false);
    }

    public void cardPlate(HudCanvas canvas, float x, float y, float width, float height, int rarity, boolean worn, boolean hover) {
        int edge = worn ? -1 : (hover ? rarity : Px.shade(rarity, -0.45f));
        int fill = worn ? -14730726 : -15000545;
        Px.framed(canvas, x, y, width, height, this.u(5.0f), edge, this.u(2.0f), this.u(4.0f), fill, 0xFFFFFFF, this.u(2.0f), 0x59000000, this.u(4.0f));
    }

    public void cardInfo(HudCanvas canvas, float x, float y, float width, float height, float artBottom, String rarity, int rarityColor, String name, String price, String status, int statusColor, boolean locked, String wornLabel) {
        if (rarity != null) {
            float size = this.u(10.0f);
            float tw = Type.width(canvas, rarity, Type.Face.BOLD, size);
            float th = size + this.u(6.0f);
            Gfx.rect(canvas, x + this.u(12.0f), artBottom - this.u(4.0f) - th, tw + this.u(10.0f), th, -1946157056);
            Type.draw(canvas, rarity, x + this.u(17.0f), artBottom - this.u(4.0f) - th + (th - size * 1.2f) / 2.0f, Type.Face.BOLD, size, rarityColor);
        }
        float nameSize = this.u(12.0f);
        float textX = x + this.u(12.0f);
        float room = width - this.u(24.0f);
        String shown = HudMenu.fitBold(canvas, name == null ? "" : name, room, nameSize);
        Type.draw(canvas, shown, textX, artBottom + this.u(4.0f), Type.Face.BOLD, nameSize, wornLabel != null ? -4196940 : (locked ? -1460801554 : -1183762));
        float lineY = artBottom + this.u(4.0f) + nameSize * 1.25f + this.u(2.0f);
        if (price != null) {
            float icon = this.u(13.0f);
            PxArt.picture(canvas, "ruby-48.png", textX, lineY, icon, icon);
            Type.draw(canvas, price, textX + icon + this.u(4.0f), lineY, Type.Face.BOLD, this.u(11.0f), -1183762);
        } else if (status != null) {
            Type.draw(canvas, HudMenu.fitBold(canvas, status, room, this.u(11.0f)), textX, lineY, Type.Face.REGULAR, this.u(11.0f), statusColor);
        }
        if (locked) {
            float box = this.u(22.0f);
            Px.bevel(canvas, x + this.u(6.0f), y + this.u(6.0f), box, box, this.u(3.0f), -653258477, 0, 0.0f, 0, 0.0f);
            PxArt.icon(canvas, "lock", x + this.u(9.0f), y + this.u(9.0f), box - this.u(6.0f), true, -1183762);
        }
        if (wornLabel != null) {
            float size = this.u(10.0f);
            float tw = Type.width(canvas, wornLabel, Type.Face.BOLD, size);
            float bx = x + width - this.u(8.0f) - tw - this.u(12.0f);
            Gfx.rect(canvas, bx, y + this.u(8.0f), tw + this.u(12.0f), size + this.u(8.0f), WORN);
            Type.draw(canvas, wornLabel, bx + this.u(6.0f), y + this.u(8.0f) + (size + this.u(8.0f) - size * 1.2f) / 2.0f, Type.Face.BOLD, size, MenuLook.ON_ACCENT);
        }
    }

    public void scrollbar(HudCanvas canvas, float x, float top, float height, float thumbY, float thumbHeight) {
        this.look.scrollbar(canvas, x, top, height, thumbY, thumbHeight);
    }
}

