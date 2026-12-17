/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.prefs.Preferences;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.PackBrowser;
import net.millida.core.hud.view.PackScreenView;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackCatalog;
import net.millida.core.packs.PackConverter;
import net.millida.core.packs.PackLibrary;
import net.millida.core.packs.PackPrefs;
import net.millida.core.quick.Quick;
import net.millida.core.sound.UiSounds;

final class InstalledPacks {
    static final float ROW = 58.0f;
    static final float COLUMN = 392.0f;
    static final float GAP = 16.0f;
    static final float FOOTER = 60.0f;
    static final float DRAG_START = 4.0f;
    static final long DELETE_WINDOW = 3000L;
    static final long FLIP_MILLIS = 3800L;
    private final PackLibrary library;
    private final PackCatalog catalog;
    private PackScreenView owner;
    private MenuLook look;
    private Hits hits;
    private final StringBuilder search = new StringBuilder();
    private boolean typing;
    private int scrollLeft;
    private int scrollRight;
    private int maxLeft;
    private int maxRight;
    private float columnSplit;
    private float leftX;
    private float rightX;
    private float columnW;
    private float listTop;
    private float listBottom;
    private String hovered;
    private String shown;
    private PackLibrary.Item pressed;
    private boolean pressedOn;
    private float pressX;
    private float pressY;
    private float grabY;
    private boolean dragging;
    private float dragX;
    private float dragY;
    private String renaming;
    private final StringBuilder name = new StringBuilder();
    private String deleting;
    private long deletingAt;
    private final Set<String> favourites = new LinkedHashSet<String>();
    private final Preferences prefs = InstalledPacks.preferences();
    private final Map<String, Match> matches = new HashMap<String, Match>();
    private final Map<String, Integer> formats = new HashMap<String, Integer>();
    private final Set<String> converting = Collections.synchronizedSet(new LinkedHashSet());
    private final List<String[]> converted = Collections.synchronizedList(new ArrayList());
    private final PackBrowser.Slots slides = new PackBrowser.Slots(PackCatalog.Shape.LARGE, 3);
    private int slide;
    private long slideAt;
    private long fadeAt;
    private long classicAt;
    private String slideFor;
    private static final ExecutorService WORK = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-pack-convert");
            thread.setDaemon(true);
            return thread;
        }
    });

    InstalledPacks(PackLibrary library, PackCatalog catalog) {
        this.library = library;
        this.catalog = catalog;
        String stored = this.prefs == null ? "" : this.prefs.get("favourites", "");
        for (String id : stored.split("\n")) {
            if (id.trim().isEmpty()) continue;
            this.favourites.add(id.trim());
        }
    }

    private static Preferences preferences() {
        try {
            return Preferences.userRoot().node("net/millida/packs");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    int count() {
        return this.library.selected().size();
    }

    void done() {
        this.library.done();
    }

    void body(HudCanvas canvas, PackScreenView owner, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        this.owner = owner;
        this.look = owner.look();
        this.hits = owner.hits();
        if (this.deleting != null && now - this.deletingAt > 3000L) {
            this.deleting = null;
        }
        this.settleConversions();
        this.hovered = null;
        float columnsBottom = bottom - this.look.u(60.0f);
        this.columnW = this.look.u(392.0f);
        float gap = this.look.u(16.0f);
        List<PackLibrary.Item> available = this.filter(this.library.available());
        List<PackLibrary.Item> selected = this.library.selected();
        this.leftX = x;
        this.rightX = x + this.columnW + gap;
        this.columnSplit = this.rightX - gap / 2.0f;
        float previewTop = top;
        top = this.setsRow(canvas, x, top, this.columnW * 2.0f + gap, mouseX, mouseY, now);
        this.listTop = top + this.look.u(70.0f);
        this.listBottom = columnsBottom;
        this.caption(canvas, this.leftX, top, Lang.tr("packs.mine.available"), available.size());
        this.look.field(canvas, this.leftX, top + this.look.u(22.0f), this.columnW, this.look.u(36.0f), this.search.toString(), Lang.tr("packs.mine.search"), this.typing, now);
        PxArt.icon(canvas, "search", this.leftX + this.columnW - this.look.u(28.0f), top + this.look.u(32.0f), this.look.u(16.0f), true, -2131890194);
        this.hits.add(Math.round(this.leftX), Math.round(top + this.look.u(22.0f)), Math.round(this.columnW), this.look.ui(36.0f), new Runnable(){

            @Override
            public void run() {
                InstalledPacks.this.typing = true;
                InstalledPacks.this.renaming = null;
            }
        });
        this.caption(canvas, this.rightX, top, Lang.tr("packs.mine.selected"), selected.size());
        Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("packs.mine.order"), this.columnW, this.look.u(11.5f)), this.rightX, top + this.look.u(32.0f), Type.Face.REGULAR, this.look.u(11.5f), -2131890194);
        int dropLeft = this.dragging && this.dragX < this.columnSplit ? this.dropIndex(available, this.scrollLeft) : -1;
        int dropRight = this.dragging && this.dragX >= this.columnSplit ? this.dropIndex(selected, this.scrollRight) : -1;
        this.scrollLeft = this.list(canvas, this.leftX, available, false, this.scrollLeft, dropLeft, mouseX, mouseY, now);
        this.scrollRight = this.list(canvas, this.rightX, selected, true, this.scrollRight, dropRight, mouseX, mouseY, now);
        float px = this.rightX + this.columnW + gap;
        float pw = x + width - px;
        if (!this.dragging && this.hovered != null) {
            this.shown = this.hovered;
        }
        if (this.shown == null || this.find(this.shown) == null) {
            this.shown = selected.isEmpty() ? (available.isEmpty() ? null : available.get(0).id()) : selected.get(0).id();
        }
        this.preview(canvas, px, previewTop, pw + this.look.u(6.0f), columnsBottom - previewTop, this.find(this.shown), mouseX, mouseY, now);
        this.footer(canvas, x, columnsBottom + this.look.u(16.0f), width, mouseX, mouseY, now);
        if (this.dragging && this.pressed != null) {
            this.floating(canvas, now);
        }
    }

    private float setsRow(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float h = this.look.u(34.0f);
        String label = Lang.tr("packs.sets.title");
        this.look.caption(canvas, label, x, y + this.look.u(10.0f));
        float cx = x + Type.width(canvas, label.toUpperCase(Locale.ROOT), Type.Face.BOLD, this.look.u(12.0f)) + this.look.u(16.0f);
        final List<String> on = this.currentIds();
        String plus = Lang.tr("packs.sets.save");
        float plusW = this.look.u(32.0f) + Type.width(canvas, plus, Type.Face.BOLD, this.look.u(13.0f));
        List<Quick.PackSet> sets = Quick.sets();
        for (final Quick.PackSet set : sets) {
            float w = this.look.u(32.0f) + Type.width(canvas, set.name, Type.Face.BOLD, this.look.u(13.0f));
            if (cx + w > x + width - plusW - this.look.u(8.0f)) break;
            boolean active = on.equals(set.packs);
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(w), Math.round(h));
            this.look.chip(canvas, cx, y, set.name, null, active, this.owner.hover("pk:set:" + set.name, over, now));
            this.hits.add(Math.round(cx), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    InstalledPacks.this.applySet(set);
                }
            });
            cx += w + this.look.u(6.0f);
        }
        if (sets.isEmpty()) {
            String hint = Lang.tr("packs.sets.hint");
            Type.draw(canvas, HudMenu.fitBold(canvas, hint, x + width - plusW - this.look.u(12.0f) - cx, this.look.u(11.5f)), cx, y + this.look.u(10.0f), Type.Face.REGULAR, this.look.u(11.5f), -2131890194);
        }
        boolean can = !on.isEmpty();
        float px = x + width - plusW;
        boolean over = Hits.over(mouseX, mouseY, Math.round(px), Math.round(y), Math.round(plusW), Math.round(h));
        if (!can) {
            Gfx.pushAlpha(0.45f);
        }
        this.look.chip(canvas, px, y, plus, null, false, this.owner.hover("pk:set:plus", over && can, now));
        if (!can) {
            Gfx.popAlpha();
        } else {
            this.hits.add(Math.round(px), Math.round(y), Math.round(plusW), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    PackLibrary.Item top = InstalledPacks.this.library.selected().isEmpty() ? null : InstalledPacks.this.library.selected().get(0);
                    Quick.PackSet made = Quick.saveSet(on, top == null ? null : top.title().replaceAll("(?i)\\.zip$", ""));
                    UiSounds.equip();
                    InstalledPacks.this.owner.say(Lang.tr("packs.sets.saved", made.name));
                }
            });
        }
        return y + h + this.look.u(14.0f);
    }

    private List<String> currentIds() {
        ArrayList<String> out = new ArrayList<String>();
        for (PackLibrary.Item item : this.library.selected()) {
            if (item.fixed()) continue;
            out.add(item.id());
        }
        return out;
    }

    private void applySet(Quick.PackSet set) {
        for (PackLibrary.Item item : this.library.selected()) {
            if (item.fixed() || set.packs.contains(item.id())) continue;
            item.toggle();
        }
        int index = 0;
        int missing = 0;
        for (String id : set.packs) {
            PackLibrary.Item item = this.find(id);
            if (item == null) {
                ++missing;
                continue;
            }
            this.place(item, index++);
        }
        UiSounds.toggle(true);
        this.owner.say(missing == 0 ? Lang.tr("packs.sets.applied", set.name) : Lang.tr("packs.sets.applied_missing", set.name, missing));
    }

    private void caption(HudCanvas canvas, float x, float y, String text, int count) {
        this.look.caption(canvas, text, x, y);
        Type.draw(canvas, String.valueOf(count), x + Type.width(canvas, text.toUpperCase(Locale.ROOT), Type.Face.BOLD, this.look.u(12.0f)) + this.look.u(8.0f), y, Type.Face.BOLD, this.look.u(12.0f), -2131890194);
    }

    private List<PackLibrary.Item> filter(List<PackLibrary.Item> items) {
        String needle = this.search.toString().trim().toLowerCase(Locale.ROOT);
        ArrayList<PackLibrary.Item> starred = new ArrayList<PackLibrary.Item>();
        ArrayList rest = new ArrayList();
        for (PackLibrary.Item item : items) {
            if (!needle.isEmpty() && !item.title().toLowerCase(Locale.ROOT).contains(needle) && !item.description().toLowerCase(Locale.ROOT).contains(needle)) continue;
            (this.favourites.contains(item.id()) ? starred : rest).add(item);
        }
        starred.addAll(rest);
        return starred;
    }

    private PackLibrary.Item find(String id) {
        if (id == null) {
            return null;
        }
        for (PackLibrary.Item item : this.library.selected()) {
            if (!item.id().equals(id)) continue;
            return item;
        }
        for (PackLibrary.Item item : this.library.available()) {
            if (!item.id().equals(id)) continue;
            return item;
        }
        return null;
    }

    private int dropIndex(List<PackLibrary.Item> items, int scroll) {
        float rowH = this.look.u(58.0f);
        int count = 0;
        for (PackLibrary.Item item : items) {
            if (this.pressed != null && item.id().equals(this.pressed.id())) continue;
            ++count;
        }
        float relative = this.dragY - this.grabY + rowH / 2.0f - (this.listTop + this.look.u(6.0f)) + (float)scroll;
        return Math.max(0, Math.min(count, (int)Math.floor(relative / rowH)));
    }

    private int list(HudCanvas canvas, float x, List<PackLibrary.Item> items, boolean on, int scroll, int drop, int mouseX, int mouseY, long now) {
        float width = this.columnW;
        this.look.panel(canvas, x, this.listTop, width, this.listBottom - this.listTop);
        if (drop >= 0) {
            int lit;
            int n = lit = this.look.modern ? 257869389 : 341755469;
            if (this.look.modern) {
                Gfx.roundRect(canvas, x, this.listTop, width, this.listBottom - this.listTop, this.look.u(14.0f), lit);
            } else {
                Gfx.rect(canvas, x + this.look.u(2.0f), this.listTop + this.look.u(2.0f), width - this.look.u(4.0f), this.listBottom - this.listTop - this.look.u(6.0f), lit);
            }
        }
        float rowH = this.look.u(58.0f);
        float inner = this.listTop + this.look.u(6.0f);
        float innerBottom = this.listBottom - this.look.u(6.0f);
        ArrayList<PackLibrary.Item> shownItems = new ArrayList<PackLibrary.Item>();
        for (PackLibrary.Item item : items) {
            if (this.dragging && this.pressed != null && item.id().equals(this.pressed.id())) continue;
            shownItems.add(item);
        }
        if (shownItems.isEmpty() && drop < 0) {
            this.emptyText(canvas, x, width, on);
            if (on) {
                this.maxRight = 0;
            } else {
                this.maxLeft = 0;
            }
            return 0;
        }
        int slots = shownItems.size() + (drop >= 0 ? 1 : 0);
        int content = Math.round((float)slots * rowH);
        int max = Math.max(0, content - Math.round(innerBottom - inner));
        if (on) {
            this.maxRight = max;
        } else {
            this.maxLeft = max;
        }
        scroll = Math.max(0, Math.min(scroll, max));
        canvas.clip(Math.round(x + this.look.u(2.0f)), Math.round(inner), Math.round(x + width - this.look.u(2.0f)), Math.round(innerBottom));
        int first = this.hits.size();
        boolean live = !this.dragging && (float)mouseY >= inner && (float)mouseY < innerBottom;
        String side = on ? "on:" : "off:";
        for (int i = 0; i < shownItems.size(); ++i) {
            PackLibrary.Item item = (PackLibrary.Item)shownItems.get(i);
            int place = drop >= 0 && i >= drop ? i + 1 : i;
            float relative = this.owner.motion().to("pk:pos:" + side + item.id(), (float)place * rowH, now);
            float y = inner - (float)scroll + relative;
            if (!(y + rowH >= inner) || !(y <= innerBottom)) continue;
            this.row(canvas, item, i, on, x + this.look.u(6.0f), y, width - this.look.u(12.0f), rowH, live ? mouseX : -100000, live ? mouseY : -100000, now);
        }
        if (drop >= 0) {
            float y = inner - (float)scroll + (float)drop * rowH;
            this.dropSlot(canvas, x + this.look.u(6.0f), y, width - this.look.u(12.0f), rowH);
        }
        this.hits.clip(first, Math.round(inner), Math.round(innerBottom));
        canvas.unclip();
        if ((float)content > innerBottom - inner) {
            float trackH = innerBottom - inner;
            float thumb = Math.max(this.look.u(30.0f), trackH * trackH / (float)content);
            this.look.scrollbar(canvas, x + width - this.look.u(9.0f), inner, trackH, inner + (trackH - thumb) * (max == 0 ? 0.0f : (float)scroll / (float)max), thumb);
        }
        return scroll;
    }

    private void emptyText(HudCanvas canvas, float x, float width, boolean on) {
        String text = on ? Lang.tr("packs.mine.none_on") : (this.search.length() > 0 ? Lang.tr("packs.mine.nothing_found") : Lang.tr("packs.mine.none_off"));
        float size = this.look.u(12.5f);
        String[] lines = RewindPage.wrap(canvas, text, width - this.look.u(48.0f), size, 3);
        float y = this.listTop + (this.listBottom - this.listTop) / 2.0f - (float)lines.length * this.look.u(9.0f);
        for (String line : lines) {
            float lw = Type.width(canvas, line, Type.Face.REGULAR, size);
            Type.draw(canvas, line, x + (width - lw) / 2.0f, y, Type.Face.REGULAR, size, -2131890194);
            y += this.look.u(18.0f);
        }
    }

    private void dropSlot(HudCanvas canvas, float x, float y, float w, float h) {
        float inset = this.look.u(3.0f);
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y + inset, w, h - inset * 2.0f, this.look.u(10.0f), 442418765);
            Gfx.outline(canvas, x, y + inset, w, h - inset * 2.0f, this.look.u(10.0f), this.look.u(1.5f), -1721842099);
        } else {
            Gfx.notch(canvas, x, y + inset, w, h - inset * 2.0f, this.look.u(3.0f), 442418765);
            Gfx.notchRing(canvas, x, y + inset, w, h - inset * 2.0f, this.look.u(3.0f), this.look.u(2.0f), -1721842099);
        }
    }

    private void row(HudCanvas canvas, final PackLibrary.Item item, int index, final boolean on, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y + this.look.u(2.0f)), Math.round(w), Math.round(h - this.look.u(4.0f)));
        float lit = this.owner.hover("pk:row:" + item.id(), over, now);
        if (over) {
            this.hovered = item.id();
        }
        this.prefetch(item);
        boolean current = item.id().equals(this.shown);
        this.plate(canvas, x, y, w, h, lit, current, on);
        final float rowY = y;
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                if (!item.fixed()) {
                    InstalledPacks.this.pressed = item;
                    InstalledPacks.this.pressedOn = on;
                    InstalledPacks.this.pressX = InstalledPacks.this.owner.pressX();
                    InstalledPacks.this.pressY = InstalledPacks.this.owner.pressY();
                    InstalledPacks.this.grabY = InstalledPacks.this.pressY - rowY;
                    InstalledPacks.this.dragX = InstalledPacks.this.pressX;
                    InstalledPacks.this.dragY = InstalledPacks.this.pressY;
                }
                InstalledPacks.this.shown = item.id();
                InstalledPacks.this.renaming = null;
            }
        });
        if (lit > 0.01f && !item.fixed()) {
            Gfx.pushAlpha(lit);
            PxArt.icon(canvas, "grip", x + this.look.u(2.0f), y + (h - this.look.u(14.0f)) / 2.0f, this.look.u(14.0f), true, -2131890194);
            Gfx.popAlpha();
        }
        float icon = this.look.u(40.0f);
        float ix = x + this.look.u(16.0f);
        float iy = y + (h - icon) / 2.0f;
        this.packIcon(canvas, item, ix, iy, icon);
        if (this.favourites.contains(item.id()) && !on) {
            PxArt.icon(canvas, "star", ix + icon - this.look.u(10.0f), iy - this.look.u(4.0f), this.look.u(14.0f), false, -1);
        }
        boolean showActions = lit > 0.01f || current;
        int buttons = this.actions(item, on);
        float b = this.look.u(28.0f);
        float actionsW = showActions ? (float)buttons * (b + this.look.u(4.0f)) + this.look.u(4.0f) : this.look.u(8.0f);
        float tx = ix + icon + this.look.u(12.0f);
        float room = x + w - actionsW - tx;
        if (item.id().equals(this.renaming)) {
            float fh = this.look.u(30.0f);
            this.look.field(canvas, tx, y + (h - fh) / 2.0f, x + w - this.look.u(8.0f) - tx, fh, this.name.toString(), item.title(), true, now);
            this.hits.add(Math.round(tx), Math.round(y + (h - fh) / 2.0f), Math.round(x + w - this.look.u(8.0f) - tx), Math.round(fh), new Runnable(){

                @Override
                public void run() {
                    InstalledPacks.this.renaming = item.id();
                }
            });
            return;
        }
        Type.draw(canvas, HudMenu.fitBold(canvas, item.title(), room, this.look.u(13.5f)), tx, y + this.look.u(10.0f), Type.Face.BOLD, this.look.u(13.5f), -1183762);
        String sub = item.compatible() ? item.description() : (this.convertible(item) ? Lang.tr("packs.mine.old_pack") : Lang.tr("packs.mine.other_version"));
        Type.draw(canvas, HudMenu.fitBold(canvas, sub.replace('\n', ' '), room, this.look.u(11.5f)), tx, y + this.look.u(31.0f), Type.Face.REGULAR, this.look.u(11.5f), item.compatible() ? -2131890194 : -15043);
        if (on) {
            this.badge(canvas, ix, iy, icon, index + 1);
        }
        if (item.fixed()) {
            PxArt.icon(canvas, "lock", x + w - this.look.u(30.0f), y + (h - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), false, -1);
            return;
        }
        if (!showActions) {
            return;
        }
        Gfx.pushAlpha(Math.max(lit, current ? 0.85f : 0.0f));
        float bx = x + w - b - this.look.u(6.0f);
        float by = y + (h - b) / 2.0f;
        bx = this.action(canvas, bx, by, b, on ? "minus" : "plus", on ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, mouseX, mouseY, now, (on ? "off:" : "on:") + item.id(), new Runnable(){

            @Override
            public void run() {
                item.toggle();
                UiSounds.toggle(!on);
            }
        });
        if (item.file()) {
            final boolean confirm = item.id().equals(this.deleting);
            bx = this.action(canvas, bx, by, b, "trash", confirm ? MenuLook.Kind.DANGER : MenuLook.Kind.DARK, mouseX, mouseY, now, "del:" + item.id(), new Runnable(){

                @Override
                public void run() {
                    if (!confirm) {
                        InstalledPacks.this.deleting = item.id();
                        InstalledPacks.this.deletingAt = System.currentTimeMillis();
                        InstalledPacks.this.owner.say(Lang.tr("packs.mine.delete_confirm"));
                        return;
                    }
                    InstalledPacks.this.deleting = null;
                    String problem = InstalledPacks.this.library.delete(item);
                    if (problem == null && InstalledPacks.this.favourites.remove(item.id())) {
                        InstalledPacks.this.storeFavourites();
                    }
                    InstalledPacks.this.owner.say(problem == null ? Lang.tr("packs.mine.deleted") : problem);
                }
            });
            bx = this.action(canvas, bx, by, b, "edit", MenuLook.Kind.DARK, mouseX, mouseY, now, "ren:" + item.id(), new Runnable(){

                @Override
                public void run() {
                    InstalledPacks.this.renaming = item.id();
                    InstalledPacks.this.typing = false;
                    InstalledPacks.this.name.setLength(0);
                    InstalledPacks.this.name.append(item.title().replaceAll("(?i)\\.zip$", ""));
                }
            });
        }
        if (!on) {
            final boolean starred = this.favourites.contains(item.id());
            this.action(canvas, bx, by, b, "star", MenuLook.Kind.DARK, mouseX, mouseY, now, "fav:" + item.id(), new Runnable(){

                @Override
                public void run() {
                    if (starred) {
                        InstalledPacks.this.favourites.remove(item.id());
                    } else {
                        InstalledPacks.this.favourites.add(item.id());
                    }
                    InstalledPacks.this.storeFavourites();
                    UiSounds.toggle(!starred);
                }
            });
        }
        Gfx.popAlpha();
    }

    private int actions(PackLibrary.Item item, boolean on) {
        if (item.fixed()) {
            return 0;
        }
        return 1 + (item.file() ? 2 : 0) + (on ? 0 : 1);
    }

    private void plate(HudCanvas canvas, float x, float y, float w, float h, float lit, boolean current, boolean on) {
        int fill;
        if (lit <= 0.01f && !current) {
            return;
        }
        int n = current ? (on ? 442418765 : 0x14FFFFFF) : (fill = Math.round(16.0f * lit) << 24 | 0xFFFFFF);
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y + this.look.u(2.0f), w, h - this.look.u(4.0f), this.look.u(10.0f), fill);
        } else {
            Gfx.notch(canvas, x, y + this.look.u(2.0f), w, h - this.look.u(4.0f), this.look.u(3.0f), fill);
        }
    }

    private void badge(HudCanvas canvas, float ix, float iy, float icon, int place) {
        String text = String.valueOf(place);
        float size = this.look.u(10.0f);
        float pw = Type.width(canvas, text, Type.Face.BOLD, size) + this.look.u(10.0f);
        float ph = this.look.u(16.0f);
        float px = ix + icon - pw + this.look.u(5.0f);
        float py = iy + icon - ph + this.look.u(5.0f);
        if (this.look.modern) {
            Gfx.roundRect(canvas, px, py, pw, ph, this.look.u(6.0f), MenuLook.ACCENT);
        } else {
            Gfx.notch(canvas, px, py, pw, ph, this.look.u(2.0f), MenuLook.ACCENT);
        }
        Type.draw(canvas, text, px + this.look.u(5.0f), py + ph / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, MenuLook.ON_ACCENT);
    }

    private float action(HudCanvas canvas, float right, float y, float s, String icon, MenuLook.Kind kind, int mouseX, int mouseY, long now, String key, Runnable run) {
        float x = right;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(s), Math.round(s));
        float lit = this.owner.hover("pk:" + key, over, now);
        if (kind == MenuLook.Kind.DARK) {
            this.look.iconPlate(canvas, x, y, s, s, lit, false);
        } else {
            this.look.plate(canvas, x, y, s, s, kind, lit, false);
        }
        float i = s - this.look.u(12.0f);
        if (this.look.modern && ("trash".equals(icon) || "edit".equals(icon))) {
            icon = "trash".equals(icon) ? "mo-trash" : "mo-pencil";
        }
        boolean mono = "plus".equals(icon) || "minus".equals(icon) || icon.startsWith("mo-");
        PxArt.icon(canvas, icon, x + (s - i) / 2.0f, y + (s - i) / 2.0f - (this.look.modern ? 0.0f : this.look.u(1.0f)), i, mono, MenuLook.ink(kind));
        this.hits.add(Math.round(x), Math.round(y), Math.round(s), Math.round(s), run);
        return x - s - this.look.u(4.0f);
    }

    private void floating(HudCanvas canvas, long now) {
        float w = this.columnW - this.look.u(12.0f);
        float h = this.look.u(58.0f);
        float x = Math.max(this.leftX, Math.min(this.dragX - w / 2.0f, this.rightX + this.columnW - w));
        float y = this.dragY - this.grabY;
        if (this.look.modern) {
            Gfx.dropShadow(canvas, x, y + this.look.u(10.0f), w, h, this.look.u(12.0f), this.look.u(24.0f), -1728053248);
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(12.0f), -14671580);
            Gfx.outline(canvas, x, y, w, h, this.look.u(12.0f), this.look.u(1.5f), -1721842099);
        } else {
            Gfx.dropShadow(canvas, x, y + this.look.u(10.0f), w, h, this.look.u(4.0f), this.look.u(24.0f), -1728053248);
            Px.framed(canvas, x, y, w, h, this.look.u(4.0f), MenuLook.ACCENT_EDGE, this.look.u(2.0f), this.look.u(3.0f), -14276564, 0x14FFFFFF, this.look.u(2.0f), 0x40000000, this.look.u(3.0f));
        }
        float icon = this.look.u(40.0f);
        this.packIcon(canvas, this.pressed, x + this.look.u(16.0f), y + (h - icon) / 2.0f, icon);
        float tx = x + this.look.u(16.0f) + icon + this.look.u(12.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, this.pressed.title(), x + w - this.look.u(12.0f) - tx, this.look.u(13.5f)), tx, y + this.look.u(10.0f), Type.Face.BOLD, this.look.u(13.5f), -1183762);
        String hint = this.dragX >= this.columnSplit ? Lang.tr("packs.mine.drop_on") : Lang.tr("packs.mine.drop_off");
        Type.draw(canvas, hint, tx, y + this.look.u(31.0f), Type.Face.REGULAR, this.look.u(11.5f), MenuLook.ACCENT);
    }

    private void packIcon(HudCanvas canvas, PackLibrary.Item item, float x, float y, float size) {
        if (this.look.modern) {
            Gfx.roundRect(canvas, x - this.look.u(1.0f), y - this.look.u(1.0f), size + this.look.u(2.0f), size + this.look.u(2.0f), this.look.u(8.0f), -15855856);
        } else {
            Gfx.notch(canvas, x - this.look.u(2.0f), y - this.look.u(2.0f), size + this.look.u(4.0f), size + this.look.u(4.0f), this.look.u(2.0f), -15855856);
        }
        Object icon = item.icon();
        boolean drawn = false;
        if (icon != null) {
            int scale = Math.max(1, canvas.guiScale());
            canvas.push();
            canvas.scale(1.0f / (float)scale);
            drawn = canvas.image(icon, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round(size * (float)scale), Math.round(size * (float)scale), Gfx.fade(-1));
            canvas.pop();
        }
        if (!drawn) {
            PxArt.icon(canvas, "image", x + size * 0.2f, y + size * 0.2f, size * 0.6f, false, -1);
        }
    }

    private void preview(HudCanvas canvas, float x, float y, float w, float h, final PackLibrary.Item item, int mouseX, int mouseY, long now) {
        PackCatalog.Pack found;
        this.look.panel(canvas, x, y, w, h);
        float pad = this.look.u(16.0f);
        float ix = x + pad;
        float iw = w - pad * 2.0f;
        float cy = y + pad;
        if (item == null) {
            this.look.caption(canvas, Lang.tr("packs.mine.preview"), ix, cy);
            String[] lines = RewindPage.wrap(canvas, Lang.tr("packs.mine.preview_hint"), iw, this.look.u(12.5f), 4);
            float ly = cy + this.look.u(24.0f);
            for (String line : lines) {
                Type.draw(canvas, line, ix, ly, Type.Face.REGULAR, this.look.u(12.5f), -2131890194);
                ly += this.look.u(18.0f);
            }
            return;
        }
        Match match = this.match(item);
        List<String> gallery = match.gallery;
        if (!item.id().equals(this.slideFor)) {
            this.slideFor = item.id();
            this.slide = 0;
            this.slideAt = now;
        }
        float imageH = iw * 9.0f / 16.0f;
        float radius = this.look.modern ? this.look.u(12.0f) : this.look.u(3.0f);
        boolean overImage = Hits.over(mouseX, mouseY, Math.round(ix), Math.round(cy), Math.round(iw), Math.round(imageH));
        if (!gallery.isEmpty()) {
            if (!overImage && now - this.slideAt > 3800L) {
                this.slide = (this.slide + 1) % gallery.size();
                this.slideAt = this.fadeAt = now;
            }
            this.slide = Math.min(this.slide, gallery.size() - 1);
            String url = gallery.get(this.slide);
            PackCatalog.Picture picture = this.catalog.picture(url, PackCatalog.Shape.LARGE);
            if (picture != null && this.draw(canvas, url, picture, ix, cy, iw, imageH, radius)) {
                float t = Math.min(1.0f, (float)(now - this.fadeAt) / 260.0f);
                if (t < 1.0f) {
                    this.block(canvas, ix, cy, iw, imageH, Math.round(153.0f * (1.0f - t)) << 24 | 0xE0F10);
                }
            } else {
                this.block(canvas, ix, cy, iw, imageH, -15066338);
                this.spinner(canvas, ix + iw / 2.0f, cy + imageH / 2.0f, now);
            }
            if (gallery.size() > 1) {
                this.arrow(canvas, ix + this.look.u(8.0f), cy + imageH / 2.0f - this.look.u(16.0f), "chev-l", mouseX, mouseY, now, -1, gallery.size(), overImage);
                this.arrow(canvas, ix + iw - this.look.u(8.0f) - this.look.u(32.0f), cy + imageH / 2.0f - this.look.u(16.0f), "chev-r", mouseX, mouseY, now, 1, gallery.size(), overImage);
                this.dots(canvas, ix, cy + imageH + this.look.u(10.0f), iw, gallery.size(), mouseX, mouseY, now);
            }
            for (int i = 0; i < gallery.size() && i < 3; ++i) {
                this.catalog.picture(gallery.get((this.slide + i) % gallery.size()), PackCatalog.Shape.LARGE);
            }
        } else {
            this.block(canvas, ix, cy, iw, imageH, -15329511);
            float big = imageH * 0.62f;
            this.packIcon(canvas, item, ix + (iw - big) / 2.0f, cy + (imageH - big) / 2.0f - this.look.u(6.0f), big);
            if (!match.done) {
                this.spinner(canvas, ix + iw - this.look.u(18.0f), cy + this.look.u(18.0f), now);
            }
        }
        float f = gallery.size() > 1 ? 30.0f : 16.0f;
        float icon = this.look.u(36.0f);
        this.packIcon(canvas, item, ix, cy += imageH + this.look.u(f), icon);
        float tx = ix + icon + this.look.u(12.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, item.title(), ix + iw - tx, this.look.u(14.5f)), tx, cy + this.look.u(1.0f), Type.Face.BOLD, this.look.u(14.5f), -1183762);
        String state = item.selected() ? Lang.tr("packs.mine.state_on") : Lang.tr("packs.mine.state_off");
        Type.draw(canvas, state, tx, cy + this.look.u(21.0f), Type.Face.REGULAR, this.look.u(11.5f), item.selected() ? MenuLook.ACCENT : -2131890194);
        cy += icon + this.look.u(12.0f);
        String text = match.pack != null && !match.pack.summary.isEmpty() ? match.pack.summary : item.description();
        for (String line : RewindPage.wrap(canvas, text.replace('\n', ' '), iw, this.look.u(12.0f), 5)) {
            if (cy + this.look.u(17.0f) > y + h - this.look.u(this.convertible(item) ? 106.0f : 56.0f)) break;
            Type.draw(canvas, line, ix, cy, Type.Face.REGULAR, this.look.u(12.0f), -1460801554);
            cy += this.look.u(17.0f);
        }
        if (!item.file()) {
            return;
        }
        float bh = this.look.u(36.0f);
        float by = y + h - pad - bh;
        if (this.convertible(item)) {
            float ch = this.look.u(40.0f);
            float cy2 = by - ch - this.look.u(10.0f);
            boolean busy = this.converting.contains(item.id());
            String label = busy ? Lang.tr("packs.mine.converting") : Lang.tr("packs.mine.convert", InstalledPacks.gameVersionLabel());
            boolean cOver = Hits.over(mouseX, mouseY, Math.round(ix), Math.round(cy2), Math.round(iw), Math.round(ch));
            this.look.button(canvas, ix, cy2, iw, ch, label, MenuLook.Kind.GREEN, this.owner.hover("pk:convert", cOver && !busy, now), false, this.look.u(13.0f));
            if (!busy) {
                this.hits.add(Math.round(ix), Math.round(cy2), Math.round(iw), Math.round(ch), new Runnable(){

                    @Override
                    public void run() {
                        InstalledPacks.this.convert(item);
                    }
                });
            }
        }
        String label = (found = match.pack) != null ? Lang.tr("packs.mine.in_catalog") : Lang.tr("packs.mine.find");
        boolean over = Hits.over(mouseX, mouseY, Math.round(ix), Math.round(by), Math.round(iw), Math.round(bh));
        this.look.button(canvas, ix, by, iw, bh, label, MenuLook.Kind.DARK, this.owner.hover("pk:findcat", over, now), false, this.look.u(12.5f));
        this.hits.add(Math.round(ix), Math.round(by), Math.round(iw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                InstalledPacks.this.owner.find(found, found != null ? found.title : InstalledPacks.query(item.title()));
            }
        });
    }

    private void arrow(HudCanvas canvas, float x, float y, String icon, int mouseX, int mouseY, long now, final int step, final int count, boolean visible) {
        float s = this.look.u(32.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(s), Math.round(s));
        float lit = this.owner.hover("pk:arrow:" + step, over, now);
        float shown = this.owner.motion().to("pk:arrows", visible ? 1.0f : 0.35f, now);
        Gfx.pushAlpha(shown);
        if (this.look.modern) {
            Gfx.circle(canvas, x + s / 2.0f, y + s / 2.0f, s / 2.0f, MenuLook.mix(-1728053248, -654311424, lit));
        } else {
            Gfx.notch(canvas, x, y, s, s, this.look.u(3.0f), MenuLook.mix(-1728053248, -654311424, lit));
        }
        PxArt.icon(canvas, icon, x + this.look.u(8.0f), y + this.look.u(8.0f), s - this.look.u(16.0f), true, -1);
        Gfx.popAlpha();
        this.hits.add(Math.round(x), Math.round(y), Math.round(s), Math.round(s), new Runnable(){

            @Override
            public void run() {
                InstalledPacks.this.slide = (InstalledPacks.this.slide + step + count) % count;
                InstalledPacks.this.slideAt = (InstalledPacks.this.fadeAt = System.currentTimeMillis());
            }
        });
    }

    private void dots(HudCanvas canvas, float x, float y, float width, int count, int mouseX, int mouseY, long now) {
        float d = this.look.u(7.0f);
        float gap = this.look.u(7.0f);
        float wide = this.look.u(18.0f);
        float total = (float)(count - 1) * (d + gap) + wide;
        float cx = x + (width - total) / 2.0f;
        for (int i = 0; i < count; ++i) {
            int colour;
            final int index = i;
            float w = this.owner.motion().to("pk:dot:" + i, i == this.slide ? wide : d, now);
            int n = colour = i == this.slide ? MenuLook.ACCENT : 0x40FFFFFF;
            if (this.look.modern) {
                Gfx.roundRect(canvas, cx, y, w, d, d / 2.0f, colour);
            } else {
                Gfx.rect(canvas, cx, y, w, d, colour);
            }
            this.hits.add(Math.round(cx - this.look.u(2.0f)), Math.round(y - this.look.u(6.0f)), Math.round(w + this.look.u(4.0f)), Math.round(d + this.look.u(12.0f)), new Runnable(){

                @Override
                public void run() {
                    InstalledPacks.this.slide = index;
                    InstalledPacks.this.slideAt = (InstalledPacks.this.fadeAt = System.currentTimeMillis());
                }
            });
            cx += w + gap;
        }
    }

    private boolean draw(HudCanvas canvas, String key, PackCatalog.Picture picture, float x, float y, float w, float h, float radius) {
        Object texture = this.slides.texture(canvas, key, picture, this.owner.frame(), this.look.modern, Math.round(radius / Math.max(1.0f, w) * (float)picture.width));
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

    private void block(HudCanvas canvas, float x, float y, float w, float h, int argb) {
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(12.0f), argb);
        } else {
            Gfx.notch(canvas, x, y, w, h, this.look.u(3.0f), argb);
        }
    }

    private void spinner(HudCanvas canvas, float cx, float cy, long now) {
        float r = this.look.u(10.0f);
        for (int i = 0; i < 8; ++i) {
            double angle = (double)i * Math.PI / 4.0;
            float alpha = (float)((((long)i - now / 90L) % 8L + 8L) % 8L) / 8.0f;
            float d = this.look.u(3.5f);
            Gfx.rect(canvas, cx + (float)Math.cos(angle) * r - d / 2.0f, cy + (float)Math.sin(angle) * r - d / 2.0f, d, d, Math.round(230.0f * alpha) << 24 | 0xFFFFFF);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean convertible(final PackLibrary.Item item) {
        Integer known;
        if (!item.file() || item.compatible() || !item.id().toLowerCase(Locale.ROOT).endsWith(".zip")) {
            return false;
        }
        Map<String, Integer> map = this.formats;
        synchronized (map) {
            known = this.formats.get(item.id());
            if (known == null) {
                this.formats.put(item.id(), -2);
            }
        }
        if (known == null) {
            final File file = new File(this.library.folder(), item.id().substring(5));
            WORK.execute(new Runnable(){

                /*
                 * WARNING - Removed try catching itself - possible behaviour change.
                 */
                @Override
                public void run() {
                    int format = PackConverter.format(file);
                    Map map = InstalledPacks.this.formats;
                    synchronized (map) {
                        InstalledPacks.this.formats.put(item.id(), format);
                    }
                }
            });
            return false;
        }
        return known >= 1 && known < 4 && this.library.resourceFormat() >= 4;
    }

    private void convert(final PackLibrary.Item item) {
        if (!this.converting.add(item.id())) {
            return;
        }
        final File folder = this.library.folder();
        final File source = new File(folder, item.id().substring(5));
        final int format = this.library.resourceFormat();
        final String base = source.getName().replaceAll("(?i)\\.zip$", "");
        UiSounds.equip();
        WORK.execute(new Runnable(){

            @Override
            public void run() {
                String made = null;
                try {
                    File target = new File(folder, base + " (" + InstalledPacks.gameVersionLabel() + ").zip");
                    int i = 2;
                    while (target.exists()) {
                        target = new File(folder, base + " (" + InstalledPacks.gameVersionLabel() + ") " + i + ".zip");
                        ++i;
                    }
                    made = PackConverter.convert((File)source, (File)target, (int)format).file.getName();
                }
                catch (Exception failed) {
                    made = null;
                }
                InstalledPacks.this.converted.add(new String[]{item.id(), made});
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void settleConversions() {
        List<String[]> list = this.converted;
        synchronized (list) {
            for (String[] done : this.converted) {
                this.converting.remove(done[0]);
                PackLibrary.Item old = this.find(done[0]);
                if (done[1] == null || old == null) {
                    this.owner.say(Lang.tr("packs.mine.convert_failed"));
                    continue;
                }
                String problem = this.library.replaced(old, done[1]);
                this.shown = "file/" + done[1];
                this.owner.say(problem == null ? Lang.tr("packs.mine.converted") : problem);
                UiSounds.toggle(true);
            }
            this.converted.clear();
        }
    }

    static String gameVersionLabel() {
        String version = PackBrowser.gameVersion();
        return version == null || version.trim().isEmpty() ? "1.21" : version.trim();
    }

    private void prefetch(PackLibrary.Item item) {
        Match match = this.match(item);
        if (!match.gallery.isEmpty()) {
            this.catalog.picture(match.gallery.get(0), PackCatalog.Shape.LARGE);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Match match(PackLibrary.Item item) {
        Match known;
        Map<String, Match> map = this.matches;
        synchronized (map) {
            known = this.matches.get(item.id());
            if (known != null) {
                return known;
            }
            known = new Match();
            this.matches.put(item.id(), known);
        }
        final Match match = known;
        final String query = InstalledPacks.query(item.title());
        if (query.length() < 3 || !item.file() || item.fixed()) {
            match.done = true;
            return match;
        }
        this.catalog.page(null, null, query, "popular", 1, new PackCatalog.Done<PackCatalog.Page>(){

            @Override
            public void done(PackCatalog.Page page) {
                PackCatalog.Pack best = null;
                for (PackCatalog.Pack each : page.packs) {
                    if (!InstalledPacks.similar(query, each.title)) continue;
                    best = each;
                    break;
                }
                if (best == null) {
                    match.done = true;
                    return;
                }
                match.pack = best;
                final PackCatalog.Pack chosen = best;
                InstalledPacks.this.catalog.details(best.slug, new PackCatalog.Done<PackCatalog.Details>(){

                    @Override
                    public void done(PackCatalog.Details details) {
                        List<String> gallery = details != null ? details.gallery : (chosen.cover == null ? Collections.emptyList() : Collections.singletonList(chosen.cover));
                        match.gallery = gallery;
                        match.done = true;
                    }
                });
            }
        });
        return match;
    }

    static String query(String title) {
        String text = title.replaceAll("(?i)\\.zip$", "").replaceAll("[_\\-\\[\\]()+]", " ").replaceAll("(?i)\\b(v|ver)?\\d+(\\.\\d+)*x?\\b", " ").replaceAll("\\s+", " ").trim();
        return text.length() > 40 ? text.substring(0, 40).trim() : text;
    }

    static boolean similar(String query, String title) {
        LinkedHashSet<String> words = new LinkedHashSet<String>();
        for (String word : query.toLowerCase(Locale.ROOT).split(" ")) {
            if (word.length() < 4 || word.equals("pack") || word.equals("texture") || word.equals("resource") || word.equals("minecraft")) continue;
            words.add(word);
        }
        String lower = title.toLowerCase(Locale.ROOT);
        for (String word : words) {
            if (!lower.contains(word)) continue;
            return true;
        }
        return false;
    }

    private void storeFavourites() {
        if (this.prefs == null) {
            return;
        }
        StringBuilder out = new StringBuilder();
        for (String id : this.favourites) {
            out.append(id).append('\n');
        }
        try {
            this.prefs.put("favourites", out.toString());
            this.prefs.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void footer(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float h = this.look.u(42.0f);
        float bx = x;
        bx += this.button(canvas, bx, y, h, Lang.tr("packs.mine.folder"), "folder", MenuLook.Kind.DARK, mouseX, mouseY, now, "folder", new Runnable(){

            @Override
            public void run() {
                InstalledPacks.this.library.openFolder();
            }
        }, 0.0f) + this.look.u(10.0f);
        this.classicSwitch(canvas, bx + this.look.u(6.0f), y, h, mouseX, mouseY, now);
        String hint = Lang.tr("packs.mine.drag_hint");
        float hw = Type.width(canvas, hint, Type.Face.REGULAR, this.look.u(11.5f));
        String done = Lang.tr("packs.mine.done");
        float doneW = Math.max(this.look.u(200.0f), Type.width(canvas, done, Type.Face.BOLD, this.look.u(14.0f)) + this.look.u(60.0f));
        Type.draw(canvas, hint, x + width - doneW - this.look.u(20.0f) - hw, y + (h - this.look.u(11.5f) * 1.2f) / 2.0f, Type.Face.REGULAR, this.look.u(11.5f), -2131890194);
        this.button(canvas, x + width - doneW, y, h, done, "check", MenuLook.Kind.GREEN, mouseX, mouseY, now, "done", new Runnable(){

            @Override
            public void run() {
                InstalledPacks.this.library.done();
            }
        }, doneW);
    }

    private void classicSwitch(HudCanvas canvas, float x, float y, float h, int mouseX, int mouseY, long now) {
        if (this.classicAt > 0L && now - this.classicAt > 240L) {
            this.classicAt = 0L;
            PackPrefs.classic(true);
            this.library.classic();
        }
        float progress = this.owner.motion().to("pk:classic", this.classicAt > 0L ? 1.0f : 0.0f, now);
        String label = Lang.tr("packs.mine.classic");
        float size = this.look.u(12.5f);
        float w = this.look.u(42.0f) + this.look.u(10.0f) + Type.width(canvas, label, Type.Face.BOLD, size);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.owner.hover("pk:classic:hover", over, now);
        this.look.toggle(canvas, x, y + (h - this.look.u(22.0f)) / 2.0f, progress);
        Type.draw(canvas, label, x + this.look.u(52.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, MenuLook.mix(-1460801554, -1183762, lit));
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                if (InstalledPacks.this.classicAt == 0L) {
                    InstalledPacks.this.classicAt = System.currentTimeMillis();
                    UiSounds.toggle(true);
                }
            }
        });
    }

    private float button(HudCanvas canvas, float x, float y, float h, String label, String icon, MenuLook.Kind kind, int mouseX, int mouseY, long now, String key, Runnable action, float fixedW) {
        float size = this.look.u(kind == MenuLook.Kind.GREEN ? 14.0f : 13.0f);
        float w = fixedW > 0.0f ? fixedW : Type.width(canvas, label, Type.Face.BOLD, size) + (icon == null ? this.look.u(36.0f) : this.look.u(60.0f));
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        this.look.plate(canvas, x, y, w, h, kind, this.owner.hover("pk:" + key, over, now), false);
        int ink = MenuLook.ink(kind);
        float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
        float iconSize = this.look.u(16.0f);
        float total = Type.width(canvas, label, Type.Face.BOLD, size) + (icon == null ? 0.0f : iconSize + this.look.u(10.0f));
        float lx = x + (w - total) / 2.0f;
        if (icon != null) {
            PxArt.icon(canvas, icon, lx, y + (h - iconSize) / 2.0f - lift, iconSize, !"folder".equals(icon), "folder".equals(icon) ? -1 : ink);
            lx += iconSize + this.look.u(10.0f);
        }
        Type.draw(canvas, label, lx, y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        return w;
    }

    void clicked() {
        this.typing = false;
        this.pressed = null;
        this.dragging = false;
    }

    boolean drag(int x, int y) {
        if (this.pressed == null) {
            return false;
        }
        this.dragX = x;
        this.dragY = y;
        if (!this.dragging && Math.abs((float)x - this.pressX) + Math.abs((float)y - this.pressY) > this.look.u(4.0f)) {
            this.dragging = true;
            this.renaming = null;
            UiSounds.click();
        }
        if (this.dragging) {
            float edge = this.look.u(30.0f);
            int step = this.look.ui(8.0f);
            if ((float)y < this.listTop + edge) {
                this.scrollBy(x, -step);
            } else if ((float)y > this.listBottom - edge) {
                this.scrollBy(x, step);
            }
        }
        return true;
    }

    private void scrollBy(int x, int step) {
        if ((float)x < this.columnSplit) {
            this.scrollLeft = Math.max(0, Math.min(this.maxLeft, this.scrollLeft + step));
        } else {
            this.scrollRight = Math.max(0, Math.min(this.maxRight, this.scrollRight + step));
        }
    }

    void release(int x, int y) {
        boolean toOn;
        PackLibrary.Item item = this.pressed;
        boolean wasDragging = this.dragging;
        this.pressed = null;
        this.dragging = false;
        if (item == null || !wasDragging) {
            return;
        }
        boolean bl = toOn = (float)x >= this.columnSplit;
        if (toOn) {
            int index = this.dropIndex(this.library.selected(), this.scrollRight);
            this.place(item, index);
            this.owner.motion().snap("pk:pos:on:" + item.id(), (float)y - this.grabY - (this.listTop + this.look.u(6.0f)) + (float)this.scrollRight, System.currentTimeMillis());
            UiSounds.toggle(true);
        } else if (this.pressedOn) {
            item.toggle();
            this.owner.motion().snap("pk:pos:off:" + item.id(), (float)y - this.grabY - (this.listTop + this.look.u(6.0f)) + (float)this.scrollLeft, System.currentTimeMillis());
            UiSounds.toggle(false);
        }
        this.shown = item.id();
    }

    private void place(PackLibrary.Item item, int index) {
        if (!item.selected()) {
            item.toggle();
        }
        for (int guard = 0; guard < 200; ++guard) {
            List<PackLibrary.Item> now = this.library.selected();
            int at = -1;
            for (int i = 0; i < now.size(); ++i) {
                if (!now.get(i).id().equals(item.id())) continue;
                at = i;
                break;
            }
            if (at < 0 || at == index) {
                return;
            }
            PackLibrary.Item current = now.get(at);
            if (at > index && current.canMoveUp()) {
                current.moveUp();
                continue;
            }
            if (at < index && current.canMoveDown()) {
                current.moveDown();
                continue;
            }
            return;
        }
    }

    boolean scroll(int x, int y, double amount) {
        Match match;
        int step;
        int n = step = amount > 0.0 ? -this.look.ui(58.0f) : this.look.ui(58.0f);
        if ((float)x < this.columnSplit) {
            this.scrollLeft = Math.max(0, Math.min(this.maxLeft, this.scrollLeft + step));
        } else if ((float)x < this.rightX + this.columnW) {
            this.scrollRight = Math.max(0, Math.min(this.maxRight, this.scrollRight + step));
        } else if (this.slideFor != null && (match = this.matches.get(this.slideFor)) != null && match.gallery.size() > 1) {
            this.slide = (this.slide + (amount > 0.0 ? -1 : 1) + match.gallery.size()) % match.gallery.size();
            this.slideAt = this.fadeAt = System.currentTimeMillis();
        }
        return true;
    }

    boolean type(char character) {
        if (this.renaming != null) {
            if (character < ' ' || this.name.length() >= 60 || "/\\:*?\"<>|".indexOf(character) >= 0) {
                return true;
            }
            this.name.append(character);
            return true;
        }
        if (!this.typing || character < ' ' || this.search.length() >= 40) {
            return false;
        }
        this.search.append(character);
        this.scrollLeft = 0;
        return true;
    }

    boolean backspace() {
        if (this.renaming != null) {
            if (this.name.length() > 0) {
                this.name.setLength(this.name.length() - 1);
            }
            return true;
        }
        if (!this.typing) {
            return false;
        }
        if (this.search.length() > 0) {
            this.search.setLength(this.search.length() - 1);
        }
        return true;
    }

    private Set<String> ids() {
        LinkedHashSet<String> all = new LinkedHashSet<String>();
        for (PackLibrary.Item each : this.library.selected()) {
            all.add(each.id());
        }
        for (PackLibrary.Item each : this.library.available()) {
            all.add(each.id());
        }
        return all;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void renamed(String old, Set<String> before) {
        for (String id : this.ids()) {
            if (before.contains(id)) continue;
            if (this.favourites.remove(old)) {
                this.favourites.add(id);
                this.storeFavourites();
            }
            if (old.equals(this.shown)) {
                this.shown = id;
            }
            Map<String, Match> map = this.matches;
            synchronized (map) {
                this.matches.remove(old);
            }
            return;
        }
    }

    boolean key(boolean enter) {
        if (this.renaming != null && enter) {
            PackLibrary.Item item = this.find(this.renaming);
            String wanted = this.name.toString().trim();
            this.renaming = null;
            if (item != null && !wanted.isEmpty() && !wanted.equals(item.title().replaceAll("(?i)\\.zip$", ""))) {
                Set<String> before = this.ids();
                String problem = this.library.rename(item, wanted);
                this.owner.say(problem == null ? Lang.tr("packs.mine.renamed") : problem);
                if (problem == null) {
                    this.renamed(item.id(), before);
                }
            }
            return true;
        }
        if (this.typing && enter) {
            this.typing = false;
            return true;
        }
        return this.typing || this.renaming != null;
    }

    boolean back() {
        if (this.renaming != null) {
            this.renaming = null;
            return true;
        }
        if (this.typing) {
            this.typing = false;
            return true;
        }
        if (this.deleting != null) {
            this.deleting = null;
            return true;
        }
        return false;
    }

    static final class Match {
        volatile boolean done;
        volatile PackCatalog.Pack pack;
        volatile List<String> gallery = Collections.emptyList();

        Match() {
        }
    }
}

