/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.skin.SkinTexture;
import net.millida.core.sound.UiSounds;
import net.millida.core.wardrobe.WheelLayout;
import net.millida.mod.Millida;
import net.millida.mod.ui.EmoteWheel;
import net.millida.mod.ui.Paint;
import net.millida.mod.ui.Ui;
import net.millida.mod.ui.WardrobeView;
import net.minecraft.class_2960;

public final class EmoteWheelView {
    static final float TAB_WIDTH = 92.0f;
    static final float TAB_HEIGHT = 30.0f;
    static final float TAB_GAP = 6.0f;
    static final float TAB_LIFT = 52.0f;
    static final float ROW_HEIGHT = 30.0f;
    static final float LIST_WIDTH = 240.0f;
    static final int KEY_ESCAPE = 256;
    static final int KEY_ENTER = 257;
    static final int KEY_PAD_ENTER = 335;
    static final int KEY_DOWN = 264;
    static final int KEY_UP = 265;
    static final int KEY_1 = 49;
    static final int KEY_PAD_1 = 321;
    static final int PAGE_SOLO = 0;
    static final int PAGES = 1;
    private static int page;
    private CosmeticItem[] places = new CosmeticItem[8];
    private Ui last;

    public void open() {
        EmoteWheel.adoptWorn();
        this.places = EmoteWheel.places();
    }

    public Click click(int realX, int realY) {
        Ui ui = this.last;
        if (ui == null) {
            return Click.NONE;
        }
        float x = ui.units(realX);
        float y = ui.units(realY);
        int tab = EmoteWheelView.tabAt(ui, x, y);
        if (tab >= 0) {
            page = tab;
            return Click.HANDLED;
        }
        return Click.NONE;
    }

    public Click key(int key) {
        return Click.NONE;
    }

    public void render(Paint paint, int realWidth, int realHeight, int realMouseX, int realMouseY) {
        Ui ui;
        this.last = ui = new Ui(paint, realWidth, realHeight, realMouseX, realMouseY);
        WheelLayout wheel = EmoteWheelView.layout(ui);
        float tile = wheel.tile;
        float artSize = wheel.art;
        ui.rect(0.0f, 0.0f, ui.width, ui.height, -1728053248);
        if (page >= PAGES) {
            page = 0;
        }
        EmoteWheelView.tabs(ui, wheel);
        int picked = this.chosen(ui, ui.mouseX, ui.mouseY, this.places.length);
        for (int at = 0; at < this.places.length; ++at) {
            class_2960 art;
            float[] middle = this.placeOf(ui, at, this.places.length);
            boolean on = at == picked;
            float x = middle[0] - tile / 2.0f;
            float y = middle[1] - tile / 2.0f;
            CosmeticItem item = this.places[at];
            ui.round(x, y, tile, tile, 12.0f, on ? Ui.SURFACE_2 : Ui.SURFACE);
            if (on) {
                ui.round(x, y, tile, tile, 12.0f, Ui.ACCENT_SOFT);
            }
            ui.ring(x, y, tile, tile, 12.0f, Math.max(1, ui.px(2.0f)), on ? Ui.ACCENT : Ui.BORDER);
            float artX = x + (tile - artSize) / 2.0f;
            float artY = y + 9.0f * wheel.scale;
            ui.round(artX, artY, artSize, artSize, 8.0f, Ui.INSET);
            if (item == null) {
                String plus = "+";
                ui.textMiddle(plus, artX + (artSize - ui.textWidth(plus)) / 2.0f, artY + artSize / 2.0f, on ? Ui.FG : Ui.FG_SUBTLE, false);
                String hint = WardrobeView.t("millida.wheel.place_empty", "\u041f\u0443\u0441\u0442\u043e", new Object[0]);
                ui.textMiddle(ui.trim(hint, tile - 12.0f), x + (tile - ui.textWidth(hint)) / 2.0f, artY + artSize + (y + tile - artY - artSize) / 2.0f, Ui.FG_SUBTLE, false);
                continue;
            }
            class_2960 class_29602 = art = item.previewUrl() == null ? null : Millida.textures().lookup(SkinTexture.remote(item.previewUrl()));
            if (art != null) {
                paint.image(art, ui.px(artX), ui.px(artY), ui.px(artSize), ui.px(artSize));
            }
            String name = ui.trim(WardrobeView.label(item), tile - 12.0f);
            ui.textMiddle(name, x + (tile - ui.textWidth(name)) / 2.0f, artY + artSize + (y + tile - artY - artSize) / 2.0f, on ? Ui.FG : Ui.FG_SUBTLE, false);
        }
        String middle = picked < 0 ? WardrobeView.t("millida.wheel.aim", "\u041d\u0430\u0432\u0435\u0434\u0438 \u043d\u0430 \u043c\u0435\u0441\u0442\u043e", new Object[0]) : (this.places[picked] == null ? WardrobeView.t("millida.wheel.fill", "\u041d\u0430\u0436\u043c\u0438, \u0447\u0442\u043e\u0431\u044b \u0432\u044b\u0431\u0440\u0430\u0442\u044c \u044d\u043c\u043e\u0446\u0438\u044e", new Object[0]) : WardrobeView.label(this.places[picked]));
        float w = ui.textWidth(middle) + 28.0f;
        float h = 34.0f;
        ui.round(wheel.centreX - w / 2.0f, wheel.centreY - h / 2.0f, w, h, 10.0f, Ui.RAISED);
        ui.ring(wheel.centreX - w / 2.0f, wheel.centreY - h / 2.0f, w, h, 10.0f, 1, Ui.BORDER);
        ui.textMiddle(middle, wheel.centreX - ui.textWidth(middle) / 2.0f, wheel.centreY, Ui.FG, false);
    }

    private static void tabs(Ui ui, WheelLayout wheel) {
        String[] names = new String[]{WardrobeView.t("millida.wheel.tab_solo", "\u041c\u043e\u0438", new Object[0])};
        for (int at = 0; at < names.length; ++at) {
            float[] box = EmoteWheelView.tabBox(wheel, at);
            boolean on = at == page;
            boolean hover = ui.over(box[0], box[1], box[2], box[3]);
            ui.round(box[0], box[1], box[2], box[3], 8.0f, on ? Ui.SEG_ON : (hover ? Ui.SEG_HOVER : Ui.SEG));
            ui.textMiddle(names[at], box[0] + (box[2] - ui.textWidth(names[at], on)) / 2.0f, box[1] + box[3] / 2.0f, on ? Ui.FG : Ui.FG_SUBTLE, on);
        }
    }

    private static float[] tabBox(WheelLayout wheel, int index) {
        float scale = Math.max(wheel.scale, 0.7f);
        float width = 92.0f * scale;
        float height = 30.0f * scale;
        float left = wheel.centreX - width / 2.0f;
        float top = wheel.centreY - 52.0f * scale - height / 2.0f;
        return new float[]{left, top, width, height};
    }

    private static int tabAt(Ui ui, float x, float y) {
        WheelLayout wheel = EmoteWheelView.layout(ui);
        for (int at = 0; at < 1; ++at) {
            float[] box = EmoteWheelView.tabBox(wheel, at);
            if (!(x >= box[0]) || !(x <= box[0] + box[2]) || !(y >= box[1]) || !(y <= box[1] + box[3])) continue;
            return at;
        }
        return -1;
    }

    public int place(int realX, int realY) {
        Ui ui = this.last;
        return ui == null || page != 0 ? -1 : this.chosen(ui, ui.units(realX), ui.units(realY), this.places.length);
    }

    public CosmeticItem pick(int realX, int realY) {
        int at = this.place(realX, realY);
        return at < 0 ? null : this.places[at];
    }

    public int[] placeCenter(int index) {
        Ui ui = this.last;
        if (ui == null || index < 0 || index >= this.places.length) {
            return null;
        }
        float[] at = this.placeOf(ui, index, this.places.length);
        return new int[]{ui.px(at[0]), ui.px(at[1])};
    }

    private static WheelLayout layout(Ui ui) {
        return WheelLayout.of(ui.width, ui.height);
    }

    private int chosen(Ui ui, float mouseX, float mouseY, int count) {
        WheelLayout wheel = EmoteWheelView.layout(ui);
        float dx = mouseX - wheel.centreX;
        float dy = mouseY - wheel.centreY;
        if (dx * dx + dy * dy < wheel.radius / 2.0f * (wheel.radius / 2.0f)) {
            return -1;
        }
        double angle = Math.atan2(dx, -dy);
        int at = (int)Math.round(angle / (Math.PI * 2) * (double)count);
        return (at % count + count) % count;
    }

    private float[] placeOf(Ui ui, int index, int count) {
        WheelLayout wheel = EmoteWheelView.layout(ui);
        double angle = Math.PI * 2 * (double)index / (double)count;
        return new float[]{(float)((double)wheel.centreX + Math.sin(angle) * (double)wheel.radius), (float)((double)wheel.centreY - Math.cos(angle) * (double)wheel.radius)};
    }

    public static enum Click {
        NONE,
        HANDLED,
        CLOSE;

    }
}

