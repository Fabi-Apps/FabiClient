/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.List;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.PlusStatus;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.WardrobeSource;
import net.millida.core.wardrobe.Shelf;

final class ProfileView {
    private final MenuApp app;
    private final WardrobeSource source;
    private float yaw = 200.0f;
    private long clock;
    private long heldUntil;
    private boolean pressing;
    private float lastX;
    private float stageX;
    private float stageY;
    private float stageW;
    private float stageH;
    private static final String[][] SLOTS = new String[][]{{"head", "wd.sec.head", "HAT,HEAD,FACE,EARS"}, {"body", "wd.sec.body", "FULL_BODY,TOP,PANTS,SHOES,ARMS"}, {"back", "wd.sec.back", "WINGS,BACK"}, {"cape", "wd.sec.cape", "CAPE"}, {"pet", "wd.sec.pet", "PET"}, {"emote", "wd.sec.emote", "EMOTE"}};

    ProfileView(MenuApp app, WardrobeSource source) {
        this.app = app;
        this.source = source;
    }

    void opened() {
        this.source.bind();
    }

    float yaw() {
        long now = System.nanoTime();
        if (this.clock != 0L && !this.pressing && now > this.heldUntil && this.app.prefs.motion()) {
            this.yaw += (float)(now - this.clock) / 1.0E9f * 22.0f;
        }
        this.clock = now;
        return this.yaw;
    }

    int[] figureRect(float u) {
        return new int[]{Math.round(this.stageX * u), Math.round(this.stageY * u), Math.round((this.stageX + this.stageW) * u), Math.round((this.stageY + this.stageH) * u)};
    }

    boolean press(float x, float y) {
        if (x >= this.stageX && x < this.stageX + this.stageW && y >= this.stageY && y < this.stageY + this.stageH) {
            this.pressing = true;
            this.lastX = x;
            return true;
        }
        return false;
    }

    boolean drag(float x) {
        if (!this.pressing) {
            return false;
        }
        this.yaw -= (x - this.lastX) * 0.9f;
        this.lastX = x;
        return true;
    }

    void release() {
        if (this.pressing) {
            this.pressing = false;
            this.heldUntil = System.nanoTime() + 2500000000L;
        }
    }

    void render(Ds d) {
        Hits hits = this.app.hits;
        final Wardrobe wardrobe = this.source.wardrobe();
        Kit.button(d, hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                ProfileView.this.app.back();
            }
        });
        d.textMid(MenuLang.text("wd.profile"), 124.0f, 76.0f, Ds.BOLD, 30.0f, -527894);
        this.app.main.wallet(d);
        float px = 48.0f;
        float py = 124.0f;
        float pw = d.width - 96.0f;
        float ph = d.height - py - 40.0f;
        d.plate(px, py, pw, ph, 10.0f, -1290531059, 570418376, 2.0f, 0xFFFFFFF, 2.0f, 0x59000000, 4.0f);
        this.stageX = px + 20.0f;
        this.stageY = py + 20.0f;
        this.stageW = Math.max(300.0f, (pw - 60.0f) * 0.34f);
        this.stageH = ph - 40.0f;
        d.plate(this.stageX, this.stageY, this.stageW, this.stageH, 10.0f, 0x66000000, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        float x = this.stageX + this.stageW + 28.0f;
        float w = px + pw - 20.0f - x;
        float y = py + 24.0f;
        String nick = this.app.host.nick();
        d.textMid(nick, x, y + 26.0f, Ds.BOLD, 44.0f, -527894);
        float nw = d.measure(nick, Ds.BOLD, 44.0f);
        PlusStatus plus = wardrobe.plus();
        if (plus.active()) {
            Kit.tag(d, x + nw + 16.0f, y + 26.0f, "PLUS", -14017275, -14029);
        } else if (plus.known()) {
            Kit.tag(d, x + nw + 16.0f, y + 26.0f, MenuLang.text("wd.no_plus"), -1711803926, 0x22FFFFFF);
        }
        y += 66.0f;
        int[] money = this.app.feeds.wallet();
        int owned = 0;
        for (CosmeticItem item : this.source.core().catalog().all()) {
            if (wardrobe.price(item) <= 0 || wardrobe.locked(item)) continue;
            ++owned;
        }
        float cw = (w - 36.0f) / 4.0f;
        this.stat(d, x, y, cw, MenuLang.text("wd.rubies"), money == null ? "-" : Kit.count(money[0]), "ws-ruby", -38022);
        this.stat(d, x + (cw + 12.0f), y, cw, MenuLang.text("wd.shards"), money == null || money[1] < 0 ? "-" : Kit.count(money[1]), "ws-effect", -14029);
        this.stat(d, x + 2.0f * (cw + 12.0f), y, cw, MenuLang.text("wd.owned"), String.valueOf(owned), "ws-bag", -10566067);
        this.stat(d, x + 3.0f * (cw + 12.0f), y, cw, MenuLang.text("wd.worn_count"), String.valueOf(wardrobe.wornItems().size()), "ws-body", -527894);
        d.textMid(MenuLang.text("wd.worn_now"), x, (y += 96.0f) + 10.0f, Ds.BOLD, 18.0f, -527894);
        y += 32.0f;
        float tile = Math.min(120.0f, (w - 50.0f) / 6.0f);
        for (int i = 0; i < SLOTS.length; ++i) {
            this.slot(d, hits, wardrobe, SLOTS[i], x + (float)i * (tile + 10.0f), y, tile);
        }
        d.textMid(MenuLang.text("wd.popular"), x, (y += tile + 36.0f) + 10.0f, Ds.BOLD, 18.0f, -527894);
        List<CosmeticItem> shop = Shelf.shop(this.source.core().catalog().all(), null, "", Shelf.Sort.POPULAR, new Shelf.Prices(){

            @Override
            public boolean owned(CosmeticItem item) {
                return !wardrobe.locked(item);
            }

            @Override
            public int price(CosmeticItem item) {
                return wardrobe.price(item);
            }
        });
        float room = py + ph - 80.0f - (y += 32.0f);
        float card = Math.min(tile + 20.0f, room);
        int fit = Math.max(1, (int)((w + 10.0f) / (card + 10.0f)));
        for (int i = 0; i < shop.size() && i < fit && card > 60.0f; ++i) {
            float cx;
            final CosmeticItem item = shop.get(i);
            boolean hover = hits.over(cx = x + (float)i * (card + 10.0f), y, card, card);
            d.plate(cx, y, card, card, 5.0f, hover ? -869916902 : -1290070510, hover ? 1509421546 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            this.picture(d, item, cx + 6.0f, y + 6.0f, card - 12.0f - 24.0f);
            d.textMid(d.fit(item.name(), Ds.BOLD, 12.0f, card - 12.0f), cx + 8.0f, y + card - 14.0f, Ds.BOLD, 12.0f, -527894);
            hits.add(cx, y, card, card, new Runnable(){

                @Override
                public void run() {
                    ProfileView.this.app.showWardrobeTab("shop");
                    wardrobe.tryOn(item);
                }
            });
        }
        float by = py + ph - 64.0f;
        Kit.button(d, hits, x, by, 220.0f, 48.0f, MenuLang.text("wd.title"), "ws-looks", Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                ProfileView.this.app.open(MenuApp.Page.WARDROBE);
            }
        });
        Kit.button(d, hits, x + 232.0f, by, 240.0f, 48.0f, MenuLang.text("wd.classic"), "ws-skin", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                ProfileView.this.app.showWardrobeTab("looks");
            }
        });
    }

    private void slot(Ds d, Hits hits, Wardrobe wardrobe, final String[] def, float x, float y, float size) {
        String name;
        EquippedCosmetic worn;
        CosmeticItem item = null;
        String[] stringArray = def[2].split(",");
        int n = stringArray.length;
        for (int i = 0; i < n && ((worn = wardrobe.wornIn(CosmeticSlot.valueOf(name = stringArray[i]))) == null || (item = this.source.core().catalog().byId(worn.itemId())) == null); ++i) {
        }
        boolean hover = hits.over(x, y, size, size);
        d.plate(x, y, size, size, 5.0f, hover ? -869916902 : -1290070510, item != null ? -10566067 : (hover ? 1509421546 : 570418376), 2.0f, 0, 0.0f, 0, 0.0f);
        if (item != null) {
            this.picture(d, item, x + 6.0f, y + 6.0f, size - 12.0f);
        } else {
            d.icon("plus", x + size / 2.0f - 12.0f, y + size / 2.0f - 12.0f, 24.0f, 1727525354);
        }
        d.textMidCentered(MenuLang.text(def[1]), x + size / 2.0f, y + size + 14.0f, Ds.BOLD, 12.0f, -1711803926);
        hits.add(x, y, size, size + 24.0f, new Runnable(){

            @Override
            public void run() {
                ProfileView.this.app.showWardrobeTab(def[0]);
            }
        });
    }

    private void picture(Ds d, CosmeticItem item, float x, float y, float size) {
        Object texture;
        Object object = texture = item.previewUrl() == null ? null : this.source.picture(item.previewUrl());
        if (texture != null) {
            d.canvas.image(texture, Math.round(x * d.u), Math.round(y * d.u), Math.round(size * d.u), Math.round(size * d.u));
        }
    }

    private void stat(Ds d, float x, float y, float w, String label, String value, String icon, int color) {
        d.plate(x, y, w, 80.0f, 10.0f, 0x66000000, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.icon(icon, x + 16.0f, y + 24.0f, 32.0f, color);
        d.textMid(label, x + 62.0f, y + 26.0f, Ds.TEXT, 13.0f, -1711803926);
        d.textMid(value, x + 62.0f, y + 54.0f, Ds.BOLD, 24.0f, -527894);
    }
}

