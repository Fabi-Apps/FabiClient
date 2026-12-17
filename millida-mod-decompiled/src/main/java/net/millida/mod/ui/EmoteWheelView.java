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
import net.millida.core.duo.DuoEmote;
import net.millida.core.duo.DuoEmotes;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoService;
import net.millida.core.skin.SkinTexture;
import net.millida.core.social.graffiti.SprayActions;
import net.millida.core.social.graffiti.SprayArt;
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
    static final int PAGE_DUO = 1;
    static final int PAGE_SPRAY = 2;
    static final int PAGES = 3;
    private static int page;
    private CosmeticItem[] places = new CosmeticItem[8];
    private final List<DuoEmote> duos = DuoEmotes.all();
    private Ui last;
    private DuoEmote picking;
    private List<DuoService.Partner> partners = new ArrayList<DuoService.Partner>();
    private int selected;

    public void open() {
        EmoteWheel.adoptWorn();
        this.places = EmoteWheel.places();
    }

    public boolean duoTab() {
        return page == 1;
    }

    public Click click(int realX, int realY) {
        Ui ui = this.last;
        if (ui == null) {
            return Click.NONE;
        }
        float x = ui.units(realX);
        float y = ui.units(realY);
        if (this.picking != null) {
            int row = this.rowAt(ui, x, y);
            if (row >= 0) {
                return this.invite(row);
            }
            this.picking = null;
            return Click.HANDLED;
        }
        int tab = EmoteWheelView.tabAt(ui, x, y);
        if (tab >= 0) {
            page = tab;
            return Click.HANDLED;
        }
        if (page == 2) {
            return this.sprayClick(ui, x, y);
        }
        if (page != 1) {
            return Click.NONE;
        }
        int at = this.chosen(ui, x, y, this.duos.size());
        if (at < 0) {
            return Click.NONE;
        }
        DuoEmote emote = this.duos.get(at);
        if (!DuoHooks.available() || EmoteWheelView.locked(emote)) {
            return Click.HANDLED;
        }
        DuoService.Start start = DuoHooks.start(emote);
        if (start == DuoService.Start.CHOOSE) {
            this.partners = DuoHooks.partners();
            this.picking = this.partners.isEmpty() ? null : emote;
            this.selected = 0;
            return Click.HANDLED;
        }
        return start == DuoService.Start.BUSY ? Click.HANDLED : Click.CLOSE;
    }

    public Click key(int key) {
        int digit;
        if (this.picking == null) {
            return Click.NONE;
        }
        if (key == 256) {
            this.picking = null;
            return Click.HANDLED;
        }
        if (key == 264 || key == 265) {
            int step = key == 264 ? 1 : this.partners.size() - 1;
            this.selected = (this.selected + step) % this.partners.size();
            return Click.HANDLED;
        }
        if (key == 257 || key == 335) {
            return this.invite(this.selected);
        }
        int n = key >= 321 && key < 330 ? key - 321 : (digit = key >= 49 && key < 58 ? key - 49 : -1);
        if (digit >= 0 && digit < this.partners.size()) {
            return this.invite(digit);
        }
        return Click.HANDLED;
    }

    private Click invite(int row) {
        DuoEmote emote = this.picking;
        this.picking = null;
        if (emote == null || row < 0 || row >= this.partners.size()) {
            return Click.HANDLED;
        }
        DuoHooks.invite(emote, this.partners.get((int)row).id);
        return Click.CLOSE;
    }

    public void render(Paint paint, int realWidth, int realHeight, int realMouseX, int realMouseY) {
        Ui ui;
        this.last = ui = new Ui(paint, realWidth, realHeight, realMouseX, realMouseY);
        WheelLayout wheel = EmoteWheelView.layout(ui);
        float tile = wheel.tile;
        float artSize = wheel.art;
        ui.rect(0.0f, 0.0f, ui.width, ui.height, -1728053248);
        EmoteWheelView.tabs(ui, wheel);
        if (page == 2) {
            this.renderSprays(ui, wheel);
            return;
        }
        if (page == 1) {
            this.renderDuo(paint, ui, wheel);
            if (this.picking != null) {
                this.renderPartners(ui, wheel);
            }
            return;
        }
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

    private void renderDuo(Paint paint, Ui ui, WheelLayout wheel) {
        int picked = this.chosen(ui, ui.mouseX, ui.mouseY, this.duos.size());
        for (int at = 0; at < this.duos.size(); ++at) {
            class_2960 art;
            DuoEmote emote = this.duos.get(at);
            float[] middle = this.placeOf(ui, at, this.duos.size());
            boolean on = at == picked;
            boolean closed = EmoteWheelView.locked(emote);
            float x = middle[0] - wheel.tile / 2.0f;
            float y = middle[1] - wheel.tile / 2.0f;
            ui.round(x, y, wheel.tile, wheel.tile, 12.0f, on ? Ui.SURFACE_2 : Ui.SURFACE);
            if (on && !closed) {
                ui.round(x, y, wheel.tile, wheel.tile, 12.0f, Ui.ACCENT_SOFT);
            }
            ui.ring(x, y, wheel.tile, wheel.tile, 12.0f, Math.max(1, ui.px(2.0f)), on && !closed ? Ui.ACCENT : Ui.BORDER);
            float artX = x + (wheel.tile - wheel.art) / 2.0f;
            float artY = y + 9.0f * wheel.scale;
            ui.round(artX, artY, wheel.art, wheel.art, 8.0f, Ui.INSET);
            CosmeticItem item = Millida.core().catalog().byId(emote.code);
            class_2960 class_29602 = art = item == null || item.previewUrl() == null ? null : Millida.textures().lookup(SkinTexture.remote(item.previewUrl()));
            if (art != null) {
                paint.image(art, ui.px(artX), ui.px(artY), ui.px(wheel.art), ui.px(wheel.art));
            }
            String name = ui.trim(EmoteWheelView.duoName(emote), wheel.tile - 12.0f);
            ui.textMiddle(name, x + (wheel.tile - ui.textWidth(name)) / 2.0f, artY + wheel.art + (y + wheel.tile - artY - wheel.art) / 2.0f, closed ? Ui.FG_FAINT : (on ? Ui.FG : Ui.FG_SUBTLE), false);
        }
        String middle = !DuoHooks.available() ? WardrobeView.t("millida.duo.unavailable", "\u041d\u0435\u0442 \u043d\u0430 \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u0438\u0433\u0440\u044b", new Object[0]) : (picked < 0 ? WardrobeView.t("millida.duo.aim", "\u0412\u0441\u0442\u0430\u043d\u044c \u0440\u044f\u0434\u043e\u043c \u0441 \u0434\u0440\u0443\u0433\u043e\u043c", new Object[0]) : (EmoteWheelView.locked(this.duos.get(picked)) ? WardrobeView.t("millida.duo.locked", "\u041a\u0443\u043f\u0438 \u0432 \u0433\u0430\u0440\u0434\u0435\u0440\u043e\u0431\u0435", new Object[0]) : EmoteWheelView.duoName(this.duos.get(picked))));
        EmoteWheelView.centreLabel(ui, wheel, middle);
    }

    private Click sprayClick(Ui ui, float x, float y) {
        List<SprayArt> arts = SprayActions.wheel();
        int at = this.chosen(ui, x, y, arts.size());
        if (at < 0) {
            return Click.NONE;
        }
        SprayActions.Result result = SprayActions.spray(arts.get(at).id(), true);
        if (result == SprayActions.Result.SPRAYED) {
            UiSounds.equip();
            return Click.CLOSE;
        }
        UiSounds.error();
        return Click.HANDLED;
    }

    private void renderSprays(Ui ui, WheelLayout wheel) {
        List<SprayArt> arts = SprayActions.wheel();
        int picked = this.chosen(ui, ui.mouseX, ui.mouseY, arts.size());
        for (int at = 0; at < arts.size(); ++at) {
            SprayArt art = arts.get(at);
            float[] middle = this.placeOf(ui, at, arts.size());
            boolean on = at == picked;
            boolean closed = SprayActions.locked(art);
            float x = middle[0] - wheel.tile / 2.0f;
            float y = middle[1] - wheel.tile / 2.0f;
            ui.round(x, y, wheel.tile, wheel.tile, 12.0f, on ? Ui.SURFACE_2 : Ui.SURFACE);
            if (on && !closed) {
                ui.round(x, y, wheel.tile, wheel.tile, 12.0f, Ui.ACCENT_SOFT);
            }
            ui.ring(x, y, wheel.tile, wheel.tile, 12.0f, Math.max(1, ui.px(2.0f)), on && !closed ? Ui.ACCENT : Ui.BORDER);
            float artX = x + (wheel.tile - wheel.art) / 2.0f;
            float artY = y + 9.0f * wheel.scale;
            ui.round(artX, artY, wheel.art, wheel.art, 8.0f, Ui.INSET);
            EmoteWheelView.drawSpray(ui, art, artX, artY, wheel.art, closed);
            String name = ui.trim(EmoteWheelView.sprayName(art), wheel.tile - 12.0f);
            ui.textMiddle(name, x + (wheel.tile - ui.textWidth(name)) / 2.0f, artY + wheel.art + (y + wheel.tile - artY - wheel.art) / 2.0f, closed ? Ui.FG_FAINT : (on ? Ui.FG : Ui.FG_SUBTLE), false);
        }
        String middle = !SprayActions.ready() ? WardrobeView.t("millida.wheel.spray_off", "\u0412\u043a\u043b\u044e\u0447\u0438 \u00ab\u0413\u0440\u0430\u0444\u0444\u0438\u0442\u0438\u00bb \u0432 \u043c\u0435\u043d\u044e \u043c\u043e\u0434\u0443\u043b\u0435\u0439", new Object[0]) : (picked < 0 ? WardrobeView.t("millida.wheel.spray_aim", "\u041f\u043e\u0441\u043c\u043e\u0442\u0440\u0438 \u043d\u0430 \u0441\u0442\u0435\u043d\u0443 \u0438 \u0432\u044b\u0431\u0435\u0440\u0438 \u0441\u043f\u0440\u0435\u0439", new Object[0]) : (SprayActions.locked(arts.get(picked)) ? WardrobeView.t("millida.wheel.spray_plus", "\u0421\u043f\u0440\u0435\u0439 \u0441 \u043f\u043e\u0434\u043f\u0438\u0441\u043a\u043e\u0439 PLUS", new Object[0]) : EmoteWheelView.sprayName(arts.get(picked))));
        EmoteWheelView.centreLabel(ui, wheel, middle);
    }

    private static void drawSpray(Ui ui, SprayArt art, float x, float y, float size, boolean dim) {
        int pixels = art.size();
        float inset = size * 0.12f;
        float cell = (size - inset * 2.0f) / (float)pixels;
        for (int row = 0; row < pixels; ++row) {
            for (int column = 0; column < pixels; ++column) {
                int argb = art.pixel(column, row);
                if (argb >>> 24 == 0) continue;
                int color = dim ? argb & 0xFFFFFF | (argb >>> 24) / 3 << 24 : argb;
                ui.rect(x + inset + (float)column * cell, y + inset + (float)row * cell, cell, cell, color);
            }
        }
    }

    private static String sprayName(SprayArt art) {
        return WardrobeView.t("millida.spray." + art.id(), art.name(), new Object[0]);
    }

    private void renderPartners(Ui ui, WheelLayout wheel) {
        int hover = this.rowAt(ui, ui.mouseX, ui.mouseY);
        if (hover >= 0) {
            this.selected = hover;
        }
        float[] box = EmoteWheelView.listBox(wheel, this.partners.size());
        ui.rect(0.0f, 0.0f, ui.width, ui.height, -1728053248);
        ui.round(box[0], box[1], box[2], box[3], 12.0f, Ui.RAISED);
        ui.ring(box[0], box[1], box[2], box[3], 12.0f, 1, Ui.BORDER);
        String title = WardrobeView.t("millida.duo.pick", "\u041a\u043e\u0433\u043e \u043f\u043e\u0437\u0432\u0430\u0442\u044c?", new Object[0]) + " " + EmoteWheelView.duoName(this.picking);
        ui.textMiddle(ui.trim(title, box[2] - 24.0f, true), box[0] + 12.0f, box[1] + box[3] / (float)(this.partners.size() + 2) / 2.0f, Ui.FG, true);
        for (int at = 0; at < this.partners.size(); ++at) {
            float[] row = EmoteWheelView.rowBox(box, at, this.partners.size());
            boolean on = at == this.selected;
            ui.round(row[0], row[1], row[2], row[3], 8.0f, on ? Ui.SEG_ON : Ui.SEG);
            if (on) {
                ui.ring(row[0], row[1], row[2], row[3], 8.0f, Math.max(1, ui.px(2.0f)), Ui.ACCENT);
            }
            DuoService.Partner partner = this.partners.get(at);
            String label = at + 1 + "  " + partner.name;
            String far = String.format(Locale.ROOT, "%.1f", partner.distance);
            ui.textMiddle(ui.trim(label, row[2] - 60.0f), row[0] + 10.0f, row[1] + row[3] / 2.0f, on ? Ui.FG : Ui.FG_SUBTLE, on);
            ui.textMiddle(far, row[0] + row[2] - 10.0f - ui.textWidth(far), row[1] + row[3] / 2.0f, Ui.FG_FAINT, false);
        }
        String hint = WardrobeView.t("millida.duo.pick_hint", "\u041d\u0430\u0436\u043c\u0438 \u043d\u0430 \u043d\u0438\u043a \u0438\u043b\u0438 \u0446\u0438\u0444\u0440\u0443 1-%s", String.valueOf(this.partners.size()));
        ui.textMiddle(ui.trim(hint, box[2] - 24.0f), box[0] + 12.0f, box[1] + box[3] - box[3] / (float)(this.partners.size() + 2) / 2.0f, Ui.FG_FAINT, false);
    }

    private static float[] listBox(WheelLayout wheel, int rows) {
        float scale = Math.max(wheel.scale, 0.7f);
        float width = 240.0f * scale;
        float height = (float)(rows + 2) * 30.0f * scale;
        return new float[]{wheel.centreX - width / 2.0f, wheel.centreY - height / 2.0f, width, height};
    }

    private static float[] rowBox(float[] box, int index, int rows) {
        float step = box[3] / (float)(rows + 2);
        return new float[]{box[0] + 8.0f, box[1] + step * (float)(index + 1) + 2.0f, box[2] - 16.0f, step - 4.0f};
    }

    private int rowAt(Ui ui, float x, float y) {
        if (this.picking == null) {
            return -1;
        }
        float[] box = EmoteWheelView.listBox(EmoteWheelView.layout(ui), this.partners.size());
        for (int at = 0; at < this.partners.size(); ++at) {
            float[] row = EmoteWheelView.rowBox(box, at, this.partners.size());
            if (!(x >= row[0]) || !(x <= row[0] + row[2]) || !(y >= row[1]) || !(y <= row[1] + row[3])) continue;
            return at;
        }
        return -1;
    }

    private static void centreLabel(Ui ui, WheelLayout wheel, String middle) {
        float w = ui.textWidth(middle) + 28.0f;
        float h = 34.0f;
        ui.round(wheel.centreX - w / 2.0f, wheel.centreY - h / 2.0f, w, h, 10.0f, Ui.RAISED);
        ui.ring(wheel.centreX - w / 2.0f, wheel.centreY - h / 2.0f, w, h, 10.0f, 1, Ui.BORDER);
        ui.textMiddle(middle, wheel.centreX - ui.textWidth(middle) / 2.0f, wheel.centreY, Ui.FG, false);
    }

    private static void tabs(Ui ui, WheelLayout wheel) {
        String[] names = new String[]{WardrobeView.t("millida.wheel.tab_solo", "\u041c\u043e\u0438", new Object[0]), WardrobeView.t("millida.wheel.tab_duo", "\u0412\u0434\u0432\u043e\u0451\u043c", new Object[0]), WardrobeView.t("millida.wheel.tab_spray", "\u0421\u043f\u0440\u0435\u0438", new Object[0])};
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
        float left = wheel.centreX - (width * 3.0f + 12.0f) / 2.0f + (float)index * (width + 6.0f);
        float top = wheel.centreY - 52.0f * scale - height / 2.0f;
        return new float[]{left, top, width, height};
    }

    private static int tabAt(Ui ui, float x, float y) {
        WheelLayout wheel = EmoteWheelView.layout(ui);
        for (int at = 0; at < 3; ++at) {
            float[] box = EmoteWheelView.tabBox(wheel, at);
            if (!(x >= box[0]) || !(x <= box[0] + box[2]) || !(y >= box[1]) || !(y <= box[1] + box[3])) continue;
            return at;
        }
        return -1;
    }

    private static boolean locked(DuoEmote emote) {
        if (emote.free) {
            return false;
        }
        CosmeticItem item = Millida.core().catalog().byId(emote.code);
        return item == null || Millida.wardrobe().locked(item);
    }

    private static String duoName(DuoEmote emote) {
        CosmeticItem item = Millida.core().catalog().byId(emote.code);
        return item != null ? WardrobeView.label(item) : WardrobeView.t("millida.cosmetic." + emote.code, emote.code, new Object[0]);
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

