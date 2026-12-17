/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.List;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.WardrobeSource;
import net.millida.core.menu.WdState;
import net.millida.core.menu.WdTiles;
import net.millida.core.wardrobe.Rarity;
import net.millida.core.wardrobe.WardrobeSections;

final class WdView {
    private static final float CARD_MIN = 156.0f;
    private static final float CARD_GAP = 10.0f;
    private static final float CARD_H = 214.0f;
    private static final float TAB_H = 78.0f;
    private static final float SPIN_DEGREES_PER_SECOND = 22.0f;
    private final MenuApp app;
    final WdState state;
    private float yaw = 200.0f;
    private long clock;
    private long heldUntil;
    private boolean pressing;
    private float lastX;
    private float stageX;
    private float stageY;
    private float stageW;
    private float stageH;
    private float gridTop;
    private float gridBottom;
    private boolean typingSearch;
    private final WdTiles tiles;
    private static final float NAME_H = 30.0f;
    private static final float PRICE_H = 34.0f;

    WdView(MenuApp app, WardrobeSource source) {
        this.app = app;
        this.state = new WdState(source);
        this.tiles = new WdTiles(app, source);
    }

    void closed() {
        this.state.source.wardrobe().clearFitting();
    }

    void opened() {
        this.state.opened();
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
        if (this.state.scroll.press(x, y)) {
            return true;
        }
        if (x >= this.stageX && x < this.stageX + this.stageW && y >= this.stageY && y < this.stageY + this.stageH) {
            this.pressing = true;
            this.lastX = x;
            return true;
        }
        return false;
    }

    boolean drag(float x, float y) {
        if (this.state.scroll.dragging()) {
            return this.state.scroll.drag(y);
        }
        if (!this.pressing) {
            return false;
        }
        this.yaw -= (x - this.lastX) * 0.9f;
        this.lastX = x;
        return true;
    }

    void release() {
        this.state.scroll.release();
        if (this.pressing) {
            this.pressing = false;
            this.heldUntil = System.nanoTime() + 2500000000L;
        }
    }

    boolean scroll(float delta) {
        this.state.scroll.wheel(delta);
        return true;
    }

    boolean type(char c) {
        if (!this.typingSearch || c < ' ') {
            return false;
        }
        this.state.query = this.state.query + c;
        this.state.scroll.reset();
        return true;
    }

    boolean backspace() {
        if (this.typingSearch && this.state.query.length() > 0) {
            this.state.query = this.state.query.substring(0, this.state.query.length() - 1);
            return true;
        }
        return false;
    }

    boolean escape() {
        if (!this.state.query.isEmpty() || this.typingSearch) {
            this.state.query = "";
            this.typingSearch = false;
            return true;
        }
        return false;
    }

    void render(Ds d) {
        Hits hits = this.app.hits;
        Wardrobe wardrobe = this.state.source.wardrobe();
        this.state.preloadOnce();
        this.header(d, hits);
        float px = 48.0f;
        float py = 124.0f;
        float pw = d.width - 96.0f;
        float ph = d.height - py - 40.0f;
        d.plate(px, py, pw, ph, 10.0f, -1290531059, 570418376, 2.0f, 0xFFFFFFF, 2.0f, 0x59000000, 4.0f);
        float pad = 20.0f;
        float leftW = Math.max(300.0f, (pw - pad * 3.0f) * 0.36f);
        float rightX = px + pad + leftW + 16.0f;
        float rightW = px + pw - pad - rightX;
        this.stage(d, hits, wardrobe, px + pad, py + pad, leftW, ph - pad * 2.0f);
        this.right(d, hits, wardrobe, rightX, py + pad, rightW, ph - pad * 2.0f);
    }

    private void header(Ds d, Hits hits) {
        Kit.button(d, hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                WdView.this.app.back();
            }
        });
        d.textMid(MenuLang.text("wd.title"), 124.0f, 76.0f, Ds.BOLD, 30.0f, -527894);
        this.app.main.wallet(d);
    }

    private void stage(Ds d, Hits hits, Wardrobe wardrobe, float x, float y, float w, float h) {
        List<CosmeticItem> fitting = wardrobe.fitting();
        float bar = 142.0f;
        this.stageX = x;
        this.stageY = y;
        this.stageW = w;
        this.stageH = h - bar - 10.0f;
        d.plate(x, y, w, this.stageH, 10.0f, 0x66000000, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        String nick = this.app.host.nick();
        d.textMid(nick, x + 14.0f, y + 22.0f, Ds.BOLD, 15.0f, -1711803926);
        float bx = x + w - 14.0f - 150.0f;
        Kit.button(d, hits, x + w - 164.0f, y + 10.0f, 150.0f, 36.0f, MenuLang.text("wd.profile"), "ws-profile", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                WdView.this.app.open(MenuApp.Page.PROFILE);
            }
        });
        if (!fitting.isEmpty()) {
            String word = MenuLang.text("wd.fitting");
            float tw = d.measure(word, Ds.BOLD, 13.0f) + 24.0f;
            d.notch(x + w / 2.0f - tw / 2.0f, y + 58.0f, tw, 26.0f, 4.0f, -11954967);
            d.textMidCentered(word, x + w / 2.0f, y + 71.0f, Ds.BOLD, 13.0f, -527894);
        }
        this.fitting(d, hits, wardrobe, fitting, x, y + this.stageH + 10.0f, w, bar);
    }

    private void fitting(Ds d, Hits hits, final Wardrobe wardrobe, List<CosmeticItem> fitting, float x, float y, float w, float h) {
        d.plate(x, y, w, h, 10.0f, -870640110, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        String title = MenuLang.text("wd.fitting");
        d.textMid(title, x + 14.0f, y + 22.0f, Ds.BOLD, 14.0f, -527894);
        boolean empty = fitting.isEmpty();
        if (!empty) {
            d.textMid(String.valueOf(fitting.size()), x + 14.0f + d.measure(title, Ds.BOLD, 14.0f) + 8.0f, y + 22.0f, Ds.TEXT, 13.0f, -1711803926);
            String reset = MenuLang.text("wd.reset");
            float rw = d.measure(reset, Ds.BOLD, 15.0f) + 28.0f;
            Kit.button(d, hits, x + w - rw - 12.0f, y + 8.0f, rw, 32.0f, reset, null, Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    wardrobe.clearFitting();
                }
            });
        }
        float tx = x + 14.0f;
        int slots = Math.max(2, Math.min(fitting.size(), 8));
        for (int i = 0; i < slots && !(tx + 52.0f > x + w - 14.0f); ++i) {
            d.plate(tx, y + 48.0f, 52.0f, 52.0f, 5.0f, Integer.MIN_VALUE, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            if (i < fitting.size()) {
                final CosmeticItem item = fitting.get(i);
                this.picture(d, item, tx + 2.0f, y + 50.0f, 48.0f);
                hits.add(tx, y + 48.0f, 52.0f, 52.0f, new Runnable(){

                    @Override
                    public void run() {
                        wardrobe.takeOffFitting(item);
                    }
                });
            }
            tx += 60.0f;
        }
        int total = wardrobe.fittingTotal();
        boolean pay = total > 0;
        float by = y + h - 42.0f;
        float half = (w - 28.0f - 8.0f) / 2.0f;
        if (pay) {
            String label = (fitting.size() == 1 ? MenuLang.text("wd.buy") : MenuLang.text("wd.buy_all")) + "  " + Kit.count(total);
            Kit.button(d, hits, x + 14.0f, by, half, 34.0f, label, "ws-ruby", Kit.Look.GREEN, true, new Runnable(){

                @Override
                public void run() {
                    wardrobe.buyFitting(null);
                }
            });
        }
        if (wardrobe.fittingHasOwned() || !pay) {
            float wx = pay ? x + 14.0f + half + 8.0f : x + 14.0f;
            Kit.button(d, hits, wx, by, pay ? half : w - 28.0f, 34.0f, MenuLang.text("wd.wear"), null, Kit.Look.DARK, !empty, new Runnable(){

                @Override
                public void run() {
                    wardrobe.wearFitting();
                }
            });
        }
    }

    private void right(Ds d, Hits hits, Wardrobe wardrobe, float x, float y, float w, float h) {
        List<WardrobeSections.Section> tabs = this.state.tabs();
        int count = tabs.size() + 1;
        float tabW = (w - (float)(count - 1) * 8.0f) / (float)count;
        float tx = x;
        this.tab(d, hits, tx, y, tabW, MenuLang.text("wd.shop"), "ws-shop", "shop".equals(this.state.tab), "shop");
        tx += tabW + 8.0f;
        for (WardrobeSections.Section s : tabs) {
            this.tab(d, hits, tx, y, tabW, MenuLang.text("wd.sec." + s.key()), s.icon(), s.key().equals(this.state.tab), s.key());
            tx += tabW + 8.0f;
        }
        float cy = y + 78.0f + 14.0f;
        this.chips(d, hits, x, cy, w);
        this.gridTop = cy + 46.0f;
        this.gridBottom = y + h;
        this.grid(d, hits, wardrobe, x, this.gridTop, w, this.gridBottom - this.gridTop);
    }

    private void tab(Ds d, Hits hits, float x, float y, float w, String label, String icon, boolean on, final String key) {
        boolean hover = hits.over(x, y, w, 78.0f);
        int fill = on ? -10566067 : (hover ? -433578213 : -1289741801);
        int ink = on ? -16375539 : -527894;
        d.plate(x, y, w, 78.0f, 5.0f, fill, 0, 0.0f, on ? 0x33FFFFFF : 0x14FFFFFF, 2.0f, 0x59000000, 3.0f);
        d.item(icon, x + (w - 32.0f) / 2.0f, y + 10.0f, 32.0f, ink);
        String shown = d.fit(label, Ds.BOLD, 13.0f, w - 8.0f);
        d.textMidCentered(shown, x + w / 2.0f, y + 78.0f - 16.0f, Ds.BOLD, 13.0f, ink);
        hits.add(x, y, w, 78.0f, new Runnable(){

            @Override
            public void run() {
                WdView.this.state.pick(key);
            }
        });
    }

    private void chips(Ds d, Hits hits, float x, float y, float w) {
        float cx = x;
        List<WardrobeSections.Chip> chips = this.state.chips();
        WardrobeSections.Chip active = this.state.chip();
        for (final WardrobeSections.Chip chip : chips) {
            if (chips.size() < 2) break;
            String name = MenuLang.text("wd.chip." + chip.key());
            float cw = d.measure(name, Ds.BOLD, 13.0f) + 28.0f;
            this.chipButton(d, hits, cx, y, cw, name, chip == active, new Runnable(){

                @Override
                public void run() {
                    WdView.this.state.chip = chip.key();
                    WdView.this.state.scroll.reset();
                }
            });
            cx += cw + 8.0f;
        }
        String sort = MenuLang.text("wd.sort." + this.state.sort.name().toLowerCase());
        float sw = d.measure(sort, Ds.BOLD, 13.0f) + 28.0f;
        float right = x + w;
        this.chipButton(d, hits, right -= sw, y, sw, sort, false, new Runnable(){

            @Override
            public void run() {
                WdView.this.state.cycleSort();
            }
        });
        float fw = 170.0f;
        boolean hover = hits.over(right -= fw + 8.0f, y, fw, 36.0f);
        d.plate(right, y, fw, 36.0f, 5.0f, -1290531059, this.typingSearch ? -10566067 : (hover ? 1509421546 : 570418376), 2.0f, 0, 0.0f, 0, 0.0f);
        d.icon("search", right + 10.0f, y + 10.0f, 16.0f, -1711803926);
        String shown = this.state.query.isEmpty() ? MenuLang.text("wd.search") : this.state.query + (this.typingSearch ? "|" : "");
        d.textMid(d.fit(shown, Ds.TEXT, 14.0f, fw - 44.0f), right + 34.0f, y + 18.0f, Ds.TEXT, 14.0f, this.state.query.isEmpty() ? 1727525354 : -527894);
        hits.add(right, y, fw, 36.0f, new Runnable(){

            @Override
            public void run() {
                WdView.this.typingSearch = true;
            }
        });
        if (!"shop".equals(this.state.tab) && !this.state.account()) {
            String mine = MenuLang.text("wd.mine");
            float mw = d.measure(mine, Ds.BOLD, 13.0f) + 28.0f;
            this.chipButton(d, hits, right -= mw + 8.0f, y, mw, mine, this.state.mine, new Runnable(){

                @Override
                public void run() {
                    WdView.this.state.mine = !WdView.this.state.mine;
                    WdView.this.state.scroll.reset();
                }
            });
        }
    }

    private void chipButton(Ds d, Hits hits, float x, float y, float w, String label, boolean on, Runnable action) {
        boolean hover = hits.over(x, y, w, 36.0f);
        d.plate(x, y, w, 36.0f, 5.0f, on ? -1587624371 : (hover ? -433578213 : -871100659), on ? -10566067 : (hover ? 1509421546 : 570418376), 2.0f, 0, 0.0f, 0, 0.0f);
        d.textMidCentered(label, x + w / 2.0f, y + 18.0f, Ds.BOLD, 13.0f, on ? -10566067 : -527894);
        hits.add(x, y, w, 36.0f, action);
    }

    private void grid(Ds d, Hits hits, Wardrobe wardrobe, float x, float y, float w, float h) {
        WdState.Load load = this.state.load();
        int cols = WdState.columns(w - 10.0f, 156.0f, 10.0f);
        float cw = (w - 10.0f - (float)(cols - 1) * 10.0f) / (float)cols;
        d.clip(x, y, w, h);
        hits.clip(x, y, w, h);
        this.state.scroll.step(this.app.prefs.motion());
        if (load == WdState.Load.LOADING) {
            this.skeletons(d, x, y, cols, cw, h);
            this.state.scroll.measure(0.0f, h);
        } else if (load == WdState.Load.EMPTY) {
            d.textMidCentered(MenuLang.text("wd.empty"), x + w / 2.0f, y + 60.0f, Ds.BOLD, 18.0f, -1711803926);
            Kit.button(d, hits, x + w / 2.0f - 80.0f, y + 90.0f, 160.0f, 44.0f, MenuLang.text("wd.retry"), null, Kit.Look.GREEN, true, new Runnable(){

                @Override
                public void run() {
                    WdView.this.state.opened();
                }
            });
        } else if (this.state.account()) {
            this.tileGrid(d, hits, x, y, w, h, cols, cw);
        } else {
            List<CosmeticItem> items = this.state.shelf();
            if (items.isEmpty()) {
                d.textMidCentered(MenuLang.text("wd.nothing"), x + w / 2.0f, y + 60.0f, Ds.BOLD, 18.0f, -1711803926);
            }
            int rows = (items.size() + cols - 1) / cols;
            float cardH = WdView.cardHeight(cw);
            this.state.scroll.measure((float)Math.max(0, rows) * (cardH + 10.0f) - 10.0f, h);
            float off = this.state.scroll.offset(d.u);
            for (int i = 0; i < items.size(); ++i) {
                float cx = x + (float)(i % cols) * (cw + 10.0f);
                float cy = y + (float)(i / cols) * (cardH + 10.0f) - off;
                if (cy + cardH < y || cy > y + h) continue;
                this.card(d, hits, wardrobe, items.get(i), cx, cy, cw);
            }
            this.state.scroll.bar(d, hits, x + w, y, h);
        }
        hits.unclip();
        d.unclip();
    }

    private void tileGrid(Ds d, Hits hits, float x, float y, float w, float h, int cols, float cw) {
        List<WdTiles.Tile> list;
        List<WdTiles.Tile> list2 = this.state.tab.equals("looks") ? this.tiles.looks() : (list = this.state.tab.equals("skin") ? this.tiles.skins() : this.tiles.capes());
        if (list.isEmpty()) {
            String key = this.state.source.core().settings().hasToken() ? "wd.nothing" : "wd.sign_in";
            d.textMidCentered(MenuLang.text(key), x + w / 2.0f, y + 60.0f, Ds.BOLD, 18.0f, -1711803926);
        }
        int rows = (list.size() + cols - 1) / cols;
        this.state.scroll.measure((float)Math.max(0, rows) * 184.0f - 10.0f, h);
        float off = this.state.scroll.offset(d.u);
        for (int i = 0; i < list.size(); ++i) {
            float cx = x + (float)(i % cols) * (cw + 10.0f);
            float cy = y + (float)(i / cols) * 184.0f - off;
            if (cy + 214.0f < y || cy > y + h) continue;
            this.tile(d, hits, list.get(i), cx, cy, cw);
        }
        this.state.scroll.bar(d, hits, x + w, y, h);
    }

    private void tile(Ds d, Hits hits, WdTiles.Tile tile, float x, float y, float w) {
        float height = 174.0f;
        boolean hover = hits.over(x, y, w, height);
        int edge = tile.on ? -10566067 : (hover ? 1509421546 : 570418376);
        d.plate(x, y, w, height, 10.0f, hover ? -869916902 : -1290070510, edge, 2.0f, 0xFFFFFFF, 2.0f, 0x59000000, 3.0f);
        float art = w - 20.0f;
        float ay = y + 10.0f;
        float boxH = height - 62.0f;
        d.notch(x + 10.0f, ay, art, boxH, 5.0f, 0x66000000);
        if (tile.collage != null && !tile.collage.isEmpty()) {
            float half = Math.min(art, boxH) / 2.0f;
            for (int i = 0; i < tile.collage.size(); ++i) {
                Object t = this.state.source.picture(tile.collage.get(i));
                if (t == null) continue;
                d.canvas.image(t, Math.round((x + 10.0f + (float)(i % 2) * half) * d.u), Math.round((ay + (float)(i / 2) * half) * d.u), Math.round(half * d.u), Math.round(half * d.u));
            }
        } else {
            Object t;
            Object object = t = tile.pictureUrl == null ? null : this.state.source.picture(tile.pictureUrl);
            if (t != null) {
                float ph = boxH - 6.0f;
                float pw = Math.min(art - 6.0f, ph * tile.aspect);
                d.canvas.image(t, Math.round((x + 10.0f + (art - pw) / 2.0f) * d.u), Math.round((ay + 3.0f) * d.u), Math.round(pw * d.u), Math.round(ph * d.u));
            } else {
                d.icon(tile.icon, x + 10.0f + art / 2.0f - 14.0f, ay + boxH / 2.0f - 14.0f, 28.0f, tile.action ? -10566067 : 871887338);
            }
        }
        d.textMid(d.fit(tile.name, Ds.BOLD, 14.0f, w - 24.0f), x + 12.0f, y + height - 40.0f, Ds.BOLD, 14.0f, tile.locked ? -1711803926 : -527894);
        d.textMid(d.fit(tile.status, Ds.TEXT, 12.0f, w - 24.0f), x + 12.0f, y + height - 18.0f, Ds.BOLD, 12.0f, tile.on ? -10566067 : -1711803926);
        hits.add(x, y, w, height, tile.click);
        if (tile.remove != null && hover) {
            Kit.button(d, hits, x + w - 40.0f, y + 8.0f, 32.0f, 32.0f, null, "x", Kit.Look.DANGER, true, tile.remove);
        }
    }

    private void skeletons(Ds d, float x, float y, int cols, float cw, float h) {
        float pulse = 0.5f + 0.5f * (float)Math.sin((double)System.nanoTime() / 3.0E8);
        int alpha = 20 + Math.round(pulse * 24.0f);
        int block = alpha << 24 | 0xF7F1EA;
        float cardH = WdView.cardHeight(cw);
        int rows = (int)Math.ceil(h / (cardH + 10.0f));
        for (int r = 0; r < rows; ++r) {
            for (int c = 0; c < cols; ++c) {
                float cx = x + (float)c * (cw + 10.0f);
                float cy = y + (float)r * (cardH + 10.0f);
                d.plate(cx, cy, cw, cardH, 10.0f, 0x66000000, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
                d.notch(cx + 10.0f, cy + 10.0f, cw - 20.0f, cw - 20.0f, 5.0f, block);
                d.rect(cx + 12.0f, cy + cw + 4.0f, cw * 0.6f, 12.0f, block);
                d.rect(cx + 12.0f, cy + cw + 24.0f, cw * 0.35f, 10.0f, block);
            }
        }
    }

    static float cardHeight(float w) {
        return w - 20.0f + 10.0f + 30.0f + 34.0f + 12.0f;
    }

    private void card(Ds d, Hits hits, final Wardrobe wardrobe, final CosmeticItem item, float x, float y, float w) {
        float tw;
        String word;
        float cardH = WdView.cardHeight(w);
        boolean worn = wardrobe.isWorn(item);
        boolean trying = wardrobe.isFitting(item);
        boolean locked = wardrobe.locked(item);
        boolean hover = hits.over(x, y, w, cardH);
        Rarity rarity = Rarity.of(this.state.source.core().catalog().rarity(item), wardrobe.price(item));
        int edge = worn ? -10566067 : (trying ? -11954967 : (hover ? 1509421546 : 570418376));
        d.plate(x, y, w, cardH, 10.0f, hover ? -869916902 : -1290070510, edge, 2.0f, 0xFFFFFFF, 2.0f, 0x59000000, 3.0f);
        hits.add(x, y, w, cardH, new Runnable(){

            @Override
            public void run() {
                if (wardrobe.locked(item)) {
                    wardrobe.tryOn(item);
                } else {
                    wardrobe.toggle(item);
                }
            }
        });
        float art = w - 20.0f;
        d.notch(x + 10.0f, y + 10.0f, art, art, 5.0f, 0x66000000);
        float inset = art * 0.08f;
        this.picture(d, item, x + 10.0f + inset, y + 10.0f + inset, art - inset * 2.0f);
        if (rarity != null) {
            word = MenuLang.text("wd.rarity." + rarity.name().toLowerCase());
            tw = d.measure(word, Ds.BOLD, 11.0f);
            d.rect(x + 14.0f, y + 10.0f + art - 22.0f, tw + 12.0f, 18.0f, -1728053248);
            d.textMid(word, x + 20.0f, y + 10.0f + art - 13.0f, Ds.BOLD, 11.0f, rarity.color());
        }
        if (trying && !worn) {
            word = MenuLang.text("wd.fitting");
            tw = d.measure(word, Ds.BOLD, 11.0f);
            d.rect(x + 14.0f, y + 14.0f, tw + 12.0f, 18.0f, -431385367);
            d.textMid(word, x + 20.0f, y + 23.0f, Ds.BOLD, 11.0f, -527894);
        }
        float nameMiddle = y + 10.0f + art + 10.0f + 15.0f;
        d.textMid(d.fit(item.name(), Ds.BOLD, 14.0f, w - 24.0f), x + 12.0f, nameMiddle, Ds.BOLD, 14.0f, locked ? -1711803926 : -527894);
        float rowTop = y + 10.0f + art + 10.0f + 30.0f;
        float rowMiddle = rowTop + 17.0f;
        int price = wardrobe.price(item);
        float bw = 0.0f;
        if (locked && price > 0) {
            bw = Math.min(84.0f, w * 0.42f);
            Kit.button(d, hits, x + w - bw - 10.0f, rowTop + 2.0f, bw, 30.0f, MenuLang.text("wd.buy"), null, Kit.Look.GREEN, true, new Runnable(){

                @Override
                public void run() {
                    wardrobe.tryOn(item);
                    wardrobe.buy(item);
                }
            });
            d.picture("ruby-24.png", x + 12.0f, rowMiddle - 9.0f, 18.0f);
            d.textMid(d.fit(Kit.count(price), Ds.BOLD, 14.0f, w - bw - 54.0f), x + 36.0f, rowMiddle, Ds.BOLD, 14.0f, -527894);
        } else {
            d.textMid(worn ? MenuLang.text("wd.worn") : (locked ? MenuLang.text("wd.locked") : ""), x + 12.0f, rowMiddle, Ds.BOLD, 13.0f, worn ? -10566067 : -1711803926);
        }
    }

    private void picture(Ds d, CosmeticItem item, float x, float y, float size) {
        Object texture;
        String url = item.previewUrl();
        Object object = texture = url == null ? null : this.state.source.picture(url);
        if (texture != null) {
            d.canvas.image(texture, Math.round(x * d.u), Math.round(y * d.u), Math.round(size * d.u), Math.round(size * d.u));
        } else {
            d.icon("ws-shop", x + size / 2.0f - 12.0f, y + size / 2.0f - 12.0f, 24.0f, 871887338);
        }
    }
}

