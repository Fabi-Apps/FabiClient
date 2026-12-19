/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.Motion;
import net.millida.core.hud.view.PackScreenView;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.hud.view.Scroller;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackCatalog;
import net.millida.core.packs.PackInstaller;
import net.millida.core.packs.PvpLibrary;
import net.millida.core.sound.UiSounds;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PackBrowser {
    static final String[][] CATEGORIES = new String[][]{{"", "all"}, {"pvp", "pvp"}, {"\u0432\u0430\u043d\u0438\u043b\u044c\u043d\u044b\u0435", "vanilla"}, {"16x", "x16"}, {"\u043c\u0438\u043d\u0438\u043c\u0430\u043b\u0438\u0437\u043c", "minimal"}, {"\u0440\u0435\u0430\u043b\u0438\u0437\u043c", "realism"}, {"\u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441", "ui"}, {"\u0442\u0435\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438\u0435", "themed"}, {"\u043e\u0440\u0443\u0436\u0438\u0435", "weapons"}};
    static final String[][] PVP_CATEGORIES = new String[][]{{"", "all"}, {"bedwars", "bedwars"}, {"default-edit", "clean"}, {"recolor", "recolor"}};
    static final String[] PVP_ICONS = new String[]{"sword", "flag", "blocks", "brush"};
    static final String[] ERAS = new String[]{null, "1.8", "1.13+"};
    static final String[] SORTS = new String[]{"popular", "new", "updated"};
    static final long SEARCH_DELAY = 450L;
    static final float CAPTION = 92.0f;
    private static final PackInstaller INSTALLER = new PackInstaller("FabiClientMod");
    private final Hud hud;
    private final Map<String, PackCatalog.Pack> titles = new LinkedHashMap<String, PackCatalog.Pack>();
    private final Host host;
    private final PackCatalog catalog;
    private final String gameVersion;
    private Hits hits = new Hits();
    private Motion motion = new Motion();
    private PackScreenView owner;
    private final Slots covers = new Slots(PackCatalog.Shape.COVER, 30);
    private final Slots icons = new Slots(PackCatalog.Shape.ICON, 30);
    private final Slots large = new Slots(PackCatalog.Shape.LARGE, 3);
    private MenuLook look = new MenuLook(0.66f);
    private final List<PackCatalog.Pack> packs = new ArrayList<PackCatalog.Pack>();
    private boolean loading;
    private String error;
    private int page;
    private int pages = 1;
    private int total;
    private int request;
    private boolean allVersions;
    private int category;
    private int sort;
    private final StringBuilder search = new StringBuilder();
    private boolean typing;
    private long typedAt;
    private boolean searchDirty;
    private int scroll;
    private int scrollMax;
    private final Scroller scroller = new Scroller();
    private final PvpLibrary pvp;
    private final Set<String> slugs = new HashSet<String>();
    private float[] bar;
    private boolean barHeld;
    private float barGrab;
    private int era;
    private PackCatalog.Pack open;
    private PackCatalog.Details details;
    private int picture;
    private long frame;
    static final int[] CODES = new int[]{-16777216, -16777046, -16733696, -16733526, -5636096, -5635926, -22016, -5592406, -11184811, -11184641, -11141291, -11141121, -43691, -43521, -171, -1};
    private static final int NOTCH = 48;

    public PackBrowser(Hud hud, PackCatalog catalog, String gameVersion, Host host) {
        this(hud, catalog, gameVersion, host, null);
    }

    public PackBrowser(Hud hud, PackCatalog catalog, String gameVersion, Host host, PvpLibrary pvp) {
        this.pvp = pvp;
        this.hud = hud;
        this.catalog = catalog;
        this.gameVersion = gameVersion == null || gameVersion.trim().isEmpty() ? null : gameVersion.trim();
        this.host = host;
        this.reload();
    }

    private void reload() {
        this.loading = false;
        this.packs.clear();
        this.slugs.clear();
        this.page = 0;
        this.pages = 1;
        this.total = 0;
        this.error = null;
        this.scroll = 0;
        this.more();
    }

    private void more() {
        if (this.loading || this.page >= this.pages) {
            return;
        }
        this.loading = true;
        final int mine = ++this.request;
        final int next = this.page + 1;
        String version = this.pvp != null ? ERAS[this.era] : (this.allVersions ? null : this.gameVersion);
        this.catalog.page(version, this.categories()[this.category][0], this.search.toString(), SORTS[this.sort], next, new PackCatalog.Done<PackCatalog.Page>(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void done(PackCatalog.Page result) {
                PackBrowser packBrowser = PackBrowser.this;
                synchronized (packBrowser) {
                    if (mine != PackBrowser.this.request) {
                        return;
                    }
                    PackBrowser.this.loading = false;
                    if (result.error != null) {
                        PackBrowser.this.error = result.error;
                        return;
                    }
                    PackBrowser.this.page = next;
                    PackBrowser.this.pages = result.pages;
                    PackBrowser.this.total = result.total;
                    for (PackCatalog.Pack each : result.packs) {
                        if (PackBrowser.this.slugs.contains(each.slug)) continue;
                        PackBrowser.this.slugs.add(each.slug);
                        PackBrowser.this.packs.add(each);
                    }
                }
            }
        });
    }

    private void openPack(final PackCatalog.Pack pack) {
        this.open = pack;
        this.details = null;
        this.picture = 0;
        UiSounds.tab();
        this.catalog.details(pack.slug, new PackCatalog.Done<PackCatalog.Details>(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void done(PackCatalog.Details value) {
                PackBrowser packBrowser = PackBrowser.this;
                synchronized (packBrowser) {
                    if (PackBrowser.this.open == pack) {
                        PackBrowser.this.details = value;
                    }
                }
            }
        });
    }

    synchronized void body(HudCanvas canvas, Theme theme, PackScreenView owner, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        this.owner = owner;
        this.look = owner.look();
        this.hits = owner.hits();
        this.motion = owner.motion();
        this.frame = owner.frame();
        if (this.searchDirty && now - this.typedAt >= 450L) {
            this.searchDirty = false;
            this.reload();
        }
        if (this.open != null) {
            this.bar = null;
            this.detail(canvas, theme, x, top, width, bottom, mouseX, mouseY, now);
        } else if (this.pvp != null) {
            this.pvpKinds(canvas, x, top, width, mouseX, mouseY, now);
            this.grid(canvas, theme, x, top + this.look.u(58.0f), width, bottom, mouseX, mouseY, now);
        } else {
            this.filters(canvas, x, top, width, mouseX, mouseY, now);
            this.grid(canvas, theme, x, top + this.look.u(106.0f), width, bottom, mouseX, mouseY, now);
        }
    }

    synchronized void clicked() {
        this.typing = false;
    }

    synchronized void find(PackCatalog.Pack known, String query) {
        this.typing = false;
        this.searchDirty = false;
        this.search.setLength(0);
        this.search.append(query);
        this.allVersions = true;
        this.reload();
        if (known != null) {
            this.openPack(known);
        } else {
            this.open = null;
            this.details = null;
        }
    }

    private float versions(HudCanvas canvas, float right, float y, int mouseX, int mouseY, long now) {
        if (this.pvp != null) {
            String[] eras = new String[]{Lang.tr("packs.era.all"), Lang.tr("packs.era.old"), Lang.tr("packs.era.new")};
            return this.segmented(canvas, right, y, eras, this.era, mouseX, mouseY, now, "era", new Pick(){

                @Override
                public void pick(int index) {
                    if (index != PackBrowser.this.era) {
                        PackBrowser.this.era = index;
                        PackBrowser.this.reload();
                    }
                }
            });
        }
        String[] labels = new String[]{this.gameVersion == null ? Lang.tr("packs.version.this") : Lang.tr("packs.version.for", this.gameVersion), Lang.tr("packs.version.all")};
        int current = this.allVersions || this.gameVersion == null ? 1 : 0;
        return this.segmented(canvas, right, y, labels, current, mouseX, mouseY, now, "ver", new Pick(){

            @Override
            public void pick(int index) {
                boolean all;
                boolean bl = all = index == 1;
                if (all != PackBrowser.this.allVersions && (PackBrowser.this.gameVersion != null || all)) {
                    PackBrowser.this.allVersions = all;
                    PackBrowser.this.reload();
                }
            }
        });
    }

    private void filters(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float fieldW = this.look.u(330.0f);
        float fieldH = this.look.u(40.0f);
        this.look.field(canvas, x, y, fieldW, fieldH, this.search.toString(), Lang.tr("packs.search"), this.typing, now);
        PxArt.icon(canvas, "search", x + fieldW - this.look.u(30.0f), y + (fieldH - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), true, -2131890194);
        this.hits.add(Math.round(x), Math.round(y), Math.round(fieldW), Math.round(fieldH), new Runnable(){

            @Override
            public void run() {
                PackBrowser.this.typing = true;
            }
        });
        String[] sorts = new String[]{Lang.tr("packs.sort.popular"), Lang.tr("packs.sort.new"), Lang.tr("packs.sort.updated")};
        float versionsW = this.versions(canvas, x + width, y + this.look.u(1.0f), mouseX, mouseY, now);
        this.segmented(canvas, x + width - versionsW - this.look.u(10.0f), y + this.look.u(1.0f), sorts, this.sort, mouseX, mouseY, now, "sort", new Pick(){

            @Override
            public void pick(int index) {
                if (index != PackBrowser.this.sort) {
                    PackBrowser.this.sort = index;
                    PackBrowser.this.reload();
                }
            }
        });
        float cy = y + fieldH + this.look.u(16.0f);
        float cx = x;
        String[][] kinds = this.categories();
        for (int i = 0; i < kinds.length; ++i) {
            final int index = i;
            String label = Lang.tr("packs.cat." + kinds[i][1]);
            float w = this.look.u(32.0f) + Type.width(canvas, label, Type.Face.BOLD, this.look.u(13.0f));
            if (cx + w > x + width) break;
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(w), this.look.ui(34.0f));
            this.look.chip(canvas, cx, cy, label, null, i == this.category, this.hover("cat:" + i, over, now));
            this.hits.add(Math.round(cx), Math.round(cy), Math.round(w), this.look.ui(34.0f), new Runnable(){

                @Override
                public void run() {
                    if (PackBrowser.this.category != index) {
                        PackBrowser.this.category = index;
                        UiSounds.tab();
                        PackBrowser.this.reload();
                    }
                }
            });
            cx += w + this.look.u(8.0f);
        }
        if (this.total > 0) {
            String found = this.pvp != null && this.era != 2 ? Lang.tr("packs.pvp.found", PackBrowser.grouped(this.total), this.gameVersion == null ? "1.21" : this.gameVersion) : Lang.tr("packs.found", PackBrowser.grouped(this.total));
            Type.draw(canvas, found, x + width - Type.width(canvas, found, Type.Face.REGULAR, this.look.u(12.0f)), cy + (this.look.u(34.0f) - this.look.u(12.0f) * 1.2f) / 2.0f, Type.Face.REGULAR, this.look.u(12.0f), -2131890194);
        }
    }

    private void grid(HudCanvas canvas, Theme theme, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        int count;
        int columns = 3;
        float gap = this.look.u(16.0f);
        float cardW = (width - gap * (float)(columns - 1)) / (float)columns;
        float coverH = (cardW - this.look.u(12.0f)) * 9.0f / 16.0f;
        float cardH = coverH + this.look.u(12.0f) + (this.pvp != null ? 0.0f : this.look.u(92.0f));
        int shown = this.packs.size();
        boolean skeleton = shown == 0 && this.loading;
        int n = count = skeleton ? columns * 2 : shown;
        if (count == 0) {
            this.emptyState(canvas, x, top, width, bottom, mouseX, mouseY, now);
            return;
        }
        int rows = (count + columns - 1) / columns;
        float content = (float)rows * cardH + (float)(rows - 1) * gap + (this.loading && !skeleton ? this.look.u(60.0f) : this.look.u(8.0f));
        int visible = Math.round(bottom - top);
        this.scrollMax = Math.max(0, Math.round(content) - visible);
        this.scroll = this.scroller.frame(this.scroll, now, false);
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        if (!this.loading && this.page < this.pages && this.scroll >= this.scrollMax - Math.round(cardH)) {
            this.more();
        }
        canvas.clip(Math.round(x - this.look.u(6.0f)), Math.round(top - this.look.u(4.0f)), Math.round(x + width + this.look.u(16.0f)), Math.round(bottom));
        int first = this.hits.size();
        boolean live = (float)mouseY >= top && (float)mouseY < bottom;
        for (int i = 0; i < count; ++i) {
            float cx = x + (float)(i % columns) * (cardW + gap);
            float cy = top - (float)this.scroll + (float)(i / columns) * (cardH + gap);
            if (cy + cardH < top - this.look.u(4.0f) || cy > bottom) continue;
            if (skeleton) {
                this.skeletonCard(canvas, cx, cy, cardW, cardH, coverH, now, i);
                continue;
            }
            if (this.pvp != null) {
                this.pvpCard(canvas, this.packs.get(i), cx, cy, cardW, cardH, coverH, live ? mouseX : -100000, live ? mouseY : -100000, now);
                continue;
            }
            this.card(canvas, this.packs.get(i), cx, cy, cardW, cardH, coverH, live ? mouseX : -100000, live ? mouseY : -100000, now);
        }
        if (this.loading && !skeleton) {
            float sy = top - (float)this.scroll + (float)rows * (cardH + gap) + this.look.u(10.0f);
            this.spinner(canvas, x + width / 2.0f, sy + this.look.u(14.0f), this.look.u(10.0f), now);
        }
        this.hits.clip(first, Math.round(top - this.look.u(4.0f)), Math.round(bottom));
        canvas.unclip();
        this.scrollbar(canvas, x + width + this.look.u(6.0f), top, bottom - top, content);
        this.scroller.drew(this.scroll, this.scrollMax);
    }

    private void card(HudCanvas canvas, final PackCatalog.Pack pack, float x, float y, float w, float h, float coverH, int mouseX, int mouseY, long now) {
        String resolution;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.hover("card:" + pack.slug, over, now);
        this.plate(canvas, x, y - this.look.u(3.0f) * lit, w, h, lit);
        float lift = this.look.u(3.0f) * lit;
        float cx = x + this.look.u(6.0f);
        float cy = y + this.look.u(6.0f) - lift;
        float cw = w - this.look.u(12.0f);
        this.picture(canvas, this.covers, pack.cover, cx, cy, cw, coverH, this.look.modern ? this.look.u(10.0f) : this.look.u(3.0f), now, lit);
        String range = PackBrowser.range(pack.versions);
        if (range != null) {
            this.tag(canvas, cx + cw - this.look.u(8.0f) - this.tagWidth(canvas, range), cy + this.look.u(8.0f), range, -872415232, -1183762);
        }
        if ((resolution = PackBrowser.resolution(pack.categories)) != null) {
            this.tag(canvas, cx + this.look.u(8.0f), cy + this.look.u(8.0f), resolution, MenuLook.ACCENT & 0xFFFFFF | 0xE6000000, MenuLook.ON_ACCENT);
        }
        float icon = this.look.u(48.0f);
        float iy = cy + coverH + this.look.u(12.0f);
        this.iconPlate(canvas, pack.icon, cx + this.look.u(2.0f), iy, icon, now);
        float tx = cx + this.look.u(2.0f) + icon + this.look.u(14.0f);
        float room = cx + cw - tx;
        if (pack.fileName.indexOf(167) >= 0) {
            this.colored(canvas, pack.fileName.replaceAll("(?i)\\.zip$", ""), tx, iy + this.look.u(1.0f), this.look.u(15.0f), room);
        } else {
            Type.draw(canvas, HudMenu.fitBold(canvas, pack.title, room, this.look.u(15.0f)), tx, iy + this.look.u(1.0f), Type.Face.BOLD, this.look.u(15.0f), -1183762);
        }
        String meta = (pack.author.isEmpty() ? "" : pack.author + " \u00b7 ") + Lang.tr("packs.downloads", PackBrowser.compact(pack.downloads));
        Type.draw(canvas, HudMenu.fitBold(canvas, meta, room, this.look.u(12.0f)), tx, iy + this.look.u(24.0f), Type.Face.REGULAR, this.look.u(12.0f), -2131890194);
        float chipY = iy + icon + this.look.u(10.0f);
        float chipX = cx + this.look.u(2.0f);
        for (String kind : pack.categories) {
            if (resolution != null && kind.equals(resolution)) continue;
            String label = PackBrowser.categoryLabel(kind);
            float tw = this.tagWidth(canvas, label);
            if (chipX + tw > cx + cw) break;
            this.tag(canvas, chipX, chipY, label, this.look.modern ? 0x14FFFFFF : -14276564, -1460801554);
            chipX += tw + this.look.u(6.0f);
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                PackBrowser.this.openPack(pack);
            }
        });
    }

    private void pvpKinds(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float h = this.look.u(42.0f);
        float cx = x;
        float size = this.look.u(14.0f);
        for (int i = 0; i < PVP_CATEGORIES.length; ++i) {
            final int index = i;
            String label = Lang.tr("packs.cat." + PVP_CATEGORIES[i][1]);
            float w = this.look.u(58.0f) + Type.width(canvas, label, Type.Face.BOLD, size);
            boolean on = i == this.category;
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(w), Math.round(h));
            float lit = this.hover("pvp:" + i, over, now);
            this.look.plate(canvas, cx, y, w, h, on ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, lit, false);
            float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
            float icon = this.look.u(20.0f);
            PxArt.icon(canvas, PVP_ICONS[i], cx + this.look.u(14.0f), y + (h - icon) / 2.0f - lift, icon, false, -1);
            Type.draw(canvas, label, cx + this.look.u(44.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, on ? MenuLook.ON_ACCENT : -1183762);
            this.hits.add(Math.round(cx), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    if (PackBrowser.this.category != index) {
                        PackBrowser.this.category = index;
                        UiSounds.tab();
                        PackBrowser.this.reload();
                    }
                }
            });
            cx += w + this.look.u(10.0f);
        }
        if (this.total > 0) {
            String found = Lang.tr("packs.pvp.count", PackBrowser.grouped(this.total));
            Type.draw(canvas, found, x + width - Type.width(canvas, found, Type.Face.REGULAR, this.look.u(12.0f)), y + (h - this.look.u(12.0f) * 1.2f) / 2.0f, Type.Face.REGULAR, this.look.u(12.0f), -2131890194);
        }
    }

    private void pvpCard(HudCanvas canvas, final PackCatalog.Pack pack, float x, float y, float w, float h, float coverH, int mouseX, int mouseY, long now) {
        boolean done;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.hover("card:" + pack.slug, over, now);
        this.plate(canvas, x, y - this.look.u(3.0f) * lit, w, h, lit);
        float cx = x + this.look.u(6.0f);
        float cy = y + this.look.u(6.0f) - this.look.u(3.0f) * lit;
        float cw = w - this.look.u(12.0f);
        this.picture(canvas, this.covers, pack.cover, cx, cy, cw, coverH, this.look.modern ? this.look.u(10.0f) : this.look.u(3.0f), now, lit);
        float band = this.look.u(46.0f);
        for (int k = 0; k < 8; ++k) {
            float part = band / 8.0f;
            Gfx.rect(canvas, cx, cy + coverH - band + part * (float)k, cw, part + 0.5f, Math.round(28 * (k + 1)) << 24);
        }
        float size = this.look.u(15.0f);
        float ty = cy + coverH - this.look.u(28.0f);
        if (pack.fileName.indexOf(167) >= 0) {
            this.colored(canvas, pack.fileName.replaceAll("(?i)\\.zip$", ""), cx + this.look.u(12.0f), ty, size, cw - this.look.u(24.0f));
        } else {
            Type.draw(canvas, HudMenu.fitBold(canvas, pack.title, cw - this.look.u(24.0f), size), cx + this.look.u(12.0f), ty, Type.Face.BOLD, size, -1);
        }
        String resolution = PackBrowser.resolution(pack.categories);
        if (resolution != null) {
            this.tag(canvas, cx + this.look.u(8.0f), cy + this.look.u(8.0f), resolution, MenuLook.ACCENT & 0xFFFFFF | 0xE6000000, MenuLook.ON_ACCENT);
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                PackBrowser.this.openPack(pack);
            }
        });
        PackInstaller.Job job = INSTALLER.job(this.jobKey(pack));
        boolean busy = job != null && (job.state == PackInstaller.State.WAITING || job.state == PackInstaller.State.DOWNLOADING || job.state == PackInstaller.State.READY && !job.applied);
        boolean bl = done = job != null && job.state == PackInstaller.State.READY && job.applied;
        if (lit < 0.01f && !busy && !done) {
            return;
        }
        String label = busy ? Lang.tr("packs.install_wait") : (done ? Lang.tr("packs.pvp.on") : Lang.tr("packs.pvp.put"));
        float bs = this.look.u(13.0f);
        float bw = Type.width(canvas, label, Type.Face.BOLD, bs) + this.look.u(30.0f);
        float bh = this.look.u(32.0f);
        float bx = cx + cw - bw - this.look.u(10.0f);
        float by = cy + this.look.u(10.0f);
        boolean bOver = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
        Gfx.pushAlpha(busy || done ? 1.0f : lit);
        this.look.plate(canvas, bx, by, bw, bh, done ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, this.hover("put:" + pack.slug, bOver, now), false);
        Type.draw(canvas, label, bx + this.look.u(15.0f), by + (bh - bs * 1.2f) / 2.0f - (this.look.modern ? 0.0f : this.look.u(1.0f)), Type.Face.BOLD, bs, done ? MenuLook.ACCENT : MenuLook.ON_ACCENT);
        Gfx.popAlpha();
        if (!busy) {
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    PackBrowser.this.startInstall(pack);
                }
            });
        }
    }

    private void skeletonCard(HudCanvas canvas, float x, float y, float w, float h, float coverH, long now, int i) {
        this.plate(canvas, x, y, w, h, 0.0f);
        float pulse = 0.5f + 0.5f * (float)Math.sin((double)(now + (long)i * 120L) / 260.0);
        int shade = MenuLook.mix(-14539736, -13881805, pulse);
        float cx = x + this.look.u(6.0f);
        float cw = w - this.look.u(12.0f);
        this.block(canvas, cx, y + this.look.u(6.0f), cw, coverH, shade);
        float iy = y + this.look.u(6.0f) + coverH + this.look.u(12.0f);
        this.block(canvas, cx + this.look.u(2.0f), iy, this.look.u(48.0f), this.look.u(48.0f), shade);
        this.block(canvas, cx + this.look.u(64.0f), iy + this.look.u(4.0f), cw * 0.5f, this.look.u(14.0f), shade);
        this.block(canvas, cx + this.look.u(64.0f), iy + this.look.u(28.0f), cw * 0.32f, this.look.u(11.0f), shade);
    }

    private void emptyState(HudCanvas canvas, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        boolean failed = this.error != null;
        String title = failed ? Lang.tr("packs.error") : Lang.tr("packs.empty");
        String hint = failed ? Lang.tr("packs.error_hint") : Lang.tr("packs.empty_hint");
        float mid = (top + bottom) / 2.0f - this.look.u(40.0f);
        PxArt.icon(canvas, failed ? "alert" : "search", x + width / 2.0f - this.look.u(20.0f), mid - this.look.u(52.0f), this.look.u(40.0f), !failed, -2131890194);
        float tw = Type.width(canvas, title, Type.Face.BOLD, this.look.u(16.0f));
        Type.draw(canvas, title, x + (width - tw) / 2.0f, mid, Type.Face.BOLD, this.look.u(16.0f), -1183762);
        float hw = Type.width(canvas, hint, Type.Face.REGULAR, this.look.u(12.5f));
        Type.draw(canvas, hint, x + (width - hw) / 2.0f, mid + this.look.u(28.0f), Type.Face.REGULAR, this.look.u(12.5f), -1460801554);
        String retry = failed ? Lang.tr("packs.retry") : Lang.tr("packs.reset");
        float bw = Type.width(canvas, retry, Type.Face.BOLD, this.look.u(13.0f)) + this.look.u(48.0f);
        float bh = this.look.u(38.0f);
        float bx = x + (width - bw) / 2.0f;
        float by = mid + this.look.u(62.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
        this.look.button(canvas, bx, by, bw, bh, retry, failed ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, this.hover("retry", over, now), false, this.look.u(13.0f));
        this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                if (PackBrowser.this.error == null) {
                    PackBrowser.this.search.setLength(0);
                    PackBrowser.this.category = 0;
                    PackBrowser.this.allVersions = PackBrowser.this.gameVersion == null;
                }
                PackBrowser.this.reload();
            }
        });
    }

    private void detail(HudCanvas canvas, Theme theme, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        PackCatalog.Picture big;
        int count;
        List gallery;
        final PackCatalog.Pack pack = this.open;
        float bw = this.look.u(46.0f);
        float bh = this.look.u(40.0f);
        boolean backOver = Hits.over(mouseX, mouseY, Math.round(x), Math.round(top), Math.round(bw), Math.round(bh));
        this.look.iconButton(canvas, x, top, bw, bh, "arrow-l", this.hover("back", backOver, now), false);
        this.hits.add(Math.round(x), Math.round(top), Math.round(bw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                PackBrowser.this.back();
            }
        });
        Type.draw(canvas, Lang.tr("packs.back"), x + bw + this.look.u(14.0f), top + (bh - this.look.u(13.0f) * 1.2f) / 2.0f, Type.Face.BOLD, this.look.u(13.0f), -1460801554);
        float bodyTop = top + bh + this.look.u(18.0f);
        float leftW = this.look.u(720.0f);
        float galleryH = leftW * 9.0f / 16.0f;
        gallery = this.details != null && !this.details.gallery.isEmpty() ? this.details.gallery : (pack.cover == null ? Collections.emptyList() : Collections.singletonList(pack.cover));
        if (this.picture >= gallery.size()) {
            this.picture = 0;
        }
        String shown = (count = gallery.size()) == 0 ? null : (String)gallery.get(this.picture);
        float r = this.look.modern ? this.look.u(14.0f) : this.look.u(4.0f);
        PackCatalog.Picture picture = big = shown == null ? null : this.catalog.picture(shown, PackCatalog.Shape.LARGE);
        if (big != null) {
            this.draw(canvas, this.large, shown, big, x, bodyTop, leftW, galleryH, r);
        } else {
            PackCatalog.Picture small = this.catalog.picture(pack.cover, PackCatalog.Shape.COVER);
            if (small != null && this.picture == 0) {
                this.draw(canvas, this.covers, pack.cover, small, x, bodyTop, leftW, galleryH, r);
            } else {
                this.block(canvas, x, bodyTop, leftW, galleryH, -14802908);
            }
            if (shown != null && !this.catalog.failed(shown, PackCatalog.Shape.LARGE)) {
                this.spinner(canvas, x + leftW / 2.0f, bodyTop + galleryH / 2.0f, this.look.u(14.0f), now);
            }
        }
        if (count > 1) {
            this.arrow(canvas, x + this.look.u(14.0f), bodyTop + galleryH / 2.0f - this.look.u(22.0f), "chev-l", mouseX, mouseY, now, -1, count);
            this.arrow(canvas, x + leftW - this.look.u(14.0f) - this.look.u(44.0f), bodyTop + galleryH / 2.0f - this.look.u(22.0f), "chev-r", mouseX, mouseY, now, 1, count);
            String counter = this.picture + 1 + " / " + count;
            float cw = this.tagWidth(canvas, counter);
            this.tag(canvas, x + leftW - this.look.u(14.0f) - cw, bodyTop + galleryH - this.look.u(14.0f) - this.look.u(22.0f), counter, -872415232, -1183762);
        }
        float stripY = bodyTop + galleryH + this.look.u(14.0f);
        float stripH = Math.min(this.look.u(76.0f), bottom - stripY);
        if (count > 1 && stripH > this.look.u(30.0f)) {
            float thumbW = stripH * 16.0f / 9.0f;
            float tx = x;
            for (int i = 0; i < count && tx + thumbW <= x + leftW + 0.5f; ++i) {
                final int index = i;
                PackCatalog.Picture thumb = this.catalog.picture((String)gallery.get(i), PackCatalog.Shape.COVER);
                if (thumb != null) {
                    this.draw(canvas, this.covers, (String)gallery.get(i), thumb, tx, stripY, thumbW, stripH, this.look.modern ? this.look.u(8.0f) : this.look.u(2.0f));
                } else {
                    this.block(canvas, tx, stripY, thumbW, stripH, -14802908);
                }
                if (i == this.picture) {
                    this.ring(canvas, tx - this.look.u(2.0f), stripY - this.look.u(2.0f), thumbW + this.look.u(4.0f), stripH + this.look.u(4.0f), MenuLook.ACCENT);
                } else {
                    boolean over = Hits.over(mouseX, mouseY, Math.round(tx), Math.round(stripY), Math.round(thumbW), Math.round(stripH));
                    float lit = this.hover("thumb:" + i, over, now);
                    this.block(canvas, tx, stripY, thumbW, stripH, Math.round(115.0f * (1.0f - lit)) << 24);
                }
                this.hits.add(Math.round(tx), Math.round(stripY), Math.round(thumbW), Math.round(stripH), new Runnable(){

                    @Override
                    public void run() {
                        PackBrowser.this.picture = index;
                    }
                });
                tx += thumbW + this.look.u(10.0f);
            }
        }
        float px = x + leftW + this.look.u(24.0f);
        float pw = x + width - px;
        this.look.panel(canvas, px, bodyTop, pw + this.look.u(6.0f), bottom - bodyTop);
        float ix = px + this.look.u(20.0f);
        float iw = pw - this.look.u(34.0f);
        float iy = bodyTop + this.look.u(20.0f);
        float icon = this.look.u(64.0f);
        this.iconPlate(canvas, pack.icon, ix, iy, icon, now);
        float tx = ix + icon + this.look.u(16.0f);
        String[] titleLines = RewindPage.wrap(canvas, pack.title, ix + iw - tx, this.look.u(18.0f), 2);
        float ty = iy + (titleLines.length > 1 ? 0.0f : this.look.u(8.0f));
        for (String line : titleLines) {
            Type.draw(canvas, line, tx, ty, Type.Face.BOLD, this.look.u(18.0f), -1183762);
            ty += this.look.u(23.0f);
        }
        if (!pack.author.isEmpty()) {
            Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("packs.by", pack.author), ix + iw - tx, this.look.u(12.5f)), tx, ty + this.look.u(2.0f), Type.Face.REGULAR, this.look.u(12.5f), -1460801554);
        }
        float y = iy + icon + this.look.u(20.0f);
        String range = PackBrowser.range(pack.versions);
        y = this.stat(canvas, ix, y, iw, Lang.tr("packs.stat.versions"), range == null ? "\u2014" : range);
        y = this.stat(canvas, ix, y, iw, Lang.tr("packs.stat.downloads"), PackBrowser.compact(pack.downloads));
        y = this.stat(canvas, ix, y, iw, Lang.tr("packs.stat.size"), this.details == null || this.details.size <= 0L ? "\u2014" : PackBrowser.size(this.details.size));
        y += this.look.u(10.0f);
        String text = this.details != null && !this.details.description.isEmpty() ? this.details.description : pack.summary;
        float installH = this.look.u(48.0f);
        float installY = bottom - this.look.u(20.0f) - installH;
        boolean hasSite = this.pvp != null;
        float siteH = hasSite ? this.look.u(38.0f) : 0.0f;
        float siteGap = hasSite ? this.look.u(10.0f) : 0.0f;
        float siteY = installY - siteGap - siteH;
        float chipsTop = siteY - this.look.u(18.0f) - this.look.u(30.0f) - this.look.u(22.0f);
        int lines = Math.max(0, (int)((chipsTop - y - this.look.u(8.0f)) / this.look.u(17.0f)));
        for (String line : RewindPage.wrap(canvas, text, iw, this.look.u(12.5f), Math.min(8, lines))) {
            Type.draw(canvas, line, ix, y, Type.Face.REGULAR, this.look.u(12.5f), -1460801554);
            y += this.look.u(17.0f);
        }
        this.look.caption(canvas, Lang.tr("packs.fits"), ix, chipsTop);
        this.versionChips(canvas, ix, chipsTop + this.look.u(22.0f), iw, pack.versions);
        if (hasSite) {
            boolean siteOver = Hits.over(mouseX, mouseY, Math.round(ix), Math.round(siteY), Math.round(iw), Math.round(siteH));
            this.look.button(canvas, ix, siteY, iw, siteH, Lang.tr("packs.site"), MenuLook.Kind.DARK, this.hover("site", siteOver, now), false, this.look.u(13.0f));
            this.hits.add(Math.round(ix), Math.round(siteY), Math.round(iw), Math.round(siteH), new Runnable(){

                @Override
                public void run() {
                    PackBrowser.this.host.open("https://resourcepacks.gg/en/packs/" + pack.slug);
                    PackBrowser.this.say(Lang.tr("packs.site_opened"));
                }
            });
        }
        this.installButton(canvas, pack, ix, installY, iw, installH, mouseX, mouseY, now);
    }

    private void installButton(HudCanvas canvas, final PackCatalog.Pack pack, float ix, float y, float iw, float h, int mouseX, int mouseY, long now) {
        int ink;
        String icon;
        String label;
        float lift;
        PackInstaller.Job job = INSTALLER.job(this.jobKey(pack));
        PackInstaller.State state = job == null ? null : job.state;
        boolean busy = state == PackInstaller.State.WAITING || state == PackInstaller.State.DOWNLOADING || state == PackInstaller.State.READY && !job.applied;
        boolean done = state == PackInstaller.State.READY && job.applied;
        boolean over = Hits.over(mouseX, mouseY, Math.round(ix), Math.round(y), Math.round(iw), Math.round(h));
        float f = lift = this.look.modern ? 0.0f : this.look.u(1.0f);
        if (busy) {
            this.look.plate(canvas, ix, y, iw, h, MenuLook.Kind.DARK, 0.0f, false);
            float shown = this.motion.to("install:bar:" + pack.slug, job.progress, now, 160L);
            float fill = Math.max(this.look.u(6.0f), (iw - this.look.u(4.0f)) * shown);
            if (this.look.modern) {
                Gfx.roundRect(canvas, ix + this.look.u(2.0f), y + this.look.u(2.0f), fill, h - this.look.u(4.0f), this.look.u(10.0f), -13665756);
            } else {
                Gfx.rect(canvas, ix + this.look.u(2.0f), y + this.look.u(2.0f), fill, h - this.look.u(6.0f), -13665756);
            }
            label = state == PackInstaller.State.DOWNLOADING && job.progress > 0.0f ? Lang.tr("packs.installing", Math.round(job.progress * 100.0f)) : Lang.tr("packs.install_wait");
            icon = "download";
            ink = -1183762;
        } else if (done) {
            this.look.plate(canvas, ix, y, iw, h, MenuLook.Kind.DARK, this.hover("install", over, now), false);
            label = Lang.tr("packs.installed");
            icon = "check";
            ink = MenuLook.ACCENT;
        } else {
            this.look.plate(canvas, ix, y, iw, h, MenuLook.Kind.GREEN, this.hover("install", over, now), false);
            label = Lang.tr("packs.install");
            icon = "download";
            ink = MenuLook.ON_ACCENT;
        }
        float size = this.look.u(15.0f);
        float iconSize = this.look.u(18.0f);
        float total = iconSize + this.look.u(10.0f) + Type.width(canvas, label, Type.Face.BOLD, size);
        PxArt.icon(canvas, icon, ix + (iw - total) / 2.0f, y + (h - iconSize) / 2.0f - lift, iconSize, true, ink);
        Type.draw(canvas, label, ix + (iw - total) / 2.0f + iconSize + this.look.u(10.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
        if (busy) {
            return;
        }
        this.hits.add(Math.round(ix), Math.round(y), Math.round(iw), Math.round(h), new Runnable(){

            @Override
            public void run() {
                PackBrowser.this.startInstall(pack);
            }
        });
    }

    private void startInstall(PackCatalog.Pack pack) {
        PackInstaller.Job started;
        File folder = this.host.packFolder();
        if (folder == null) {
            this.launcher(pack);
            return;
        }
        PackInstaller.Job job = started = this.pvp != null && this.pvp.has(pack.slug) ? INSTALLER.installLocal(this.jobKey(pack), this.pvp.zip(pack.slug), this.pvp.fileName(pack.slug), folder, this.host.resourceFormat()) : INSTALLER.install(pack.slug, this.gameVersion, folder, this.host.resourceFormat());
        if (started.state == PackInstaller.State.READY && started.applied) {
            String problem = this.host.added(started.fileName);
            this.say(problem == null ? Lang.tr("packs.installed_on", pack.title) : problem);
            return;
        }
        this.titles.put(this.jobKey(pack), pack);
        UiSounds.equip();
    }

    private void colored(HudCanvas canvas, String text, float x, float y, float size, float room) {
        int colour = -1183762;
        float pen = 0.0f;
        StringBuilder run = new StringBuilder();
        for (int i = 0; i <= text.length(); ++i) {
            boolean code;
            boolean bl = code = i < text.length() - 1 && text.charAt(i) == '\u00a7';
            if (i == text.length() || code) {
                if (run.length() > 0) {
                    String part = run.toString().replace('_', ' ');
                    float w = Type.width(canvas, part, Type.Face.BOLD, size);
                    if (pen + w > room) {
                        Type.draw(canvas, HudMenu.fitBold(canvas, part, room - pen, size), x + pen, y, Type.Face.BOLD, size, colour);
                        return;
                    }
                    pen += Type.draw(canvas, part, x + pen, y, Type.Face.BOLD, size, colour);
                    run.setLength(0);
                }
                if (!code) continue;
                int index = Character.digit(text.charAt(i + 1), 16);
                if (index >= 0) {
                    colour = index == 0 ? -12961222 : CODES[index];
                } else if (Character.toLowerCase(text.charAt(i + 1)) == 'r') {
                    colour = -1183762;
                }
                ++i;
                continue;
            }
            run.append(text.charAt(i));
        }
    }

    private String jobKey(PackCatalog.Pack pack) {
        return this.pvp != null ? "pvp:" + pack.slug : pack.slug;
    }

    private void launcher(PackCatalog.Pack pack) {
        String version = this.gameVersion == null ? "" : "?version=" + this.gameVersion;
        this.host.open("millida://install/texture-packs/" + pack.slug + version);
        this.say(Lang.tr("packs.install_sent"));
    }

    synchronized void settle() {
        Iterator<Map.Entry<String, PackCatalog.Pack>> it = this.titles.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, PackCatalog.Pack> entry = it.next();
            PackInstaller.Job job = INSTALLER.job(entry.getKey());
            if (job == null) {
                it.remove();
                continue;
            }
            if (job.state == PackInstaller.State.READY && !job.applied) {
                job.applied = true;
                String problem = this.host.added(job.fileName);
                this.say(problem == null ? Lang.tr("packs.installed_on", entry.getValue().title) : problem);
                UiSounds.toggle(true);
                it.remove();
                continue;
            }
            if (job.state == PackInstaller.State.LAUNCHER) {
                this.launcher(entry.getValue());
                it.remove();
                continue;
            }
            if (job.state != PackInstaller.State.FAILED) continue;
            this.say(Lang.tr("packs.install_failed"));
            it.remove();
        }
    }

    private void arrow(HudCanvas canvas, float x, float y, String icon, int mouseX, int mouseY, long now, final int step, final int count) {
        float s = this.look.u(44.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(s), Math.round(s));
        float lit = this.hover("arrow:" + step, over, now);
        if (this.look.modern) {
            Gfx.circle(canvas, x + s / 2.0f, y + s / 2.0f, s / 2.0f, MenuLook.mix(-1728053248, -872415232, lit));
        } else {
            Gfx.notch(canvas, x, y, s, s, this.look.u(4.0f), MenuLook.mix(-1728053248, -872415232, lit));
        }
        PxArt.icon(canvas, icon, x + this.look.u(12.0f), y + this.look.u(12.0f), s - this.look.u(24.0f), true, -1);
        this.hits.add(Math.round(x), Math.round(y), Math.round(s), Math.round(s), new Runnable(){

            @Override
            public void run() {
                PackBrowser.this.picture = (PackBrowser.this.picture + step + count) % count;
            }
        });
    }

    private float stat(HudCanvas canvas, float x, float y, float width, String label, String value) {
        float size = this.look.u(12.5f);
        Type.draw(canvas, label, x, y, Type.Face.REGULAR, size, -2131890194);
        float vw = Type.width(canvas, value, Type.Face.BOLD, size);
        Type.draw(canvas, value, x + width - vw, y, Type.Face.BOLD, size, -1183762);
        Gfx.rect(canvas, x, y + this.look.u(24.0f), width, this.look.u(1.0f), this.look.modern ? 0xFFFFFFF : -14276564);
        return y + this.look.u(32.0f);
    }

    private void versionChips(HudCanvas canvas, float x, float y, float width, List<String> versions) {
        ArrayList<String> sorted = new ArrayList<String>(versions);
        Collections.sort(sorted, new Comparator<String>(){

            @Override
            public int compare(String a, String b) {
                return PackBrowser.compareVersions(b, a);
            }
        });
        float cx = x;
        for (String version : sorted) {
            float w = this.tagWidth(canvas, version);
            if (cx + w > x + width) {
                String more = "+" + (sorted.size() - sorted.indexOf(version));
                if (!(cx + this.tagWidth(canvas, more) <= x + width)) break;
                this.tag(canvas, cx, y, more, this.look.modern ? 0x14FFFFFF : -14276564, -2131890194);
                break;
            }
            boolean here = version.equals(this.gameVersion);
            this.tag(canvas, cx, y, version, here ? MenuLook.ACCENT & 0xFFFFFF | 0xFF000000 : (this.look.modern ? 0x14FFFFFF : -14276564), here ? MenuLook.ON_ACCENT : -1460801554);
            cx += w + this.look.u(6.0f);
        }
    }

    private float segmented(HudCanvas canvas, float right, float y, String[] labels, int current, int mouseX, int mouseY, long now, String key, final Pick pick) {
        float size = this.look.u(12.5f);
        float h = this.look.u(38.0f);
        float pad = this.look.u(14.0f);
        float[] widths = new float[labels.length];
        float total = this.look.u(6.0f);
        for (int i = 0; i < labels.length; ++i) {
            widths[i] = Type.width(canvas, labels[i], Type.Face.BOLD, size) + pad * 2.0f;
            total += widths[i];
        }
        float x = right - total;
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, total, h, this.look.u(10.0f), -15855856);
            Gfx.outline(canvas, x, y, total, h, this.look.u(10.0f), Math.max(this.look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), 0x14FFFFFF);
        } else {
            Px.well(canvas, x, y, total, h, this.look.u(4.0f), -15855856, 0x1AFFFFFF, this.look.u(3.0f));
        }
        float sx = x + this.look.u(3.0f);
        for (int i = 0; i < labels.length; ++i) {
            final int index = i;
            boolean on = i == current;
            boolean over = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(y), Math.round(widths[i]), Math.round(h));
            float lit = this.hover(key + ":" + i, over, now);
            float inset = this.look.u(3.0f);
            if (on) {
                if (this.look.modern) {
                    Gfx.roundRect(canvas, sx, y + inset, widths[i], h - inset * 2.0f, this.look.u(8.0f), MenuLook.ACCENT);
                } else {
                    Px.bevel(canvas, sx, y + inset, widths[i], h - inset * 2.0f, this.look.u(3.0f), MenuLook.ACCENT, MenuLook.ACCENT_HI, this.look.u(2.0f), MenuLook.ACCENT_LO, this.look.u(3.0f));
                }
            } else if (lit > 0.01f) {
                this.block(canvas, sx, y + inset, widths[i], h - inset * 2.0f, Math.round(20.0f * lit) << 24 | 0xFFFFFF);
            }
            Type.draw(canvas, labels[i], sx + pad, y + (h - size * 1.2f) / 2.0f - (on && !this.look.modern ? this.look.u(1.0f) : 0.0f), Type.Face.BOLD, size, on ? MenuLook.ON_ACCENT : MenuLook.mix(-1460801554, -1183762, lit));
            this.hits.add(Math.round(sx), Math.round(y), Math.round(widths[i]), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    pick.pick(index);
                }
            });
            sx += widths[i];
        }
        return total;
    }

    private void plate(HudCanvas canvas, float x, float y, float w, float h, float lit) {
        if (this.look.modern) {
            if (lit > 0.01f) {
                Gfx.dropShadow(canvas, x, y + this.look.u(10.0f), w, h, this.look.u(14.0f), this.look.u(26.0f), Math.round(102.0f * lit) << 24);
            }
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(14.0f), MenuLook.mix(-15066339, -14671580, lit));
            Gfx.outline(canvas, x, y, w, h, this.look.u(14.0f), Math.max(this.look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), MenuLook.mix(0xFFFFFFF, 0x24FFFFFF, lit));
            return;
        }
        int fill = Px.blend(-15000545, Math.round(20.0f * lit) << 24 | 0xFFFFFF);
        Px.framed(canvas, x, y, w, h, this.look.u(5.0f), MenuLook.mix(-13947599, -11907756, lit), this.look.u(2.0f), this.look.u(4.0f), fill, 0xFFFFFFF, this.look.u(2.0f), 0x59000000, this.look.u(4.0f));
    }

    private void block(HudCanvas canvas, float x, float y, float w, float h, int argb) {
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(10.0f), argb);
        } else {
            Gfx.notch(canvas, x, y, w, h, this.look.u(3.0f), argb);
        }
    }

    private void ring(HudCanvas canvas, float x, float y, float w, float h, int argb) {
        if (this.look.modern) {
            Gfx.outline(canvas, x, y, w, h, this.look.u(10.0f), this.look.u(2.0f), argb);
        } else {
            Gfx.notchRing(canvas, x, y, w, h, this.look.u(3.0f), this.look.u(2.0f), argb);
        }
    }

    private void picture(HudCanvas canvas, Slots slots, String url, float x, float y, float w, float h, float radius, long now, float lit) {
        PackCatalog.Picture picture = this.catalog.picture(url, slots.shape);
        if (picture == null || !this.draw(canvas, slots, url, picture, x, y, w, h, radius)) {
            float pulse = 0.5f + 0.5f * (float)Math.sin((double)now / 300.0);
            this.block(canvas, x, y, w, h, MenuLook.mix(-14802908, -14276306, url == null ? 0.0f : pulse));
            if (url == null || this.catalog.failed(url, slots.shape)) {
                PxArt.icon(canvas, "image", x + w / 2.0f - this.look.u(16.0f), y + h / 2.0f - this.look.u(16.0f), this.look.u(32.0f), true, 0x40FFFFFF);
            }
            return;
        }
        int shade = Math.round(38.0f * (1.0f - lit));
        if (shade > 0) {
            this.block(canvas, x, y, w, h, shade << 24);
        }
    }

    private boolean draw(HudCanvas canvas, Slots slots, String url, PackCatalog.Picture picture, float x, float y, float w, float h, float radius) {
        Object texture = slots.texture(canvas, url, picture, this.frame, this.look.modern, Math.round(radius / Math.max(1.0f, w) * (float)picture.width));
        if (texture == null) {
            return false;
        }
        int scale = Math.max(1, canvas.guiScale());
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        boolean drawn = canvas.image(texture, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round(w * (float)scale), Math.round(h * (float)scale), Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    private void iconPlate(HudCanvas canvas, String url, float x, float y, float size, long now) {
        this.block(canvas, x - this.look.u(2.0f), y - this.look.u(2.0f), size + this.look.u(4.0f), size + this.look.u(4.0f), -15855856);
        this.picture(canvas, this.icons, url, x, y, size, size, this.look.modern ? this.look.u(8.0f) : this.look.u(2.0f), now, 1.0f);
    }

    private float tagWidth(HudCanvas canvas, String text) {
        return Type.width(canvas, text, Type.Face.BOLD, this.look.u(10.5f)) + this.look.u(14.0f);
    }

    private void tag(HudCanvas canvas, float x, float y, String text, int fill, int ink) {
        float size = this.look.u(10.5f);
        float w = this.tagWidth(canvas, text);
        float h = this.look.u(22.0f);
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(7.0f), fill);
        } else {
            Gfx.notch(canvas, x, y, w, h, this.look.u(2.0f), fill);
        }
        Type.draw(canvas, text, x + this.look.u(7.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) + (this.look.modern ? 0.0f : this.look.u(0.5f)), Type.Face.BOLD, size, ink);
    }

    private void spinner(HudCanvas canvas, float cx, float cy, float r, long now) {
        for (int i = 0; i < 8; ++i) {
            double angle = (double)i * Math.PI / 4.0;
            float alpha = (float)((((long)i - now / 90L) % 8L + 8L) % 8L) / 8.0f;
            float dx = (float)Math.cos(angle) * r;
            float dy = (float)Math.sin(angle) * r;
            float d = this.look.u(3.5f);
            Gfx.rect(canvas, cx + dx - d / 2.0f, cy + dy - d / 2.0f, d, d, Math.round(230.0f * alpha) << 24 | 0xFFFFFF);
        }
    }

    private void scrollbar(HudCanvas canvas, float x, float top, float height, float content) {
        if (content <= height) {
            this.bar = null;
            return;
        }
        float thumb = Math.max(this.look.u(30.0f), height * height / content);
        float y = top + (height - thumb) * (this.scrollMax == 0 ? 0.0f : (float)this.scroll / (float)this.scrollMax);
        this.look.scrollbar(canvas, x, top, height, y, thumb);
        this.bar = new float[]{x, top, height, thumb, y};
    }

    synchronized boolean press(int x, int y) {
        float[] at = this.bar;
        if (at == null || (float)x < at[0] - this.look.u(8.0f) || (float)x > at[0] + this.look.u(16.0f) || (float)y < at[1] || (float)y > at[1] + at[2]) {
            return false;
        }
        this.barHeld = true;
        this.barGrab = (float)y >= at[4] && (float)y <= at[4] + at[3] ? (float)y - at[4] : at[3] / 2.0f;
        this.drag(x, y);
        return true;
    }

    synchronized boolean drag(int x, int y) {
        float[] at = this.bar;
        if (!this.barHeld || at == null) {
            return false;
        }
        float room = Math.max(1.0f, at[2] - at[3]);
        float t = Math.max(0.0f, Math.min(1.0f, ((float)y - this.barGrab - at[1]) / room));
        this.scroll = Math.round(t * (float)this.scrollMax);
        return true;
    }

    synchronized void release() {
        this.barHeld = false;
    }

    private void say(String text) {
        if (this.owner != null) {
            this.owner.say(text);
        }
    }

    private float hover(String key, boolean over, long now) {
        return this.motion.to(key, over ? 1.0f : 0.0f, now, 120L);
    }

    static String range(List<String> versions) {
        String low = null;
        String high = null;
        for (String version : versions) {
            if (!version.matches("[0-9][0-9.]*")) continue;
            if (low == null || PackBrowser.compareVersions(version, low) < 0) {
                low = version;
            }
            if (high != null && PackBrowser.compareVersions(version, high) <= 0) continue;
            high = version;
        }
        if (low == null) {
            return null;
        }
        return low.equals(high) ? low : low + " \u2013 " + high;
    }

    static int compareVersions(String a, String b) {
        String[] x = a.split("\\.");
        String[] y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); ++i) {
            int q;
            int p = i < x.length ? PackBrowser.number(x[i]) : 0;
            int n = q = i < y.length ? PackBrowser.number(y[i]) : 0;
            if (p == q) continue;
            return p < q ? -1 : 1;
        }
        return 0;
    }

    private static int number(String part) {
        try {
            return Integer.parseInt(part);
        }
        catch (NumberFormatException notNumber) {
            return 0;
        }
    }

    static String resolution(List<String> categories) {
        for (String kind : categories) {
            if (!kind.matches("[0-9]+x.*")) continue;
            return kind.length() > 6 ? kind.substring(0, kind.indexOf(120) + 1) + "+" : kind;
        }
        return null;
    }

    String[][] categories() {
        return this.pvp != null ? PVP_CATEGORIES : CATEGORIES;
    }

    static String categoryLabel(String kind) {
        for (String[] each : PVP_CATEGORIES) {
            if (!each[0].equals(kind) || kind.isEmpty()) continue;
            return Lang.tr("packs.cat." + each[1]);
        }
        for (String[] each : CATEGORIES) {
            if (!each[0].equals(kind)) continue;
            return Lang.tr("packs.cat." + each[1]);
        }
        return kind.isEmpty() ? kind : kind.substring(0, 1).toUpperCase(Locale.ROOT) + kind.substring(1);
    }

    static String compact(long value) {
        if (value >= 1000000L) {
            return Lang.tr("packs.millions", String.format(Locale.ROOT, "%.1f", (double)value / 1000000.0).replace(".0", "").replace('.', ','));
        }
        if (value >= 1000L) {
            return Lang.tr("packs.thousands", value / 1000L);
        }
        return String.valueOf(value);
    }

    static String grouped(int value) {
        return HudMenu.grouped(value).replace('\u2009', ' ');
    }

    static String size(long bytes) {
        double mb = (double)bytes / 1048576.0;
        if (mb < 1.0) {
            return Lang.tr("packs.kb", Math.max(1L, Math.round((double)bytes / 1024.0)));
        }
        return Lang.tr("packs.mb", String.format(Locale.ROOT, mb >= 10.0 ? "%.0f" : "%.1f", mb).replace('.', ','));
    }

    public synchronized boolean scroll(int x, int y, double amount) {
        if (this.open != null) {
            if (this.details != null && this.details.gallery.size() > 1) {
                int count = this.details.gallery.size();
                this.picture = (this.picture + (amount > 0.0 ? -1 : 1) + count) % count;
            }
            return true;
        }
        this.scroller.wheel(amount > 0.0 ? -48 : 48, this.scrollMax);
        return true;
    }

    synchronized int wheelStep() {
        return this.open == null && this.scrollMax > 0 ? 48 : 0;
    }

    public synchronized boolean type(char character) {
        if (!this.typing || character < ' ' || this.search.length() >= 48) {
            return false;
        }
        this.search.append(character);
        this.typedAt = System.currentTimeMillis();
        this.searchDirty = true;
        return true;
    }

    public synchronized boolean backspace() {
        if (!this.typing) {
            return false;
        }
        if (this.search.length() > 0) {
            this.search.setLength(this.search.length() - 1);
            this.typedAt = System.currentTimeMillis();
            this.searchDirty = true;
        }
        return true;
    }

    public synchronized boolean key(int code, boolean enter, int arrow) {
        if (this.typing && enter) {
            this.typing = false;
            if (this.searchDirty) {
                this.searchDirty = false;
                this.reload();
            }
            return true;
        }
        if (this.open != null && arrow != 0 && this.details != null && this.details.gallery.size() > 1) {
            int count = this.details.gallery.size();
            this.picture = (this.picture + arrow + count) % count;
            return true;
        }
        return this.typing;
    }

    public synchronized boolean back() {
        if (this.typing) {
            this.typing = false;
            return true;
        }
        if (this.open != null) {
            this.open = null;
            this.details = null;
            UiSounds.tab();
            return true;
        }
        return false;
    }

    public synchronized boolean typing() {
        return this.typing;
    }

    public static String gameVersion() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.gameVersion();
    }

    public static interface Host {
        public void close();

        public void open(String var1);

        public File packFolder();

        public String added(String var1);

        public int resourceFormat();
    }

    static final class Slots {
        final PackCatalog.Shape shape;
        private final Object[] textures;
        private final String[] urls;
        private final long[] used;
        private final boolean[] modern;
        private boolean refused;

        Slots(PackCatalog.Shape shape, int count) {
            this.shape = shape;
            this.textures = new Object[count];
            this.urls = new String[count];
            this.used = new long[count];
            this.modern = new boolean[count];
        }

        Object texture(HudCanvas canvas, String url, PackCatalog.Picture picture, long frame, boolean round, int radius) {
            if (this.refused) {
                return null;
            }
            int free = 0;
            for (int i = 0; i < this.urls.length; ++i) {
                if (url.equals(this.urls[i]) && this.modern[i] == round && this.textures[i] != null) {
                    this.used[i] = frame;
                    return this.textures[i];
                }
                if (this.used[i] >= this.used[free]) continue;
                free = i;
            }
            if (this.used[free] == frame && this.urls[free] != null) {
                return null;
            }
            int[] pixels = Slots.corners(picture, round, radius);
            String key = "packs." + this.shape.name() + "." + free;
            try {
                if (this.textures[free] == null || !canvas.textureUpdate(this.textures[free], key, this.shape.width, this.shape.height, pixels)) {
                    this.textures[free] = canvas.texture(key, this.shape.width, this.shape.height, pixels);
                }
            }
            catch (RuntimeException unsupported) {
                this.textures[free] = null;
            }
            if (this.textures[free] == null) {
                this.refused = true;
                return null;
            }
            this.urls[free] = url;
            this.modern[free] = round;
            this.used[free] = frame;
            return this.textures[free];
        }

        static int[] corners(PackCatalog.Picture picture, boolean round, int radius) {
            int w = picture.width;
            int h = picture.height;
            int[] out = (int[])picture.argb.clone();
            int r = Math.max(0, Math.min(radius, Math.min(w, h) / 3));
            for (int y = 0; y < r; ++y) {
                for (int x = 0; x < r; ++x) {
                    float keep;
                    if (round) {
                        float dx = (float)(r - x) - 0.5f;
                        float dy = (float)(r - y) - 0.5f;
                        float d = (float)Math.sqrt(dx * dx + dy * dy) - (float)r;
                        keep = Math.max(0.0f, Math.min(1.0f, 0.5f - d));
                    } else {
                        keep = 0.0f;
                    }
                    Slots.fade(out, w, x, y, keep);
                    Slots.fade(out, w, w - 1 - x, y, keep);
                    Slots.fade(out, w, x, h - 1 - y, keep);
                    Slots.fade(out, w, w - 1 - x, h - 1 - y, keep);
                }
            }
            return out;
        }

        private static void fade(int[] pixels, int width, int x, int y, float keep) {
            int i = y * width + x;
            int alpha = Math.round((float)(pixels[i] >>> 24 & 0xFF) * keep);
            pixels[i] = alpha << 24 | pixels[i] & 0xFFFFFF;
        }
    }

    static interface Pick {
        public void pick(int var1);
    }
}

