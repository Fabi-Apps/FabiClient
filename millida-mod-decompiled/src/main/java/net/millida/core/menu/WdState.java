/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.menu.WardrobeSource;
import net.millida.core.menu.WdScroll;
import net.millida.core.wardrobe.Shelf;
import net.millida.core.wardrobe.WardrobeSections;

final class WdState {
    private static final long GIVE_UP_MILLIS = 12000L;
    final WardrobeSource source;
    String tab = "shop";
    String chip;
    String query = "";
    boolean mine;
    Shelf.Sort sort = Shelf.Sort.POPULAR;
    final WdScroll scroll = new WdScroll();
    private long openedAt;
    private boolean preloaded;

    WdState(WardrobeSource source) {
        this.source = source;
    }

    void opened() {
        this.openedAt = System.currentTimeMillis();
        this.preloaded = false;
        this.source.bind();
        this.source.core().account().refresh();
        if (this.source.core().catalog().isEmpty()) {
            this.source.core().refreshCatalog();
        }
    }

    Load load() {
        if (!this.source.core().catalog().isEmpty()) {
            return Load.READY;
        }
        return System.currentTimeMillis() - this.openedAt > 12000L ? Load.EMPTY : Load.LOADING;
    }

    void preloadOnce() {
        if (!this.preloaded && this.load() == Load.READY) {
            this.preloaded = true;
            this.source.preload(Shelf.preloadOrder(this.source.core().catalog().all(), this.prices(), 40));
        }
    }

    Shelf.Prices prices() {
        final Wardrobe wardrobe = this.source.wardrobe();
        return new Shelf.Prices(){

            @Override
            public boolean owned(CosmeticItem item) {
                return !wardrobe.locked(item);
            }

            @Override
            public int price(CosmeticItem item) {
                return wardrobe.price(item);
            }
        };
    }

    List<WardrobeSections.Section> tabs() {
        ArrayList<WardrobeSections.Section> out = new ArrayList<WardrobeSections.Section>();
        for (WardrobeSections.Section s : WardrobeSections.tabs(this.source.core().catalog().all())) {
            out.add(s);
        }
        return out;
    }

    void pick(String key) {
        this.tab = key;
        this.chip = null;
        this.scroll.reset();
    }

    boolean account() {
        return "looks".equals(this.tab) || "skin".equals(this.tab) || "cape".equals(this.tab);
    }

    List<WardrobeSections.Chip> chips() {
        if ("shop".equals(this.tab) || this.account()) {
            return new ArrayList<WardrobeSections.Chip>();
        }
        WardrobeSections.Section s = WardrobeSections.byKey(this.tabs(), this.tab);
        return s == null ? new ArrayList() : s.chips();
    }

    WardrobeSections.Chip chip() {
        WardrobeSections.Section s = WardrobeSections.byKey(this.tabs(), this.tab);
        return s == null ? null : s.chip(this.chip);
    }

    List<CosmeticItem> shelf() {
        List<CosmeticItem> all = this.source.core().catalog().all();
        if ("shop".equals(this.tab)) {
            return Shelf.shop(all, null, this.query, this.sort, this.prices());
        }
        WardrobeSections.Chip c = this.chip();
        List<CosmeticItem> out = WardrobeSections.shelf(all, c, this.query, this.mine, new WardrobeSections.Owned(){

            @Override
            public boolean owned(CosmeticItem item) {
                return !WdState.this.source.wardrobe().locked(item);
            }
        });
        Shelf.order(out, this.sort, this.prices());
        return out;
    }

    void cycleSort() {
        Shelf.Sort[] all = Shelf.Sort.values();
        this.sort = all[(this.sort.ordinal() + 1) % all.length];
        this.scroll.reset();
    }

    static int columns(float width, float min, float gap) {
        return Math.max(1, (int)((width + gap) / (min + gap)));
    }

    static enum Load {
        LOADING,
        READY,
        EMPTY;

    }
}

