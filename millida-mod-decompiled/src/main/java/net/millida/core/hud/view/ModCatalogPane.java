/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.ModDraw;
import net.millida.core.hud.view.ModScreenView;
import net.millida.core.hud.view.PackBrowser;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.i18n.Lang;
import net.millida.core.mods.ModCatalog;
import net.millida.core.mods.ModInstaller;
import net.millida.core.mods.ModManager;
import net.millida.core.mods.hot.Hotload;
import net.millida.core.packs.PackCatalog;
import net.millida.core.sound.UiSounds;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class ModCatalogPane {
    static final String[][] CATEGORIES = new String[][]{{"", "all"}, {"\u043e\u043f\u0442\u0438\u043c\u0438\u0437\u0430\u0446\u0438\u044f", "optimization"}, {"\u0443\u0442\u0438\u043b\u0438\u0442\u044b", "utility"}, {"\u0434\u0435\u043a\u043e\u0440", "decoration"}, {"\u043f\u0440\u0438\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u044f", "adventure"}, {"\u043c\u0435\u0445\u0430\u043d\u0438\u043a\u0430", "mechanics"}, {"\u0431\u0438\u0431\u043b\u0438\u043e\u0442\u0435\u043a\u0438", "library"}};
    static final String[] SORTS = new String[]{"popular", "new", "updated"};
    static final long SEARCH_DELAY = 450L;
    static final float CARD = 156.0f;
    static final float GAP = 12.0f;
    private final ModScreenView view;
    private final StringBuilder query = new StringBuilder();
    private boolean typing;
    private long typedAt;
    private boolean dirty;
    private final List<ModCatalog.Entry> entries = new ArrayList<ModCatalog.Entry>();
    private final Set<String> slugs = new HashSet<String>();
    private boolean started;
    private boolean loading;
    private String error;
    private int page;
    private int pages = 1;
    private int request;
    private int category;
    private int sort;
    private ModCatalog.Entry open;
    private PackCatalog.Details details;
    private int picture;
    private int scroll;
    private int scrollMax;
    private int gridTop;
    private int gridBottom;
    private final Map<String, ModCatalog.Entry> installing = new LinkedHashMap<String, ModCatalog.Entry>();
    private final PackBrowser.Slots icons = new PackBrowser.Slots(PackCatalog.Shape.ICON, 40);
    private final PackBrowser.Slots large = new PackBrowser.Slots(PackCatalog.Shape.LARGE, 3);

    ModCatalogPane(ModScreenView view) {
        this.view = view;
    }

    private MenuLook look() {
        return this.view.look();
    }

    void settle(ModManager m, long now) {
        if (this.dirty && now - this.typedAt >= 450L) {
            this.dirty = false;
            this.reload(m);
        }
        ModInstaller installer = ModScreenView.services().installer();
        Iterator<Map.Entry<String, ModCatalog.Entry>> it = this.installing.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, ModCatalog.Entry> each = it.next();
            ModInstaller.Job job = installer.job(each.getKey());
            if (job == null) {
                it.remove();
                continue;
            }
            if (job.state == ModInstaller.State.READY) {
                this.installed(m, each.getValue(), job);
                it.remove();
                continue;
            }
            if (job.state == ModInstaller.State.FAILED) {
                this.view.say(Lang.tr("mods.screen.install_failed"));
                it.remove();
                continue;
            }
            if (job.state != ModInstaller.State.NOT_AVAILABLE) continue;
            this.view.say(Lang.tr("mods.screen.not_available", m.gameVersion() == null ? "" : m.gameVersion(), m.loader() == null ? "" : m.loader()));
            it.remove();
        }
    }

    private void installed(ModManager m, ModCatalog.Entry entry, ModInstaller.Job job) {
        String text;
        ArrayList<String> files = new ArrayList<String>(job.dependencies());
        files.add(job.fileName);
        ModManager.Outcome outcome = m.installed(files, Hotload.current());
        ArrayList<String> dependencies = new ArrayList<String>();
        for (String file : job.dependencies()) {
            dependencies.add(file.replaceAll("(?i)\\.jar$", ""));
        }
        if (!job.missing().isEmpty()) {
            text = Lang.tr("mods.screen.missing_deps", entry.title, ModScreenView.join(job.missing()));
        } else if (outcome == ModManager.Outcome.HOT) {
            text = dependencies.isEmpty() ? Lang.tr("mods.screen.hot_loaded_named", entry.title) : Lang.tr("mods.screen.hot_loaded_with", entry.title, ModScreenView.join(dependencies));
        } else {
            text = dependencies.isEmpty() ? Lang.tr("mods.screen.installed_ok", entry.title) : Lang.tr("mods.screen.installed_with", entry.title, ModScreenView.join(dependencies));
            text = ModScreenView.withRefusal(text, m.hotRefusal());
        }
        this.view.say(text);
        UiSounds.toggle(true);
        this.view.rescan();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void reload(ModManager m) {
        ModCatalogPane modCatalogPane = this;
        synchronized (modCatalogPane) {
            this.loading = false;
            this.entries.clear();
            this.slugs.clear();
            this.page = 0;
            this.pages = 1;
            this.error = null;
        }
        this.scroll = 0;
        this.more(m);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void more(ModManager m) {
        int next;
        int mine;
        ModCatalogPane modCatalogPane = this;
        synchronized (modCatalogPane) {
            if (this.loading || this.page >= this.pages) {
                return;
            }
            this.loading = true;
            mine = ++this.request;
            next = this.page + 1;
        }
        ModScreenView.services().catalog().page(m.gameVersion(), m.loader(), CATEGORIES[this.category][0], this.query.toString(), SORTS[this.sort], next, new PackCatalog.Done<ModCatalog.Page>(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void done(ModCatalog.Page result) {
                ModCatalogPane modCatalogPane = ModCatalogPane.this;
                synchronized (modCatalogPane) {
                    if (mine != ModCatalogPane.this.request) {
                        return;
                    }
                    ModCatalogPane.this.loading = false;
                    if (result.error != null) {
                        ModCatalogPane.this.error = result.error;
                        return;
                    }
                    ModCatalogPane.this.page = next;
                    ModCatalogPane.this.pages = result.pages;
                    for (ModCatalog.Entry each : result.mods) {
                        if (!ModCatalogPane.this.slugs.add(each.slug)) continue;
                        ModCatalogPane.this.entries.add(each);
                    }
                }
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void openEntry(final ModCatalog.Entry entry) {
        ModCatalogPane modCatalogPane = this;
        synchronized (modCatalogPane) {
            this.open = entry;
            this.details = null;
            this.picture = 0;
        }
        this.typing = false;
        UiSounds.tab();
        ModScreenView.services().pictures().details(entry.slug, new PackCatalog.Done<PackCatalog.Details>(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void done(PackCatalog.Details value) {
                ModCatalogPane modCatalogPane = ModCatalogPane.this;
                synchronized (modCatalogPane) {
                    if (ModCatalogPane.this.open == entry) {
                        ModCatalogPane.this.details = value;
                    }
                }
            }
        });
    }

    synchronized boolean ready() {
        return !this.entries.isEmpty() || this.error != null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void body(HudCanvas canvas, final ModManager m, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        ModCatalog.Entry opened;
        if (!this.started) {
            this.started = true;
            this.reload(m);
        }
        ModCatalogPane modCatalogPane = this;
        synchronized (modCatalogPane) {
            opened = this.open;
        }
        if (opened != null) {
            this.detail(canvas, m, opened, x, top, width, bottom, mouseX, mouseY, now);
            return;
        }
        MenuLook look = this.look();
        Hits hits = this.view.hits();
        float chipH = look.u(34.0f);
        float fieldH = look.u(40.0f);
        float fieldW = Math.min(look.u(360.0f), width * 0.4f);
        float fx = x + width - fieldW;
        look.field(canvas, fx, top, fieldW, fieldH, this.query.toString(), Lang.tr("mods.screen.catalog_search"), this.typing, now);
        PxArt.icon(canvas, "search", fx + fieldW - look.u(30.0f), top + (fieldH - look.u(16.0f)) / 2.0f, look.u(16.0f), true, -2131890194);
        hits.add(Math.round(fx), Math.round(top), Math.round(fieldW), Math.round(fieldH), new Runnable(){

            @Override
            public void run() {
                ModCatalogPane.this.typing = true;
            }
        });
        float sx = x;
        float sy = top + (fieldH - chipH) / 2.0f;
        String[] sortLabels = new String[]{Lang.tr("packs.sort.popular"), Lang.tr("packs.sort.new"), Lang.tr("packs.sort.updated")};
        for (int i = 0; i < sortLabels.length; ++i) {
            final int index = i;
            float w = look.u(32.0f) + Type.width(canvas, sortLabels[i], Type.Face.BOLD, look.u(13.0f));
            if (sx + w > fx - look.u(12.0f)) break;
            boolean over = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(sy), Math.round(w), Math.round(chipH));
            look.chip(canvas, sx, sy, sortLabels[i], null, i == this.sort, this.view.hover("mods:sort:" + i, over, now));
            hits.add(Math.round(sx), Math.round(sy), Math.round(w), Math.round(chipH), new Runnable(){

                @Override
                public void run() {
                    if (ModCatalogPane.this.sort != index) {
                        ModCatalogPane.this.sort = index;
                        ModCatalogPane.this.reload(m);
                    }
                }
            });
            sx += w + look.u(8.0f);
        }
        float cy = top + fieldH + look.u(12.0f);
        float cx = x;
        for (int i = 0; i < CATEGORIES.length; ++i) {
            final int index = i;
            String label = Lang.tr("mods.screen.cat." + CATEGORIES[i][1]);
            float w = look.u(32.0f) + Type.width(canvas, label, Type.Face.BOLD, look.u(13.0f));
            if (cx + w > x + width) break;
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(w), Math.round(chipH));
            look.chip(canvas, cx, cy, label, null, i == this.category, this.view.hover("mods:cat:" + i, over, now));
            hits.add(Math.round(cx), Math.round(cy), Math.round(w), Math.round(chipH), new Runnable(){

                @Override
                public void run() {
                    if (ModCatalogPane.this.category != index) {
                        ModCatalogPane.this.category = index;
                        UiSounds.tab();
                        ModCatalogPane.this.reload(m);
                    }
                }
            });
            cx += w + look.u(8.0f);
        }
        this.grid(canvas, m, x, Math.round(cy + chipH + look.u(14.0f)), width, Math.round(bottom), mouseX, mouseY, now);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void grid(HudCanvas canvas, final ModManager m, float x, int top, float width, int bottom, int mouseX, int mouseY, long now) {
        int live;
        boolean moreToCome;
        String failed;
        boolean busy;
        ArrayList<ModCatalog.Entry> shown;
        MenuLook look = this.look();
        Hits hits = this.view.hits();
        this.gridTop = top;
        this.gridBottom = bottom;
        ModCatalogPane modCatalogPane = this;
        synchronized (modCatalogPane) {
            shown = new ArrayList<ModCatalog.Entry>(this.entries);
            busy = this.loading;
            failed = this.error;
            moreToCome = this.page < this.pages;
        }
        int n = live = mouseY >= top && mouseY < bottom ? mouseY : -100000;
        if (shown.isEmpty()) {
            this.scrollMax = 0;
            if (busy) {
                ModDraw.spinner(look, canvas, x + width / 2.0f, (float)(top + bottom) / 2.0f, look.u(12.0f), now);
                return;
            }
            boolean broken = failed != null;
            ModDraw.empty(look, canvas, x, top, width, (float)bottom - look.u(60.0f), Lang.tr(broken ? "packs.error" : "packs.empty"), Lang.tr(broken ? "packs.error_hint" : "packs.empty_hint"));
            String retry = Lang.tr(broken ? "packs.retry" : "packs.reset");
            float bw = ModDraw.buttonWidth(look, canvas, retry, null);
            float bh = look.u(38.0f);
            float bx = x + (width - bw) / 2.0f;
            float by = (float)(top + bottom) / 2.0f + look.u(10.0f);
            final boolean reset = !broken;
            boolean over = Hits.over(mouseX, live, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
            ModDraw.button(look, canvas, hits, bx, by, bh, retry, null, broken ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, true, this.view.hover("mods:retry", over, now), new Runnable(){

                @Override
                public void run() {
                    if (reset) {
                        ModCatalogPane.this.query.setLength(0);
                        ModCatalogPane.this.category = 0;
                    }
                    ModCatalogPane.this.reload(m);
                }
            });
            return;
        }
        int columns = 3;
        float gap = look.u(12.0f);
        float cardW = (width - look.u(14.0f) - gap * (float)(columns - 1)) / (float)columns;
        float cardH = look.u(156.0f);
        int rows = (shown.size() + columns - 1) / columns;
        int content = Math.round((float)rows * cardH + (float)(rows - 1) * gap + (busy ? look.u(50.0f) : 0.0f));
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        if (!busy && moreToCome && this.scroll >= this.scrollMax - Math.round(cardH)) {
            this.more(m);
        }
        canvas.clip(Math.round(x) - look.ui(4.0f), top - look.ui(4.0f), Math.round(x + width), bottom);
        int first = hits.size();
        for (int i = 0; i < shown.size(); ++i) {
            float px = x + (float)(i % columns) * (cardW + gap);
            float py = (float)(top - this.scroll) + (float)(i / columns) * (cardH + gap);
            if (py + cardH < (float)top - look.u(4.0f) || py > (float)bottom) continue;
            this.card(canvas, m, (ModCatalog.Entry)shown.get(i), px, py, cardW, cardH, mouseX, live, now);
        }
        if (busy) {
            ModDraw.spinner(look, canvas, x + width / 2.0f, (float)(top - this.scroll) + (float)rows * (cardH + gap) + look.u(16.0f), look.u(10.0f), now);
        }
        hits.clip(first, top - look.ui(4.0f), bottom);
        canvas.unclip();
        ModDraw.scrollbar(look, canvas, x + width - look.u(6.0f), top, bottom - top, content, this.scroll);
    }

    private void card(HudCanvas canvas, ModManager m, final ModCatalog.Entry entry, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        MenuLook look = this.look();
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        ModDraw.plate(look, canvas, x, y, w, h, this.view.hover("mods:entry:" + entry.slug, over, now));
        this.view.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                ModCatalogPane.this.openEntry(entry);
            }
        });
        float pad = look.u(14.0f);
        float icon = look.u(56.0f);
        this.remoteIcon(canvas, entry.icon, entry.title, x + pad, y + pad, icon, now);
        float tx = x + pad + icon + look.u(14.0f);
        float room = x + w - pad - tx;
        Type.draw(canvas, HudMenu.fitBold(canvas, entry.title, room, look.u(15.0f)), tx, y + pad + look.u(4.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
        String meta = (entry.author.isEmpty() ? "" : entry.author + " \u00b7 ") + Lang.tr("packs.downloads", PackBrowser.compact(entry.downloads));
        Type.draw(canvas, HudMenu.fitBold(canvas, meta, room, look.u(12.0f)), tx, y + pad + look.u(28.0f), Type.Face.REGULAR, look.u(12.0f), -2131890194);
        float ly = y + pad + icon + look.u(10.0f);
        for (String line : RewindPage.wrap(canvas, entry.summary, w - pad * 2.0f, look.u(12.0f), 2)) {
            Type.draw(canvas, line, x + pad, ly, Type.Face.REGULAR, look.u(12.0f), -1460801554);
            ly += look.u(16.0f);
        }
        float bh = look.u(30.0f);
        float by = y + h - pad - bh;
        String side = Lang.tr("mods.screen.side." + entry.side.name().toLowerCase(Locale.ROOT));
        ModDraw.tag(look, canvas, x + pad, by + (bh - look.u(22.0f)) / 2.0f, side, ModDraw.neutral(look), -1460801554);
        float bw = Math.min(look.u(150.0f), w * 0.45f);
        this.installButton(canvas, m, entry, x + w - pad - bw, by, bw, bh, look.u(12.0f), mouseX, mouseY, now);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void detail(HudCanvas canvas, ModManager m, ModCatalog.Entry entry, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        float r;
        PackCatalog.Details known;
        MenuLook look = this.look();
        Hits hits = this.view.hits();
        float bw = look.u(46.0f);
        float bh = look.u(40.0f);
        boolean backOver = Hits.over(mouseX, mouseY, Math.round(x), Math.round(top), Math.round(bw), Math.round(bh));
        look.iconButton(canvas, x, top, bw, bh, "arrow-l", this.view.hover("mods:cback", backOver, now), false);
        hits.add(Math.round(x), Math.round(top), Math.round(bw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                ModCatalogPane.this.back();
            }
        });
        Type.draw(canvas, Lang.tr("mods.screen.catalog_back"), x + bw + look.u(14.0f), top + (bh - look.u(13.0f) * 1.2f) / 2.0f, Type.Face.BOLD, look.u(13.0f), -1460801554);
        ModCatalogPane modCatalogPane = this;
        synchronized (modCatalogPane) {
            known = this.details;
        }
        float bodyTop = top + bh + look.u(18.0f);
        float leftW = Math.min(look.u(720.0f), width * 0.6f);
        float galleryH = Math.min(leftW * 9.0f / 16.0f, bottom - bodyTop);
        List<String> gallery = known != null && !known.gallery.isEmpty() ? known.gallery : (entry.cover == null ? Collections.<String>emptyList() : Collections.singletonList(entry.cover));
        int count = gallery.size();
        if (this.picture >= count) {
            this.picture = 0;
        }
        float f = r = look.modern ? look.u(14.0f) : look.u(4.0f);
        if (count == 0) {
            ModDraw.block(look, canvas, x, bodyTop, leftW, galleryH, look.modern ? -15855856 : -15790063);
            PxArt.icon(canvas, "image", x + leftW / 2.0f - look.u(20.0f), bodyTop + galleryH / 2.0f - look.u(20.0f), look.u(40.0f), true, -2131890194);
        } else {
            this.remote(canvas, this.large, PackCatalog.Shape.LARGE, (String)gallery.get(this.picture), x, bodyTop, leftW, galleryH, r, now);
        }
        if (count > 1) {
            this.arrow(canvas, x + look.u(14.0f), bodyTop + galleryH / 2.0f - look.u(22.0f), "chev-l", -1, count, mouseX, mouseY, now);
            this.arrow(canvas, x + leftW - look.u(58.0f), bodyTop + galleryH / 2.0f - look.u(22.0f), "chev-r", 1, count, mouseX, mouseY, now);
            String counter = this.picture + 1 + " / " + count;
            ModDraw.tag(look, canvas, x + leftW - look.u(14.0f) - ModDraw.tagWidth(look, canvas, counter), bodyTop + galleryH - look.u(36.0f), counter, ModDraw.tint(-16777216, 204), -1183762);
        }
        float px = x + leftW + look.u(24.0f);
        float pw = x + width - px;
        look.panel(canvas, px, bodyTop, pw, bottom - bodyTop);
        float ix = px + look.u(20.0f);
        float iw = pw - look.u(40.0f);
        float iy = bodyTop + look.u(20.0f);
        float icon = look.u(64.0f);
        this.remoteIcon(canvas, entry.icon, entry.title, ix, iy, icon, now);
        float tx = ix + icon + look.u(16.0f);
        String[] titleLines = RewindPage.wrap(canvas, entry.title, ix + iw - tx, look.u(18.0f), 2);
        float ty = iy + (titleLines.length > 1 ? 0.0f : look.u(8.0f));
        for (String line : titleLines) {
            Type.draw(canvas, line, tx, ty, Type.Face.BOLD, look.u(18.0f), -1183762);
            ty += look.u(23.0f);
        }
        if (!entry.author.isEmpty()) {
            Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("packs.by", entry.author), ix + iw - tx, look.u(12.5f)), tx, ty + look.u(2.0f), Type.Face.REGULAR, look.u(12.5f), -1460801554);
        }
        float y = iy + icon + look.u(20.0f);
        String range = PackBrowser.range(entry.versions);
        y = ModDraw.stat(look, canvas, ix, y, iw, Lang.tr("packs.stat.versions"), range == null ? "\u2014" : range);
        y = ModDraw.stat(look, canvas, ix, y, iw, Lang.tr("packs.stat.downloads"), PackBrowser.compact(entry.downloads));
        y = ModDraw.stat(look, canvas, ix, y, iw, Lang.tr("mods.screen.side"), Lang.tr("mods.screen.side." + entry.side.name().toLowerCase(Locale.ROOT)));
        float installH = look.u(48.0f);
        float installY = bottom - look.u(20.0f) - installH;
        String text = known != null && !known.description.isEmpty() ? known.description : entry.summary;
        int lines = Math.max(0, (int)((installY - look.u(12.0f) - (y += look.u(8.0f))) / look.u(17.0f)));
        for (String line : RewindPage.wrap(canvas, text, iw, look.u(12.5f), Math.min(10, lines))) {
            Type.draw(canvas, line, ix, y, Type.Face.REGULAR, look.u(12.5f), -1460801554);
            y += look.u(17.0f);
        }
        this.installButton(canvas, m, entry, ix, installY, iw, installH, look.u(15.0f), mouseX, mouseY, now);
    }

    private void arrow(HudCanvas canvas, float x, float y, String icon, final int step, final int count, int mouseX, int mouseY, long now) {
        MenuLook look = this.look();
        float s = look.u(44.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(s), Math.round(s));
        float lit = this.view.hover("mods:arrow:" + step, over, now);
        int fill = MenuLook.mix(ModDraw.tint(-16777216, 153), ModDraw.tint(-16777216, 204), lit);
        if (look.modern) {
            Gfx.circle(canvas, x + s / 2.0f, y + s / 2.0f, s / 2.0f, fill);
        } else {
            Gfx.notch(canvas, x, y, s, s, look.u(4.0f), fill);
        }
        PxArt.icon(canvas, icon, x + look.u(12.0f), y + look.u(12.0f), s - look.u(24.0f), true, -1183762);
        this.view.hits().add(Math.round(x), Math.round(y), Math.round(s), Math.round(s), new Runnable(){

            @Override
            public void run() {
                ModCatalogPane.this.picture = (ModCatalogPane.this.picture + step + count) % count;
            }
        });
    }

    private void installButton(HudCanvas canvas, final ModManager m, final ModCatalog.Entry entry, float x, float y, float w, float h, float size, int mouseX, int mouseY, long now) {
        int ink;
        String icon;
        String label;
        float lift;
        MenuLook look = this.look();
        ModInstaller.Job job = ModScreenView.services().installer().job(entry.slug);
        ModInstaller.State state = job == null ? null : job.state;
        boolean busy = state == ModInstaller.State.WAITING || state == ModInstaller.State.DOWNLOADING;
        boolean done = state == ModInstaller.State.READY;
        boolean present = !busy && !done && m.library().has(entry.slug);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float f = lift = look.modern ? 0.0f : look.u(1.0f);
        if (busy) {
            look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, 0.0f, false);
            float shown = this.view.motion().to("mods:bar:" + entry.slug, job.progress, now, 160L);
            float fill = Math.max(look.u(6.0f), (w - look.u(4.0f)) * shown);
            ModDraw.block(look, canvas, x + look.u(2.0f), y + look.u(2.0f), fill, h - look.u(4.0f), MenuLook.ACCENT_EDGE);
            label = state == ModInstaller.State.DOWNLOADING && job.progress > 0.0f ? Lang.tr("packs.installing", Math.round(job.progress * 100.0f)) : Lang.tr("packs.install_wait");
            icon = "download";
            ink = -1183762;
        } else if (done || present) {
            look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, this.view.hover("mods:inst:" + entry.slug, over, now), false);
            label = Lang.tr(done ? "mods.screen.installed" : "mods.screen.in_folder");
            icon = "check";
            ink = MenuLook.ACCENT;
        } else {
            look.plate(canvas, x, y, w, h, MenuLook.Kind.GREEN, this.view.hover("mods:inst:" + entry.slug, over, now), false);
            label = Lang.tr("mods.screen.install");
            icon = "download";
            ink = MenuLook.ON_ACCENT;
        }
        float iconSize = size * 1.2f;
        String fitted = HudMenu.fitBold(canvas, label, w - iconSize - look.u(24.0f), size);
        float total = iconSize + look.u(8.0f) + Type.width(canvas, fitted, Type.Face.BOLD, size);
        PxArt.icon(canvas, icon, x + (w - total) / 2.0f, y + (h - iconSize) / 2.0f - lift, iconSize, true, ink);
        Type.draw(canvas, fitted, x + (w - total) / 2.0f + iconSize + look.u(8.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
        if (busy || done || present) {
            this.view.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                }
            });
            return;
        }
        this.view.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                ModScreenView.services().installer().install(entry.slug, m.gameVersion(), m.loader(), m.modsDir(), m.library());
                ModCatalogPane.this.installing.put(entry.slug, entry);
                UiSounds.equip();
            }
        });
    }

    private void remoteIcon(HudCanvas canvas, String url, String title, float x, float y, float size, long now) {
        MenuLook look = this.look();
        if (url == null || !this.remote(canvas, this.icons, PackCatalog.Shape.ICON, url, x, y, size, size, look.modern ? look.u(8.0f) : look.u(2.0f), now)) {
            ModDraw.letterTile(look, canvas, title, x, y, size);
        }
    }

    private boolean remote(HudCanvas canvas, PackBrowser.Slots slots, PackCatalog.Shape shape, String url, float x, float y, float w, float h, float radius, long now) {
        Object texture;
        MenuLook look = this.look();
        PackCatalog.Picture picture = ModScreenView.services().pictures().picture(url, shape);
        if (picture != null && (texture = slots.texture(canvas, url, picture, this.view.frame(), look.modern, Math.round(radius / Math.max(1.0f, w) * (float)picture.width))) != null) {
            int scale = Math.max(1, canvas.guiScale());
            canvas.push();
            canvas.scale(1.0f / (float)scale);
            boolean drawn = canvas.image(texture, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round(w * (float)scale), Math.round(h * (float)scale), Gfx.fade(-1));
            canvas.pop();
            if (drawn) {
                return true;
            }
        }
        if (shape == PackCatalog.Shape.LARGE) {
            float pulse = 0.5f + 0.5f * (float)Math.sin((double)now / 300.0);
            ModDraw.block(look, canvas, x, y, w, h, MenuLook.mix(-15790063, -14474201, pulse));
        }
        return false;
    }

    void clicked() {
        this.typing = false;
    }

    boolean typing() {
        return this.typing;
    }

    boolean type(char character) {
        if (character < ' ') {
            return false;
        }
        if (this.open != null) {
            return false;
        }
        this.typing = true;
        if (this.query.length() < 48) {
            this.query.append(character);
            this.changed();
        }
        return true;
    }

    boolean backspace() {
        if (this.open != null || this.query.length() == 0) {
            return this.open == null && this.typing;
        }
        this.query.setLength(this.query.length() - 1);
        this.changed();
        return true;
    }

    private void changed() {
        this.scroll = 0;
        this.typedAt = System.currentTimeMillis();
        this.dirty = true;
    }

    boolean enter(ModManager m) {
        if (!this.typing) {
            return false;
        }
        this.typing = false;
        if (this.dirty && m != null) {
            this.dirty = false;
            this.reload(m);
        }
        return true;
    }

    boolean scroll(int x, int y, double amount) {
        if (this.open != null || y < this.gridTop || y >= this.gridBottom) {
            return false;
        }
        this.scroll = Math.max(0, Math.min(this.scrollMax, this.scroll - (int)Math.round(amount * (double)this.look().u(168.0f) / 2.0)));
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean back() {
        if (this.typing) {
            this.typing = false;
            return true;
        }
        ModCatalogPane modCatalogPane = this;
        synchronized (modCatalogPane) {
            if (this.open != null) {
                this.open = null;
                this.details = null;
                return true;
            }
        }
        return false;
    }
}

